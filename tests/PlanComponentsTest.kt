package com.lordreset.fnb58

import com.lordreset.fnb58.ui.components.Severity
import com.lordreset.fnb58.ui.components.durationLabel
import com.lordreset.fnb58.ui.components.milestonePercent
import com.lordreset.fnb58.ui.components.severityFromCode
import com.lordreset.fnb58.ui.components.slicePercent
import org.junit.Assert.assertEquals
import org.junit.Test

class PlanComponentsTest {
    @Test
    fun milestonePercentClamps() {
        assertEquals(0, milestonePercent(0, 0))
        assertEquals(0, milestonePercent(0, 5))
        assertEquals(60, milestonePercent(3, 5))
        assertEquals(100, milestonePercent(5, 5))
        assertEquals(100, milestonePercent(9, 5))
    }

    @Test
    fun severityMapping() {
        assertEquals(Severity.INFO, severityFromCode(200))
        assertEquals(Severity.WARN, severityFromCode(404))
        assertEquals(Severity.CRITICAL, severityFromCode(500))
        assertEquals(Severity.CRITICAL, severityFromCode(503))
    }

    @Test
    fun sliceAndDuration() {
        assertEquals(25, slicePercent(25, 100))
        assertEquals(0, slicePercent(10, 0))
        assertEquals(0, slicePercent(-1, 100))
        assertEquals("45m", durationLabel(45))
        assertEquals("2h", durationLabel(120))
        assertEquals("1h 5m", durationLabel(65))
        assertEquals("0m", durationLabel(-5))
    }
}
