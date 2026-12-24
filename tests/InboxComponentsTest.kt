package com.lordreset.fnb58

import com.lordreset.fnb58.ui.components.dedupeName
import com.lordreset.fnb58.ui.components.normalizeSubject
import com.lordreset.fnb58.ui.components.parkingCostCents
import com.lordreset.fnb58.ui.components.paymentSplit
import com.lordreset.fnb58.ui.components.stepGoalPercent
import org.junit.Assert.assertEquals
import org.junit.Test

class InboxComponentsTest {
    @Test
    fun subjectAndSteps() {
        assertEquals("Hello", normalizeSubject("Re: Fwd: RE: Hello"))
        assertEquals("Hello", normalizeSubject("  Hello  "))
        assertEquals("", normalizeSubject("Re:"))
        assertEquals(75, stepGoalPercent(7500, 10000))
        assertEquals(0, stepGoalPercent(100, 0))
        assertEquals(150, stepGoalPercent(15000, 10000)) // allows over 100
    }

    @Test
    fun parkingPaymentDedupe() {
        assertEquals(0, parkingCostCents(0, 500))
        assertEquals(500, parkingCostCents(1, 500))
        assertEquals(1000, parkingCostCents(61, 500))
        val s = paymentSplit(100000, 0.5f, 2000)
        assertEquals(500, s.interestCents)
        assertEquals(1500, s.principalCents)
        assertEquals("photo (2).jpg", dedupeName("photo.jpg", setOf("photo.jpg")))
        assertEquals("photo (3).jpg", dedupeName("photo.jpg", setOf("photo.jpg", "photo (2).jpg")))
        assertEquals("notes.txt", dedupeName("notes.txt", setOf("other.txt")))
    }
}
