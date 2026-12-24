package com.lordreset.fnb58

import com.lordreset.fnb58.ui.components.availableSlots
import com.lordreset.fnb58.ui.components.calcTip
import com.lordreset.fnb58.ui.components.fileKind
import com.lordreset.fnb58.ui.components.kmToMiles
import com.lordreset.fnb58.ui.components.milesToKm
import com.lordreset.fnb58.ui.components.passFail
import org.junit.Assert.assertEquals
import org.junit.Test

class UtilComponentsTest {
    @Test
    fun tipCalc() {
        val r = calcTip(10000, 20, 2)
        assertEquals(2000, r.tipCents)
        assertEquals(12000, r.totalCents)
        assertEquals(6000, r.perPersonCents)
        val r2 = calcTip(1000, 15, 3)
        assertEquals(1150, r2.totalCents)
        assertEquals(384, r2.perPersonCents) // ceil split
        assertEquals(0, calcTip(-1, 20, 1).tipCents)
    }

    @Test
    fun passFailAndFileKind() {
        assertEquals("Pass", passFail(60))
        assertEquals("Fail", passFail(59))
        assertEquals("Pass", passFail(90, 90))
        assertEquals("Image", fileKind("photo.JPG"))
        assertEquals("Video", fileKind("clip.mp4"))
        assertEquals("PDF", fileKind("doc.pdf"))
        assertEquals("App", fileKind("app.apk"))
        assertEquals("Unknown", fileKind("README"))
        assertEquals("File", fileKind("data.xyz"))
    }

    @Test
    fun availabilityAndDistance() {
        assertEquals(2, availableSlots(listOf(true, false, true, false)))
        assertEquals(0, availableSlots(emptyList()))
        assertEquals(0.621371f, kmToMiles(1f), 0.001f)
        assertEquals(1.60934f, milesToKm(1f), 0.001f)
        assertEquals(10f, milesToKm(kmToMiles(10f)), 0.01f)
    }
}
