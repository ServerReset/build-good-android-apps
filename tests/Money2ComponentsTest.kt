package com.lordreset.fnb58

import com.lordreset.fnb58.ui.components.hourOverlap
import com.lordreset.fnb58.ui.components.ltvPercent
import com.lordreset.fnb58.ui.components.majorityIndex
import com.lordreset.fnb58.ui.components.readabilityLabel
import com.lordreset.fnb58.ui.components.volumeLiters
import org.junit.Assert.assertEquals
import org.junit.Test

class Money2ComponentsTest {
    @Test
    fun ltvAndMajority() {
        assertEquals(80, ltvPercent(80000, 100000))
        assertEquals(0, ltvPercent(100, 0))
        assertEquals(200, ltvPercent(300, 100)) // clamped
        assertEquals(1, majorityIndex(listOf(10, 50, 20)))
        assertEquals(-1, majorityIndex(listOf(10, 10)))
        assertEquals(-1, majorityIndex(emptyList()))
    }

    @Test
    fun overlapVolumeReadability() {
        assertEquals(2, hourOverlap(9, 3, 10, 4)) // 9-12 overlaps 10-14 => 2 hours
        assertEquals(0, hourOverlap(9, 1, 10, 1))
        assertEquals(1, hourOverlap(9, 2, 10, 2))
        assertEquals(24f, volumeLiters(20f, 30f, 40f), 0.001f)
        assertEquals("Easy", readabilityLabel(100, 10, 120))
        assertEquals("Hard", readabilityLabel(100, 2, 200))
    }
}
