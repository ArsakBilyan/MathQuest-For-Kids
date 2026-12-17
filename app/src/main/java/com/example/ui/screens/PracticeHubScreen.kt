package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.BubbleChart
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Rule
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.DifficultyLevel
import com.example.data.MathOperation
import com.example.data.MiniGameType
import com.example.data.PracticeSettings
import com.example.data.SessionTotals
import com.example.ui.components.StatMiniChip
import com.example.ui.components.operationColor
import com.example.ui.components.operationContainer
import com.example.ui.theme.LocalMathAccents

@Composable
fun PracticeHubScreen(
  settings: PracticeSettings,
  sessionTotals: SessionTotals,
  onToggleOperation: (MathOperation) -> Unit,
  onSelectDifficulty: (DifficultyLevel) -> Unit,
  onSetTimedMode: (Boolean) -> Unit,
  onSetHaptics: (Boolean) -> Unit,
  onStartMiniGame: (MiniGameType) -> Unit,
  onStartQuickMix: () -> Unit,
  onOpenVoiceCoach: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val haptics = LocalHapticFeedback.current
  val accents = LocalMathAccents.current

  Box(
    modifier = modifier.fillMaxSize(),
    contentAlignment = Alignment.TopCenter,
  ) {
    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .widthIn(max = 620.dp),
      contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      // Hero Banner Card
      item {
        Surface(
          shape = RoundedCornerShape(26.dp),
          color = MaterialTheme.colorScheme.surface,
          border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline),
          shadowElevation = 2.dp,
        ) {
          Column {
            Box(
              modifier = Modifier
                .fillMaxWidth()
                .height(168.dp),
            ) {
              Image(
                painter = painterResource(id = R.drawable.img_practice_hero),
                contentDescription = stringResource(id = R.string.hub_hero_cd),
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
              )
              Box(
                modifier = Modifier
                  .fillMaxSize()
                  .background(
                    Brush.verticalGradient(
                      colors = listOf(
                        Color.Transparent,
                        Color(0xCC121521),
                      )
                    )
                  ),
              )
              Column(
                modifier = Modifier
                  .align(Alignment.BottomStart)
                  .padding(16.dp),
              ) {
                Surface(
                  color = MaterialTheme.colorScheme.primary,
                  shape = RoundedCornerShape(50),
                ) {
                  Text(
                    text = "PRACTICE MODE",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                  )
                }
                Spacer(Modifier.height(6.dp))
                Text(
                  text = stringResource(id = R.string.hub_title),
                  style = MaterialTheme.typography.headlineLarge,
                  color = Color.White,
                )
                Text(
                  text = "Master +, −, ×, ÷ with rapid mini-games & voice coaching",
                  style = MaterialTheme.typography.bodyMedium,
                  color = Color.White.copy(alpha = 0.88f),
                )
              }
            }

            // Quick Mix Action Bar
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Button(
                onClick = {
                  if (settings.hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                  onStartQuickMix()
                },
                modifier = Modifier
                  .weight(1f)
                  .height(50.dp)
                  .testTag("quick_mix_button"),
                shape = RoundedCornerShape(16.dp),
              ) {
                Icon(Icons.Filled.Shuffle, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(
                  text = stringResource(id = R.string.quick_mix_cta),
                  style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                )
              }
              Surface(
                onClick = onOpenVoiceCoach,
                modifier = Modifier
                  .height(50.dp)
                  .testTag("hero_voice_coach_button"),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)),
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 14.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                  Icon(
                    imageVector = Icons.Filled.GraphicEq,
                    contentDescription = "Open Voice Coach",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp),
                  )
                  Text(
                    text = "Voice",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                  )
                }
              }
            }
          }
        }
      }

      // Live Session Snapshot (only when user has played at least 1 round)
      if (sessionTotals.roundsPlayed > 0) {
        item {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            StatMiniChip(
              label = "Solved",
              value = "${sessionTotals.totalCorrect}/${sessionTotals.totalSolved}",
              accentColor = MaterialTheme.colorScheme.primary,
              modifier = Modifier.weight(1f),
            )
            StatMiniChip(
              label = "Accuracy",
              value = "${sessionTotals.accuracyPercent}%",
              accentColor = accents.addition,
              modifier = Modifier.weight(1f),
            )
            StatMiniChip(
              label = "Best Streak",
              value = "${sessionTotals.bestStreak}x",
              accentColor = accents.streak,
              modifier = Modifier.weight(1f),
            )
          }
        }
      }

      // Voice Coach Highlight Card
      item {
        Surface(
          onClick = onOpenVoiceCoach,
          modifier = Modifier
            .fillMaxWidth()
            .testTag("voice_coach_card"),
          shape = RoundedCornerShape(22.dp),
          color = MaterialTheme.colorScheme.primaryContainer,
          border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
          ) {
            Box(
              modifier = Modifier
                .size(52.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primary),
              contentAlignment = Alignment.Center,
            ) {
              Icon(
                imageVector = Icons.Filled.GraphicEq,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(28.dp),
              )
            }
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = "Voice Math Coach — Sparky",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onPrimaryContainer,
              )
              Text(
                text = stringResource(id = R.string.voice_coach_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f),
              )
            }
            Icon(
              imageVector = Icons.AutoMirrored.Filled.ArrowForward,
              contentDescription = "Start voice conversation",
              tint = MaterialTheme.colorScheme.primary,
            )
          }
        }
      }

      // Practice Setup Controls
      item {
        Surface(
          shape = RoundedCornerShape(22.dp),
          color = MaterialTheme.colorScheme.surface,
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        ) {
          Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
          ) {
            Text(
              text = stringResource(id = R.string.section_practice_setup),
              style = MaterialTheme.typography.titleLarge,
            )

            // 4 Operations Multi-Select Row
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              MathOperation.entries.forEach { op ->
                val selected = op in settings.enabledOperations
                val opColor = operationColor(op)
                val opBg = operationContainer(op)

                Surface(
                  onClick = {
                    if (settings.hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onToggleOperation(op)
                  },
                  modifier = Modifier
                    .weight(1f)
                    .height(62.dp)
                    .testTag("op_chip_${op.name.lowercase()}"),
                  shape = RoundedCornerShape(16.dp),
                  color = if (selected) opBg else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                  border = BorderStroke(
                    width = if (selected) 2.dp else 1.dp,
                    color = if (selected) opColor else MaterialTheme.colorScheme.outline,
                  ),
                ) {
                  Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally,
                  ) {
                    Text(
                      text = op.symbol,
                      style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                      color = if (selected) opColor else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                      text = op.shortLabel,
                      style = MaterialTheme.typography.labelSmall,
                      color = if (selected) opColor else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                  }
                }
              }
            }

            // Difficulty Selector
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              DifficultyLevel.entries.forEach { level ->
                val selected = settings.difficulty == level
                Surface(
                  onClick = {
                    if (settings.hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onSelectDifficulty(level)
                  },
                  modifier = Modifier
                    .weight(1f)
                    .height(54.dp)
                    .testTag("difficulty_${level.name.lowercase()}"),
                  shape = RoundedCornerShape(14.dp),
                  color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                ) {
                  Column(
                    modifier = Modifier
                      .fillMaxSize()
                      .padding(horizontal = 6.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally,
                  ) {
                    Row(
                      verticalAlignment = Alignment.CenterVertically,
                      horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                      if (selected) {
                        Icon(
                          imageVector = Icons.Filled.Check,
                          contentDescription = null,
                          tint = Color.White,
                          modifier = Modifier.size(14.dp),
                        )
                      }
                      Text(
                        text = level.label,
                        style = MaterialTheme.typography.labelLarge,
                        color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                      )
                    }
                    Text(
                      text = level.subtitle,
                      style = MaterialTheme.typography.labelSmall,
                      color = if (selected) Color.White.copy(alpha = 0.85f) else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                  }
                }
              }
            }

            // Timed Rush & Haptics toggles
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Icon(
                  imageVector = Icons.Filled.Timer,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.primary,
                  modifier = Modifier.size(20.dp),
                )
                Column {
                  Text(
                    text = if (settings.timedMode) stringResource(R.string.timed_rush) else stringResource(R.string.zen_practice),
                    style = MaterialTheme.typography.titleMedium,
                  )
                  Text(
                    text = if (settings.timedMode) "Countdown timer & speed bonus" else "No timer — relaxed practice",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
              }
              Switch(
                checked = settings.timedMode,
                onCheckedChange = onSetTimedMode,
                modifier = Modifier.testTag("timed_mode_switch"),
              )
            }

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Icon(
                  imageVector = Icons.Filled.Vibration,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.onSurfaceVariant,
                  modifier = Modifier.size(20.dp),
                )
                Text(
                  text = "Tactile Haptics",
                  style = MaterialTheme.typography.bodyLarge,
                )
              }
              Switch(
                checked = settings.hapticsEnabled,
                onCheckedChange = onSetHaptics,
                modifier = Modifier.testTag("haptics_switch"),
              )
            }
          }
        }
      }

      // Section Header: Mini-Games
      item {
        Text(
          text = stringResource(id = R.string.section_mini_games),
          style = MaterialTheme.typography.headlineMedium,
          modifier = Modifier.padding(top = 4.dp),
        )
      }

      // 4 Mini-Game Cards
      item {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
          MiniGameCard(
            title = MiniGameType.SPEED_BLITZ.title,
            subtitle = MiniGameType.SPEED_BLITZ.subtitle,
            badgeText = "${MiniGameType.SPEED_BLITZ.roundSize} Qs",
            icon = Icons.Filled.Bolt,
            accentColor = accents.addition,
            accentContainer = accents.additionContainer,
            testTag = "minigame_speed_blitz",
            onClick = { onStartMiniGame(MiniGameType.SPEED_BLITZ) },
          )
          MiniGameCard(
            title = MiniGameType.MISSING_NUMBER.title,
            subtitle = MiniGameType.MISSING_NUMBER.subtitle,
            badgeText = "${MiniGameType.MISSING_NUMBER.roundSize} Puzzles",
            icon = Icons.Filled.HelpOutline,
            accentColor = accents.multiplication,
            accentContainer = accents.multiplicationContainer,
            testTag = "minigame_missing_number",
            onClick = { onStartMiniGame(MiniGameType.MISSING_NUMBER) },
          )
          MiniGameCard(
            title = MiniGameType.BUBBLE_MATCH.title,
            subtitle = MiniGameType.BUBBLE_MATCH.subtitle,
            badgeText = "${MiniGameType.BUBBLE_MATCH.roundSize} Waves",
            icon = Icons.Filled.BubbleChart,
            accentColor = accents.division,
            accentContainer = accents.divisionContainer,
            testTag = "minigame_bubble_match",
            onClick = { onStartMiniGame(MiniGameType.BUBBLE_MATCH) },
          )
          MiniGameCard(
            title = MiniGameType.TRUE_FALSE_RUSH.title,
            subtitle = MiniGameType.TRUE_FALSE_RUSH.subtitle,
            badgeText = "${MiniGameType.TRUE_FALSE_RUSH.roundSize} Calls",
            icon = Icons.Filled.Rule,
            accentColor = accents.subtraction,
            accentContainer = accents.subtractionContainer,
            testTag = "minigame_true_false",
            onClick = { onStartMiniGame(MiniGameType.TRUE_FALSE_RUSH) },
          )
        }
      }

      item {
        Spacer(Modifier.height(16.dp))
      }
    }
  }
}

