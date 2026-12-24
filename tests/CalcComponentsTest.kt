package com.lordreset.fnb58

import com.lordreset.fnb58.ui.components.WeightedItem
import com.lordreset.fnb58.ui.components.maskPromo
import com.lordreset.fnb58.ui.components.missingFeatures
import com.lordreset.fnb58.ui.components.riskScore
import com.lordreset.fnb58.ui.components.splitCents
import com.lordreset.fnb58.ui.components.weightedPercent
import org.junit.Assert.assertEquals
import org.junit.Test

class CalcComponentsTest {
    @Test
    fun riskScoreLabels() {
        assertEquals("Low", riskScore(0).label)
        assertEquals("Low", riskScore(24).label)
        assertEquals("Moderate", riskScore(25).label)
        assertEquals("High", riskScore(60).label)
        assertEquals("Critical", riskScore(90).label)
        assertEquals(100, riskScore(200).score)
        assertEquals(0, riskScore(-5).score)
    }

    @Test
    fun splitCentsDistributesRemainder() {
        assertEquals(listOf(334, 333, 333), splitCents(1000, 3))
        assertEquals(listOf(500, 500), splitCents(1000, 2))
        assertEquals(listOf(0, 0, 0), splitCents(0, 3))
        assertEquals(listOf(100), splitCents(100, 0)) // people coerced to 1
    }

    @Test
    fun maskPromoAndMissingFeatures() {
        assertEquals("••••••AVE", maskPromo("SAVE-SAVE"))
        assertEquals("ABC", maskPromo("ABC"))
        assertEquals("", maskPromo("  "))
        assertEquals(listOf("nfc", "usb"), missingFeatures(setOf("USB", "BLE", "NFC"), setOf("ble", "wifi")))
        assertEquals(emptyList<String>(), missingFeatures(setOf("BLE"), setOf("ble")))
    }

    @Test
    fun weightedPercent() {
        val items = listOf(WeightedItem(2, true), WeightedItem(1, false), WeightedItem(1, true))
        assertEquals(75, weightedPercent(items))
        assertEquals(0, weightedPercent(emptyList()))
        assertEquals(0, weightedPercent(listOf(WeightedItem(0, true))))
        assertEquals(100, weightedPercent(listOf(WeightedItem(3, true))))
    }
}
