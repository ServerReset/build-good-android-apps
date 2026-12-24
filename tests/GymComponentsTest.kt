package com.lordreset.fnb58

import com.lordreset.fnb58.ui.components.linearEtaDays
import com.lordreset.fnb58.ui.components.passwordEntropyBits
import com.lordreset.fnb58.ui.components.pricePer100gCents
import com.lordreset.fnb58.ui.components.rsvpTally
import com.lordreset.fnb58.ui.components.workoutVolumeKg
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GymComponentsTest {
    @Test
    fun workoutAndEntropy() {
        assertEquals(1500f, workoutVolumeKg(5, 10, 30f), 0.001f)
        assertEquals(0f, workoutVolumeKg(-1, 10, 30f), 0.001f)
        assertEquals(0, passwordEntropyBits(""))
        assertTrue(passwordEntropyBits("Abcdefgh1!") > passwordEntropyBits("abc"))
    }

    @Test
    fun rsvpPriceEta() {
        val t = rsvpTally(listOf("yes", "YES", "no", "maybe", "x"))
        assertEquals(2, t.yes); assertEquals(1, t.no); assertEquals(1, t.maybe)
        assertEquals(200, pricePer100gCents(500, 250))
        assertEquals(0, pricePer100gCents(0, 100))
        assertEquals(5, linearEtaDays(50, 100, 10f))
        assertEquals(Int.MAX_VALUE, linearEtaDays(50, 100, 0f))
        assertEquals(0, linearEtaDays(100, 100, 10f))
    }
}
