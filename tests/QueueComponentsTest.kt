package com.lordreset.fnb58

import com.lordreset.fnb58.ui.components.DownloadState
import com.lordreset.fnb58.ui.components.downloadProgress
import com.lordreset.fnb58.ui.components.filterLogs
import com.lordreset.fnb58.ui.components.summarizeQueue
import org.junit.Assert.assertEquals
import org.junit.Test

class QueueComponentsTest {
    @Test
    fun downloadProgressClamps() {
        assertEquals(0f, downloadProgress(0, 100), 0.001f)
        assertEquals(0.5f, downloadProgress(50, 100), 0.001f)
        assertEquals(1f, downloadProgress(200, 100), 0.001f)
        assertEquals(0f, downloadProgress(10, 0), 0.001f)
    }

    @Test
    fun queueSummaryCounts() {
        val s = summarizeQueue(listOf(DownloadState.QUEUED, DownloadState.RUNNING, DownloadState.DONE, DownloadState.DONE, DownloadState.FAILED))
        assertEquals(1, s.queued)
        assertEquals(1, s.running)
        assertEquals(2, s.done)
        assertEquals(1, s.failed)
    }

    @Test
    fun logFilterByLevel() {
        val logs = listOf("DEBUG" to "d", "INFO" to "i", "WARN" to "w", "ERROR" to "e")
        assertEquals(4, filterLogs(logs, "DEBUG").size)
        assertEquals(2, filterLogs(logs, "WARN").size)
        assertEquals(listOf("ERROR" to "e"), filterLogs(logs, "ERROR"))
        assertEquals(4, filterLogs(logs, "UNKNOWN").size) // unknown min defaults to 0
    }
}
