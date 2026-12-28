package com.kidzquiz.app

import com.kidzquiz.app.content.*
import com.kidzquiz.app.model.*
import org.junit.Assert.*
import org.junit.Test

class ContentTest {
    @Test fun everyQuizIsValid() {
        for (g in Rules.GRADES) for (t in Theme.entries) for (l in Rules.LEVELS) for (seed in 0L until 100L) {
            val key = LevelKey(g, t, l)
            val quiz = QuizFactory.create(key, seed)
            assertEquals("$key", 10, quiz.size)
            assertEquals("$key repeats a question", 10, quiz.map { it.prompt }.toSet().size)
            quiz.forEach { q ->
                assertTrue(q.prompt.isNotBlank() && q.explanation.isNotBlank())
                when (q) {
                    is Question.Choice -> {
                        assertEquals(q.prompt, 4, q.options.size)
                        assertEquals("Duplicate choice in $q", 4, q.options.map { it.lowercase() }.toSet().size)
                        assertEquals(q.prompt, 1, q.options.count { it == q.answer })
                    }
                    is Question.Tiles -> {
                        val left = q.tiles.toMutableList()
                        assertTrue("$q", q.answer.all { left.remove(it) })
                        assertEquals("$q", 2, left.size)
                    }
                }
            }
        }
    }

    /** Uses many seeds, because a bad spare letter turns up in only a few quizzes. */
    @Test fun spareTilesAreNeverLettersOfTheWord() {
        val capitalised = mutableSetOf<String>()
        for (level in Rules.LEVELS) for (seed in 0L until 3000L) {
            QuizFactory.create(LevelKey(5, Theme.SPELLING, level), seed).filterIsInstance<Question.Tiles>().forEach { q ->
                val spare = q.tiles.toMutableList().apply { q.answer.forEach { remove(it) } }
                assertTrue("$q", spare.none { q.answer.contains(it, ignoreCase = true) })
                if (q.answer[0].isUpperCase()) capitalised += q.answer
            }
        }
        assertEquals(setOf("Wednesday", "February"), capitalised)
    }

    @Test fun sameSeedRestoresTheSameQuiz() {
        for (t in Theme.entries) LevelKey(3, t, 3).let { assertEquals(QuizFactory.create(it, 42), QuizFactory.create(it, 42)) }
    }

    @Test fun banksHaveTwentyUniqueEntriesPerTier() {
        for (tier in Rules.TIERS) {
            assertEquals(20, GeographyBank.byTier.getValue(tier).map { it.prompt }.toSet().size)
            assertEquals(20, SpellingBank.byTier.getValue(tier).map { it.word }.toSet().size)
        }
        val words = SpellingBank.byTier.values.flatten()
        assertEquals("A word is used in two tiers", words.size, words.map { it.word }.toSet().size)
        val prompts = GeographyBank.byTier.values.flatten().map { it.prompt }
        assertEquals("A question is used in two tiers", prompts.size, prompts.toSet().size)
    }

    @Test fun misspellingsAreWrongAndCluesDoNotGiveTheWordAway() {
        for (e in SpellingBank.byTier.values.flatten()) {
            assertTrue("${e.word}: ${e.misspellings}", e.misspellings.none { it.equals(e.word, ignoreCase = true) })
            assertFalse("Clue reveals ${e.word}", e.clue.lowercase().split(Regex("[^a-z]+")).contains(e.word.lowercase()))
        }
    }
}
