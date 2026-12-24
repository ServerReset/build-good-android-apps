package com.lordreset.fnb58

import com.lordreset.fnb58.ui.components.backoffDelayMs
import com.lordreset.fnb58.ui.components.bumpBadge
import com.lordreset.fnb58.ui.components.connStateLabel
import com.lordreset.fnb58.ui.components.ConnState
import com.lordreset.fnb58.ui.components.shouldRetry
import com.lordreset.fnb58.ui.components.timeSlotLabel
import com.lordreset.fnb58.ui.components.validateLogin
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RetryComponentsTest {
    @Test
    fun backoffGrowsAndCaps() {
        assertEquals(1000L, backoffDelayMs(0))
        assertEquals(2000L, backoffDelayMs(1))
        assertEquals(4000L, backoffDelayMs(2))
        assertEquals(30000L, backoffDelayMs(10, baseMs = 1000L, maxMs = 30000L))
        assertEquals(1000L, backoffDelayMs(-1))
    }

    @Test
    fun retryAndConnLabels() {
        assertTrue(shouldRetry(0, 3))
        assertTrue(shouldRetry(2, 3))
        assertFalse(shouldRetry(3, 3))
        assertFalse(shouldRetry(-1, 3))
        assertEquals("Online", connStateLabel(ConnState.ONLINE))
        assertEquals("Offline", connStateLabel(ConnState.OFFLINE))
        assertEquals("Poor connection", connStateLabel(ConnState.DEGRADED))
    }

    @Test
    fun loginValidation() {
        assertTrue(validateLogin("a@b.com", "password1").ok)
        val bad = validateLogin("nope", "short")
        assertFalse(bad.ok)
        assertEquals(2, bad.errors.size)
    }

    @Test
    fun bumpBadgeAndTimeSlot() {
        assertEquals("no-change", bumpBadge(5, 5))
        assertEquals("patch", bumpBadge(5, 6))
        assertEquals("minor", bumpBadge(5, 10))
        assertEquals("major", bumpBadge(5, 50))
        assertEquals("9:00 AM", timeSlotLabel(9, 0))
        assertEquals("12:00 PM", timeSlotLabel(12, 0))
        assertEquals("3:30 PM", timeSlotLabel(15, 30))
        assertEquals("12:05 AM", timeSlotLabel(0, 5))
    }
}
