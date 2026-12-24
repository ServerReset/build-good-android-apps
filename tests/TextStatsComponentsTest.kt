package com.lordreset.fnb58

import com.lordreset.fnb58.ui.components.carbonKg
import com.lordreset.fnb58.ui.components.doseHours
import com.lordreset.fnb58.ui.components.scaleQuantity
import com.lordreset.fnb58.ui.components.textStats
import com.lordreset.fnb58.ui.components.truncateWords
import org.junit.Assert.assertEquals
import org.junit.Test

class TextStatsComponentsTest {
    @Test
    fun statsAndScale() {
        val s = textStats("hello world\nsecond line")
        assertEquals(23, s.chars)
        assertEquals(4, s.words)
        assertEquals(2, s.lines)
        assertEquals(0, textStats("").lines)
        assertEquals(150f, scaleQuantity(100f, 2, 3), 0.001f)
        assertEquals(0f, scaleQuantity(100f, 2, 0), 0.001f)
    }

    @Test
    fun carbonTruncateDose() {
        assertEquals(0f, carbonKg(10f, "walk"), 0.001f)
        assertEquals(1.92f, carbonKg(10f, "car"), 0.01f)
        assertEquals("Hello…", truncateWords("Hello world this is long", 8))
        assertEquals("Hi", truncateWords("Hi", 8))
        assertEquals("", truncateWords("Hi", 0))
        assertEquals(listOf(8, 16, 0), doseHours(8, 3))
        assertEquals(listOf(9), doseHours(9, 1))
    }
}
