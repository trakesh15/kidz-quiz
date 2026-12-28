package com.kidzquiz.app.model

object Rules {
    val GRADES = 1..5
    val LEVELS = 1..5
    val TIERS = 1..9
    const val QUESTIONS_PER_QUIZ = 10
    const val PASS_MARK = 7

    /** Difficulty from 1 to 9. Both a higher grade and a higher level make it harder. */
    fun tier(grade: Int, level: Int): Int = grade + level - 1

    fun passed(score: Int): Boolean = score >= PASS_MARK

    fun stars(score: Int): Int = when {
        score >= QUESTIONS_PER_QUIZ -> 3
        score >= 8 -> 2
        score >= PASS_MARK -> 1
        else -> 0
    }

    /** Level 1 is always open; other levels open once the one before is cleared. */
    fun isUnlocked(key: LevelKey, bestScores: Map<LevelKey, Int>): Boolean =
        key.level == 1 || passed(bestScores[key.copy(level = key.level - 1)] ?: 0)
}
