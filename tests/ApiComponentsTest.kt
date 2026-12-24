package com.lordreset.fnb58

import com.lordreset.fnb58.ui.components.burnRateCents
import com.lordreset.fnb58.ui.components.comfortLabel
import com.lordreset.fnb58.ui.components.emailDomain
import com.lordreset.fnb58.ui.components.rateLimitRemainingPercent
import com.lordreset.fnb58.ui.components.seatLabel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ApiComponentsTest {
    @Test
    fun rateLimitAndDomain() {
        assertEquals(25, rateLimitRemainingPercent(75, 100))
        assertEquals(0, rateLimitRemainingPercent(100, 0))
        assertEquals(100, rateLimitRemainingPercent(-5, 100))
        assertEquals("example.com", emailDomain("Adi@Example.com"))
        assertNull(emailDomain("bad"))
        assertNull(emailDomain("@x.com"))
        assertNull(emailDomain("a@localhost"))
    }

    @Test
    fun comfortBurnSeat() {
        assertEquals("Freezing", comfortLabel(-5f))
        assertEquals("Cold", comfortLabel(5f))
        assertEquals("Comfortable", comfortLabel(22f))
        assertEquals("Hot", comfortLabel(40f))
        assertEquals(500, burnRateCents(1500, 3))
        assertEquals(1500, burnRateCents(1500, 0))
        assertEquals("A1", seatLabel(0, 1))
        assertEquals("C7", seatLabel(2, 7))
        assertEquals("Z1", seatLabel(99, 1))
    }
}
