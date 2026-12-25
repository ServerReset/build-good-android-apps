package com.lordreset.fnb58

import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import com.google.zxing.BarcodeFormat
import com.google.zxing.BinaryBitmap
import com.google.zxing.DecodeHintType
import com.google.zxing.RGBLuminanceSource
import com.google.zxing.common.HybridBinarizer
import com.google.zxing.qrcode.QRCodeReader
import com.lordreset.fnb58.ui.components.*
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** The kit's pure maths: every rule a component follows, without a screen. */
class GlassKitTest {
    @Test
    fun tonesGetDenserAsTheyCarryMoreText() {
        for (dark in listOf(true, false)) {
            val a = listOf(GlassTone.CLEAR, GlassTone.REGULAR, GlassTone.THICK).map { glassSpec(it, dark).ceiling }
            assertEquals(a.sortedDescending(), a)
            assertEquals(a.map(::glassBacking).sorted(), a.map(::glassBacking))
            assertEquals(a.map(::glassBlur).sorted(), a.map(::glassBlur))
        }
    }

    /** Text on THICK glass must reach AA even when the page behind it is the worst possible colour. */
    @Test
    fun thickGlassIsReadableOverAnything() {
        val cases = listOf(true to (Color(0xFF1A120D) to Color(0xFFF0DED4)), false to (Color.White to Color(0xFF221A15)))
        for ((dark, pair) in cases) for (behind in listOf(Color.White, Color.Black, Color.Red, Color.Blue)) {
            val bg = veilOver(pair.first.copy(alpha = glassBacking(glassSpec(GlassTone.THICK, dark).ceiling)), behind)
            assertTrue("dark=$dark over $behind: ${contrast(bg, pair.second)}", contrast(bg, pair.second) >= 4.5f)
        }
    }

    @Test
    fun lensStretchesWithSpeedAndStops() {
        assertEquals(1f, lensStretch(0f), 0f)
        assertEquals(lensStretch(8f), lensStretch(-8f), 0f)
        assertEquals(1.28f, lensStretch(9999f), 0.001f)
    }

    @Test
    fun slotsCoverTheWidthBothWays() {
        assertEquals(listOf(0, 1, 2, 2), listOf(0f, 50f, 99f, 500f).map { slotAt(it, 100f, 3) })
        assertEquals(2, slotAt(5f, 100f, 3, rtl = true))
        assertEquals(0, slotAt(5f, 0f, 3))
    }

    @Test
    fun trackValuesSnapAndRoundTrip() {
        assertEquals(2f, trackValue(0.41f, 0f..5f, 4), 0.0001f)
        assertEquals(15f, trackValue(-3f, 15f..28f), 0f)
        assertEquals(0.5f, trackFraction(trackValue(0.5f, 10f..20f), 10f..20f), 0.0001f)
        assertEquals(0f, trackFraction(4f, 4f..4f), 0f)
    }

    @Test
    fun badgeCaps() = assertEquals(listOf("7", "99", "99+"), listOf(7, 99, 100).map { badgeText(it) })

    @Test
    fun barFoldsOnlyAfterRealScrolling() {
        val s = GlassScrollState(48f)
        s.onScroll(-30f); assertFalse(s.minimized)
        s.onScroll(10f); s.onScroll(-30f); assertFalse("a change of direction restarts the count", s.minimized)
        s.onScroll(-30f); assertTrue(s.minimized)
        s.onScroll(20f); assertTrue(s.minimized)
        s.onScroll(40f); assertFalse(s.minimized)
        s.onScroll(-90f); s.restore(); assertFalse(s.minimized)
    }

    @Test
    fun menusStayOnScreen() {
        val win = IntSize(400, 800); val menu = IntSize(200, 300)
        assertEquals(IntOffset(20, 156), menuPosition(IntRect(20, 100, 70, 150), menu, win, 12))
        assertEquals("flips up near the foot", 394, menuPosition(IntRect(20, 700, 70, 750), menu, win, 12).y)
        assertEquals("lines up with an anchor on the right", 180, menuPosition(IntRect(330, 100, 380, 150), menu, win, 12).x)
        for (x in 0..400 step 25) for (y in 0..800 step 25) for (rtl in listOf(true, false)) {
            val p = menuPosition(IntRect(x, y, x + 48, y + 48), menu, win, 12, rtl)
            assertTrue("$x,$y -> $p", p.x >= 12 && p.y >= 12 && p.x + 200 <= 388 && p.y + 300 <= 788)
        }
    }

