package com.lordreset.fnb58

import com.lordreset.fnb58.ui.components.chargeMinutesRemaining
import com.lordreset.fnb58.ui.components.makeTags
import com.lordreset.fnb58.ui.components.oneRepMaxKg
import com.lordreset.fnb58.ui.components.waitlistCount
import com.lordreset.fnb58.ui.components.yearlySavingsCents
import org.junit.Assert.assertEquals
import org.junit.Test

class FitComponentsTest {
    @Test
    fun oneRmAndSavings() {
        assertEquals(100f, oneRepMaxKg(100f, 1), 0.001f)
        assertEquals(110f, oneRepMaxKg(100f, 3), 0.1f)
        assertEquals(2400, yearlySavingsCents(1200, 12000))
        assertEquals(0, yearlySavingsCents(500, 12000))
    }

    @Test
    fun tagsChargeWaitlist() {
        assertEquals(listOf("#build", "#more", "#components"), makeTags("Build more components now", 3))
        assertEquals(emptyList<String>(), makeTags("a to b", 3))
        assertEquals(60, chargeMinutesRemaining(50, 80, 30f))
        assertEquals(Int.MAX_VALUE, chargeMinutesRemaining(50, 80, 0f))
        assertEquals(0, chargeMinutesRemaining(80, 50, 30f))
        assertEquals(5, waitlistCount(25, 20))
        assertEquals(0, waitlistCount(10, 20))
    }
}
