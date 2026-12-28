package com.kidzquiz.app

import com.kidzquiz.app.model.*
import org.junit.Assert.*
import org.junit.Test

class RulesTest {
    @Test fun starsAndPassing() {
        assertEquals(listOf(0, 1, 2, 2, 3), listOf(6, 7, 8, 9, 10).map(Rules::stars))
        assertEquals(listOf(false, true, true, true), listOf(6, 7, 8, 10).map(Rules::passed))
    }

    @Test fun tiersCoverOneToNineAndRise() {
        val tiers = Rules.GRADES.flatMap { g -> Rules.LEVELS.map { Rules.tier(g, it) } }
        assertEquals(Rules.TIERS.toSet(), tiers.toSet())
        assertTrue(Rules.tier(2, 1) > Rules.tier(1, 1) && Rules.tier(1, 2) > Rules.tier(1, 1))
    }

    @Test fun levelsUnlockInOrderPerGradeAndTheme() {
        val one = LevelKey(2, Theme.MATH, 1); val two = one.copy(level = 2)
        assertTrue(Rules.isUnlocked(one, emptyMap()))
        assertFalse(Rules.isUnlocked(two, emptyMap()))
        assertFalse(Rules.isUnlocked(two, mapOf(one to 6)))
        assertTrue(Rules.isUnlocked(two, mapOf(one to 7)))
        assertFalse(Rules.isUnlocked(two.copy(level = 3), mapOf(one to 10)))
        assertFalse(Rules.isUnlocked(two.copy(grade = 3), mapOf(one to 10)))
        assertFalse(Rules.isUnlocked(two.copy(theme = Theme.SPELLING), mapOf(one to 10)))
    }

    @Test fun fifteenDifferentStickers() {
        val all = Theme.entries.flatMap { t -> Rules.LEVELS.map { Stickers.of(t, it) } }
        assertEquals(15, all.map { it.name }.toSet().size)
        assertEquals(15, all.map { it.emoji }.toSet().size)
    }
}
