package com.lordreset.fnb58

import com.lordreset.fnb58.ui.components.formatExpiry
import com.lordreset.fnb58.ui.components.formatIban
import com.lordreset.fnb58.ui.components.isCouponValid
import com.lordreset.fnb58.ui.components.isExpiryPlausible
import com.lordreset.fnb58.ui.components.isIbanPlausible
import com.lordreset.fnb58.ui.components.normalizeCoupon
import com.lordreset.fnb58.ui.components.passwordStrength
import com.lordreset.fnb58.ui.components.stackFractions
import com.lordreset.fnb58.ui.components.stepValue
import com.lordreset.fnb58.ui.components.toggleChip
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SecurityComponentsTest {
    @Test
    fun passwordStrengthScores() {
        assertEquals(0, passwordStrength("").score)
        assertEquals("Empty", passwordStrength("").label)
        assertTrue(passwordStrength("abc").score <= 1)
        assertTrue(passwordStrength("abcdefgh").score >= 1)
        val strong = passwordStrength("Abcdefgh123!")
        assertTrue(strong.score >= 3)
        assertEquals("Very strong", passwordStrength("Abcdefghijkl1!").label)
    }

    @Test
    fun expiryFormatsAndValidates() {
        assertEquals("", formatExpiry(""))
        assertEquals("1", formatExpiry("1"))
        assertEquals("12", formatExpiry("12"))
        assertEquals("12/34", formatExpiry("1234"))
        assertEquals("12/34", formatExpiry("12/34"))
        assertEquals("12/34", formatExpiry("123456"))
        assertTrue(isExpiryPlausible("01/29"))
        assertTrue(isExpiryPlausible("12/30"))
        assertFalse(isExpiryPlausible("00/29"))
        assertFalse(isExpiryPlausible("13/29"))
        assertFalse(isExpiryPlausible("1/29"))
        assertFalse(isExpiryPlausible(""))
    }

    @Test
    fun ibanFormatsAndChecksPlausibility() {
        assertEquals("DE89 3704 0044 0532 0130 00", formatIban("de89370400440532013000"))
        assertEquals("GB82 WEST 1234 5698 7654 32", formatIban("GB82 WEST 1234 5698 7654 32"))
        assertTrue(isIbanPlausible("DE89370400440532013000"))
        assertTrue(isIbanPlausible("GB82WEST12345698765432"))
        assertFalse(isIbanPlausible("D189370400440532013000")) // starts with digit
        assertFalse(isIbanPlausible("DE12")) // too short
        assertFalse(isIbanPlausible(""))
    }

    @Test
    fun couponNormalizesAndValidates() {
        assertEquals("SAVE-20", normalizeCoupon(" save-20 "))
        assertEquals("ABC123", normalizeCoupon("abc123!@#"))
        assertTrue(isCouponValid("SAVE20"))
        assertTrue(isCouponValid("WIN-2026"))
        assertFalse(isCouponValid("A1")) // too short
        assertFalse(isCouponValid("1234")) // no letter
        assertFalse(isCouponValid(""))
    }

    @Test
    fun stepperClamps() {
        assertEquals(1, stepValue(0, 1, 0, 5))
        assertEquals(0, stepValue(0, -1, 0, 5))
        assertEquals(5, stepValue(5, 1, 0, 5))
        assertEquals(3, stepValue(2, 1, 0, 5))
        // reversed bounds handled
        assertEquals(0, stepValue(0, -1, 5, 0))
    }

    @Test
    fun chipToggleAndStackFractions() {
        assertEquals(setOf("A"), toggleChip(emptySet(), "A"))
        assertEquals(emptySet<String>(), toggleChip(setOf("A"), "A"))
        assertEquals(setOf("A", "B"), toggleChip(setOf("A"), "B"))

        val f = stackFractions(listOf(2f, 1f, 1f))
        assertEquals(0.5f, f[0], 0.001f)
        assertEquals(0.25f, f[1], 0.001f)
        assertEquals(1.0f, f.sum(), 0.001f)
        assertEquals(listOf(0f, 0f), stackFractions(listOf(0f, -1f)))
        assertEquals(emptyList<Float>(), stackFractions(emptyList()))
    }
}
