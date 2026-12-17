package com.example.ui.viewmodel

import android.annotation.SuppressLint
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.DifficultyLevel
import com.example.data.MathOperation
import com.example.data.PracticeSettings
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.AudioTranscriptionConfig
import com.google.firebase.ai.type.GenerativeBackend
import com.google.firebase.ai.type.LiveSession
import com.google.firebase.ai.type.PublicPreviewAPI
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ResponseModality
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.Transcription
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.liveGenerationConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout

private const val TAG = "VoiceCoachViewModel"
private const val LIVE_CONNECT_TIMEOUT_MS = 20_000L

enum class TranscriptSpeaker { USER, COACH }

data class VoiceTranscriptTurn(
  val id: Long,
  val speaker: TranscriptSpeaker,
  val text: String,
)

sealed interface VoiceSessionStatus {
  data object Idle : VoiceSessionStatus
  data object Connecting : VoiceSessionStatus
  data object Live : VoiceSessionStatus
  data class Error(val message: String) : VoiceSessionStatus
}

data class VoiceCoachUiState(
  val status: VoiceSessionStatus = VoiceSessionStatus.Idle,
  val transcripts: List<VoiceTranscriptTurn> = emptyList(),
  val activeTopicHint: String? = null,
  val isSessionActive: Boolean = false,
)

@OptIn(PublicPreviewAPI::class)
class VoiceCoachViewModel : ViewModel() {

  private val _uiState = MutableStateFlow(VoiceCoachUiState())
  val uiState: StateFlow<VoiceCoachUiState> = _uiState.asStateFlow()

  private var liveSession: LiveSession? = null
  private var nextTurnId = 1L

  fun setTopicHint(hint: String?) {
    _uiState.update { it.copy(activeTopicHint = hint) }
  }

  private fun buildSystemInstruction(settings: PracticeSettings, topicHint: String?): String {
    val ops = settings.enabledOperations.joinToString(", ") { "${it.label} (${it.symbol})" }
    val diffDesc = when (settings.difficulty) {
      DifficultyLevel.STARTER -> "Starter level (small whole numbers 1 to 15)"
      DifficultyLevel.CHALLENGER -> "Challenger level (times tables up to 12 and two-digit arithmetic)"
      DifficultyLevel.MASTER -> "Master level (fast mental math up to 99 and multi-digit products)"
    }
    val topicLine = if (!topicHint.isNullOrBlank()) {
      "The learner just asked about: $topicHint. Start by warmly greeting them and addressing that topic."
    } else {
      "Start with a brief, enthusiastic greeting and offer to quiz them aloud or teach a quick mental-math trick."
    }
    return """
      You are Sparky, an upbeat, encouraging, concise voice math coach inside MathSpark.
      Keep every spoken reply short, friendly, and conversational (1 to 3 sentences max) so it feels like a snappy live voice conversation.
      Focus on fundamental arithmetic skills: $ops at $diffDesc.
      When quizzing, ask ONE math question at a time, wait for the learner's spoken answer, praise correct answers energetically, and if they miss, give a quick mental-math trick (like breaking tens or doubling) and invite them to try again.
      $topicLine
    """.trimIndent()
  }

  private fun createLiveModel(
    modelName: String,
    systemPrompt: String,
  ) = Firebase.ai(backend = GenerativeBackend.googleAI()).liveModel(
    modelName = modelName,
    generationConfig = liveGenerationConfig {
      responseModality = ResponseModality.AUDIO
      inputAudioTranscription = AudioTranscriptionConfig()
      outputAudioTranscription = AudioTranscriptionConfig()
    },
    systemInstruction = content { text(systemPrompt) },
  )

  private fun isTransientFailure(e: Exception): Boolean {
    if (e is RequestTimeoutException || e is QuotaExceededException) return true
    if (e is ServerException) {
      val msg = e.message.orEmpty().lowercase()
      if ("app check" in msg || Regex("\\b(?:400|401|403)\\b").containsMatchIn(msg)) return false
      return Regex("\\b(?:429|503|504)\\b").containsMatchIn(msg) ||
        listOf("unavailable", "overloaded", "high demand", "quota", "rate limit").any { it in msg }
    }
    return false
  }

