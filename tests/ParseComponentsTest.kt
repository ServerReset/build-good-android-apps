package com.lordreset.fnb58

import com.lordreset.fnb58.ui.components.compoundCents
import com.lordreset.fnb58.ui.components.deliveryWindow
import com.lordreset.fnb58.ui.components.extractMentions
import com.lordreset.fnb58.ui.components.fromRoman
import com.lordreset.fnb58.ui.components.tempDeltaLabel
import com.lordreset.fnb58.ui.components.toRoman
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ParseComponentsTest {
    @Test
    fun romanRoundTrip() {
        assertEquals(1994, fromRoman("MCMXCIV"))
        assertEquals(2026, fromRoman("MMXXVI"))
        assertEquals(4, fromRoman("IV"))
        assertNull(fromRoman("IIII"))
        assertNull(fromRoman(""))
        assertNull(fromRoman("ABC"))
        // round trip
        listOf(1, 9, 42, 3999).forEach { assertEquals(it, fromRoman(toRoman(it))) }
    }

    @Test
    fun compoundMentionWindowDelta() {
        val v = compoundCents(100000, 10f, 2, 1)
        assertEquals(121000, v)
        assertEquals(listOf("adi", "Maya_2"), extractMentions("hi @adi and @Maya_2 and @adi"))
        assertEquals(emptyList<String>(), extractMentions("no mentions here"))
        assertEquals("9 AM – 5 PM", deliveryWindow(9, 17))
        assertEquals("12 PM – 12 AM", deliveryWindow(12, 0))
        assertEquals("+2.5°C vs yesterday", tempDeltaLabel(20f, 17.5f))
        assertEquals("-1.0°C vs yesterday", tempDeltaLabel(19f, 20f))
    }
}
