package com.lordreset.fnb58

import com.lordreset.fnb58.ui.components.basename
import com.lordreset.fnb58.ui.components.conflictCount
import com.lordreset.fnb58.ui.components.neededOnFinal
import com.lordreset.fnb58.ui.components.pathDepth
import com.lordreset.fnb58.ui.components.windChillLabel
import org.junit.Assert.assertEquals
import org.junit.Test

class ExamComponentsTest {
    @Test
    fun finalNeeded() {
        // current 85, final 40%, target 90 => need (90 - 85*0.6)/0.4 = (90-51)/0.4 = 97.5
        assertEquals(97.5f, neededOnFinal(85f, 40f, 90f), 0.1f)
        // already enough
        assertEquals(50f, neededOnFinal(50f, 50f, 50f), 0.1f)
    }

    @Test
    fun windAndPath() {
        assertEquals("Mild", windChillLabel(15f, 10f))
        assertEquals("Chilly", windChillLabel(2f, 20f))
        assertEquals("report.pdf", basename("/home/adi/docs/report.pdf"))
        assertEquals("file.txt", basename("file.txt"))
        assertEquals(3, pathDepth("/home/adi/docs"))
        assertEquals(1, pathDepth("file.txt"))
    }

    @Test
    fun conflicts() {
        assertEquals(0, conflictCount(listOf(9 to 10, 10 to 11)))
        assertEquals(1, conflictCount(listOf(9 to 11, 10 to 12)))
        assertEquals(2, conflictCount(listOf(9 to 12, 10 to 11, 11 to 13)))
        assertEquals(0, conflictCount(emptyList()))
    }
}
