package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.MiniGameType
import com.example.data.RoundSummary
import com.example.ui.components.StatMiniChip
import com.example.ui.components.operationColor
import com.example.ui.components.operationContainer
import com.example.ui.theme.LocalMathAccents

@Composable
fun RoundSummaryScreen(
  summary: RoundSummary,
  onPlayAgain: (MiniGameType) -> Unit,
  onBackToHub: () -> Unit,
  onDiscussWithVoiceCoach: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val accents = LocalMathAccents.current

  Box(
    modifier = modifier.fillMaxSize(),
    contentAlignment = Alignment.TopCenter,
  ) {
    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .widthIn(max = 600.dp),
      contentPadding = PaddingValues(horizontal = 18.dp, vertical = 20.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      // Star Celebration Header
      item {
        Surface(
          shape = RoundedCornerShape(26.dp),
          color = MaterialTheme.colorScheme.surface,
          border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline),
          shadowElevation = 3.dp,
        ) {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              repeat(3) { idx ->
                val earned = idx < summary.starCount
                Icon(
                  imageVector = if (earned) Icons.Filled.Star else Icons.Outlined.StarOutline,
                  contentDescription = null,
                  tint = if (earned) accents.star else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                  modifier = Modifier.size(44.dp),
                )
              }
            }

            Text(
              text = when (summary.starCount) {
                3 -> "Math Master!"
                2 -> "Great Flow!"
                1 -> "Solid Warm-Up!"
                else -> "Keep Practicing!"
              },
              style = MaterialTheme.typography.headlineLarge,
            )
            Text(
              text = "${summary.miniGameType.title} complete in ${summary.elapsedSeconds}s",
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }

      // Score / Accuracy / Streak Strip
      item {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          StatMiniChip(
            label = "Score",
            value = summary.score.toString(),
            accentColor = MaterialTheme.colorScheme.primary,
            modifier = Modifier.weight(1f),
          )
          StatMiniChip(
            label = "Accuracy",
            value = "${summary.accuracyPercent}%",
            accentColor = accents.addition,
            modifier = Modifier.weight(1f),
          )
          StatMiniChip(
            label = "Best Streak",
            value = "${summary.bestStreak}x",
            accentColor = accents.streak,
            modifier = Modifier.weight(1f),
          )
        }
      }

      // Per-Operation Breakdown
      if (summary.operationStats.isNotEmpty()) {
        item {
          Surface(
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
          ) {
            Column(
              modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
              verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Text(
                text = "Skill Breakdown",
                style = MaterialTheme.typography.titleLarge,
              )
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                summary.operationStats.forEach { stat ->
                  val color = operationColor(stat.operation)
                  val bg = operationContainer(stat.operation)
                  Surface(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(16.dp),
                    color = bg,
                    border = BorderStroke(1.dp, color.copy(alpha = 0.35f)),
                  ) {
                    Column(
                      modifier = Modifier.padding(10.dp),
                      horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                      Text(
                        text = stat.operation.symbol,
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = color,
                      )
                      Text(
                        text = "${stat.correct}/${stat.total}",
                        style = MaterialTheme.typography.labelLarge,
                        color = color,
                      )
                      Text(
                        text = "${stat.accuracyPercent}%",
                        style = MaterialTheme.typography.labelSmall,
                        color = color.copy(alpha = 0.85f),
                      )
                    }
                  }
                }
              }
            }
          }
        }
      }

      // Missed Problems Review + Voice Coach CTA
      if (summary.missedProblems.isNotEmpty()) {
        item {
          Text(
            text = "Review & Practice",
            style = MaterialTheme.typography.titleLarge,
          )
        }

        items(summary.missedProblems.take(5)) { missed ->
          Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
          ) {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Column {
                Text(
                  text = missed.correction,
                  style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                )
                Text(
                  text = missed.operation.label,
                  style = MaterialTheme.typography.labelSmall,
                  color = operationColor(missed.operation),
                )
              }
              OutlinedButton(
                onClick = { onDiscussWithVoiceCoach("Teach me a quick mental math trick for ${missed.correction}") },
                shape = RoundedCornerShape(12.dp),
              ) {
                Icon(Icons.Filled.GraphicEq, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("Coach Me")
              }
            }
          }
        }
      }

      // Action Buttons
      item {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Button(
            onClick = { onPlayAgain(summary.miniGameType) },
            modifier = Modifier
              .fillMaxWidth()
              .height(54.dp)
              .testTag("summary_play_again_btn"),
            shape = RoundedCornerShape(18.dp),
          ) {
            Icon(Icons.Filled.Replay, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text(
              text = stringResource(id = R.string.play_again),
              style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            )
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            OutlinedButton(
              onClick = {
                val prompt = if (summary.missedProblems.isNotEmpty()) {
                  val sample = summary.missedProblems.first().correction
                  "I finished ${summary.miniGameType.title} with ${summary.accuracyPercent}% accuracy. Can you help me practice $sample?"
                } else {
                  "I just scored ${summary.accuracyPercent}% in ${summary.miniGameType.title}! Give me a fun oral lightning quiz."
                }
                onDiscussWithVoiceCoach(prompt)
              },
              modifier = Modifier
                .weight(1f)
                .height(50.dp)
                .testTag("summary_voice_coach_btn"),
              shape = RoundedCornerShape(16.dp),
            ) {
              Icon(Icons.Filled.GraphicEq, contentDescription = null, modifier = Modifier.size(18.dp))
              Spacer(Modifier.width(6.dp))
              Text(stringResource(id = R.string.ask_voice_coach))
            }

            OutlinedButton(
              onClick = onBackToHub,
              modifier = Modifier
                .weight(1f)
                .height(50.dp)
                .testTag("summary_back_hub_btn"),
              shape = RoundedCornerShape(16.dp),
            ) {
              Icon(Icons.Filled.Home, contentDescription = null, modifier = Modifier.size(18.dp))
              Spacer(Modifier.width(6.dp))
              Text(stringResource(id = R.string.back_to_hub))
            }
          }
        }
      }
    }
  }
}
