package com.lordreset.fnb58

import com.lordreset.fnb58.ui.components.capRemainingPercent
import com.lordreset.fnb58.ui.components.fuelCostCents
import com.lordreset.fnb58.ui.components.nameColorIndex
import com.lordreset.fnb58.ui.components.priorityLabel
import com.lordreset.fnb58.ui.components.restPresetLabel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class EverydayComponentsTest {
    @Test
    fun fuelAndCap() {
        assertEquals(1000, fuelCostCents(100f, 10f, 100))
        assertEquals(10000, fuelCostCents(100f, 0f, 100)) // bad eff defaults to 1
        assertEquals(25, capRemainingPercent(750, 1000))
        assertEquals(0, capRemainingPercent(1000, 0))
        assertEquals(0, capRemainingPercent(2000, 1000)) // clamped
    }

    @Test
    fun priorityPresetColor() {
        assertEquals("None", priorityLabel(0))
        assertEquals("Urgent", priorityLabel(9))
        assertEquals("1:00", restPresetLabel(60))
        assertEquals("1:30", restPresetLabel(90))
        val a = nameColorIndex("Adi", 4)
        val b = nameColorIndex("Adi", 4)
        assertEquals(a, b)
        assertTrue(a in 0..3)
    }
}