@Composable
private fun MiniGameCard(
  title: String,
  subtitle: String,
  badgeText: String,
  icon: ImageVector,
  accentColor: Color,
  accentContainer: Color,
  testTag: String,
  onClick: () -> Unit,
) {
  Surface(
    onClick = onClick,
    modifier = Modifier
      .fillMaxWidth()
      .testTag(testTag),
    shape = RoundedCornerShape(22.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline),
    shadowElevation = 2.dp,
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(16.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      Box(
        modifier = Modifier
          .size(54.dp)
          .clip(RoundedCornerShape(16.dp))
          .background(accentContainer),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint = accentColor,
          modifier = Modifier.size(30.dp),
        )
      }

      Column(
        modifier = Modifier.weight(1f),
        verticalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Text(
            text = title,
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
          )
          Surface(
            shape = RoundedCornerShape(50),
            color = accentContainer,
          ) {
            Text(
              text = badgeText,
              style = MaterialTheme.typography.labelSmall,
              color = accentColor,
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
            )
          }
        }
        Text(
          text = subtitle,
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }

      Box(
        modifier = Modifier
          .size(40.dp)
          .clip(CircleShape)
          .background(accentColor),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = Icons.Filled.PlayArrow,
          contentDescription = "Play $title",
          tint = Color.White,
        )
      }
    }
  }
}
