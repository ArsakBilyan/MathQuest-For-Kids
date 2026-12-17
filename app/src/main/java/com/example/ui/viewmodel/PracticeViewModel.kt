package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.DifficultyLevel
import com.example.data.MatchPair
import com.example.data.MathOperation
import com.example.data.MathProblemGenerator
import com.example.data.MissedProblem
import com.example.data.MiniGameType
import com.example.data.MissingNumberQuestion
import com.example.data.MultipleChoiceQuestion
import com.example.data.OperationStat
import com.example.data.PracticePreferencesRepository
import com.example.data.PracticeSettings
import com.example.data.RoundSummary
import com.example.data.SessionTotals
import com.example.data.TrueFalseQuestion
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class FeedbackBanner(
  val isCorrect: Boolean,
  val message: String,
  val correctionEquation: String? = null,
)

data class SpeedBlitzUiState(
  val questionIndex: Int = 0,
  val totalQuestions: Int = MiniGameType.SPEED_BLITZ.roundSize,
  val question: MultipleChoiceQuestion? = null,
  val selectedOption: Int? = null,
  val score: Int = 0,
  val streak: Int = 0,
  val bestStreak: Int = 0,
  val timeRemainingMs: Long = 12_000L,
  val totalTimeMs: Long = 12_000L,
  val feedback: FeedbackBanner? = null,
  val isTransitioning: Boolean = false,
)

data class MissingNumberUiState(
  val questionIndex: Int = 0,
  val totalQuestions: Int = MiniGameType.MISSING_NUMBER.roundSize,
  val question: MissingNumberQuestion? = null,
  val typedInput: String = "",
  val score: Int = 0,
  val streak: Int = 0,
  val bestStreak: Int = 0,
  val timeRemainingMs: Long = 15_000L,
  val totalTimeMs: Long = 15_000L,
  val feedback: FeedbackBanner? = null,
  val isTransitioning: Boolean = false,
)

data class BubbleCard(
  val id: String,
  val pairId: Int,
  val isExpression: Boolean,
  val label: String,
  val operation: MathOperation,
  val isMatched: Boolean = false,
)

data class BubbleMatchUiState(
  val waveIndex: Int = 0,
  val totalWaves: Int = MiniGameType.BUBBLE_MATCH.roundSize,
  val expressionBubbles: List<BubbleCard> = emptyList(),
  val answerBubbles: List<BubbleCard> = emptyList(),
  val selectedExpressionId: String? = null,
  val selectedAnswerId: String? = null,
  val activePairs: List<MatchPair> = emptyList(),
  val score: Int = 0,
  val streak: Int = 0,
  val bestStreak: Int = 0,
  val timeRemainingMs: Long = 28_000L,
  val totalTimeMs: Long = 28_000L,
  val feedback: FeedbackBanner? = null,
)

data class TrueFalseUiState(
  val questionIndex: Int = 0,
  val totalQuestions: Int = MiniGameType.TRUE_FALSE_RUSH.roundSize,
  val question: TrueFalseQuestion? = null,
  val score: Int = 0,
  val streak: Int = 0,
  val bestStreak: Int = 0,
  val timeRemainingMs: Long = 8_000L,
  val totalTimeMs: Long = 8_000L,
  val feedback: FeedbackBanner? = null,
  val isTransitioning: Boolean = false,
)

