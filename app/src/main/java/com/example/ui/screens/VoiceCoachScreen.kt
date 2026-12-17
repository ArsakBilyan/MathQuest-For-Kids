package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.CallEnd
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.R
import com.example.data.PracticeSettings
import com.example.ui.components.PulsingDotIndicator
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.SuccessGreen
import com.example.ui.viewmodel.TranscriptSpeaker
import com.example.ui.viewmodel.VoiceCoachUiState
import com.example.ui.viewmodel.VoiceSessionStatus

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun VoiceCoachScreen(
  uiState: VoiceCoachUiState,
  settings: PracticeSettings,
  onStartSession: (PracticeSettings, String?) -> Unit,
  onStopSession: () -> Unit,
  onSendQuickPrompt: (String) -> Unit,
  onBack: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  var hasMicPermission by remember {
    mutableStateOf(
      ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) ==
        PackageManager.PERMISSION_GRANTED
    )
  }
  var permissionDenied by remember { mutableStateOf(false) }
  var pendingStartPrompt by remember { mutableStateOf<String?>(null) }
  var typedCue by remember { mutableStateOf("") }

  val permissionLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.RequestPermission()
  ) { granted ->
    hasMicPermission = granted
    permissionDenied = !granted
    if (granted) {
      val cue = pendingStartPrompt
      pendingStartPrompt = null
      onStartSession(settings, cue)
    }
  }

  val startWithPermissionCheck: (String?) -> Unit = { cue ->
    if (hasMicPermission) {
      onStartSession(settings, cue)
    } else {
      pendingStartPrompt = cue
      permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
    }
  }

  BackHandler {
    onStopSession()
    onBack()
  }

  DisposableEffect(Unit) {
    onDispose {
      onStopSession()
    }
  }

  val listState = rememberLazyListState()
  LaunchedEffect(uiState.transcripts.size) {
    if (uiState.transcripts.isNotEmpty()) {
      listState.animateScrollToItem(uiState.transcripts.lastIndex)
    }
  }

  val isLive = uiState.status is VoiceSessionStatus.Live
  val isConnecting = uiState.status is VoiceSessionStatus.Connecting

  Box(
    modifier = modifier.fillMaxSize(),
    contentAlignment = Alignment.TopCenter,
  ) {
    Column(
      modifier = Modifier
        .fillMaxSize()
        .widthIn(max = 620.dp),
    ) {
      // Top Bar
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          IconButton(
            onClick = {
              onStopSession()
              onBack()
            },
            modifier = Modifier.testTag("voice_back_button"),
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Filled.ArrowBack,
              contentDescription = "Back to Practice Hub",
            )
          }
          Column {
            Text(
              text = stringResource(id = R.string.voice_coach_title),
              style = MaterialTheme.typography.titleLarge,
            )
            Text(
              text = "${settings.difficulty.label} • ${settings.enabledOperations.joinToString(" ") { it.symbol }}",
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }

        Surface(
          shape = RoundedCornerShape(50),
          color = when (uiState.status) {
            is VoiceSessionStatus.Live -> SuccessGreen.copy(alpha = 0.16f)
            is VoiceSessionStatus.Connecting -> MaterialTheme.colorScheme.primaryContainer
            is VoiceSessionStatus.Error -> ErrorRed.copy(alpha = 0.16f)
            is VoiceSessionStatus.Idle -> MaterialTheme.colorScheme.surfaceVariant
          },
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            PulsingDotIndicator(
              color = when (uiState.status) {
                is VoiceSessionStatus.Live -> SuccessGreen
                is VoiceSessionStatus.Connecting -> MaterialTheme.colorScheme.primary
                is VoiceSessionStatus.Error -> ErrorRed
                is VoiceSessionStatus.Idle -> MaterialTheme.colorScheme.onSurfaceVariant
              }
            )
            Text(
              text = when (uiState.status) {
                is VoiceSessionStatus.Live -> "LIVE"
                is VoiceSessionStatus.Connecting -> "CONNECTING"
                is VoiceSessionStatus.Error -> "ERROR"
                is VoiceSessionStatus.Idle -> "READY"
              },
              style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            )
          }
        }
      }

      // Voice Orb Visualizer
      VoiceCoachOrbBanner(
        status = uiState.status,
        activeTopicHint = uiState.activeTopicHint,
        modifier = Modifier.padding(horizontal = 16.dp),
      )

      Spacer(Modifier.height(10.dp))

      // Permission rationale if user denied mic access
      if (permissionDenied && !hasMicPermission) {
        Surface(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp),
          shape = RoundedCornerShape(18.dp),
          color = ErrorRed.copy(alpha = 0.1f),
          border = BorderStroke(1.dp, ErrorRed.copy(alpha = 0.4f)),
        ) {
          Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Text(
              text = stringResource(id = R.string.voice_coach_mic_title),
              style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            )
            Text(
              text = stringResource(id = R.string.voice_coach_mic_body),
              style = MaterialTheme.typography.bodyMedium,
            )
            Button(
              onClick = { permissionLauncher.launch(Manifest.permission.RECORD_AUDIO) },
              shape = RoundedCornerShape(12.dp),
            ) {
              Text(stringResource(id = R.string.voice_coach_mic_grant))
            }
          }
        }
      }

      // Error banner if Gemini Live returned an error
      if (uiState.status is VoiceSessionStatus.Error) {
        Surface(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp),
          shape = RoundedCornerShape(16.dp),
          color = ErrorRed.copy(alpha = 0.12f),
          border = BorderStroke(1.dp, ErrorRed.copy(alpha = 0.45f)),
        ) {
          Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Icon(
              imageVector = Icons.Filled.WarningAmber,
              contentDescription = null,
              tint = ErrorRed,
            )
            Text(
              text = uiState.status.message,
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurface,
            )
          }
        }
      }

      // Live Transcript Stream or Starter Prompts
      LazyColumn(
        state = listState,
        modifier = Modifier
          .weight(1f)
          .fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        if (uiState.transcripts.isEmpty()) {
          item {
            Surface(
              shape = RoundedCornerShape(20.dp),
              color = MaterialTheme.colorScheme.surface,
              border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            ) {
              Column(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
              ) {
                Text(
                  text = "Try saying or tapping a starter:",
                  style = MaterialTheme.typography.titleMedium,
                )
                val starters = listOf(
                  "Quiz me aloud with 5 quick questions!",
                  "Teach me a mental trick for multiplying by 9",
                  "Let's practice division facts together",
                  "Give me a fast mixed warm-up!",
                )
                FlowRow(
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                  verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  starters.forEachIndexed { idx, prompt ->
                    Surface(
                      onClick = {
                        if (isLive) {
                          onSendQuickPrompt(prompt)
                        } else if (!isConnecting) {
                          startWithPermissionCheck(prompt)
                        }
                      },
                      modifier = Modifier.testTag("voice_starter_$idx"),
                      shape = RoundedCornerShape(14.dp),
                      color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
                      border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
                    ) {
                      Text(
                        text = prompt,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                      )
                    }
                  }
                }
              }
            }
          }
        } else {
          items(uiState.transcripts, key = { it.id }) { turn ->
            val isUser = turn.speaker == TranscriptSpeaker.USER
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start,
            ) {
              Surface(
                modifier = Modifier.widthIn(max = 310.dp),
                shape = RoundedCornerShape(
                  topStart = 18.dp,
                  topEnd = 18.dp,
                  bottomStart = if (isUser) 18.dp else 4.dp,
                  bottomEnd = if (isUser) 4.dp else 18.dp,
                ),
                color = if (isUser) {
                  MaterialTheme.colorScheme.primary
                } else {
                  MaterialTheme.colorScheme.surface
                },
                border = if (isUser) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
              ) {
                Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                  Text(
                    text = if (isUser) "You" else "Sparky",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = if (isUser) {
                      Color.White.copy(alpha = 0.8f)
                    } else {
                      MaterialTheme.colorScheme.primary
                    },
                  )
                  Spacer(Modifier.height(2.dp))
                  Text(
                    text = turn.text,
                    style = MaterialTheme.typography.bodyLarge,
                    color = if (isUser) Color.White else MaterialTheme.colorScheme.onSurface,
                  )
                }
              }
            }
          }
        }
      }

      // Bottom Live Control Deck
      Surface(
        modifier = Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
      ) {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          if (isLive) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              OutlinedTextField(
                value = typedCue,
                onValueChange = { typedCue = it },
                placeholder = { Text("Or type a note to Sparky…") },
                singleLine = true,
                modifier = Modifier
                  .weight(1f)
                  .testTag("voice_text_input"),
                shape = RoundedCornerShape(16.dp),
              )
              IconButton(
                onClick = {
                  val msg = typedCue.trim()
                  if (msg.isNotEmpty()) {
                    typedCue = ""
                    onSendQuickPrompt(msg)
                  }
                },
                enabled = typedCue.isNotBlank(),
                modifier = Modifier.testTag("voice_send_text_btn"),
              ) {
                Icon(
                  imageVector = Icons.AutoMirrored.Filled.Send,
                  contentDescription = "Send text prompt",
                )
              }
            }
          }

          if (isLive || isConnecting) {
            Button(
              onClick = onStopSession,
              modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .testTag("voice_end_button"),
              shape = RoundedCornerShape(18.dp),
              colors = ButtonDefaults.buttonColors(containerColor = ErrorRed),
            ) {
              if (isConnecting) {
                CircularProgressIndicator(
                  color = Color.White,
                  strokeWidth = 2.5.dp,
                  modifier = Modifier.size(20.dp),
                )
                Spacer(Modifier.width(10.dp))
                Text("Cancel Connection")
              } else {
                Icon(Icons.Filled.CallEnd, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(
                  text = stringResource(id = R.string.voice_coach_end),
                  style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                )
              }
            }
          } else {
            Button(
              onClick = { startWithPermissionCheck(uiState.activeTopicHint) },
              modifier = Modifier
                .fillMaxWidth()
                .height(58.dp)
                .testTag("voice_start_button"),
              shape = RoundedCornerShape(18.dp),
            ) {
              Icon(Icons.Filled.Mic, contentDescription = null)
              Spacer(Modifier.width(8.dp))
              Text(
                text = stringResource(id = R.string.voice_coach_start),
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun VoiceCoachOrbBanner(
  status: VoiceSessionStatus,
  activeTopicHint: String?,
  modifier: Modifier = Modifier,
) {
  val transition = rememberInfiniteTransition(label = "voice_orb_pulse")
  val pulse by transition.animateFloat(
    initialValue = 1f,
    targetValue = if (status is VoiceSessionStatus.Live) 1.15f else 1.04f,
    animationSpec = infiniteRepeatable(
      animation = tween(durationMillis = if (status is VoiceSessionStatus.Live) 900 else 1800),
      repeatMode = RepeatMode.Reverse,
    ),
    label = "orb_scale",
  )

  Surface(
    modifier = modifier.fillMaxWidth(),
    shape = RoundedCornerShape(24.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline),
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(vertical = 18.dp, horizontal = 16.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier.size(92.dp),
      ) {
        Box(
          modifier = Modifier
            .size(86.dp)
            .scale(if (status is VoiceSessionStatus.Live || status is VoiceSessionStatus.Connecting) pulse else 1f)
            .clip(CircleShape)
            .background(
              MaterialTheme.colorScheme.primary.copy(
                alpha = if (status is VoiceSessionStatus.Live) 0.18f else 0.08f
              )
            ),
        )
        Box(
          modifier = Modifier
            .size(66.dp)
            .clip(CircleShape)
            .background(
              Brush.linearGradient(
                colors = listOf(
                  MaterialTheme.colorScheme.primary,
                  MaterialTheme.colorScheme.secondary,
                )
              )
            ),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = Icons.Filled.GraphicEq,
            contentDescription = "Sparky Voice Orb",
            tint = Color.White,
            modifier = Modifier.size(32.dp),
          )
        }
      }

      Text(
        text = when (status) {
          is VoiceSessionStatus.Idle -> "Ready for a live math voice chat"
          is VoiceSessionStatus.Connecting -> stringResource(id = R.string.voice_coach_connecting)
          is VoiceSessionStatus.Live -> stringResource(id = R.string.voice_coach_live)
          is VoiceSessionStatus.Error -> "Connection interrupted — tap Start to retry"
        },
        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
        textAlign = TextAlign.Center,
      )

      if (!activeTopicHint.isNullOrBlank()) {
        Surface(
          shape = RoundedCornerShape(50),
          color = MaterialTheme.colorScheme.primaryContainer,
        ) {
          Text(
            text = "Focus: $activeTopicHint",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
          )
        }
      }
    }
  }
}
