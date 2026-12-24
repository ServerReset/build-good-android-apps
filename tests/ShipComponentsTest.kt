package com.lordreset.fnb58

import com.lordreset.fnb58.ui.components.applyDiscounts
import com.lordreset.fnb58.ui.components.billableWeightKg
import com.lordreset.fnb58.ui.components.readingProgress
import com.lordreset.fnb58.ui.components.safeFilename
import com.lordreset.fnb58.ui.components.utcOffsetLabel
import com.lordreset.fnb58.ui.components.volumetricWeightKg
import org.junit.Assert.assertEquals
import org.junit.Test

class ShipComponentsTest {
    @Test
    fun volumetricAndBillable() {
        assertEquals(2.0f, volumetricWeightKg(20f, 20f, 25f, 5000), 0.001f)
        assertEquals(3f, billableWeightKg(1f, 3f), 0.001f)
        assertEquals(2f, billableWeightKg(2f, 1f), 0.001f)
        assertEquals(0f, volumetricWeightKg(-1f, 20f, 20f), 0.001f)
    }

    @Test
    fun discountsAndReading() {
        assertEquals(8000, applyDiscounts(10000, listOf(20)))
        assertEquals(7200, applyDiscounts(10000, listOf(20, 10)))
        assertEquals(10000, applyDiscounts(10000, emptyList()))
        val p = readingProgress(30, 200)
        assertEquals(15, p.percent)
        assertEquals(170, p.remainingPages)
        assertEquals(0, readingProgress(-1, 200).percent)
    }

    @Test
    fun filenameAndOffset() {
        assertEquals("my_file.pdf", safeFilename("my file?.pdf"))
        assertEquals("file", safeFilename("..."))
        assertEquals("UTC+05:30", utcOffsetLabel(330))
        assertEquals("UTC-08:00", utcOffsetLabel(-480))
        assertEquals("UTC+00:00", utcOffsetLabel(0))
    }
}
