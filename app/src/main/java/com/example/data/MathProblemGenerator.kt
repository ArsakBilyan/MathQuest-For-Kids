package com.example.data

import kotlin.math.abs
import kotlin.random.Random

class MathProblemGenerator(
  private val random: Random = Random.Default,
) {
  private data class CoreEquation(
    val operation: MathOperation,
    val left: Int,
    val right: Int,
    val answer: Int,
  ) {
    val expression: String get() = "$left ${operation.symbol} $right"
    val fullEquation: String get() = "$left ${operation.symbol} $right = $answer"
  }

  private fun pickOperation(enabledOperations: Set<MathOperation>): MathOperation {
    val pool = if (enabledOperations.isEmpty()) MathOperation.entries else enabledOperations.toList()
    return pool[random.nextInt(pool.size)]
  }

  private fun generateCore(
    operation: MathOperation,
    difficulty: DifficultyLevel,
  ): CoreEquation {
    return when (operation) {
      MathOperation.ADD -> {
        val range = when (difficulty) {
          DifficultyLevel.STARTER -> 1..15
          DifficultyLevel.CHALLENGER -> 6..49
          DifficultyLevel.MASTER -> 18..99
        }
        val a = random.nextInt(range.first, range.last + 1)
        val b = random.nextInt(range.first, range.last + 1)
        CoreEquation(operation, a, b, a + b)
      }

      MathOperation.SUBTRACT -> {
        val (bRange, ansRange) = when (difficulty) {
          DifficultyLevel.STARTER -> (1..12) to (1..12)
          DifficultyLevel.CHALLENGER -> (5..35) to (3..45)
          DifficultyLevel.MASTER -> (14..75) to (12..85)
        }
        val b = random.nextInt(bRange.first, bRange.last + 1)
        val ans = random.nextInt(ansRange.first, ansRange.last + 1)
        val a = b + ans
        CoreEquation(operation, a, b, ans)
      }

      MathOperation.MULTIPLY -> {
        val (aRange, bRange) = when (difficulty) {
          DifficultyLevel.STARTER -> (2..6) to (1..6)
          DifficultyLevel.CHALLENGER -> (3..12) to (2..12)
          DifficultyLevel.MASTER -> (6..15) to (4..14)
        }
        val a = random.nextInt(aRange.first, aRange.last + 1)
        val b = random.nextInt(bRange.first, bRange.last + 1)
        CoreEquation(operation, a, b, a * b)
      }

      MathOperation.DIVIDE -> {
        val (divisorRange, quotientRange) = when (difficulty) {
          DifficultyLevel.STARTER -> (2..6) to (1..6)
          DifficultyLevel.CHALLENGER -> (2..12) to (2..12)
          DifficultyLevel.MASTER -> (3..15) to (4..15)
        }
        val divisor = random.nextInt(divisorRange.first, divisorRange.last + 1)
        val quotient = random.nextInt(quotientRange.first, quotientRange.last + 1)
        val dividend = divisor * quotient
        CoreEquation(operation, dividend, divisor, quotient)
      }
    }
  }

  fun generateMultipleChoice(
    enabledOperations: Set<MathOperation>,
    difficulty: DifficultyLevel,
  ): MultipleChoiceQuestion {
    val op = pickOperation(enabledOperations)
    val core = generateCore(op, difficulty)
    val distractors = buildDistractors(core, count = 3)
    val options = (distractors + core.answer).shuffled(random)
    return MultipleChoiceQuestion(
      operation = core.operation,
      expression = core.expression,
      correctAnswer = core.answer,
      options = options,
      fullEquation = core.fullEquation,
    )
  }

  fun generateMissingNumber(
    enabledOperations: Set<MathOperation>,
    difficulty: DifficultyLevel,
  ): MissingNumberQuestion {
    val op = pickOperation(enabledOperations)
    val core = generateCore(op, difficulty)
    val hideLeft = random.nextBoolean()
    return if (hideLeft) {
      MissingNumberQuestion(
        operation = core.operation,
        leftDisplay = "?",
        rightDisplay = core.right.toString(),
        resultDisplay = core.answer.toString(),
        missingValue = core.left,
        fullEquation = core.fullEquation,
      )
    } else {
      MissingNumberQuestion(
        operation = core.operation,
        leftDisplay = core.left.toString(),
        rightDisplay = "?",
        resultDisplay = core.answer.toString(),
        missingValue = core.right,
        fullEquation = core.fullEquation,
      )
    }
  }

  fun generateBubbleWave(
    enabledOperations: Set<MathOperation>,
    difficulty: DifficultyLevel,
    pairCount: Int = 4,
  ): List<MatchPair> {
    val pairs = mutableListOf<MatchPair>()
    val usedAnswers = mutableSetOf<Int>()
    val usedExpressions = mutableSetOf<String>()
    var attempts = 0

    while (pairs.size < pairCount && attempts < 120) {
      attempts++
      val op = pickOperation(enabledOperations)
      val core = generateCore(op, difficulty)
      if (core.answer !in usedAnswers && core.expression !in usedExpressions) {
        usedAnswers.add(core.answer)
        usedExpressions.add(core.expression)
        pairs.add(
          MatchPair(
            pairId = pairs.size,
            operation = core.operation,
            expression = core.expression,
            answer = core.answer,
            fullEquation = core.fullEquation,
          )
        )
      }
    }
    return pairs
  }

  fun generateTrueFalse(
    enabledOperations: Set<MathOperation>,
    difficulty: DifficultyLevel,
  ): TrueFalseQuestion {
    val op = pickOperation(enabledOperations)
    val core = generateCore(op, difficulty)
    val isTrue = random.nextBoolean()
    val shownAnswer = if (isTrue) {
      core.answer
    } else {
      buildDistractors(core, count = 1).first()
    }
    return TrueFalseQuestion(
      operation = core.operation,
      statement = "${core.expression} = $shownAnswer",
      isTrue = isTrue,
      fullEquation = core.fullEquation,
    )
  }

  private fun buildDistractors(core: CoreEquation, count: Int): List<Int> {
    val candidates = linkedSetOf<Int>()

    // Smart operation-aware plausible errors
    when (core.operation) {
      MathOperation.MULTIPLY -> {
        candidates.add((core.left - 1) * core.right)
        candidates.add((core.left + 1) * core.right)
        candidates.add(core.left * (core.right + 1))
        candidates.add(core.answer + 10)
        candidates.add(core.answer - 10)
        candidates.add(core.answer + 2)
        candidates.add(core.answer - 2)
      }
      MathOperation.DIVIDE -> {
        candidates.add(core.answer + 1)
        candidates.add(core.answer - 1)
        candidates.add(core.answer + 2)
        candidates.add(core.answer - 2)
        candidates.add(core.right)
      }
      MathOperation.ADD, MathOperation.SUBTRACT -> {
        candidates.add(core.answer + 1)
        candidates.add(core.answer - 1)
        candidates.add(core.answer + 2)
        candidates.add(core.answer - 2)
        candidates.add(core.answer + 10)
        candidates.add(core.answer - 10)
      }
    }

    val valid = candidates
      .filter { it >= 0 && it != core.answer }
      .shuffled(random)
      .toMutableList()

    var delta = 3
    while (valid.size < count) {
      val option = if (random.nextBoolean()) core.answer + delta else abs(core.answer - delta)
      if (option != core.answer && option !in valid) {
        valid.add(option)
      }
      delta++
    }
    return valid.take(count)
  }
}