    @Test
    fun sheetsSettleWhereTheyAreThrown() {
        val d = listOf(SheetDetent.FULL, SheetDetent.HALF)
        assertEquals(SheetDetent.HALF, settleDetent(0.6f, 0f, d))
        assertEquals(SheetDetent.FULL, settleDetent(0.6f, 2f, d))
        assertEquals(SheetDetent.HALF, settleDetent(0.9f, -2f, d))
        assertNull(settleDetent(0.5f, -2f, d))
        assertNull(settleDetent(0.2f, 0f, d))
    }

    @Test
    fun playTimes() = assertEquals(listOf("0:00", "3:34", "1:01:05", "0:00"), listOf(0L, 214_000, 3_665_000, -5).map { playTime(it) })

    @Test
    fun readouts() {
        assertEquals(listOf("N", "NE", "S", "N", "NW", "N"), listOf(0f, 45f, 180f, 359f, -45f, 720f).map { compassPoint(it) })
        assertEquals(20f, shortestTurn(350f, 10f), 0.01f)
        assertEquals(-20f, shortestTurn(10f, 350f), 0.01f)
        assertEquals(20f, shortestTurn(710f, 10f), 0.01f)
        assertEquals(listOf(4, 3, 2, 1), listOf(-50, -65, -80, -95).map { signalLevel(it) })
    }

    @Test
    fun smallThings() {
        assertEquals(listOf("", "K", "ML", "AB"), listOf("  ", "kai", "Maya Lindqvist", "Ada B. Cole").map { avatarInitials(it) })
        assertEquals(34f to 34f, groupCorners(0, 1))
        assertEquals(34f to 8f, groupCorners(0, 3))
        assertEquals(8f to 8f, groupCorners(1, 3))
        assertEquals(listOf("Lisbon", "Lisburn", "Minneapolis"), rankSuggestions("lis", listOf("Minneapolis", "Lisbon", "Paris x", "Lisburn")).filter { it != "Paris x" })
        assertEquals(emptyList<String>(), rankSuggestions("Rome", listOf("Rome")))
        assertEquals(1 to true, swipeVerdict(200f, 300f, 0f) to (swipeVerdict(-20f, 300f, 2000f) == 0))
        assertEquals(-1, swipeVerdict(-10f, 300f, -2000f))
        val who = listOf(false, false, true)
        assertEquals(listOf(true to false, false to true, true to true), who.indices.map { bubbleRun(who, it) })
    }

    @Test
    fun dialAndWheelAngles() {
        assertEquals(0.5f, dialFraction(0f, -1f), 0.001f)
        assertEquals(0f, dialFraction(-1f, 1f), 0.001f)
        assertEquals(1f, dialFraction(1f, 1.0001f), 0.001f)
        assertEquals(0f, dialFraction(-0.1f, 1f), 0f)
        assertEquals(90f to 1f, wheelColor(0f, 50f, 20f))
        assertEquals(0f, wheelColor(3f, 0f, 0f).second, 0f)
    }

    @Test
    fun axesAreRound() {
        assertEquals(listOf(0f, 100f, 200f, 300f), niceTicks(230f))
        assertEquals(listOf(0f, 50f, 100f, 150f, 200f), niceTicks(190f))
        assertEquals(listOf(0f, 1f), niceTicks(0f))
        assertEquals(listOf(35f, 40f, 45f, 50f, 55f), tickRange(39f, 53f))
        assertEquals(listOf(6f, 7f, 8f), tickRange(7f, 7f))
        assertEquals("room for all", 1, labelStep(6, 40f, 300f))
        assertEquals("every other", 2, labelStep(6, 80f, 300f))
        assertEquals(1, labelStep(0, 80f, 300f))
        for (m in listOf(0.3f, 7f, 11.2f, 999f, 12400f)) { val t = niceTicks(m); assertTrue("$m: $t", t.last() >= m * 0.999f && t.size in 3..7) }
        assertEquals(listOf("950", "1,200", "12K", "3.4M", "8.2"), listOf(950f, 1200f, 12000f, 3_400_000f, 8.2f).map { compactNumber(it) })
    }

