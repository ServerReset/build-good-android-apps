package com.lordreset.fnb58

import com.lordreset.fnb58.ui.components.AddressInput
import com.lordreset.fnb58.ui.components.ReceiptLine
import com.lordreset.fnb58.ui.components.clampRating
import com.lordreset.fnb58.ui.components.formatCents
import com.lordreset.fnb58.ui.components.quotaFraction
import com.lordreset.fnb58.ui.components.quotaLabel
import com.lordreset.fnb58.ui.components.receiptSubtotal
import com.lordreset.fnb58.ui.components.timeAgo
import com.lordreset.fnb58.ui.components.validateAddress
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CommerceComponentsTest {
    @Test
    fun timeAgoFormatsBuckets() {
        assertEquals("just now", timeAgo(0))
        assertEquals("just now", timeAgo(10))
        assertEquals("1m ago", timeAgo(60))
        assertEquals("5m ago", timeAgo(300))
        assertEquals("1h ago", timeAgo(3600))
        assertEquals("3h ago", timeAgo(3 * 3600))
        assertEquals("1d ago", timeAgo(86400))
        assertEquals("3d ago", timeAgo(3 * 86400))
        assertEquals("5m ago", timeAgo(-300)) // abs
    }

    @Test
    fun receiptMathAndFormatting() {
        val lines = listOf(
            ReceiptLine("Subtotal", 1299),
            ReceiptLine("Tax", 104),
            ReceiptLine("Shipping", 0),
            ReceiptLine("Total", 1403, isTotal = true),
        )
        assertEquals(1403, receiptSubtotal(lines))
        assertEquals("$12.99", formatCents(1299))
        assertEquals("$0.00", formatCents(0))
        assertEquals("-$1.50", formatCents(-150))
    }

    @Test
    fun quotaFractionClampsAndLabel() {
        assertEquals(0f, quotaFraction(0, 100), 0.001f)
        assertEquals(0.5f, quotaFraction(50, 100), 0.001f)
        assertEquals(1f, quotaFraction(200, 100), 0.001f)
        assertEquals(0f, quotaFraction(10, 0), 0.001f)
        assertEquals(0f, quotaFraction(-1, 100), 0.001f)
        val label = quotaLabel(1536L * 1024 * 1024, 10L * 1024 * 1024 * 1024)
        assertTrue(label.contains("of"))
        assertTrue(label.contains("used"))
    }

    @Test
    fun ratingClamps() {
        assertEquals(0, clampRating(-1))
        assertEquals(0, clampRating(0))
        assertEquals(3, clampRating(3))
        assertEquals(5, clampRating(9))
        assertEquals(0, clampRating(2, maxStars = 0))
    }

    @Test
    fun addressValidation() {
        val good = AddressInput("123 Main St", "Sunnyvale", "CA", "94086")
        assertTrue(validateAddress(good).isEmpty())
        assertTrue(validateAddress(good.copy(zip = "94086-1234")).isEmpty())
        val bad = AddressInput("", "S", "C", "12")
        val errs = validateAddress(bad)
        assertTrue(errs.any { it.contains("Address") })
        assertTrue(errs.any { it.contains("City") })
        assertTrue(errs.any { it.contains("State") })
        assertTrue(errs.any { it.contains("ZIP") })
    }
}
