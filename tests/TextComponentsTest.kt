package com.lordreset.fnb58

import com.lordreset.fnb58.ui.components.WipStatus
import com.lordreset.fnb58.ui.components.gradeLabel
import com.lordreset.fnb58.ui.components.readingMinutes
import com.lordreset.fnb58.ui.components.redactEmail
import com.lordreset.fnb58.ui.components.unitPriceCents
import com.lordreset.fnb58.ui.components.wipStatus
import com.lordreset.fnb58.ui.components.wordCount
import org.junit.Assert.assertEquals
import org.junit.Test

class TextComponentsTest {
    @Test
    fun redactEmailWorks() {
        assertEquals("a***@example.com", redactEmail("adi@example.com"))
        assertEquals("***", redactEmail("not-an-email"))
        assertEquals("***", redactEmail("@x.com"))
        assertEquals("***", redactEmail(""))
    }

    @Test
    fun readingStats() {
        assertEquals(0, wordCount(""))
        assertEquals(3, wordCount("one two   three"))
        assertEquals(0, readingMinutes(""))
        assertEquals(1, readingMinutes("short text"))
        assertEquals(2, readingMinutes("word ".repeat(250).trim(), wpm = 200))
    }

    @Test
    fun wipUnitPriceGrade() {
        assertEquals(WipStatus.OK, wipStatus(2, 5))
        assertEquals(WipStatus.AT_LIMIT, wipStatus(5, 5))
        assertEquals(WipStatus.OVER, wipStatus(6, 5))
        assertEquals(WipStatus.OK, wipStatus(6, 0))
        assertEquals(250, unitPriceCents(1000, 4f))
        assertEquals(0, unitPriceCents(1000, 0f))
        assertEquals("A", gradeLabel(95))
        assertEquals("B", gradeLabel(80))
        assertEquals("C", gradeLabel(70))
        assertEquals("D", gradeLabel(60))
        assertEquals("F", gradeLabel(59))
    }
}
