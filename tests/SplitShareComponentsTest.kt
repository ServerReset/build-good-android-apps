package com.lordreset.fnb58

import com.lordreset.fnb58.ui.components.movingAverage
import com.lordreset.fnb58.ui.components.pacePer100mSec
import com.lordreset.fnb58.ui.components.quotaWarning
import com.lordreset.fnb58.ui.components.splitByShares
import com.lordreset.fnb58.ui.components.uvLabel
import org.junit.Assert.assertEquals
import org.junit.Test

class SplitShareComponentsTest {
    @Test
    fun splitBySharesWorks() {
        assertEquals(listOf(6000, 2000, 2000), splitByShares(10000, listOf(3, 1, 1)))
        assertEquals(listOf(34, 33, 33), splitByShares(100, listOf(1, 1, 1)))
        assertEquals(listOf(0, 0), splitByShares(100, listOf(0, 0)))
        assertEquals(emptyList<Int>(), splitByShares(100, emptyList()))
    }

    @Test
    fun uvQuotaPaceAvg() {
        assertEquals("Low", uvLabel(2f))
        assertEquals("High", uvLabel(7f))
        assertEquals("Extreme", uvLabel(11f))
        assertEquals("OK", quotaWarning(10, 100))
        assertEquals("Warning", quotaWarning(76, 100))
        assertEquals("Critical", quotaWarning(95, 100))
        assertEquals("Full", quotaWarning(100, 100))
        assertEquals("Unknown", quotaWarning(10, 0))
        assertEquals(120, pacePer100mSec(200f, 240))
        assertEquals(0, pacePer100mSec(0f, 240))
        val ma = movingAverage(listOf(1f, 2f, 3f, 4f), 3)
        assertEquals(listOf(1f, 1.5f, 2f, 3f), ma)
        assertEquals(emptyList<Float>(), movingAverage(emptyList(), 3))
    }
}
