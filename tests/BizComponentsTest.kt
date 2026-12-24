package com.lordreset.fnb58

import com.lordreset.fnb58.ui.components.CommentNode
import com.lordreset.fnb58.ui.components.bandwidthState
import com.lordreset.fnb58.ui.components.calcInvoice
import com.lordreset.fnb58.ui.components.countThread
import com.lordreset.fnb58.ui.components.promoBadge
import com.lordreset.fnb58.ui.components.wizardCanProceed
import com.lordreset.fnb58.ui.components.wizardNext
import com.lordreset.fnb58.ui.components.wizardPrev
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class BizComponentsTest {
    @Test
    fun invoiceCalcHandlesDiscountAndTax() {
        val t = calcInvoice(10000, 8.25f, discountCents = 1000)
        assertEquals(10000, t.subtotalCents)
        assertEquals(1000, t.discountCents)
        assertEquals(743, t.taxCents) // 9000 * 8.25%
        assertEquals(9743, t.totalCents)
        val zero = calcInvoice(-50, -5f, discountCents = 9999)
        assertEquals(0, zero.subtotalCents)
        assertEquals(0, zero.totalCents)
    }

    @Test
    fun bandwidthStateClampsAndFlags() {
        val ok = bandwidthState(50f, 100f)
        assertEquals(0.5f, ok.fraction, 0.001f)
        assertFalse(ok.overLimit)
        val over = bandwidthState(120f, 100f)
        assertEquals(1f, over.fraction, 0.001f)
        assertTrue(over.overLimit)
        val none = bandwidthState(10f, 0f)
        assertEquals("No limit", none.label)
        assertFalse(none.overLimit)
    }

    @Test
    fun promoBadgeComputesPercent() {
        assertEquals("-20%", promoBadge(8000, 10000))
        assertNull(promoBadge(10000, 10000))
        assertNull(promoBadge(12000, 10000))
        assertNull(promoBadge(0, 0))
        assertNull(promoBadge(-1, 1000))
    }

    @Test
    fun wizardNavigation() {
        assertTrue(wizardCanProceed(0, 3, true))
        assertFalse(wizardCanProceed(0, 3, false))
        assertFalse(wizardCanProceed(3, 3, true))
        assertEquals(1, wizardNext(0, 3))
        assertEquals(2, wizardNext(2, 3))
        assertEquals(0, wizardPrev(0))
        assertEquals(1, wizardPrev(2))
    }

    @Test
    fun commentThreadCountsRecursively() {
        val t = CommentNode("1", "A", "root", listOf(
            CommentNode("2", "B", "reply"),
            CommentNode("3", "C", "reply2", listOf(CommentNode("4", "D", "nested"))),
        ))
        assertEquals(4, countThread(t))
        assertEquals(1, countThread(CommentNode("x", "X", "alone")))
    }
}
