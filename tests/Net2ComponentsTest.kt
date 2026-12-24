package com.lordreset.fnb58

import com.lordreset.fnb58.ui.components.chunkCount
import com.lordreset.fnb58.ui.components.initialsFromEmail
import com.lordreset.fnb58.ui.components.latencyLabel
import com.lordreset.fnb58.ui.components.milestonesRemaining
import com.lordreset.fnb58.ui.components.selfConsumptionPercent
import org.junit.Assert.assertEquals
import org.junit.Test

class Net2ComponentsTest {
    @Test
    fun latencyAndChunks() {
        assertEquals("Great", latencyLabel(20))
        assertEquals("Good", latencyLabel(80))
        assertEquals("Poor", latencyLabel(500))
        assertEquals("Unknown", latencyLabel(-1))
        assertEquals(3, chunkCount(1025, 512))
        assertEquals(0, chunkCount(0, 512))
        assertEquals(1, chunkCount(1, 0)) // chunk coerced to 1
    }

    @Test
    fun solarMilestonesInitials() {
        assertEquals(80, selfConsumptionPercent(10f, 8f))
        assertEquals(100, selfConsumptionPercent(5f, 10f))
        assertEquals(0, selfConsumptionPercent(0f, 10f))
        assertEquals(2, milestonesRemaining(3, 5))
        assertEquals(0, milestonesRemaining(10, 5))
        assertEquals("AP", initialsFromEmail("adi.perets@example.com"))
        assertEquals("A", initialsFromEmail("admin@example.com"))
        assertEquals("?", initialsFromEmail("@x.com"))
    }
}
