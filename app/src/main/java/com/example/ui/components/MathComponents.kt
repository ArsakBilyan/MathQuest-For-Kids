package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.filled.AllInclusive
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.MathOperation
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.LocalMathAccents
import com.example.ui.theme.SuccessGreen
import com.example.ui.viewmodel.FeedbackBanner

@Composable
fun operationColor(op: MathOperation): Color {
  val accents = LocalMathAccents.current
  return when (op) {
    MathOperation.ADD -> accents.addition
    MathOperation.SUBTRACT -> accents.subtraction
    MathOperation.MULTIPLY -> accents.multiplication
    MathOperation.DIVIDE -> accents.division
  }
}

@Composable
fun operationContainer(op: MathOperation): Color {
  val accents = LocalMathAccents.current
  return when (op) {
    MathOperation.ADD -> accents.additionContainer
    MathOperation.SUBTRACT -> accents.subtractionContainer
    MathOperation.MULTIPLY -> accents.multiplicationContainer
    MathOperation.DIVIDE -> accents.divisionContainer
  }
}

@Composable
fun OperationBadge(
  operation: MathOperation,
  modifier: Modifier = Modifier,
) {
  val color = operationColor(operation)
  val bg = operationContainer(operation)
  Surface(
    modifier = modifier,
    color = bg,
    shape = RoundedCornerShape(10.dp),
    border = BorderStroke(1.dp, color.copy(alpha = 0.35f)),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
      Text(
        text = operation.symbol,
        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
        color = color,
      )
      Text(
        text = operation.label,
        style = MaterialTheme.typography.labelLarge,
        color = color,
      )
    }
  }
}

@Composable
fun GameTopHud(
  title: String,
  progressLabel: String,
  score: Int,
  streak: Int,
  timedMode: Boolean,
  timeRemainingMs: Long,
  totalTimeMs: Long,
  onBack: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val accents = LocalMathAccents.current
  val fraction = if (totalTimeMs > 0L) (timeRemainingMs.toFloat() / totalTimeMs).coerceIn(0f, 1f) else 1f
  val animatedFraction by animateFloatAsState(targetValue = fraction, label = "timer_progress")
  val timerColor = when {
    !timedMode -> MaterialTheme.colorScheme.primary
    fraction > 0.45f -> MaterialTheme.colorScheme.primary
    fraction > 0.22f -> accents.division
    else -> ErrorRed
  }

  Column(
    modifier = modifier
      .fillMaxWidth()
      .padding(horizontal = 16.dp, vertical = 8.dp),
    verticalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        IconButton(
          onClick = onBack,
          modifier = Modifier.testTag("game_back_button"),
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
            contentDescription = "Back to Practice Hub",
          )
        }
        Column {
          Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          Text(
            text = progressLabel,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        // Streak flame pill
        Surface(
          shape = RoundedCornerShape(50),
          color = if (streak >= 3) accents.streak.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surfaceVariant,
          border = if (streak >= 3) BorderStroke(1.dp, accents.streak.copy(alpha = 0.5f)) else null,
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            Icon(
              imageVector = Icons.Filled.LocalFireDepartment,
              contentDescription = "Streak",
              tint = if (streak > 0) accents.streak else MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.size(16.dp),
            )
            Text(
              text = "${streak}x",
              style = MaterialTheme.typography.labelMedium,
              color = if (streak > 0) accents.streak else MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }

        // Score pill
        Surface(
          shape = RoundedCornerShape(50),
          color = MaterialTheme.colorScheme.primaryContainer,
        ) {
          Text(
            text = "$score pts",
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onPrimaryContainer,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
          )
        }
      }
    }

    if (timedMode) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        LinearProgressIndicator(
          progress = { animatedFraction },
          modifier = Modifier
            .weight(1f)
            .height(9.dp)
            .clip(RoundedCornerShape(50)),
          color = timerColor,
          trackColor = MaterialTheme.colorScheme.surfaceVariant,
          strokeCap = StrokeCap.Round,
        )
        Text(
          text = "${((timeRemainingMs + 900L) / 1000L)}s",
          style = MaterialTheme.typography.labelMedium,
          color = timerColor,
        )
      }
    } else {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        Icon(
          imageVector = Icons.Filled.AllInclusive,
          contentDescription = "Zen Practice",
          tint = MaterialTheme.colorScheme.primary,
          modifier = Modifier.size(16.dp),
        )
        Text(
          text = "Zen Practice — take your time",
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }
  }
}

