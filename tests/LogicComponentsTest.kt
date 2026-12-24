package com.lordreset.fnb58

import com.lordreset.fnb58.ui.components.avatarOverflow
import com.lordreset.fnb58.ui.components.collapseBreadcrumbs
import com.lordreset.fnb58.ui.components.countdownState
import com.lordreset.fnb58.ui.components.formatCardNumber
import com.lordreset.fnb58.ui.components.formatCountdown
import com.lordreset.fnb58.ui.components.luhnValid
import com.lordreset.fnb58.ui.components.maskCardNumber
import com.lordreset.fnb58.ui.components.normalizeBars
import com.lordreset.fnb58.ui.components.paginationWindow
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LogicComponentsTest {
    @Test
    fun luhnValidatesKnownNumbers() {
        assertTrue(luhnValid("79927398713"))
        assertTrue(luhnValid("4111111111111111"))
        assertTrue(luhnValid("5555555555554444"))
        assertFalse(luhnValid("79927398710"))
        assertFalse(luhnValid("4111111111111112"))
        assertFalse(luhnValid("")) 
        assertFalse(luhnValid("1")) // too short
        assertFalse(luhnValid("4111 1111")) // spaces not allowed (digits-only contract)
        assertFalse(luhnValid("abcdabcdabcdabcd"))
    }

    @Test
    fun cardFormattingAndMasking() {
        assertEquals("4111 1111 1111 1111", formatCardNumber("4111111111111111"))
        assertEquals("4111 1111", formatCardNumber("4111-1111"))
        assertEquals("", formatCardNumber(""))
        assertEquals("1234 5678 9", formatCardNumber("123456789"))
        // masking
        assertEquals("•••• •••• •••• 1111", maskCardNumber("4111111111111111"))
        assertEquals("1234", maskCardNumber("1234"))
        assertEquals("12", maskCardNumber("12"))
        assertEquals("", maskCardNumber(""))
    }

    @Test
    fun paginationWindowBuildsEllipses() {
        // small total fits fully
        assertEquals(listOf(1, 2, 3, 4, 5), paginationWindow(1, 5))
        // middle window with ellipses on both sides
        assertEquals(listOf(1, -1, 3, 4, 5, 6, 7, -1, 10), paginationWindow(5, 10))
        // window=0 collapses to ends
        assertEquals(listOf(1, -1, 10), paginationWindow(10, 10, window = 0))
        // single page
        assertEquals(listOf(1), paginationWindow(1, 1))
        // empty
        assertEquals(emptyList<Int>(), paginationWindow(1, 0))
        // clamp current past end
        assertEquals(listOf(1, 2, 3), paginationWindow(99, 3))
        // near start
        assertEquals(listOf(1, 2, 3, 4, 5, -1, 10), paginationWindow(1, 10))
        // near end
        assertEquals(listOf(1, -1, 6, 7, 8, 9, 10), paginationWindow(10, 10))
    }

    @Test
    fun avatarOverflowHandlesBounds() {
        assertEquals(0 to 0, avatarOverflow(0, 4))
        assertEquals(3 to 0, avatarOverflow(3, 4))
        assertEquals(4 to 0, avatarOverflow(4, 4))
        assertEquals(3 to 2, avatarOverflow(5, 4)) // show 3 + "+2"
        assertEquals(0 to 5, avatarOverflow(5, 0))
        assertEquals(1 to 4, avatarOverflow(5, 2))
        assertEquals(0 to 0, avatarOverflow(-1, 4))
    }

    @Test
    fun breadcrumbCollapseKeepsEnds() {
        assertEquals(listOf("Home", "Products", "Phones"), collapseBreadcrumbs(listOf("Home", "Products", "Phones"), 3))
        assertEquals(listOf("Home", "…", "Pixel"), collapseBreadcrumbs(listOf("Home", "Products", "Android", "Pixel"), 3))
        assertEquals(listOf("Home", "…", "Android", "Pixel"), collapseBreadcrumbs(listOf("Home", "Products", "Phones", "Android", "Pixel"), 4))
        assertEquals(listOf("A", "B"), collapseBreadcrumbs(listOf("A", "B"), 1)) // maxVisible < 2 returns original
        assertEquals(emptyList<String>(), collapseBreadcrumbs(emptyList(), 3))
    }

    @Test
    fun countdownBreaksDownAndFormats() {
        val a = countdownState(90_000)
        assertEquals(0, a.hours); assertEquals(1, a.minutes); assertEquals(30, a.seconds); assertFalse(a.finished)
        assertEquals("01:30", formatCountdown(90_000))
        assertEquals("1:02:03", formatCountdown(3_723_000))
        val done = countdownState(0)
        assertTrue(done.finished)
        assertEquals("00:00", formatCountdown(0))
        val neg = countdownState(-5000)
        assertTrue(neg.finished)
        assertEquals(0, neg.seconds)
    }

    @Test
    fun normalizeBarsHandlesEdgeCases() {
        assertEquals(emptyList<Float>(), normalizeBars(emptyList()))
        assertEquals(listOf(0f, 0f), normalizeBars(listOf(0f, 0f)))
        val n = normalizeBars(listOf(10f, 20f, 0f, 40f))
        assertEquals(0.25f, n[0], 0.001f)
        assertEquals(0.5f, n[1], 0.001f)
        assertEquals(0f, n[2], 0.001f)
        assertEquals(1f, n[3], 0.001f)
        val neg = normalizeBars(listOf(-5f, Float.NaN, 5f))
        assertEquals(0f, neg[0], 0.001f)
        assertEquals(0f, neg[1], 0.001f)
        assertEquals(1f, neg[2], 0.001f)
    }
}
