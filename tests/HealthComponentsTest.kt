package com.lordreset.fnb58

import com.lordreset.fnb58.ui.components.calcBmi
import com.lordreset.fnb58.ui.components.formatEta
import com.lordreset.fnb58.ui.components.heatBucket
import com.lordreset.fnb58.ui.components.pollPercents
import org.junit.Assert.assertEquals
import org.junit.Test

class HealthComponentsTest {
    @Test
    fun bmiCalculatesAndLabels() {
        val n = calcBmi(70f, 175f)
        assertEquals(22.9f, n.bmi, 0.1f)
        assertEquals("Normal", n.label)
        assertEquals("Underweight", calcBmi(50f, 175f).label)
        assertEquals("Overweight", calcBmi(85f, 175f).label)
        assertEquals("Obese", calcBmi(110f, 175f).label)
        assertEquals("Invalid", calcBmi(0f, 175f).label)
        assertEquals("Invalid", calcBmi(70f, 0f).label)
    }

    @Test
    fun etaFormats() {
        assertEquals("Arriving now", formatEta(0))
        assertEquals("5h", formatEta(5))
        assertEquals("2d", formatEta(48))
        assertEquals("2d 3h", formatEta(51))
        assertEquals("Arriving now", formatEta(-2))
    }

    @Test
    fun pollPercentsAndHeatBuckets() {
        assertEquals(listOf(50, 30, 20), pollPercents(listOf(50, 30, 20)))
        assertEquals(listOf(0, 0, 0), pollPercents(listOf(0, 0, 0)))
        assertEquals(listOf(100), pollPercents(listOf(5)))
        assertEquals(0, heatBucket(0, 10))
        assertEquals(0, heatBucket(5, 0))
        assertEquals(4, heatBucket(10, 10))
        assertEquals(1, heatBucket(1, 10))
    }
}
