package com.lordreset.fnb58

import com.lordreset.fnb58.ui.components.ageYears
import com.lordreset.fnb58.ui.components.formatSpeed
import com.lordreset.fnb58.ui.components.monthlyPaymentCents
import com.lordreset.fnb58.ui.components.slugify
import com.lordreset.fnb58.ui.components.stockStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MoreComponentsTest {
    @Test
    fun loanPayment() {
        assertEquals(100000, monthlyPaymentCents(1200000, 0f, 12)) // 0% interest
        val p = monthlyPaymentCents(1000000, 6f, 36)
        assertTrue(p in 30400..30500) // ~30422
        assertEquals(0, monthlyPaymentCents(0, 5f, 12))
    }

    @Test
    fun ageSlugStock() {
        assertEquals(30, ageYears(1996, 2026))
        assertEquals(0, ageYears(2030, 2026))
        assertEquals("hello-world-123", slugify("  Hello, World! 123  "))
        assertEquals("", slugify("!!!"))
        assertEquals("Out of stock", stockStatus(0))
        assertEquals("Low stock", stockStatus(3, 5))
        assertEquals("In stock", stockStatus(10, 5))
    }

    @Test
    fun speedFormat() {
        assertEquals("8.0 Mbps", formatSpeed(1_000_000)) // 1MB/s = 8Mbps
        assertEquals("8.0 Kbps", formatSpeed(1000))
        assertTrue(formatSpeed(0).contains("0"))
    }
}
