package com.example.data

enum class MathOperation(
  val symbol: String,
  val label: String,
  val shortLabel: String,
) {
  ADD("+", "Addition", "Add"),
  SUBTRACT("−", "Subtraction", "Sub"),
  MULTIPLY("×", "Multiplication", "Mul"),
  DIVIDE("÷", "Division", "Div"),
}

enum class DifficultyLevel(
  val label: String,
  val subtitle: String,
  val timePerQuestionSeconds: Int,
  val bubbleWaveSeconds: Int,
) {
  STARTER("Starter", "1–15 basics", 15, 35),
  CHALLENGER("Challenger", "Tables & 2-digit", 12, 28),
  MASTER("Master", "Mental sprint", 10, 24),
}

enum class MiniGameType(
  val routeId: String,
  val title: String,
  val subtitle: String,
  val roundSize: Int,
) {
  SPEED_BLITZ(
    routeId = "speed_blitz",
    title = "Speed Blitz",
    subtitle = "Tap the right answer fast to stack x3 combos",
    roundSize = 10,
  ),
  MISSING_NUMBER(
    routeId = "missing_number",
    title = "Missing Number",
    subtitle = "Fill the mystery tile using our tactile keypad",
    roundSize = 8,
  ),
  BUBBLE_MATCH(
    routeId = "bubble_match",
    title = "Bubble Pop Match",
    subtitle = "Pair each math expression with its matching value",
    roundSize = 3, // 3 waves x 4 pairs = 12 matches
  ),
  TRUE_FALSE_RUSH(
    routeId = "true_false_rush",
    title = "True or False",
    subtitle = "Spot sneaky near-misses before the fuse burns down",
    roundSize = 12,
  ),
}

data class PracticeSettings(
  val enabledOperations: Set<MathOperation> = MathOperation.entries.toSet(),
  val difficulty: DifficultyLevel = DifficultyLevel.CHALLENGER,
  val timedMode: Boolean = true,
  val hapticsEnabled: Boolean = true,
)

data class MultipleChoiceQuestion(
  val operation: MathOperation,
  val expression: String,
  val correctAnswer: Int,
  val options: List<Int>,
  val fullEquation: String,
)

data class MissingNumberQuestion(
  val operation: MathOperation,
  val leftDisplay: String,
  val rightDisplay: String,
  val resultDisplay: String,
  val missingValue: Int,
  val fullEquation: String,
)

data class MatchPair(
  val pairId: Int,
  val operation: MathOperation,
  val expression: String,
  val answer: Int,
  val fullEquation: String,
)

data class TrueFalseQuestion(
  val operation: MathOperation,
  val statement: String,
  val isTrue: Boolean,
  val fullEquation: String,
)

data class OperationStat(
  val operation: MathOperation,
  val total: Int,
  val correct: Int,
) {
  val accuracyPercent: Int
    get() = if (total == 0) 0 else ((correct * 100f) / total).toInt()
}

data class MissedProblem(
  val operation: MathOperation,
  val prompt: String,
  val correction: String,
)

data class RoundSummary(
  val miniGameType: MiniGameType,
  val score: Int,
  val correctCount: Int,
  val totalCount: Int,
  val bestStreak: Int,
  val elapsedSeconds: Int,
  val operationStats: List<OperationStat>,
  val missedProblems: List<MissedProblem>,
) {
  val accuracyPercent: Int
    get() = if (totalCount == 0) 0 else ((correctCount * 100f) / totalCount).toInt()

  val starCount: Int
    get() = when {
      accuracyPercent >= 90 -> 3
      accuracyPercent >= 65 -> 2
      accuracyPercent > 0 -> 1
      else -> 0
    }
}

data class SessionTotals(
  val roundsPlayed: Int = 0,
  val totalSolved: Int = 0,
  val totalCorrect: Int = 0,
  val bestStreak: Int = 0,
  val totalScore: Int = 0,
) {
  val accuracyPercent: Int
    get() = if (totalSolved == 0) 0 else ((totalCorrect * 100f) / totalSolved).toInt()
}
