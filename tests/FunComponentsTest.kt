package com.lordreset.fnb58

import com.lordreset.fnb58.ui.components.cToF
import com.lordreset.fnb58.ui.components.fToC
import com.lordreset.fnb58.ui.components.middleEllipsis
import com.lordreset.fnb58.ui.components.percentileLabel
import com.lordreset.fnb58.ui.components.streakLabel
import com.lordreset.fnb58.ui.components.toRoman
import org.junit.Assert.assertEquals
import org.junit.Test

class FunComponentsTest {
    @Test
    fun romanNumerals() {
        assertEquals("I", toRoman(1))
        assertEquals("IV", toRoman(4))
        assertEquals("MCMXCIV", toRoman(1994))
        assertEquals("MMXXVI", toRoman(2026))
        assertEquals("", toRoman(0))
        assertEquals("", toRoman(4000))
    }

    @Test
    fun tempConversion() {
        assertEquals(32f, cToF(0f), 0.01f)
        assertEquals(212f, cToF(100f), 0.01f)
        assertEquals(0f, fToC(32f), 0.01f)
        assertEquals(100f, fToC(212f), 0.01f)
    }

    @Test
    fun middleEllipsisAndRankStreak() {
        assertEquals("hello", middleEllipsis("hello", 10))
        assertEquals("ab…yz", middleEllipsis("abcdefyz", 5))
        assertEquals("N/A", percentileLabel(1, 0))
        assertEquals("Top 1%", percentileLabel(1, 100))
        assertEquals("No streak", streakLabel(0))
        assertEquals("1 day streak", streakLabel(1))
        assertEquals("7 day streak", streakLabel(7))
    }
}
