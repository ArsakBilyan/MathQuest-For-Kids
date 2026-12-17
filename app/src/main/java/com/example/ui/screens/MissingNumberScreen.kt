package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.MiniGameType
import com.example.ui.components.ArcadeNumpad
import com.example.ui.components.FeedbackStrip
import com.example.ui.components.GameTopHud
import com.example.ui.components.OperationBadge
import com.example.ui.components.operationColor
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.SuccessGreen
import com.example.ui.viewmodel.MissingNumberUiState

@Composable
fun MissingNumberScreen(
  state: MissingNumberUiState,
  timedMode: Boolean,
  hapticsEnabled: Boolean,
  onDigit: (String) -> Unit,
  onBackspace: () -> Unit,
  onClear: () -> Unit,
  onSubmit: () -> Unit,
  onAskVoiceCoach: (String) -> Unit,
  onBack: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val haptics = LocalHapticFeedback.current
  val q = state.question

  Box(
    modifier = modifier.fillMaxSize(),
    contentAlignment = Alignment.TopCenter,
  ) {
    Column(
      modifier = Modifier
        .fillMaxSize()
        .widthIn(max = 600.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      GameTopHud(
        title = MiniGameType.MISSING_NUMBER.title,
        progressLabel = "Puzzle ${state.questionIndex + 1} / ${state.totalQuestions}",
        score = state.score,
        streak = state.streak,
        timedMode = timedMode,
        timeRemainingMs = state.timeRemainingMs,
        totalTimeMs = state.totalTimeMs,
        onBack = onBack,
      )

      if (q != null) {
        Column(
          modifier = Modifier
            .weight(1f)
            .fillMaxWidth()
            .padding(horizontal = 18.dp, vertical = 8.dp),
          verticalArrangement = Arrangement.SpaceBetween,
          horizontalAlignment = Alignment.CenterHorizontally,
        ) {
          // Equation Display Card
          Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(26.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(2.dp, operationColor(q.operation).copy(alpha = 0.35f)),
            shadowElevation = 3.dp,
          ) {
            Column(
              modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 22.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
              OperationBadge(operation = q.operation)

              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                if (q.leftDisplay == "?") {
                  MysterySlotBox(
                    typedInput = state.typedInput,
                    isTransitioning = state.isTransitioning,
                    isCorrect = state.feedback?.isCorrect,
                  )
                } else {
                  Text(
                    text = q.leftDisplay,
                    style = MaterialTheme.typography.displayMedium,
                  )
                }

                Text(
                  text = q.operation.symbol,
                  style = MaterialTheme.typography.displayMedium,
                  color = operationColor(q.operation),
                )

                if (q.rightDisplay == "?") {
                  MysterySlotBox(
                    typedInput = state.typedInput,
                    isTransitioning = state.isTransitioning,
                    isCorrect = state.feedback?.isCorrect,
                  )
                } else {
                  Text(
                    text = q.rightDisplay,
                    style = MaterialTheme.typography.displayMedium,
                  )
                }

                Text(
                  text = "=",
                  style = MaterialTheme.typography.displayMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                Text(
                  text = q.resultDisplay,
                  style = MaterialTheme.typography.displayMedium,
                )
              }
            }
          }

          FeedbackStrip(
            feedback = state.feedback,
            onAskVoiceCoach = onAskVoiceCoach,
          )

          ArcadeNumpad(
            onDigit = {
              if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
              onDigit(it)
            },
            onBackspace = {
              if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
              onBackspace()
            },
            onClear = onClear,
            onSubmit = {
              if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.LongPress)
              onSubmit()
            },
            submitEnabled = state.typedInput.isNotEmpty() && !state.isTransitioning,
          )
        }
      }
    }
  }
}

@Composable
private fun MysterySlotBox(
  typedInput: String,
  isTransitioning: Boolean,
  isCorrect: Boolean?,
) {
  val borderColor = when {
    isTransitioning && isCorrect == true -> SuccessGreen
    isTransitioning && isCorrect == false -> ErrorRed
    else -> MaterialTheme.colorScheme.primary
  }
  val bgColor = when {
    isTransitioning && isCorrect == true -> SuccessGreen.copy(alpha = 0.14f)
    isTransitioning && isCorrect == false -> ErrorRed.copy(alpha = 0.14f)
    else -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
  }

  Surface(
    shape = RoundedCornerShape(16.dp),
    color = bgColor,
    border = BorderStroke(2.5.dp, borderColor),
    modifier = Modifier.testTag("missing_number_slot"),
  ) {
    Box(
      modifier = Modifier
        .widthIn(min = 74.dp)
        .padding(horizontal = 14.dp, vertical = 6.dp),
      contentAlignment = Alignment.Center,
    ) {
      Text(
        text = typedInput.ifEmpty { "?" },
        style = MaterialTheme.typography.displayMedium.copy(fontWeight = FontWeight.Bold),
        color = if (typedInput.isEmpty()) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
      )
    }
  }
}
