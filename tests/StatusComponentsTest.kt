package com.lordreset.fnb58

import com.lordreset.fnb58.ui.components.MacroSplit
import com.lordreset.fnb58.ui.components.SeatState
import com.lordreset.fnb58.ui.components.laneCounts
import com.lordreset.fnb58.ui.components.levelBars
import com.lordreset.fnb58.ui.components.macroFractions
import com.lordreset.fnb58.ui.components.selectedSeats
import com.lordreset.fnb58.ui.components.toggleSeat
import com.lordreset.fnb58.ui.components.uptimePercent
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class StatusComponentsTest {
    @Test
    fun uptimePercentHandlesEmptyAndMixed() {
        assertEquals(100f, uptimePercent(emptyList()), 0.001f)
        assertEquals(100f, uptimePercent(listOf(true, true)), 0.001f)
        assertEquals(0f, uptimePercent(listOf(false, false)), 0.001f)
        assertEquals(75f, uptimePercent(listOf(true, true, true, false)), 0.001f)
    }

    @Test
    fun macroFractionsNormalize() {
        val f = macroFractions(MacroSplit(50f, 25f, 25f))
        assertEquals(0.5f, f[0], 0.001f)
        assertEquals(0.25f, f[1], 0.001f)
        assertEquals(0.25f, f[2], 0.001f)
        assertEquals(1.0f, f.sum(), 0.001f)
        assertEquals(listOf(0f, 0f, 0f), macroFractions(MacroSplit(0f, 0f, 0f)))
    }

    @Test
    fun seatToggleRespectsTaken() {
        val m = mapOf("A1" to SeatState.FREE, "A2" to SeatState.TAKEN)
        val s1 = toggleSeat(m, "A1")
        assertEquals(SeatState.SELECTED, s1["A1"])
        val s2 = toggleSeat(s1, "A1")
        assertEquals(SeatState.FREE, s2["A1"])
        val s3 = toggleSeat(m, "A2")
        assertEquals(SeatState.TAKEN, s3["A2"])
        assertEquals(listOf("A1"), selectedSeats(s1))
    }

    @Test
    fun laneCountsAndLevelBars() {
        val counts = laneCounts(listOf("a" to "Todo", "b" to "Done", "c" to "Todo"), listOf("Todo", "Doing", "Done"))
        assertEquals(2, counts["Todo"])
        assertEquals(0, counts["Doing"])
        assertEquals(1, counts["Done"])
        assertEquals(0, levelBars(0f, 8))
        assertEquals(8, levelBars(1f, 8))
        assertEquals(4, levelBars(0.5f, 8))
        assertEquals(0, levelBars(Float.NaN, 8))
        assertEquals(0, levelBars(-1f, 8))
        assertTrue(levelBars(2f, 8) == 8)
    }
}
