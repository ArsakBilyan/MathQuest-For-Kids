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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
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
import com.example.ui.components.operationColor
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.SuccessGreen
import com.example.ui.viewmodel.TrueFalseUiState

@Composable
fun TrueFalseRushScreen(
  state: TrueFalseUiState,
  timedMode: Boolean,
  hapticsEnabled: Boolean,
  onSubmit: (Boolean) -> Unit,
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
        title = MiniGameType.TRUE_FALSE_RUSH.title,
        progressLabel = "Call ${state.questionIndex + 1} / ${state.totalQuestions}",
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
            .padding(horizontal = 18.dp, vertical = 14.dp),
          verticalArrangement = Arrangement.SpaceBetween,
          horizontalAlignment = Alignment.CenterHorizontally,
        ) {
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
              Spacer(Modifier.height(24.dp))
              Text(
                text = q.statement,
                style = MaterialTheme.typography.displayMedium.copy(fontWeight = FontWeight.Bold),
                textAlign = TextAlign.Center,
                modifier = Modifier.testTag("true_false_statement"),
              )
              Spacer(Modifier.height(12.dp))
              Text(
                text = "Is this equation right?",
                style = MaterialTheme.typography.bodyLarge,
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

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Surface(
              onClick = {
                if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onSubmit(false)
              },
              enabled = !state.isTransitioning,
              modifier = Modifier
                .weight(1f)
                .height(86.dp)
                .testTag("true_false_false_btn"),
              shape = RoundedCornerShape(22.dp),
              color = ErrorRed.copy(alpha = 0.14f),
              border = BorderStroke(2.dp, ErrorRed),
            ) {
              Row(
                modifier = Modifier.fillMaxSize(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
              ) {
                Icon(
                  imageVector = Icons.Filled.Close,
                  contentDescription = null,
                  tint = ErrorRed,
                  modifier = Modifier.size(28.dp),
                )
                Spacer(Modifier.size(8.dp))
                Text(
                  text = "FALSE",
                  style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                  color = ErrorRed,
                )
              }
            }

            Surface(
              onClick = {
                if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onSubmit(true)
              },
              enabled = !state.isTransitioning,
              modifier = Modifier
                .weight(1f)
                .height(86.dp)
                .testTag("true_false_true_btn"),
              shape = RoundedCornerShape(22.dp),
              color = SuccessGreen,
              shadowElevation = 3.dp,
            ) {
              Row(
                modifier = Modifier.fillMaxSize(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
              ) {
                Icon(
                  imageVector = Icons.Filled.Check,
                  contentDescription = null,
                  tint = Color.White,
                  modifier = Modifier.size(28.dp),
                )
                Spacer(Modifier.size(8.dp))
                Text(
                  text = "TRUE",
                  style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                  color = Color.White,
                )
              }
            }
          }

          Spacer(Modifier.height(6.dp))
        }
      }
    }
  }
}