class PracticeViewModel @JvmOverloads constructor(
  application: Application,
  private val prefsRepo: PracticePreferencesRepository = PracticePreferencesRepository(application),
  private val generator: MathProblemGenerator = MathProblemGenerator(),
) : AndroidViewModel(application) {

  val settings: StateFlow<PracticeSettings> = prefsRepo.settingsFlow.stateIn(
    scope = viewModelScope,
    started = SharingStarted.WhileSubscribed(5_000L),
    initialValue = PracticeSettings(),
  )

  private val _sessionTotals = MutableStateFlow(SessionTotals())
  val sessionTotals: StateFlow<SessionTotals> = _sessionTotals.asStateFlow()

  private val _speedBlitz = MutableStateFlow(SpeedBlitzUiState())
  val speedBlitz: StateFlow<SpeedBlitzUiState> = _speedBlitz.asStateFlow()

  private val _missingNumber = MutableStateFlow(MissingNumberUiState())
  val missingNumber: StateFlow<MissingNumberUiState> = _missingNumber.asStateFlow()

  private val _bubbleMatch = MutableStateFlow(BubbleMatchUiState())
  val bubbleMatch: StateFlow<BubbleMatchUiState> = _bubbleMatch.asStateFlow()

  private val _trueFalse = MutableStateFlow(TrueFalseUiState())
  val trueFalse: StateFlow<TrueFalseUiState> = _trueFalse.asStateFlow()

  private val _lastSummary = MutableStateFlow<RoundSummary?>(null)
  val lastSummary: StateFlow<RoundSummary?> = _lastSummary.asStateFlow()

  private val _roundCompleteEvent = MutableStateFlow<MiniGameType?>(null)
  val roundCompleteEvent: StateFlow<MiniGameType?> = _roundCompleteEvent.asStateFlow()

  private var timerJob: Job? = null
  private var roundStartMillis: Long = 0L
  private val roundOpTotals = mutableMapOf<MathOperation, Int>()
  private val roundOpCorrect = mutableMapOf<MathOperation, Int>()
  private val roundMissed = mutableListOf<MissedProblem>()

  fun toggleOperation(operation: MathOperation) {
    viewModelScope.launch { prefsRepo.toggleOperation(operation) }
  }

  fun setDifficulty(difficulty: DifficultyLevel) {
    viewModelScope.launch { prefsRepo.setDifficulty(difficulty) }
  }

  fun setTimedMode(enabled: Boolean) {
    viewModelScope.launch { prefsRepo.setTimedMode(enabled) }
  }

  fun setHapticsEnabled(enabled: Boolean) {
    viewModelScope.launch { prefsRepo.setHapticsEnabled(enabled) }
  }

  fun consumeRoundCompleteEvent() {
    _roundCompleteEvent.value = null
  }

  fun cancelActiveRoundTimer() {
    timerJob?.cancel()
    timerJob = null
  }

  private fun resetRoundTracking() {
    cancelActiveRoundTimer()
    roundStartMillis = System.currentTimeMillis()
    roundOpTotals.clear()
    roundOpCorrect.clear()
    roundMissed.clear()
    _roundCompleteEvent.value = null
  }

  private fun recordAttempt(
    operation: MathOperation,
    isCorrect: Boolean,
    prompt: String,
    correction: String,
  ) {
    roundOpTotals[operation] = (roundOpTotals[operation] ?: 0) + 1
    if (isCorrect) {
      roundOpCorrect[operation] = (roundOpCorrect[operation] ?: 0) + 1
    } else {
      roundMissed.add(MissedProblem(operation, prompt, correction))
    }
  }

  private fun finishRound(
    type: MiniGameType,
    score: Int,
    bestStreak: Int,
  ) {
    cancelActiveRoundTimer()
    val totalCount = roundOpTotals.values.sum()
    val correctCount = roundOpCorrect.values.sum()
    val elapsed = ((System.currentTimeMillis() - roundStartMillis) / 1000L).toInt().coerceAtLeast(1)
    val stats = MathOperation.entries.mapNotNull { op ->
      val total = roundOpTotals[op] ?: 0
      if (total == 0) null else OperationStat(op, total, roundOpCorrect[op] ?: 0)
    }

    val summary = RoundSummary(
      miniGameType = type,
      score = score,
      correctCount = correctCount,
      totalCount = totalCount,
      bestStreak = bestStreak,
      elapsedSeconds = elapsed,
      operationStats = stats,
      missedProblems = roundMissed.toList(),
    )
    _lastSummary.value = summary
    _sessionTotals.update { cur ->
      cur.copy(
        roundsPlayed = cur.roundsPlayed + 1,
        totalSolved = cur.totalSolved + totalCount,
        totalCorrect = cur.totalCorrect + correctCount,
        bestStreak = maxOf(cur.bestStreak, bestStreak),
        totalScore = cur.totalScore + score,
      )
    }
    _roundCompleteEvent.value = type
  }

  // ---------------- SPEED BLITZ ----------------

  fun startSpeedBlitz() {
    resetRoundTracking()
    val currentSettings = settings.value
    val timeMs = currentSettings.difficulty.timePerQuestionSeconds * 1000L
    val first = generator.generateMultipleChoice(
      currentSettings.enabledOperations,
      currentSettings.difficulty,
    )
    _speedBlitz.value = SpeedBlitzUiState(
      questionIndex = 0,
      totalQuestions = MiniGameType.SPEED_BLITZ.roundSize,
      question = first,
      timeRemainingMs = timeMs,
      totalTimeMs = timeMs,
    )
    if (currentSettings.timedMode) {
      startSpeedBlitzTimer()
    }
  }

  private fun startSpeedBlitzTimer() {
    timerJob?.cancel()
    timerJob = viewModelScope.launch {
      while (_speedBlitz.value.timeRemainingMs > 0 && !_speedBlitz.value.isTransitioning) {
        delay(50L)
        _speedBlitz.update { it.copy(timeRemainingMs = (it.timeRemainingMs - 50L).coerceAtLeast(0L)) }
      }
      if (_speedBlitz.value.timeRemainingMs <= 0L && !_speedBlitz.value.isTransitioning) {
        handleSpeedBlitzTimeout()
      }
    }
  }

  private fun handleSpeedBlitzTimeout() {
    val q = _speedBlitz.value.question ?: return
    recordAttempt(q.operation, false, q.expression, q.fullEquation)
    _speedBlitz.update {
      it.copy(
        streak = 0,
        isTransitioning = true,
        feedback = FeedbackBanner(
          isCorrect = false,
          message = "Time's up! ${q.fullEquation}",
          correctionEquation = q.fullEquation,
        ),
      )
    }
    advanceSpeedBlitzAfterDelay()
  }

  fun submitSpeedBlitzOption(option: Int) {
    val state = _speedBlitz.value
    val q = state.question ?: return
    if (state.isTransitioning) return
    cancelActiveRoundTimer()

    val isCorrect = option == q.correctAnswer
    recordAttempt(q.operation, isCorrect, q.expression, q.fullEquation)

    val newStreak = if (isCorrect) state.streak + 1 else 0
    val multiplier = when {
      newStreak >= 6 -> 3
      newStreak >= 3 -> 2
      else -> 1
    }
    val timeBonus = if (isCorrect && settings.value.timedMode) {
      ((state.timeRemainingMs / 1000L) * 5).toInt()
    } else 0
    val points = if (isCorrect) (100 * multiplier) + timeBonus else 0

    _speedBlitz.update {
      it.copy(
        selectedOption = option,
        score = it.score + points,
        streak = newStreak,
        bestStreak = maxOf(it.bestStreak, newStreak),
        isTransitioning = true,
        feedback = if (isCorrect) {
          FeedbackBanner(true, "+$points pts${if (multiplier > 1) " (×$multiplier!)" else ""}")
        } else {
          FeedbackBanner(false, "Not quite! ${q.fullEquation}", q.fullEquation)
        },
      )
    }
    advanceSpeedBlitzAfterDelay()
  }

  private fun advanceSpeedBlitzAfterDelay() {
    viewModelScope.launch {
      delay(900L)
      val cur = _speedBlitz.value
      val nextIdx = cur.questionIndex + 1
      if (nextIdx >= cur.totalQuestions) {
        finishRound(MiniGameType.SPEED_BLITZ, cur.score, cur.bestStreak)
      } else {
        val currentSettings = settings.value
        val timeMs = currentSettings.difficulty.timePerQuestionSeconds * 1000L
        val nextQ = generator.generateMultipleChoice(
          currentSettings.enabledOperations,
          currentSettings.difficulty,
        )
        _speedBlitz.update {
          it.copy(
            questionIndex = nextIdx,
            question = nextQ,
            selectedOption = null,
            feedback = null,
            isTransitioning = false,
            timeRemainingMs = timeMs,
            totalTimeMs = timeMs,
          )
        }
        if (currentSettings.timedMode) {
          startSpeedBlitzTimer()
        }
      }
    }
  }

  // ---------------- MISSING NUMBER ----------------

  fun startMissingNumber() {
    resetRoundTracking()
    val currentSettings = settings.value
    val timeMs = (currentSettings.difficulty.timePerQuestionSeconds + 4) * 1000L
    val first = generator.generateMissingNumber(
      currentSettings.enabledOperations,
      currentSettings.difficulty,
    )
    _missingNumber.value = MissingNumberUiState(
      questionIndex = 0,
      totalQuestions = MiniGameType.MISSING_NUMBER.roundSize,
      question = first,
      typedInput = "",
      timeRemainingMs = timeMs,
      totalTimeMs = timeMs,
    )
    if (currentSettings.timedMode) {
      startMissingNumberTimer()
    }
  }

  private fun startMissingNumberTimer() {
    timerJob?.cancel()
    timerJob = viewModelScope.launch {
      while (_missingNumber.value.timeRemainingMs > 0 && !_missingNumber.value.isTransitioning) {
        delay(50L)
        _missingNumber.update {
          it.copy(timeRemainingMs = (it.timeRemainingMs - 50L).coerceAtLeast(0L))
        }
      }
      if (_missingNumber.value.timeRemainingMs <= 0L && !_missingNumber.value.isTransitioning) {
        val q = _missingNumber.value.question ?: return@launch
        recordAttempt(
          q.operation,
          false,
          "${q.leftDisplay} ${q.operation.symbol} ${q.rightDisplay} = ${q.resultDisplay}",
          q.fullEquation,
        )
        _missingNumber.update {
          it.copy(
            streak = 0,
            isTransitioning = true,
            feedback = FeedbackBanner(false, "Time's up! ${q.fullEquation}", q.fullEquation),
          )
        }
        advanceMissingNumberAfterDelay()
      }
    }
  }

  fun onNumpadDigit(digit: String) {
    val cur = _missingNumber.value
    if (cur.isTransitioning || cur.typedInput.length >= 4) return
    val next = if (cur.typedInput == "0") digit else cur.typedInput + digit
    _missingNumber.update { it.copy(typedInput = next) }
  }

  fun onNumpadBackspace() {
    val cur = _missingNumber.value
    if (cur.isTransitioning || cur.typedInput.isEmpty()) return
    _missingNumber.update { it.copy(typedInput = it.typedInput.dropLast(1)) }
  }

  fun onNumpadClear() {
    if (_missingNumber.value.isTransitioning) return
    _missingNumber.update { it.copy(typedInput = "") }
  }

  fun submitMissingNumber() {
    val state = _missingNumber.value
    val q = state.question ?: return
    val guess = state.typedInput.toIntOrNull() ?: return
    if (state.isTransitioning) return
    cancelActiveRoundTimer()

    val isCorrect = guess == q.missingValue
    val prompt = "${q.leftDisplay} ${q.operation.symbol} ${q.rightDisplay} = ${q.resultDisplay}"
    recordAttempt(q.operation, isCorrect, prompt, q.fullEquation)

    val newStreak = if (isCorrect) state.streak + 1 else 0
    val points = if (isCorrect) 120 + (newStreak * 20) else 0

    _missingNumber.update {
      it.copy(
        score = it.score + points,
        streak = newStreak,
        bestStreak = maxOf(it.bestStreak, newStreak),
        isTransitioning = true,
        feedback = if (isCorrect) {
          FeedbackBanner(true, "Spot on! ${q.fullEquation} (+$points pts)")
        } else {
          FeedbackBanner(false, "Answer is ${q.missingValue}: ${q.fullEquation}", q.fullEquation)
        },
      )
    }
    advanceMissingNumberAfterDelay()
  }

  private fun advanceMissingNumberAfterDelay() {
    viewModelScope.launch {
      delay(1000L)
      val cur = _missingNumber.value
      val nextIdx = cur.questionIndex + 1
      if (nextIdx >= cur.totalQuestions) {
        finishRound(MiniGameType.MISSING_NUMBER, cur.score, cur.bestStreak)
      } else {
        val currentSettings = settings.value
        val timeMs = (currentSettings.difficulty.timePerQuestionSeconds + 4) * 1000L
        val nextQ = generator.generateMissingNumber(
          currentSettings.enabledOperations,
          currentSettings.difficulty,
        )
        _missingNumber.update {
          it.copy(
            questionIndex = nextIdx,
            question = nextQ,
            typedInput = "",
            feedback = null,
            isTransitioning = false,
            timeRemainingMs = timeMs,
            totalTimeMs = timeMs,
          )
        }
        if (currentSettings.timedMode) {
          startMissingNumberTimer()
        }
      }
    }
  }

  // ---------------- BUBBLE POP MATCH ----------------

  fun startBubbleMatch() {
    resetRoundTracking()
    loadBubbleWave(waveIndex = 0, score = 0, streak = 0, bestStreak = 0)
  }

  private fun loadBubbleWave(waveIndex: Int, score: Int, streak: Int, bestStreak: Int) {
    val currentSettings = settings.value
    val pairs = generator.generateBubbleWave(
      currentSettings.enabledOperations,
      currentSettings.difficulty,
      pairCount = 4,
    )
    val exprCards = pairs.map {
      BubbleCard(
        id = "expr_${it.pairId}",
        pairId = it.pairId,
        isExpression = true,
        label = it.expression,
        operation = it.operation,
      )
    }.shuffled()
    val ansCards = pairs.map {
      BubbleCard(
        id = "ans_${it.pairId}",
        pairId = it.pairId,
        isExpression = false,
        label = it.answer.toString(),
        operation = it.operation,
      )
    }.shuffled()
    val waveMs = currentSettings.difficulty.bubbleWaveSeconds * 1000L

    _bubbleMatch.value = BubbleMatchUiState(
      waveIndex = waveIndex,
      totalWaves = MiniGameType.BUBBLE_MATCH.roundSize,
      expressionBubbles = exprCards,
      answerBubbles = ansCards,
      activePairs = pairs,
      score = score,
      streak = streak,
      bestStreak = bestStreak,
      timeRemainingMs = waveMs,
      totalTimeMs = waveMs,
    )
    if (currentSettings.timedMode) {
      startBubbleTimer()
    }
  }

  private fun startBubbleTimer() {
    timerJob?.cancel()
    timerJob = viewModelScope.launch {
      while (_bubbleMatch.value.timeRemainingMs > 0) {
        delay(50L)
        _bubbleMatch.update {
          it.copy(timeRemainingMs = (it.timeRemainingMs - 50L).coerceAtLeast(0L))
        }
      }
      if (_bubbleMatch.value.timeRemainingMs <= 0L) {
        val state = _bubbleMatch.value
        val unmatchedIds = state.expressionBubbles.filter { !it.isMatched }.map { it.pairId }.toSet()
        state.activePairs.filter { it.pairId in unmatchedIds }.forEach { pair ->
          recordAttempt(pair.operation, false, pair.expression, pair.fullEquation)
        }
        val nextWave = state.waveIndex + 1
        if (nextWave >= state.totalWaves) {
          finishRound(MiniGameType.BUBBLE_MATCH, state.score, state.bestStreak)
        } else {
          loadBubbleWave(nextWave, state.score, 0, state.bestStreak)
        }
      }
    }
  }

  fun selectBubble(card: BubbleCard) {
    if (card.isMatched) return
    val state = _bubbleMatch.value
    val nextExprId = if (card.isExpression) {
      if (state.selectedExpressionId == card.id) null else card.id
    } else state.selectedExpressionId
    val nextAnsId = if (!card.isExpression) {
      if (state.selectedAnswerId == card.id) null else card.id
    } else state.selectedAnswerId

    if (nextExprId == null || nextAnsId == null) {
      _bubbleMatch.update {
        it.copy(
          selectedExpressionId = nextExprId,
          selectedAnswerId = nextAnsId,
          feedback = null,
        )
      }
      return
    }

    val exprCard = state.expressionBubbles.firstOrNull { it.id == nextExprId } ?: return
    val ansCard = state.answerBubbles.firstOrNull { it.id == nextAnsId } ?: return
    val pair = state.activePairs.firstOrNull { it.pairId == exprCard.pairId } ?: return

    if (exprCard.pairId == ansCard.pairId) {
      recordAttempt(pair.operation, true, pair.expression, pair.fullEquation)
      val newStreak = state.streak + 1
      val points = 80 + (newStreak * 15)
      val updatedExpr = state.expressionBubbles.map {
        if (it.id == exprCard.id) it.copy(isMatched = true) else it
      }
      val updatedAns = state.answerBubbles.map {
        if (it.id == ansCard.id) it.copy(isMatched = true) else it
      }
      val allMatched = updatedExpr.all { it.isMatched }
      val newScore = state.score + points
      val newBest = maxOf(state.bestStreak, newStreak)

      _bubbleMatch.update {
        it.copy(
          expressionBubbles = updatedExpr,
          answerBubbles = updatedAns,
          selectedExpressionId = null,
          selectedAnswerId = null,
          score = newScore,
          streak = newStreak,
          bestStreak = newBest,
          feedback = FeedbackBanner(true, "Pop! ${pair.fullEquation} (+$points pts)"),
        )
      }

      if (allMatched) {
        cancelActiveRoundTimer()
        viewModelScope.launch {
          delay(650L)
          val nextWave = state.waveIndex + 1
          if (nextWave >= state.totalWaves) {
            finishRound(MiniGameType.BUBBLE_MATCH, newScore, newBest)
          } else {
            loadBubbleWave(nextWave, newScore, newStreak, newBest)
          }
        }
      }
    } else {
      recordAttempt(pair.operation, false, pair.expression, pair.fullEquation)
      _bubbleMatch.update {
        it.copy(
          selectedExpressionId = null,
          selectedAnswerId = null,
          streak = 0,
          feedback = FeedbackBanner(false, "Oops! Try matching ${exprCard.label} again."),
        )
      }
    }
  }

  // ---------------- TRUE OR FALSE RUSH ----------------

  fun startTrueFalseRush() {
    resetRoundTracking()
    val currentSettings = settings.value
    val timeMs = (currentSettings.difficulty.timePerQuestionSeconds - 3).coerceAtLeast(6) * 1000L
    val first = generator.generateTrueFalse(
      currentSettings.enabledOperations,
      currentSettings.difficulty,
    )
    _trueFalse.value = TrueFalseUiState(
      questionIndex = 0,
      totalQuestions = MiniGameType.TRUE_FALSE_RUSH.roundSize,
      question = first,
      timeRemainingMs = timeMs,
      totalTimeMs = timeMs,
    )
    if (currentSettings.timedMode) {
      startTrueFalseTimer()
    }
  }

  private fun startTrueFalseTimer() {
    timerJob?.cancel()
    timerJob = viewModelScope.launch {
      while (_trueFalse.value.timeRemainingMs > 0 && !_trueFalse.value.isTransitioning) {
        delay(50L)
        _trueFalse.update {
          it.copy(timeRemainingMs = (it.timeRemainingMs - 50L).coerceAtLeast(0L))
        }
      }
      if (_trueFalse.value.timeRemainingMs <= 0L && !_trueFalse.value.isTransitioning) {
        val q = _trueFalse.value.question ?: return@launch
        recordAttempt(q.operation, false, q.statement, q.fullEquation)
        _trueFalse.update {
          it.copy(
            streak = 0,
            isTransitioning = true,
            feedback = FeedbackBanner(false, "Time's up! ${q.fullEquation}", q.fullEquation),
          )
        }
        advanceTrueFalseAfterDelay()
      }
    }
  }

  fun submitTrueFalse(answerIsTrue: Boolean) {
    val state = _trueFalse.value
    val q = state.question ?: return
    if (state.isTransitioning) return
    cancelActiveRoundTimer()

    val isCorrect = answerIsTrue == q.isTrue
    recordAttempt(q.operation, isCorrect, q.statement, q.fullEquation)

    val newStreak = if (isCorrect) state.streak + 1 else 0
    val points = if (isCorrect) 75 + (newStreak * 15) else 0

    _trueFalse.update {
      it.copy(
        score = it.score + points,
        streak = newStreak,
        bestStreak = maxOf(it.bestStreak, newStreak),
        isTransitioning = true,
        feedback = if (isCorrect) {
          FeedbackBanner(true, "${if (q.isTrue) "True!" else "Good catch!"} ${q.fullEquation} (+$points)")
        } else {
          FeedbackBanner(false, "Actually: ${q.fullEquation}", q.fullEquation)
        },
      )
    }
    advanceTrueFalseAfterDelay()
  }

  private fun advanceTrueFalseAfterDelay() {
    viewModelScope.launch {
      delay(800L)
      val cur = _trueFalse.value
      val nextIdx = cur.questionIndex + 1
      if (nextIdx >= cur.totalQuestions) {
        finishRound(MiniGameType.TRUE_FALSE_RUSH, cur.score, cur.bestStreak)
      } else {
        val currentSettings = settings.value
        val timeMs = (currentSettings.difficulty.timePerQuestionSeconds - 3).coerceAtLeast(6) * 1000L
        val nextQ = generator.generateTrueFalse(
          currentSettings.enabledOperations,
          currentSettings.difficulty,
        )
        _trueFalse.update {
          it.copy(
            questionIndex = nextIdx,
            question = nextQ,
            feedback = null,
            isTransitioning = false,
            timeRemainingMs = timeMs,
            totalTimeMs = timeMs,
          )
        }
        if (currentSettings.timedMode) {
          startTrueFalseTimer()
        }
      }
    }
  }
}
