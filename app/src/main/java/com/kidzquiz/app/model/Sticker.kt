package com.kidzquiz.app.model

data class Sticker(val name: String, val emoji: String)

object Stickers {
    private val all = mapOf(
        Theme.MATH to listOf(
            Sticker("Counting Caterpillar", "🐛"),
            Sticker("Number Fox", "🦊"),
            Sticker("Puzzle Panda", "🐼"),
            Sticker("Rocket Reckoner", "🚀"),
            Sticker("Math Magician", "🎩"),
        ),
        Theme.GEOGRAPHY to listOf(
            Sticker("Little Explorer", "🎒"),
            Sticker("Ocean Whale", "🐳"),
            Sticker("Mountain Climber", "🏔️"),
            Sticker("Sky Traveller", "✈️"),
            Sticker("World Champion", "🌍"),
        ),
        Theme.SPELLING to listOf(
            Sticker("Busy Spelling Bee", "🐝"),
            Sticker("Word Owl", "🦉"),
            Sticker("Book Dragon", "🐉"),
            Sticker("Letter Lion", "🦁"),
            Sticker("Spelling Superstar", "🌟"),
        ),
    )

    fun of(theme: Theme, level: Int): Sticker = all.getValue(theme)[level - 1]
}
