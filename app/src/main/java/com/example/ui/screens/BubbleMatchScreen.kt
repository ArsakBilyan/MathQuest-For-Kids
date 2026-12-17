package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleOut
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
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.MiniGameType
import com.example.ui.components.FeedbackStrip
import com.example.ui.components.GameTopHud
import com.example.ui.components.operationColor
import com.example.ui.components.operationContainer
import com.example.ui.viewmodel.BubbleCard
import com.example.ui.viewmodel.BubbleMatchUiState

@Composable
fun BubbleMatchScreen(
  state: BubbleMatchUiState,
  timedMode: Boolean,
  hapticsEnabled: Boolean,
  onSelectBubble: (BubbleCard) -> Unit,
  onBack: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val haptics = LocalHapticFeedback.current

  Box(
    modifier = modifier.fillMaxSize(),
    contentAlignment = Alignment.TopCenter,
  ) {
    Column(
      modifier = Modifier
        .fillMaxSize()
        .widthIn(max = 620.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      GameTopHud(
        title = MiniGameType.BUBBLE_MATCH.title,
        progressLabel = "Wave ${state.waveIndex + 1} / ${state.totalWaves}",
        score = state.score,
        streak = state.streak,
        timedMode = timedMode,
        timeRemainingMs = state.timeRemainingMs,
        totalTimeMs = state.totalTimeMs,
        onBack = onBack,
      )

      Column(
        modifier = Modifier
          .weight(1f)
          .fillMaxWidth()
          .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Text(
          text = "Tap an expression and its matching answer to pop the pair!",
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          textAlign = TextAlign.Center,
          modifier = Modifier.fillMaxWidth(),
        )

        Row(
          modifier = Modifier
            .weight(1f)
            .fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          // Left Column: Expressions
          Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Text(
              text = "EXPRESSIONS",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.align(Alignment.CenterHorizontally),
            )
            state.expressionBubbles.forEach { card ->
              val isSelected = state.selectedExpressionId == card.id
              BubbleTile(
                card = card,
                isSelected = isSelected,
                useOperationTint = true,
                onClick = {
                  if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                  onSelectBubble(card)
                },
                modifier = Modifier
                  .weight(1f)
                  .testTag("bubble_${card.id}"),
              )
            }
          }

          // Right Column: Answers
          Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Text(
              text = "ANSWERS",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.align(Alignment.CenterHorizontally),
            )
            state.answerBubbles.forEach { card ->
              val isSelected = state.selectedAnswerId == card.id
              BubbleTile(
                card = card,
                isSelected = isSelected,
                useOperationTint = false,
                onClick = {
                  if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                  onSelectBubble(card)
                },
                modifier = Modifier
                  .weight(1f)
                  .testTag("bubble_${card.id}"),
              )
            }
          }
        }

        FeedbackStrip(feedback = state.feedback)
        Spacer(Modifier.height(4.dp))
      }
    }
  }
}

@Composable
private fun BubbleTile(
  card: BubbleCard,
  isSelected: Boolean,
  useOperationTint: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val scale by animateFloatAsState(
    targetValue = when {
      card.isMatched -> 0.85f
      isSelected -> 1.04f
      else -> 1f
    },
    animationSpec = spring(dampingRatio = 0.55f, stiffness = 450f),
    label = "bubble_scale",
  )

  val opColor = operationColor(card.operation)
  val opBg = operationContainer(card.operation)

  val containerColor = when {
    card.isMatched -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.25f)
    isSelected -> MaterialTheme.colorScheme.primaryContainer
    useOperationTint -> opBg
    else -> MaterialTheme.colorScheme.surface
  }

  val borderColor = when {
    card.isMatched -> MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)
    isSelected -> MaterialTheme.colorScheme.primary
    useOperationTint -> opColor.copy(alpha = 0.5f)
    else -> MaterialTheme.colorScheme.outline
  }

  Box(
    modifier = modifier
      .scale(scale)
      .alpha(if (card.isMatched) 0.22f else 1f),
  ) {
    AnimatedVisibility(
      visible = true,
      exit = fadeOut() + scaleOut(),
    ) {
      Surface(
        onClick = onClick,
        enabled = !card.isMatched,
        modifier = Modifier.fillMaxSize(),
        shape = RoundedCornerShape(22.dp),
        color = containerColor,
        border = BorderStroke(if (isSelected) 3.dp else 1.5.dp, borderColor),
        shadowElevation = if (card.isMatched) 0.dp else if (isSelected) 6.dp else 2.dp,
      ) {
        Box(
          modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 10.dp),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = card.label,
            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
            color = when {
              card.isMatched -> MaterialTheme.colorScheme.onSurfaceVariant
              isSelected -> MaterialTheme.colorScheme.onPrimaryContainer
              useOperationTint -> opColor
              else -> MaterialTheme.colorScheme.onSurface
            },
            textAlign = TextAlign.Center,
          )
        }
      }
    }
  }
}