    @Test
    fun treemapFillsItsAreaExactly() {
        val v = listOf(1400f, 620f, 380f, 240f, 210f, 90f, 0f)
        val r = squarify(v, Rect(0f, 0f, 300f, 200f))
        assertEquals(60000f, r.sumOf { (it.width * it.height).toDouble() }.toFloat(), 5f)
        assertEquals(Rect.Zero, r.last())
        r.dropLast(1).forEachIndexed { i, a ->
            assertEquals(60000f * v[i] / v.sum(), a.width * a.height, 2f)
            assertTrue(a.left >= -0.1f && a.top >= -0.1f && a.right <= 300.1f && a.bottom <= 200.1f)
            r.dropLast(1).drop(i + 1).forEach { b -> assertFalse("$a over $b", a.deflate(0.05f).overlaps(b.deflate(0.05f))) }
        }
    }

    @Test
    fun treesOpenBranchByBranch() {
        val t = listOf(TreeNode("a", "A", children = listOf(TreeNode("b", "B", children = listOf(TreeNode("c", "C"))))), TreeNode("d", "D"))
        assertEquals(listOf("a", "d"), flattenTree(t, setOf("b")).map { it.first.id })
        assertEquals(listOf("a" to 0, "b" to 1, "c" to 2, "d" to 0), flattenTree(t, setOf("a", "b")).map { it.first.id to it.second })
    }

    @Test
    fun lettersAndMasonry() {
        assertEquals(mapOf('#' to 0, 'A' to 1, 'B' to 3), alphabetIndex(listOf("7up", "ada", "Amy", "bea")))
        assertEquals(listOf(0, 1, 1, 0), masonryColumns(listOf(100, 40, 50, 10).let { listOf(100, 40, 70, 10) }, 2))
    }

    @Test
    fun overlappingEventsShareTheWidth() {
        val e = listOf(DayEvent("a", 0, 60), DayEvent("b", 30, 90), DayEvent("c", 60, 120), DayEvent("d", 120, 150))
        assertEquals(listOf(0 to 2, 1 to 2, 0 to 2, 0 to 1), eventLanes(e))
        assertEquals(emptyList<Pair<Int, Int>>(), eventLanes(emptyList()))
    }

    @Test
    fun boardMovesKeepEveryCard() {
        val b = mapOf("x" to listOf(BoardTask("1", "one"), BoardTask("2", "two")), "y" to emptyList())
        val m = moveCard(b, "1", "y")
        assertEquals(listOf("2") to listOf("1"), m.getValue("x").map { it.id } to m.getValue("y").map { it.id })
        assertEquals(b, moveCard(b, "9", "y")); assertEquals(b, moveCard(b, "1", "x")); assertEquals(b, moveCard(b, "1", "nowhere"))
    }

    /** The encoder is judged by an independent decoder, in every version it can produce. */
    @Test
    fun qrCodesDecode() {
        val texts = listOf("A", "https://example.com/t/8F2K-19", "héllo ✓ 日本") + (10..213 step 7).map { n -> (0 until n).map { ('a' + (it * 7 + n) % 26) }.joinToString("") } + "z".repeat(213)
        val sizes = mutableSetOf<Int>()
        texts.forEach { text ->
            val m = qrMatrix(text)
            assertNotNull(text, m)
            sizes += m!!.size
            val s = 4; val quiet = 4; val w = (m.size + 2 * quiet) * s
            val px = IntArray(w * w) { i -> val r = i / w / s - quiet; val c = i % w / s - quiet; if (m.getOrNull(r)?.getOrNull(c) == true) 0xFF000000.toInt() else -1 }
            val hints = mapOf(DecodeHintType.POSSIBLE_FORMATS to listOf(BarcodeFormat.QR_CODE), DecodeHintType.CHARACTER_SET to "UTF-8")
            assertEquals(text, QRCodeReader().decode(BinaryBitmap(HybridBinarizer(RGBLuminanceSource(w, w, px))), hints).text)
        }
        assertEquals((1..10).map { 17 + 4 * it }.toSet(), sizes)
        assertNull(qrMatrix("z".repeat(214)))
    }

    @Test
    fun clarityRunsFromFrostedToClear() {
        assertEquals(0f, glassBacking(1f), 0f)
        assertEquals(1.5f, glassBlur(1f), 0.001f)
        assertEquals(18f, glassBlur(-3f), 0.001f)
        assertEquals(0.8f, GlassSettings().clarity, 0f)
        assertFalse(GlassSettings().ultraGlass)
    }

