package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.ai.configureAppCheck
import com.example.data.MiniGameType
import com.example.ui.screens.BubbleMatchScreen
import com.example.ui.screens.MissingNumberScreen
import com.example.ui.screens.PracticeHubScreen
import com.example.ui.screens.RoundSummaryScreen
import com.example.ui.screens.SpeedBlitzScreen
import com.example.ui.screens.TrueFalseRushScreen
import com.example.ui.screens.VoiceCoachScreen
import com.example.ui.theme.MathSparkTheme
import com.example.ui.viewmodel.PracticeViewModel
import com.example.ui.viewmodel.VoiceCoachViewModel

const val ROUTE_HUB = "practice_hub"
const val ROUTE_SPEED_BLITZ = "speed_blitz"
const val ROUTE_MISSING_NUMBER = "missing_number"
const val ROUTE_BUBBLE_MATCH = "bubble_match"
const val ROUTE_TRUE_FALSE = "true_false_rush"
const val ROUTE_SUMMARY = "round_summary"
const val ROUTE_VOICE_COACH = "voice_coach"

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)

    // Configure Firebase App Check with launch intent before any UI or ViewModels
    configureAppCheck(this, intent)

    enableEdgeToEdge()
    setContent {
      MathSparkTheme {
        MathSparkApp()
      }
    }
  }
}

