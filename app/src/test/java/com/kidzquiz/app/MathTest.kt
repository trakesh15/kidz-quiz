package com.kidzquiz.app

import com.kidzquiz.app.content.MathGenerator
import com.kidzquiz.app.model.Rules
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs
import kotlin.random.Random

/** Works each question out again from its words, without using the generator's own sums. */
class MathTest {
    @Test fun answersAreRightAndNoOtherChoiceHasTheSameValue() {
        for (tier in Rules.TIERS) {
            val generator = MathGenerator(Random(tier))
            repeat(5000) {
                val q = generator.generate(tier)
                val expected = solve(q.prompt)
                val matching = q.options.filter { abs(value(it) - expected) < 1e-9 }
                assertEquals("Tier $tier: ${q.prompt} ${q.options}", listOf(q.answer), matching)
                assertTrue("Negative choice: $q", q.options.none { it.startsWith("-") })
            }
        }
    }

    private fun solve(p: String): Double {
        val n = Regex("\\d+(\\.\\d+)?").findAll(p).map { it.value.toDouble() }.toList()
        return when {
            "right after" in p -> n[0] + 1
            "comes next" in p -> n[2] + (n[1] - n[0])
            "You find" in p -> n[0] + n[1]
            "are given away" in p -> n[0] - n[1]
            "+ ? =" in p -> n[1] - n[0]
            "sides does" in p -> sides.entries.first { "does ${it.key} have" in p }.value.toDouble()
            "left over" in p -> n[0] % n[1]
            "boxes" in p -> n[0] * n[1]
            "each friend" in p -> n[0] / n[1]
            "You pay" in p -> n[1] - n[0]
            "packs" in p -> n[0] * n[1] - n[2]
            "perimeter" in p -> 2 * (n[0] + n[1])
            "what is its area" in p.lowercase() -> n[0] * n[1]
            "has an area" in p -> n[0] / n[1]
            "average" in p -> n.sum() / 3
            "% of " in p -> n[0] / 100 * n[1]
            "% off" in p -> n[0] * (100 - n[1]) / 100
            "o'clock" in p -> n[0] + n[1]
            "film" in p -> n[0] * 60 + n[1] + n[2]
            p.startsWith("What is ") && "/" in p -> n[0] / n[1] * n[2]
            p.endsWith(" = ?") -> Sum(p.removeSuffix(" = ?").replace(" ", "")).parse()
            else -> error("Test cannot read this question: $p")
        }
    }

    private fun value(s: String): Double = when {
        "/" in s -> s.split("/").let { it[0].toDouble() / it[1].toDouble() }
        ":" in s -> s.split(":").let { it[0].toDouble() * 60 + it[1].toDouble() }
        else -> s.removeSuffix(" o'clock").toDouble()
    }

    /** Tiny calculator that follows the usual order of operations. */
    private class Sum(val s: String) {
        var i = 0
        fun parse() = expr().also { check(i == s.length) { s } }
        fun expr(): Double {
            var v = term()
            while (i < s.length && s[i] in "+−") v = if (s[i++] == '+') v + term() else v - term()
            return v
        }
        fun term(): Double {
            var v = atom()
            while (i < s.length && s[i] in "×÷/") v = if (s[i++] == '×') v * atom() else v / atom()
            return v
        }
        fun atom(): Double {
            if (s[i] == '(') { i++; return expr().also { check(s[i++] == ')') } }
            val from = i
            while (i < s.length && (s[i].isDigit() || s[i] == '.')) i++
            return s.substring(from, i).toDouble()
        }
    }

    private val sides = mapOf(
        "a triangle" to 3, "a square" to 4, "a rectangle" to 4, "a pentagon" to 5, "a hexagon" to 6, "an octagon" to 8,
    )
}