    @Test
    fun clusterKeepsItsWidthWhileAButtonGrows() {
        val rest = clusterWidths(floatArrayOf(60f, 60f, 120f), FloatArray(3), FloatArray(3), 240f)
        assertEquals(listOf(60f, 60f, 120f), rest.toList())
        val held = clusterWidths(floatArrayOf(60f, 60f, 120f), FloatArray(3), floatArrayOf(0f, 1f, 0f), 240f)
        assertEquals(240f, held.sum(), 0.01f); assertTrue(held[1] > 60f && held[0] < 60f && held[2] < 120f)
        assertEquals(listOf(340f, 60f), clusterWidths(floatArrayOf(100f, 60f), floatArrayOf(1f, 0f), FloatArray(2), 400f).toList())
        // Too tight: the one that can shorten its words gives way, the icon does not.
        assertEquals(listOf(140f, 60f), clusterWidths(floatArrayOf(200f, 60f), floatArrayOf(1f, 0f), FloatArray(2), 200f).toList())
    }

    @Test
    fun levelBarSplitsAtTheLimit() {
        assertEquals(listOf(BarPart(0f, 48f), BarPart(52f, 26f), BarPart(82f, 18f)), levelBarParts(100f, 10f, 0.5f, 0.8f, 4f))
        assertEquals(listOf(BarPart(0f, 88f), BarPart(92f, 8f), null), levelBarParts(100f, 10f, 0.9f, 0.8f, 4f))
        assertEquals(listOf(null, BarPart(0f, 100f), null), levelBarParts(100f, 10f, 0f, null, 4f))
        assertEquals(listOf(BarPart(0f, 100f), null, null), levelBarParts(100f, 10f, 1f, null, 4f))
        assertEquals("a sliver still reads as a drop", 8f, levelBarParts(100f, 10f, 0.01f, null, 4f)[0]!!.width, 0f)
    }

    @Test
    fun segmentsFillTheTrackAndTheChosenOneIsWidest() {
        for (n in 2..6) for (p in 0 until n) {
            val w = segmentWidths(600f, segmentWeights(n, p.toFloat(), segmentStretch(n)), FloatArray(n) { 40f })
            assertEquals(600f, w.sum(), 0.1f); assertEquals(p, w.indices.maxBy { w[it] })
        }
        assertEquals("long words keep their room", 200f, segmentWidths(400f, floatArrayOf(1.5f, 1f, 1f), floatArrayOf(40f, 200f, 40f))[1], 0.1f)
        assertEquals(300f, segmentWidths(300f, floatArrayOf(1f, 1f), floatArrayOf(400f, 200f)).sum(), 0.1f)
    }

    @Test
    fun cascadeStartsAtTheTopAndFinishesWhole() {
        assertTrue(cascadeAt(0.3f, 0, 4) > cascadeAt(0.3f, 2, 4))
        for (i in 0..3) { assertEquals(0f, cascadeAt(0f, i, 4), 0f); assertEquals(1f, cascadeAt(1f, i, 4), 0f) }
    }

    @Test
    fun wheelLandsOnTheSliceUnderThePointer() {
        assertEquals(0, wheelIndex(0f, 6))
        // Turned one slice clockwise, the last slice is at the top.
        assertEquals(5, wheelIndex(59f, 6))
        assertEquals(-1, wheelIndex(10f, 0))
        for (n in 2..9) for (i in 0 until n) for (f in listOf(0.25f, 0.5f, 0.74f)) assertEquals(i, wheelIndex(6 * 360f + 360f - (i + f) * 360f / n, n))
    }

    @Test
    fun scratchingAddsUpAndNeverGoesBack() {
        val g = ScratchGrid()
        assertEquals(0f, g.share, 0f)
        g.rub(0.5f, 0.5f, 0.1f, 2f)
        val one = g.share
        assertTrue(one > 0f)
        g.rub(0.5f, 0.5f, 0.1f, 2f)
        assertEquals(one, g.share, 0f)
        for (x in 0..20) for (y in 0..10) g.rub(x / 20f, y / 10f, 0.1f, 2f)
        assertEquals(1f, g.share, 0f)
    }

    @Test
    fun playMaths() {
        assertEquals(1.6f, dockScale(0f), 0.001f)
        assertEquals(1f, dockScale(2f), 0.001f)
        assertEquals(dockScale(-1f), dockScale(1f), 0f)
        assertEquals(listOf("Awful", "Okay", "Brilliant", "Brilliant"), listOf(-1f, 0.5f, 1f, 9f).map(::moodName))
        val (x, y, _) = burstPiece(3, 12, 0f)
        assertEquals(0f, x, 0f); assertEquals(0f, y, 0f)
        assertEquals(burstPiece(3, 12, 0.7f), burstPiece(3, 12, 0.7f))
    }
}