@Composable
fun MathSparkApp(
  practiceViewModel: PracticeViewModel = viewModel(),
  voiceCoachViewModel: VoiceCoachViewModel = viewModel(),
) {
  val navController = rememberNavController()

  val settings by practiceViewModel.settings.collectAsStateWithLifecycle()
  val sessionTotals by practiceViewModel.sessionTotals.collectAsStateWithLifecycle()
  val speedBlitzState by practiceViewModel.speedBlitz.collectAsStateWithLifecycle()
  val missingNumberState by practiceViewModel.missingNumber.collectAsStateWithLifecycle()
  val bubbleMatchState by practiceViewModel.bubbleMatch.collectAsStateWithLifecycle()
  val trueFalseState by practiceViewModel.trueFalse.collectAsStateWithLifecycle()
  val lastSummary by practiceViewModel.lastSummary.collectAsStateWithLifecycle()
  val roundCompleteEvent by practiceViewModel.roundCompleteEvent.collectAsStateWithLifecycle()
  val voiceUiState by voiceCoachViewModel.uiState.collectAsStateWithLifecycle()

  LaunchedEffect(roundCompleteEvent) {
    if (roundCompleteEvent != null) {
      practiceViewModel.consumeRoundCompleteEvent()
      navController.navigate(ROUTE_SUMMARY) {
        popUpTo(ROUTE_HUB)
      }
    }
  }

  val launchMiniGame: (MiniGameType) -> Unit = { type ->
    when (type) {
      MiniGameType.SPEED_BLITZ -> {
        practiceViewModel.startSpeedBlitz()
        navController.navigate(ROUTE_SPEED_BLITZ)
      }
      MiniGameType.MISSING_NUMBER -> {
        practiceViewModel.startMissingNumber()
        navController.navigate(ROUTE_MISSING_NUMBER)
      }
      MiniGameType.BUBBLE_MATCH -> {
        practiceViewModel.startBubbleMatch()
        navController.navigate(ROUTE_BUBBLE_MATCH)
      }
      MiniGameType.TRUE_FALSE_RUSH -> {
        practiceViewModel.startTrueFalseRush()
        navController.navigate(ROUTE_TRUE_FALSE)
      }
    }
  }

  val openVoiceCoachWithHint: (String?) -> Unit = { hint ->
    practiceViewModel.cancelActiveRoundTimer()
    voiceCoachViewModel.setTopicHint(hint)
    navController.navigate(ROUTE_VOICE_COACH)
  }

  Scaffold(
    modifier = Modifier.fillMaxSize(),
    containerColor = MaterialTheme.colorScheme.background,
    contentWindowInsets = WindowInsets.safeDrawing,
  ) { innerPadding ->
    NavHost(
      navController = navController,
      startDestination = ROUTE_HUB,
      modifier = Modifier
        .fillMaxSize()
        .padding(innerPadding),
    ) {
      composable(ROUTE_HUB) {
        PracticeHubScreen(
          settings = settings,
          sessionTotals = sessionTotals,
          onToggleOperation = practiceViewModel::toggleOperation,
          onSelectDifficulty = practiceViewModel::setDifficulty,
          onSetTimedMode = practiceViewModel::setTimedMode,
          onSetHaptics = practiceViewModel::setHapticsEnabled,
          onStartMiniGame = launchMiniGame,
          onStartQuickMix = {
            val pick = MiniGameType.entries.random()
            launchMiniGame(pick)
          },
          onOpenVoiceCoach = { openVoiceCoachWithHint(null) },
        )
      }

      composable(ROUTE_SPEED_BLITZ) {
        SpeedBlitzScreen(
          state = speedBlitzState,
          timedMode = settings.timedMode,
          hapticsEnabled = settings.hapticsEnabled,
          onSelectOption = practiceViewModel::submitSpeedBlitzOption,
          onAskVoiceCoach = { eq -> openVoiceCoachWithHint("Explain $eq") },
          onBack = {
            practiceViewModel.cancelActiveRoundTimer()
            navController.popBackStack(ROUTE_HUB, inclusive = false)
          },
        )
      }

      composable(ROUTE_MISSING_NUMBER) {
        MissingNumberScreen(
          state = missingNumberState,
          timedMode = settings.timedMode,
          hapticsEnabled = settings.hapticsEnabled,
          onDigit = practiceViewModel::onNumpadDigit,
          onBackspace = practiceViewModel::onNumpadBackspace,
          onClear = practiceViewModel::onNumpadClear,
          onSubmit = practiceViewModel::submitMissingNumber,
          onAskVoiceCoach = { eq -> openVoiceCoachWithHint("Explain $eq") },
          onBack = {
            practiceViewModel.cancelActiveRoundTimer()
            navController.popBackStack(ROUTE_HUB, inclusive = false)
          },
        )
      }

      composable(ROUTE_BUBBLE_MATCH) {
        BubbleMatchScreen(
          state = bubbleMatchState,
          timedMode = settings.timedMode,
          hapticsEnabled = settings.hapticsEnabled,
          onSelectBubble = practiceViewModel::selectBubble,
          onBack = {
            practiceViewModel.cancelActiveRoundTimer()
            navController.popBackStack(ROUTE_HUB, inclusive = false)
          },
        )
      }

      composable(ROUTE_TRUE_FALSE) {
        TrueFalseRushScreen(
          state = trueFalseState,
          timedMode = settings.timedMode,
          hapticsEnabled = settings.hapticsEnabled,
          onSubmit = practiceViewModel::submitTrueFalse,
          onAskVoiceCoach = { eq -> openVoiceCoachWithHint("Explain $eq") },
          onBack = {
            practiceViewModel.cancelActiveRoundTimer()
            navController.popBackStack(ROUTE_HUB, inclusive = false)
          },
        )
      }

      composable(ROUTE_SUMMARY) {
        val summary = lastSummary
        if (summary != null) {
          RoundSummaryScreen(
            summary = summary,
            onPlayAgain = { type ->
              navController.popBackStack(ROUTE_HUB, inclusive = false)
              launchMiniGame(type)
            },
            onBackToHub = {
              navController.popBackStack(ROUTE_HUB, inclusive = false)
            },
            onDiscussWithVoiceCoach = { prompt ->
              openVoiceCoachWithHint(prompt)
            },
          )
        }
      }

      composable(ROUTE_VOICE_COACH) {
        VoiceCoachScreen(
          uiState = voiceUiState,
          settings = settings,
          onStartSession = voiceCoachViewModel::startVoiceSession,
          onStopSession = voiceCoachViewModel::stopVoiceSession,
          onSendQuickPrompt = voiceCoachViewModel::sendQuickPrompt,
          onBack = {
            navController.popBackStack()
          },
        )
      }
    }
  }
}
