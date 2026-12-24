package com.lordreset.fnb58

import com.lordreset.fnb58.ui.components.curvedScore
import com.lordreset.fnb58.ui.components.daysRemaining
import com.lordreset.fnb58.ui.components.diffStats
import com.lordreset.fnb58.ui.components.displayUrl
import com.lordreset.fnb58.ui.components.headroomPercent
import org.junit.Assert.assertEquals
import org.junit.Test

class NetComponentsTest {
    @Test
    fun curveAndDays() {
        assertEquals(95, curvedScore(90, 5))
        assertEquals(100, curvedScore(98, 10))
        assertEquals(0, curvedScore(5, -10))
        assertEquals(10L, daysRemaining(100L, 110L))
        assertEquals(-3L, daysRemaining(110L, 107L))
    }

    @Test
    fun diffStatsAndUrl() {
        val ds = diffStats(listOf("a", "b", "c"), listOf("b", "c", "d"))
        assertEquals(1, ds.added)
        assertEquals(1, ds.removed)
        assertEquals(2, ds.unchanged)
        assertEquals("example.com/path", displayUrl("https://example.com/path/"))
        assertEquals("example.com", displayUrl("http://example.com/"))
    }

    @Test
    fun headroom() {
        assertEquals(25, headroomPercent(75, 100))
        assertEquals(0, headroomPercent(100, 100))
        assertEquals(0, headroomPercent(10, 0))
        assertEquals(100, headroomPercent(-5, 100))
    }
}
