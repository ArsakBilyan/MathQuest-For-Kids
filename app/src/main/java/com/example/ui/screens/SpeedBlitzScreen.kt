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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.MiniGameType
import com.example.ui.components.FeedbackStrip
import com.example.ui.components.GameTopHud
import com.example.ui.components.OperationBadge
import com.example.ui.components.TactileTileButton
import com.example.ui.components.operationColor
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.SuccessGreen
import com.example.ui.viewmodel.SpeedBlitzUiState

@Composable
fun SpeedBlitzScreen(
  state: SpeedBlitzUiState,
  timedMode: Boolean,
  hapticsEnabled: Boolean,
  onSelectOption: (Int) -> Unit,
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
        title = MiniGameType.SPEED_BLITZ.title,
        progressLabel = "Question ${state.questionIndex + 1} / ${state.totalQuestions}",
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
            .padding(horizontal = 18.dp, vertical = 12.dp),
          verticalArrangement = Arrangement.SpaceBetween,
          horizontalAlignment = Alignment.CenterHorizontally,
        ) {
          // Prompt Card
          Surface(
            modifier = Modifier
              .fillMaxWidth()
              .weight(1f),
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(2.dp, operationColor(q.operation).copy(alpha = 0.35f)),
            shadowElevation = 4.dp,
          ) {
            Column(
              modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.Center,
            ) {
              OperationBadge(operation = q.operation)
              Spacer(Modifier.height(22.dp))
              Text(
                text = q.expression,
                style = MaterialTheme.typography.displayLarge,
                textAlign = TextAlign.Center,
                modifier = Modifier.testTag("speed_blitz_expression"),
              )
              Spacer(Modifier.height(10.dp))
              Text(
                text = "= ?",
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }

          Spacer(Modifier.height(14.dp))

          FeedbackStrip(
            feedback = state.feedback,
            onAskVoiceCoach = onAskVoiceCoach,
          )

          Spacer(Modifier.height(14.dp))

          // 2x2 Options Grid
          Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            q.options.chunked(2).forEachIndexed { rowIndex, rowOptions ->
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
              ) {
                rowOptions.forEachIndexed { colIndex, option ->
                  val idx = rowIndex * 2 + colIndex
                  val isSelected = state.selectedOption == option
                  val isCorrectOption = option == q.correctAnswer

                  val containerColor = when {
                    !state.isTransitioning -> MaterialTheme.colorScheme.surface
                    isCorrectOption -> SuccessGreen.copy(alpha = 0.16f)
                    isSelected -> ErrorRed.copy(alpha = 0.16f)
                    else -> MaterialTheme.colorScheme.surface
                  }
                  val borderColor = when {
                    !state.isTransitioning -> MaterialTheme.colorScheme.outline
                    isCorrectOption -> SuccessGreen
                    isSelected -> ErrorRed
                    else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
                  }
                  val textColor = when {
                    !state.isTransitioning -> MaterialTheme.colorScheme.onSurface
                    isCorrectOption -> SuccessGreen
                    isSelected -> ErrorRed
                    else -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                  }

                  TactileTileButton(
                    text = option.toString(),
                    onClick = {
                      if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                      onSelectOption(option)
                    },
                    enabled = !state.isTransitioning,
                    containerColor = containerColor,
                    borderColor = borderColor,
                    contentColor = textColor,
                    modifier = Modifier
                      .weight(1f)
                      .testTag("speed_blitz_option_$idx"),
                  )
                }
              }
            }
          }

          Spacer(Modifier.height(8.dp))
        }
      }
    }
  }
}