@Composable
fun TactileTileButton(
  text: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  containerColor: Color = MaterialTheme.colorScheme.surface,
  contentColor: Color = MaterialTheme.colorScheme.onSurface,
  borderColor: Color = MaterialTheme.colorScheme.outline,
  enabled: Boolean = true,
  fontSizeSp: Int = 26,
) {
  val interactionSource = remember { MutableInteractionSource() }
  val isPressed by interactionSource.collectIsPressedAsState()
  val scale by animateFloatAsState(
    targetValue = if (isPressed) 0.95f else 1f,
    animationSpec = spring(dampingRatio = 0.6f, stiffness = 500f),
    label = "tile_press_scale",
  )

  Surface(
    onClick = onClick,
    enabled = enabled,
    interactionSource = interactionSource,
    modifier = modifier.scale(scale),
    shape = RoundedCornerShape(20.dp),
    color = containerColor,
    contentColor = contentColor,
    border = BorderStroke(2.dp, borderColor),
    shadowElevation = if (isPressed) 0.dp else 3.dp,
  ) {
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .padding(vertical = 18.dp, horizontal = 12.dp),
      contentAlignment = Alignment.Center,
    ) {
      Text(
        text = text,
        style = MaterialTheme.typography.headlineLarge.copy(
          fontSize = fontSizeSp.sp,
          fontWeight = FontWeight.Bold,
        ),
        maxLines = 1,
      )
    }
  }
}

@Composable
fun FeedbackStrip(
  feedback: FeedbackBanner?,
  onAskVoiceCoach: ((String) -> Unit)? = null,
  modifier: Modifier = Modifier,
) {
  AnimatedVisibility(
    visible = feedback != null,
    enter = fadeIn() + slideInVertically { it / 3 },
    exit = fadeOut(),
    modifier = modifier,
  ) {
    feedback?.let { item ->
      val tint = if (item.isCorrect) SuccessGreen else ErrorRed
      Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = tint.copy(alpha = 0.13f),
        border = BorderStroke(1.5.dp, tint.copy(alpha = 0.45f)),
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Icon(
              imageVector = if (item.isCorrect) Icons.Filled.CheckCircle else Icons.Filled.ErrorOutline,
              contentDescription = null,
              tint = tint,
              modifier = Modifier.size(22.dp),
            )
            Text(
              text = item.message,
              style = MaterialTheme.typography.titleMedium,
              color = MaterialTheme.colorScheme.onSurface,
            )
          }

          if (!item.isCorrect && item.correctionEquation != null && onAskVoiceCoach != null) {
            TextButton(
              onClick = { onAskVoiceCoach(item.correctionEquation) },
              contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
            ) {
              Icon(
                imageVector = Icons.Filled.GraphicEq,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
              )
              Spacer(Modifier.width(4.dp))
              Text("Coach")
            }
          }
        }
      }
    }
  }
}

@Composable
fun ArcadeNumpad(
  onDigit: (String) -> Unit,
  onBackspace: () -> Unit,
  onClear: () -> Unit,
  onSubmit: () -> Unit,
  submitEnabled: Boolean,
  modifier: Modifier = Modifier,
) {
  val rows = listOf(
    listOf("1", "2", "3"),
    listOf("4", "5", "6"),
    listOf("7", "8", "9"),
  )

  Column(
    modifier = modifier.fillMaxWidth(),
    verticalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    rows.forEach { row ->
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        row.forEach { digit ->
          Surface(
            onClick = { onDigit(digit) },
            modifier = Modifier
              .weight(1f)
              .height(56.dp)
              .testTag("numpad_$digit"),
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline),
            shadowElevation = 2.dp,
          ) {
            Box(contentAlignment = Alignment.Center) {
              Text(
                text = digit,
                style = MaterialTheme.typography.headlineMedium,
              )
            }
          }
        }
      }
    }

    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Surface(
        onClick = onClear,
        modifier = Modifier
          .weight(1f)
          .height(56.dp)
          .testTag("numpad_clear"),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
      ) {
        Box(contentAlignment = Alignment.Center) {
          Text(
            text = "CLR",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      Surface(
        onClick = { onDigit("0") },
        modifier = Modifier
          .weight(1f)
          .height(56.dp)
          .testTag("numpad_0"),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline),
        shadowElevation = 2.dp,
      ) {
        Box(contentAlignment = Alignment.Center) {
          Text(
            text = "0",
            style = MaterialTheme.typography.headlineMedium,
          )
        }
      }

      Surface(
        onClick = onBackspace,
        modifier = Modifier
          .weight(1f)
          .height(56.dp)
          .testTag("numpad_backspace"),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
      ) {
        Box(contentAlignment = Alignment.Center) {
          Icon(
            imageVector = Icons.AutoMirrored.Filled.Backspace,
            contentDescription = "Backspace",
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
    }

    Button(
      onClick = onSubmit,
      enabled = submitEnabled,
      modifier = Modifier
        .fillMaxWidth()
        .height(56.dp)
        .testTag("numpad_submit"),
      shape = RoundedCornerShape(18.dp),
      colors = ButtonDefaults.buttonColors(
        containerColor = MaterialTheme.colorScheme.primary,
      ),
    ) {
      Text(
        text = "Check Answer",
        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
      )
    }
  }
}

@Composable
fun StatMiniChip(
  label: String,
  value: String,
  accentColor: Color = MaterialTheme.colorScheme.primary,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier,
    shape = RoundedCornerShape(16.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
  ) {
    Column(
      modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Text(
        text = value,
        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
        color = accentColor,
      )
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}

@Composable
fun PulsingDotIndicator(
  color: Color,
  modifier: Modifier = Modifier,
) {
  Box(
    modifier = modifier
      .size(10.dp)
      .clip(CircleShape)
      .background(color),
  )
}
