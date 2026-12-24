package com.lordreset.fnb58

import com.lordreset.fnb58.ui.components.Scoreboard
import com.lordreset.fnb58.ui.components.applyScore
import com.lordreset.fnb58.ui.components.decimalSize
import com.lordreset.fnb58.ui.components.groceryTotal
import com.lordreset.fnb58.ui.components.mileageOverageCents
import com.lordreset.fnb58.ui.components.waterPercent
import org.junit.Assert.assertEquals
import org.junit.Test

class LifeComponentsTest {
    @Test
    fun leaseAndGrocery() {
        assertEquals(0, mileageOverageCents(10000, 9000, 25))
        assertEquals(2500, mileageOverageCents(10000, 10100, 25))
        val g = groceryTotal(10000, 8.25f)
        assertEquals(10000, g.subtotalCents)
        assertEquals(825, g.taxCents)
        assertEquals(10825, g.totalCents)
    }

    @Test
    fun waterScoreSize() {
        assertEquals(50, waterPercent(1000, 2000))
        assertEquals(0, waterPercent(1000, 0))
        assertEquals(150, waterPercent(3000, 2000))
        val b = applyScore(Scoreboard(1, 2), 2, -1)
        assertEquals(3, b.home); assertEquals(1, b.away)
        val b2 = applyScore(Scoreboard(0, 0), -5, 1)
        assertEquals(0, b2.home); assertEquals(1, b2.away)
        assertEquals("1.0 MB", decimalSize(1_000_000))
        assertEquals("1.0 KB", decimalSize(1000))
    }
}
