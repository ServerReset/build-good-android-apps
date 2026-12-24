package com.lordreset.fnb58

import com.lordreset.fnb58.ui.components.SortDir
import com.lordreset.fnb58.ui.components.nextSort
import com.lordreset.fnb58.ui.components.otpSlots
import com.lordreset.fnb58.ui.components.ratingAverage
import com.lordreset.fnb58.ui.components.ratingPercents
import com.lordreset.fnb58.ui.components.sortRows
import com.lordreset.fnb58.ui.components.stepStates
import com.lordreset.fnb58.ui.components.StepState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DataComponentsTest {
    @Test
    fun sortToggleCyclesNoneAscDescAsc() {
        assertEquals(SortDir.ASC, nextSort(SortDir.NONE, SortDir.ASC))
        assertEquals(SortDir.DESC, nextSort(SortDir.ASC, SortDir.ASC))
        assertEquals(SortDir.ASC, nextSort(SortDir.DESC, SortDir.DESC))
        // tapping a different column resets to ASC
        assertEquals(SortDir.ASC, nextSort(SortDir.DESC, SortDir.ASC))
    }

    @Test
    fun sortRowsOrdersAndPreservesNone() {
        val rows = listOf("b" to "2", "A" to "1", "c" to "3")
        assertEquals(listOf("b" to "2", "A" to "1", "c" to "3"), sortRows(rows, SortDir.NONE) { row: Pair<String, String> -> row.first })
        assertEquals(listOf("A", "b", "c"), sortRows(rows, SortDir.ASC) { row: Pair<String, String> -> row.first }.map { it.first })
        assertEquals(listOf("c", "b", "A"), sortRows(rows, SortDir.DESC) { row: Pair<String, String> -> row.first }.map { it.first })
        // empty
        assertEquals(emptyList<Pair<String, String>>(), sortRows(emptyList<Pair<String, String>>(), SortDir.ASC) { row: Pair<String, String> -> row.first })
    }

    @Test
    fun ratingPercentsSumToAround100AndHandleEmpty() {
        val counts = mapOf(5 to 50, 4 to 30, 3 to 10, 2 to 5, 1 to 5)
        val p = ratingPercents(counts)
        assertEquals(5, p.size)
        assertEquals(5, p[0].first)
        assertEquals(50, p[0].second) // 50/100
        assertEquals(30, p[1].second)
        assertTrue(p.sumOf { it.second } in 99..101) // rounding
        // empty -> all zero
        val empty = ratingPercents(emptyMap())
        assertTrue(empty.all { it.second == 0 })
    }

    @Test
    fun ratingAverageComputesAndHandlesEmpty() {
        assertEquals(0f, ratingAverage(emptyMap()), 0.001f)
        assertEquals(5f, ratingAverage(mapOf(5 to 10)), 0.001f)
        assertEquals(1f, ratingAverage(mapOf(1 to 3)), 0.001f)
        // (5*2 + 1*2) / 4 = 3.0
        assertEquals(3f, ratingAverage(mapOf(5 to 2, 1 to 2)), 0.001f)
    }

    @Test
    fun stepStatesMarkDoneCurrentTodo() {
        assertEquals(listOf(StepState.CURRENT, StepState.TODO, StepState.TODO), stepStates(3, 0))
        assertEquals(listOf(StepState.DONE, StepState.CURRENT, StepState.TODO), stepStates(3, 1))
        assertEquals(listOf(StepState.DONE, StepState.DONE, StepState.CURRENT), stepStates(3, 2))
        // all done when current past end
        assertEquals(listOf(StepState.DONE, StepState.DONE), stepStates(2, 5))
        // empty
        assertEquals(emptyList<StepState>(), stepStates(0, 0))
    }

    @Test
    fun otpSlotsPadFilterAndCap() {
        assertEquals(listOf('1', '2', '3', null, null, null), otpSlots("123", 6))
        assertEquals(listOf(null, null, null, null), otpSlots("", 4))
        assertEquals(listOf('1', '2', '3', '4'), otpSlots("12ab34", 4))
        assertEquals(listOf('9', '8', '7', '6', '5', '4'), otpSlots("987654321", 6))
        // zero length
        assertEquals(emptyList<Char?>(), otpSlots("123", 0))
    }
}
