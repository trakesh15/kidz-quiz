package com.kidzquiz.app.model

enum class Theme(val title: String, val emoji: String) {
    MATH("Math", "🔢"),
    GEOGRAPHY("Geography", "🌍"),
    SPELLING("Spelling", "🔤"),
}

/** One playable quiz: a level of a theme, at a school grade. */
data class LevelKey(val grade: Int, val theme: Theme, val level: Int) {
    init {
        require(grade in Rules.GRADES && level in Rules.LEVELS)
    }
}

sealed interface Question {
    val prompt: String
    val answer: String

    /** Shown after answering, to help the child learn. */
    val explanation: String

    /** Word the speaker button reads out, if this question has one. */
    val spokenWord: String?

    data class Choice(
        override val prompt: String,
        override val answer: String,
        val options: List<String>,
        override val explanation: String,
        override val spokenWord: String? = null,
    ) : Question

    data class Tiles(
        override val prompt: String,
        override val answer: String,
        val tiles: List<Char>,
        override val explanation: String,
        override val spokenWord: String? = null,
    ) : Question
}
