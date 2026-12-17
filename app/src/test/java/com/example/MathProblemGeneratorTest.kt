package com.example

import com.example.data.DifficultyLevel
import com.example.data.MathOperation
import com.example.data.MathProblemGenerator
import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MathProblemGeneratorTest {

  private val generator = MathProblemGenerator(Random(42))

  @Test
  fun `multiple choice generates 4 unique options containing correct answer`() {
    DifficultyLevel.entries.forEach { diff ->
      MathOperation.entries.forEach { op ->
        repeat(20) {
          val q = generator.generateMultipleChoice(setOf(op), diff)
          assertEquals(op, q.operation)
          assertEquals(4, q.options.size)
          assertEquals(4, q.options.toSet().size)
          assertTrue(q.correctAnswer in q.options)
          assertTrue(q.options.all { it >= 0 })
        }
      }
    }
  }

  @Test
  fun `missing number produces valid positive missing value`() {
    DifficultyLevel.entries.forEach { diff ->
      MathOperation.entries.forEach { op ->
        repeat(15) {
          val q = generator.generateMissingNumber(setOf(op), diff)
          assertTrue(q.missingValue > 0)
          assertTrue(q.leftDisplay == "?" || q.rightDisplay == "?")
          assertTrue(q.leftDisplay != q.rightDisplay)
        }
      }
    }
  }

  @Test
  fun `bubble wave guarantees unique answers across all pairs`() {
    DifficultyLevel.entries.forEach { diff ->
      repeat(20) {
        val wave = generator.generateBubbleWave(MathOperation.entries.toSet(), diff, pairCount = 4)
        assertEquals(4, wave.size)
        assertEquals(4, wave.map { it.answer }.toSet().size)
        assertEquals(4, wave.map { it.expression }.toSet().size)
      }
    }
  }

  @Test
  fun `true false generates both true and false statements`() {
    val results = (1..40).map {
      generator.generateTrueFalse(MathOperation.entries.toSet(), DifficultyLevel.CHALLENGER)
    }
    assertTrue(results.any { it.isTrue })
    assertTrue(results.any { !it.isTrue })
  }
}
