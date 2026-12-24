package com.lordreset.fnb58

import com.lordreset.fnb58.ui.components.batteryMinutesRemaining
import com.lordreset.fnb58.ui.components.isbn10CheckDigit
import com.lordreset.fnb58.ui.components.occupancyPercent
import com.lordreset.fnb58.ui.components.parsePercentOff
import com.lordreset.fnb58.ui.components.trackingStep
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class TrackComponentsTest {
    @Test
    fun occupancyAndBattery() {
        assertEquals(50, occupancyPercent(5, 10))
        assertEquals(0, occupancyPercent(5, 0))
        assertEquals(100, occupancyPercent(20, 10))
        assertEquals(300, batteryMinutesRemaining(50, 10f)) // 5 hours
        assertEquals(Int.MAX_VALUE, batteryMinutesRemaining(50, 0f))
    }

    @Test
    fun isbnCouponTracking() {
        assertEquals('2', isbn10CheckDigit("030640615")) // 0306406152
        assertEquals('X', isbn10CheckDigit("155404295")) // check digit X
        assertNull(isbn10CheckDigit("123"))
        assertNull(isbn10CheckDigit("abcdefghij"))
        assertEquals(20, parsePercentOff("SAVE20"))
        assertEquals(15, parsePercentOff("15%OFF"))
        assertNull(parsePercentOff("FREE"))
        assertEquals(0, trackingStep(-1, 5))
        assertEquals(4, trackingStep(99, 5))
        assertEquals(0, trackingStep(2, 0))
    }
}
