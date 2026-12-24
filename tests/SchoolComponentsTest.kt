package com.lordreset.fnb58

import com.lordreset.fnb58.ui.components.categorySums
import com.lordreset.fnb58.ui.components.gpa
import com.lordreset.fnb58.ui.components.shiftHex
import com.lordreset.fnb58.ui.components.simpleInterestCents
import com.lordreset.fnb58.ui.components.usernameIssues
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SchoolComponentsTest {
    @Test
    fun gpaAndInterest() {
        assertEquals(3.5f, gpa(listOf(4f, 3f), listOf(3, 3)), 0.001f)
        assertEquals(0f, gpa(listOf(4f), listOf(0)), 0.001f)
        assertEquals(12000, simpleInterestCents(10000, 10f, 2))
        assertEquals(10000, simpleInterestCents(10000, 0f, 5))
    }

    @Test
    fun usernameColorCategory() {
        assertTrue(usernameIssues("Adi_1").isEmpty())
        assertTrue(usernameIssues("1bad").any { it.contains("start") })
        assertTrue(usernameIssues("ab").any { it.contains("short") })
        assertTrue(usernameIssues("bad name").any { it.contains("Only") })
        val sums = categorySums(listOf("A" to 2, "B" to 3, "A" to 1))
        assertEquals(3, sums["A"])
        assertEquals(3, sums["B"])
        assertEquals("#FFFFFF", shiftHex("#000000", 1f))
        assertEquals("#000000", shiftHex("#FFFFFF", -1f))
    }
}
