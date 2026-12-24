package com.lordreset.fnb58

import com.lordreset.fnb58.ui.components.AgendaEvent
import com.lordreset.fnb58.ui.components.agendaByHour
import com.lordreset.fnb58.ui.components.cycleEstimate
import com.lordreset.fnb58.ui.components.dedupeRecent
import com.lordreset.fnb58.ui.components.etaLabel
import com.lordreset.fnb58.ui.components.etaSeconds
import com.lordreset.fnb58.ui.components.statusTone
import org.junit.Assert.assertEquals
import org.junit.Test

class TimeComponentsTest {
    @Test
    fun cycleEstimateLabels() {
        assertEquals(100, cycleEstimate(0).remainingPercent)
        assertEquals("Healthy", cycleEstimate(50, 500).label)
        assertEquals("Aging", cycleEstimate(150, 500).label)
        assertEquals("Low", cycleEstimate(400, 500).label)
        assertEquals("End of life", cycleEstimate(600, 500).label)
        assertEquals(100, cycleEstimate(-1, 500).remainingPercent) // negative treated as 0 used
    }

    @Test
    fun etaMath() {
        assertEquals(10L, etaSeconds(1000, 100))
        assertEquals(Long.MAX_VALUE, etaSeconds(1000, 0))
        assertEquals("done", etaLabel(0))
        assertEquals("30s", etaLabel(30))
        assertEquals("2m 5s", etaLabel(125))
        assertEquals("1h 1m", etaLabel(3660))
        assertEquals("unknown", etaLabel(Long.MAX_VALUE))
    }

    @Test
    fun agendaDedupeTone() {
        val grouped = agendaByHour(listOf(AgendaEvent("09:00", "Standup"), AgendaEvent("09:30", "Design"), AgendaEvent("13:00", "Demo")))
        assertEquals(2, grouped["09"]?.size)
        assertEquals(1, grouped["13"]?.size)
        assertEquals(listOf("USB-C", "PD"), dedupeRecent(listOf(" USB-C ", "usb-c", "PD", "pd", ""), maxItems = 10))
        assertEquals(listOf("a", "b"), dedupeRecent(listOf("a", "b", "c"), maxItems = 2))
        assertEquals("positive", statusTone("Paid"))
        assertEquals("warning", statusTone("pending"))
        assertEquals("negative", statusTone("offline"))
        assertEquals("neutral", statusTone("draft"))
    }
}