  @SuppressLint("MissingPermission")
  fun startVoiceSession(settings: PracticeSettings, initialPrompt: String? = null) {
    if (_uiState.value.status is VoiceSessionStatus.Connecting ||
      _uiState.value.status is VoiceSessionStatus.Live
    ) {
      return
    }

    viewModelScope.launch {
      _uiState.update {
        it.copy(
          status = VoiceSessionStatus.Connecting,
          isSessionActive = true,
        )
      }

      val systemPrompt = buildSystemInstruction(settings, initialPrompt ?: _uiState.value.activeTopicHint)

      try {
        val session = connectWithFallback(systemPrompt)
        liveSession = session

        withContext(Dispatchers.Main) {
          session.startAudioConversation(
            functionCallHandler = null,
            transcriptHandler = ::onTranscriptReceived,
            enableInterruptions = true,
          )
        }

        _uiState.update {
          it.copy(
            status = VoiceSessionStatus.Live,
            isSessionActive = true,
          )
        }

        val greetingCue = initialPrompt
          ?: "Hi Sparky! Say hello briefly and ask me if I want a quick voice quiz or a math tip."
        sendTextCueInternal(session, greetingCue)
      } catch (e: TimeoutCancellationException) {
        Log.e(TAG, "Timed out connecting to Gemini Live", e)
        cleanupSession()
        _uiState.update {
          it.copy(
            status = VoiceSessionStatus.Error("Voice connection timed out. Check your network and try again."),
            isSessionActive = false,
          )
        }
      } catch (e: CancellationException) {
        cleanupSession()
        throw e
      } catch (e: Exception) {
        Log.e(TAG, "Failed to start voice conversation", e)
        cleanupSession()
        _uiState.update {
          it.copy(
            status = VoiceSessionStatus.Error(
              e.localizedMessage ?: "Unable to start live voice session."
            ),
            isSessionActive = false,
          )
        }
      }
    }
  }

  private suspend fun connectWithFallback(systemPrompt: String): LiveSession {
    val primary = createLiveModel("gemini-4-live", systemPrompt)
    try {
      return withTimeout(LIVE_CONNECT_TIMEOUT_MS) {
        primary.connect()
      }
    } catch (e: TimeoutCancellationException) {
      currentCoroutineContext().ensureActive()
      Log.w(TAG, "Primary live model timed out, trying fallback gemini-3.8-live", e)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      if (!isTransientFailure(e)) throw e
      Log.w(TAG, "Primary live model transient failure, trying fallback gemini-3.8-live", e)
    }

    val fallback = createLiveModel("gemini-3.8-live", systemPrompt)
    return withTimeout(LIVE_CONNECT_TIMEOUT_MS) {
      fallback.connect()
    }
  }

  fun sendQuickPrompt(prompt: String) {
    val session = liveSession ?: return
    appendTranscript(TranscriptSpeaker.USER, prompt)
    viewModelScope.launch {
      try {
        sendTextCueInternal(session, prompt)
      } catch (e: CancellationException) {
        throw e
      } catch (e: Exception) {
        Log.e(TAG, "Failed sending prompt to live session", e)
        _uiState.update {
          it.copy(status = VoiceSessionStatus.Error(e.localizedMessage ?: "Failed to send prompt."))
        }
      }
    }
  }

  private suspend fun sendTextCueInternal(session: LiveSession, text: String) {
    session.send(text)
  }

  private fun onTranscriptReceived(input: Transcription?, output: Transcription?) {
    input?.text?.takeIf { it.isNotBlank() }?.let { chunk ->
      appendTranscript(TranscriptSpeaker.USER, chunk)
    }
    output?.text?.takeIf { it.isNotBlank() }?.let { chunk ->
      appendTranscript(TranscriptSpeaker.COACH, chunk)
    }
  }

  private fun appendTranscript(speaker: TranscriptSpeaker, delta: String) {
    _uiState.update { state ->
      val list = state.transcripts.toMutableList()
      val last = list.lastOrNull()
      if (last != null && last.speaker == speaker) {
        val merged = mergeTranscriptChunk(last.text, delta)
        list[list.lastIndex] = last.copy(text = merged)
      } else {
        list.add(
          VoiceTranscriptTurn(
            id = nextTurnId++,
            speaker = speaker,
            text = delta.trimStart(),
          )
        )
      }
      state.copy(transcripts = list)
    }
  }

  private fun mergeTranscriptChunk(existing: String, delta: String): String {
    if (existing.isBlank()) return delta.trimStart()
    val needsSpace = !existing.endsWith(" ") &&
      !delta.startsWith(" ") &&
      delta.firstOrNull()?.let { it.isLetterOrDigit() } == true
    return if (needsSpace) "$existing $delta" else "$existing$delta"
  }

  fun stopVoiceSession() {
    viewModelScope.launch {
      cleanupSession()
      _uiState.update {
        it.copy(
          status = VoiceSessionStatus.Idle,
          isSessionActive = false,
        )
      }
    }
  }

  fun clearTranscripts() {
    _uiState.update { it.copy(transcripts = emptyList()) }
  }

  private suspend fun cleanupSession() {
    val session = liveSession ?: return
    liveSession = null
    try {
      withContext(Dispatchers.Main) {
        session.stopAudioConversation()
      }
    } catch (e: Exception) {
      Log.w(TAG, "Error stopping audio conversation", e)
    }
    try {
      session.close()
    } catch (e: Exception) {
      Log.w(TAG, "Error closing live session", e)
    }
  }

  override fun onCleared() {
    val session = liveSession
    liveSession = null
    if (session != null) {
      try {
        session.stopAudioConversation()
      } catch (_: Exception) {
      }
    }
    super.onCleared()
  }
}
