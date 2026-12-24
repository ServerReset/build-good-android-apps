package com.lordreset.fnb58

import com.lordreset.fnb58.ui.components.buildTrackSteps
import com.lordreset.fnb58.ui.components.carouselAdvance
import com.lordreset.fnb58.ui.components.carouselNext
import com.lordreset.fnb58.ui.components.formatMaskedSsn
import com.lordreset.fnb58.ui.components.formatPinBullets
import com.lordreset.fnb58.ui.components.gaugeLevel
import com.lordreset.fnb58.ui.components.maskDigits
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MiscComponentsTest {
    @Test
    fun gaugeLevelClampsAndScales() {
        assertEquals(0, gaugeLevel(0f, 0f, 100f, 10))
        assertEquals(10, gaugeLevel(100f, 0f, 100f, 10))
        assertEquals(5, gaugeLevel(50f, 0f, 100f, 10))
        assertEquals(0, gaugeLevel(-10f, 0f, 100f, 10))
        assertEquals(10, gaugeLevel(999f, 0f, 100f, 10))
        assertEquals(0, gaugeLevel(50f, 100f, 0f, 10)) // invalid range
        assertEquals(1, gaugeLevel(50f, 0f, 100f, 0)) // segments coerced to 1
    }

    @Test
    fun carouselWraps() {
        assertEquals(2, carouselNext(-1, 3)) // wraps negative
        assertEquals(2, carouselNext(2, 3))
        assertEquals(0, carouselNext(3, 3))
        assertEquals(0, carouselNext(5, 0))
        assertEquals(2, carouselAdvance(0, -1, 3))
        assertEquals(0, carouselAdvance(2, 1, 3))
        assertEquals(1, carouselAdvance(0, 4, 3))
    }

    @Test
    fun maskingWorks() {
        assertEquals("••••5678", maskDigits("12345678"))
        assertEquals("12", maskDigits("12", visibleTail = 4))
        assertEquals("", maskDigits(""))
        assertEquals("••••", maskDigits("1234", visibleTail = 0))
        assertEquals("•••-••-6789", formatMaskedSsn("123456789"))
        assertEquals("•••-••-6789", formatMaskedSsn("123-45-6789"))
        assertEquals("", formatMaskedSsn(""))
        assertEquals("••••", formatPinBullets("1234"))
        assertEquals("••", formatPinBullets("12ab", length = 6))
        assertEquals("", formatPinBullets(""))
    }

    @Test
    fun trackingStepsMarkDone() {
        val steps = buildTrackSteps(listOf("Placed", "Packed", "Shipped"), listOf("10:00", "11:00", null), lastDoneIndex = 1)
        assertTrue(steps[0].done)
        assertTrue(steps[1].done)
        assertFalse(steps[2].done)
        assertEquals("11:00", steps[1].time)
        assertEquals(null, steps[2].time)
        val none = buildTrackSteps(listOf("A", "B"), emptyList(), lastDoneIndex = -1)
        assertFalse(none[0].done)
        val all = buildTrackSteps(listOf("A", "B"), emptyList(), lastDoneIndex = 5)
        assertTrue(all.all { it.done })
    }
}
