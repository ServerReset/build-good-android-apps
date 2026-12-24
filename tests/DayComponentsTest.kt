package com.lordreset.fnb58

import com.lordreset.fnb58.ui.components.betterBulk
import com.lordreset.fnb58.ui.components.costPerDayCents
import com.lordreset.fnb58.ui.components.shelfProgress
import com.lordreset.fnb58.ui.components.totalWeightGrams
import org.junit.Assert.assertEquals
import org.junit.Test

class DayComponentsTest {
    @Test
    fun costPerDay() {
        assertEquals(1000, costPerDayCents(3000, 3))
        assertEquals(333, costPerDayCents(1000, 3))
        assertEquals(1000, costPerDayCents(1000, 0))
    }

    @Test
    fun bulkPick() {
        val p = betterBulk(listOf(299, 199, 249))
        assertEquals(1, p.cheaperIndex)
        assertEquals(100, p.savingsPerUnitCents)
        assertEquals(-1, betterBulk(emptyList()).cheaperIndex)
    }

    @Test
    fun shelfAndWeight() {
        val s = shelfProgress(listOf(100, 50, 0), listOf(100, 200, 300))
        assertEquals(1, s.booksDone)
        assertEquals(3, s.totalBooks)
        assertEquals(25, s.percent)
        assertEquals(0, shelfProgress(emptyList(), emptyList()).percent)
        assertEquals(1500, totalWeightGrams(listOf(500, 700, 300)))
        assertEquals(0, totalWeightGrams(listOf(-1, 0)))
    }
}
