package com.kidzquiz.app.content

import com.kidzquiz.app.model.LevelKey
import com.kidzquiz.app.model.Question
import com.kidzquiz.app.model.Rules
import com.kidzquiz.app.model.Theme
import kotlin.random.Random

object QuizFactory {

    /** The same key and seed always give the same quiz, so a quiz can be restored. */
    fun create(key: LevelKey, seed: Long): List<Question> {
        val random = Random(seed)
        val tier = Rules.tier(key.grade, key.level)
        return when (key.theme) {
            Theme.MATH -> math(tier, random)
            Theme.GEOGRAPHY -> GeographyBank.byTier.getValue(tier).shuffled(random)
                .take(Rules.QUESTIONS_PER_QUIZ).map { it.toQuestion(random) }
            Theme.SPELLING -> spelling(tier, random)
        }
    }

    private fun math(tier: Int, random: Random): List<Question> {
        val generator = MathGenerator(random)
        return generateSequence { generator.generate(tier) }
            .distinctBy { it.prompt }.take(Rules.QUESTIONS_PER_QUIZ).toList()
    }

    private fun spelling(tier: Int, random: Random): List<Question> {
        val words = SpellingBank.byTier.getValue(tier).shuffled(random).take(Rules.QUESTIONS_PER_QUIZ)
        return words.mapIndexed { i, entry ->
            when (i % 3) {
                0 -> pickSpelling(entry, random)
                1 -> missingLetter(entry, random)
                else -> letterTiles(entry, random)
            }
        }
    }

    private fun why(e: SpellingBank.Entry) = "The correct spelling is “${e.word}”."

    private fun pickSpelling(e: SpellingBank.Entry, random: Random) = Question.Choice(
        "Which spelling is correct?\n${e.clue}.", e.word, (e.misspellings + e.word).shuffled(random), why(e), e.word,
    )

    private fun missingLetter(e: SpellingBank.Entry, random: Random): Question {
        val at = random.nextInt(1, e.word.length)
        val letter = e.word[at]
        val pool = if (letter in VOWELS) VOWELS else CONSONANTS
        val wrong = pool.filter { it != letter }.toList().shuffled(random).take(3)
        return Question.Choice(
            "Which letter is missing?\n${e.word.replaceRange(at, at + 1, "_")}\n${e.clue}.",
            letter.toString(), (wrong + letter).map { it.toString() }.shuffled(random), why(e), e.word,
        )
    }

    private fun letterTiles(e: SpellingBank.Entry, random: Random): Question {
        // Ignores case, so "Wednesday" never offers a spare "w" that looks right but is marked wrong.
        val extras = (VOWELS + CONSONANTS).filter { !e.word.contains(it, ignoreCase = true) }.toList().shuffled(random).take(2)
        return Question.Tiles(
            "Build the word!\n${e.clue}.", e.word, (e.word.toList() + extras).shuffled(random), why(e), e.word,
        )
    }

    private const val VOWELS = "aeiou"
    private const val CONSONANTS = "bcdfghklmnprstvwy"
}
