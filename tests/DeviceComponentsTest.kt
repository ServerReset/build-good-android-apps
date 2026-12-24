package com.lordreset.fnb58

import com.lordreset.fnb58.ui.components.batteryHealth
import com.lordreset.fnb58.ui.components.formatSerial
import com.lordreset.fnb58.ui.components.parseCsvPreview
import com.lordreset.fnb58.ui.components.wifiBars
import org.junit.Assert.assertEquals
import org.junit.Test

class DeviceComponentsTest {
    @Test
    fun batteryHealthLabels() {
        assertEquals(100, batteryHealth(5000, 5000).percent)
        assertEquals("Good", batteryHealth(5000, 5000).label)
        assertEquals("Fair", batteryHealth(5000, 4200).label)
        assertEquals("Degraded", batteryHealth(5000, 3500).label)
        assertEquals("Replace", batteryHealth(5000, 2000).label)
        assertEquals("Unknown", batteryHealth(0, 100).label)
    }

    @Test
    fun wifiBarsThresholds() {
        assertEquals(4, wifiBars(-40))
        assertEquals(4, wifiBars(-55))
        assertEquals(3, wifiBars(-60))
        assertEquals(2, wifiBars(-70))
        assertEquals(1, wifiBars(-80))
        assertEquals(0, wifiBars(-90))
    }

    @Test
    fun serialFormattingAndCsvPreview() {
        assertEquals("ABCD-EF12-3456", formatSerial("abcd ef12-3456"))
        assertEquals("", formatSerial("!!!"))
        assertEquals("AB-CD-EF", formatSerial("ABCDEF", group = 2))
        val rows = parseCsvPreview("a,b,c\n1,2,3\n4,5,6\n", maxRows = 2)
        assertEquals(2, rows.size)
        assertEquals(listOf("a","b","c"), rows[0])
        assertEquals(listOf("1","2","3"), rows[1])
        assertEquals(emptyList<List<String>>(), parseCsvPreview("", maxRows = 5))
    }
}
