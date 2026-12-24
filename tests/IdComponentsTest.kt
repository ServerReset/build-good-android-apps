package com.lordreset.fnb58

import com.lordreset.fnb58.ui.components.calcSavings
import com.lordreset.fnb58.ui.components.formatPace
import com.lordreset.fnb58.ui.components.httpStatusLabel
import com.lordreset.fnb58.ui.components.paceMinPerKm
import com.lordreset.fnb58.ui.components.shortId
import org.junit.Assert.assertEquals
import org.junit.Test

class IdComponentsTest {
    @Test
    fun shortIdKeepsEnds() {
        assertEquals("abcdef…wxyz", shortId("abcdefghijklmnopqrstuvwxyz", 6, 4))
        assertEquals("short", shortId("short", 6, 4))
        assertEquals("", shortId(""))
    }

    @Test
    fun paceMath() {
        assertEquals(5f, paceMinPerKm(5f, 25), 0.001f)
        assertEquals(0f, paceMinPerKm(0f, 25), 0.001f)
        assertEquals("5:00 /km", formatPace(5f, 25))
        assertEquals("--:-- /km", formatPace(0f, 25))
    }

    @Test
    fun savingsAndHttp() {
        val s = calcSavings(10000, 7500)
        assertEquals(2500, s.saveCents)
        assertEquals(25, s.percentOff)
        assertEquals(0, calcSavings(0, 0).percentOff)
        assertEquals("200 OK", httpStatusLabel(200))
        assertEquals("404 Not Found", httpStatusLabel(404))
        assertEquals("418 Client Error", httpStatusLabel(418))
        assertEquals("302 Redirect", httpStatusLabel(302))
    }
}
