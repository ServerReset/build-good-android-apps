package com.lordreset.fnb58

import androidx.compose.ui.graphics.Color
import com.lordreset.fnb58.ui.components.addTag
import com.lordreset.fnb58.ui.components.colorToHex
import com.lordreset.fnb58.ui.components.formatBitrate
import com.lordreset.fnb58.ui.components.formatBytes
import com.lordreset.fnb58.ui.components.formatLapDelta
import com.lordreset.fnb58.ui.components.formatStopwatch
import com.lordreset.fnb58.ui.components.normalizeSegments
import com.lordreset.fnb58.ui.components.normalizeTags
import com.lordreset.fnb58.ui.components.parseHexColor
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class FormatComponentsTest {
    @Test
    fun stopwatchFormatsMinutesSecondsCentis() {
        assertEquals("00:00.00", formatStopwatch(0))
        assertEquals("00:01.23", formatStopwatch(1230))
        assertEquals("01:02.03", formatStopwatch(62_030))
        assertEquals("59:59.99", formatStopwatch(59 * 60_000 + 59_990))
    }

    @Test
    fun stopwatchFormatsHoursAndNegatives() {
        assertEquals("1:00:00.00", formatStopwatch(3_600_000))
        assertEquals("-00:05.00", formatStopwatch(-5_000))
    }

    @Test
    fun lapDeltaHasSign() {
        assertEquals("+01:02.03", formatLapDelta(62_030))
        assertEquals("-00:05.50", formatLapDelta(-5_500))
        assertEquals("+00:00.00", formatLapDelta(0))
    }

    @Test
    fun bytesFormatScales() {
        assertEquals("0 B", formatBytes(0))
        assertEquals("512 B", formatBytes(512))
        assertEquals("1.0 KB", formatBytes(1024))
        assertEquals("1.5 KB", formatBytes(1536))
        assertEquals("1.0 MB", formatBytes(1024 * 1024))
        assertEquals("1.00 GB", formatBytes(1024L * 1024 * 1024))
        assertEquals("-1.0 KB", formatBytes(-1024))
    }

    @Test
    fun bitrateFormatScales() {
        assertEquals("999 bps", formatBitrate(999))
        assertEquals("1.0 Kbps", formatBitrate(1000))
        assertEquals("2.5 Mbps", formatBitrate(2_500_000))
        assertEquals("1.00 Gbps", formatBitrate(1_000_000_000))
        assertEquals("-1.0 Kbps", formatBitrate(-1000))
    }

    @Test
    fun colorHexRoundTrips() {
        assertEquals("#FF0000", colorToHex(Color.Red))
        assertEquals("#00FF00", colorToHex(Color.Green))
        assertEquals("#0000FF", colorToHex(Color.Blue))
        assertEquals("#FFFFFF", colorToHex(Color.White))
        assertEquals("#000000", colorToHex(Color.Black))
        val c = parseHexColor("#1A2B3C")
        assertEquals("#1A2B3C", colorToHex(c!!))
        // without hash
        assertEquals(Color.White, parseHexColor("FFFFFF"))
    }

    @Test
    fun parseHexRejectsBadInput() {
        assertNull(parseHexColor(""))
        assertNull(parseHexColor("#FFF"))
        assertNull(parseHexColor("#GGGGGG"))
        assertNull(parseHexColor("1234567"))
        assertNull(parseHexColor("#12 345"))
    }

    @Test
    fun normalizeSegmentsSumsToOneAndHandlesEdgeCases() {
        val n = normalizeSegments(listOf(2f, 1f, 1f))
        assertEquals(0.5f, n[0], 0.001f)
        assertEquals(0.25f, n[1], 0.001f)
        assertEquals(0.25f, n[2], 0.001f)
        assertEquals(1.0f, n.sum(), 0.001f)
        // zeros / negatives / NaN
        val bad = normalizeSegments(listOf(0f, -1f, Float.NaN))
        assertEquals(listOf(0f, 0f, 0f), bad)
        // empty
        assertTrue(normalizeSegments(emptyList()).isEmpty())
        // single
        assertEquals(listOf(1f), normalizeSegments(listOf(5f)))
    }

    @Test
    fun tagNormalizationDedupesAndCleans() {
        assertEquals(listOf("USB-C", "PD"), normalizeTags(listOf(" USB-C ", "usb-c", "PD", "  ", "pd")))
        assertEquals(emptyList<String>(), normalizeTags(listOf("", "  ")))
        assertEquals(listOf("A B"), normalizeTags(listOf("A   B")))
    }

    @Test
    fun addTagRejectsEmptyAndDuplicate() {
        assertEquals(listOf("a"), addTag(listOf("a"), ""))
        assertEquals(listOf("a"), addTag(listOf("a"), "  "))
        assertEquals(listOf("a"), addTag(listOf("a"), "A"))
        assertEquals(listOf("a"), addTag(listOf("a"), " a "))
        assertEquals(listOf("a", "b"), addTag(listOf("a"), "b"))
    }
}
