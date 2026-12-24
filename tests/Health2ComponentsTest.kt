package com.lordreset.fnb58

import com.lordreset.fnb58.ui.components.averageInt
import com.lordreset.fnb58.ui.components.guessMime
import com.lordreset.fnb58.ui.components.hrZone
import com.lordreset.fnb58.ui.components.roiPercent
import com.lordreset.fnb58.ui.components.wpm
import org.junit.Assert.assertEquals
import org.junit.Test

class Health2ComponentsTest {
    @Test
    fun hrZones() {
        assertEquals(1, hrZone(90, 200))
        assertEquals(2, hrZone(125, 200))
        assertEquals(3, hrZone(145, 200))
        assertEquals(4, hrZone(170, 200))
        assertEquals(5, hrZone(190, 200))
    }

    @Test
    fun roiWpmAverage() {
        assertEquals(50, roiPercent(150, 100))
        assertEquals(-25, roiPercent(75, 100))
        assertEquals(0, roiPercent(100, 0))
        assertEquals(200, wpm(600, 3f))
        assertEquals(0, wpm(600, 0f))
        assertEquals(3, averageInt(listOf(2, 3, 4)))
        assertEquals(0, averageInt(emptyList()))
    }

    @Test
    fun mimeGuess() {
        assertEquals("image/png", guessMime("pic.PNG"))
        assertEquals("application/pdf", guessMime("doc.pdf"))
        assertEquals("application/octet-stream", guessMime("blob.bin"))
        assertEquals("text/csv", guessMime("data.csv"))
    }
}
