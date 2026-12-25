package com.lordreset.fnb58

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import com.lordreset.fnb58.ui.components.*
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LakeWorldTest {
    private fun ratio(a: Color, b: Color): Float { val x = a.luminance() + 0.05f; val y = b.luminance() + 0.05f; return maxOf(x, y) / minOf(x, y) }

    @Test
    fun everyHourReadsInLightAndDark() {
        for (h in LakeHour.entries) for (dark in listOf(false, true)) {
            val c = lakeScheme(h, dark)
            listOf(
                "primary" to (c.primary to c.onPrimary), "primaryContainer" to (c.primaryContainer to c.onPrimaryContainer), "secondary" to (c.secondary to c.onSecondary),
                "secondaryContainer" to (c.secondaryContainer to c.onSecondaryContainer), "tertiary" to (c.tertiary to c.onTertiary), "tertiaryContainer" to (c.tertiaryContainer to c.onTertiaryContainer),
                "surface" to (c.surface to c.onSurface), "variant" to (c.surfaceContainerHighest to c.onSurfaceVariant), "inverse" to (c.inverseSurface to c.inverseOnSurface), "primary text" to (c.surfaceContainerLow to c.primary),
            ).forEach { (name, pair) -> assertTrue("$h dark=$dark $name is ${ratio(pair.first, pair.second)}", ratio(pair.first, pair.second) >= 4.5f) }
        }
    }

    @Test
    fun wordsReadOnTheSkyItself() {
        // Titles sit straight on the picture, so every band of it has to hold them.
        for (h in LakeHour.entries) for (dark in listOf(false, true)) {
            val ink = lakeScheme(h, dark).onSurface
            lakeLook(h, dark).colors.take(5).forEachIndexed { i, sky -> assertTrue("$h dark=$dark band $i is ${ratio(ink, sky)}", ratio(ink, sky) >= 4.5f) }
        }
    }

    @Test
    fun wordsCanScrollAcrossTheMoon() {
        for (h in LakeHour.entries) { val r = ratio(lakeScheme(h, true).onSurface, lakeLook(h, true).quieted(1f).colors[6]); assertTrue("$h is $r", r >= 4.5f) }
    }

    @Test
    fun theSunTravelsAndArrives() {
        val a = lakeLook(LakeHour.DUSK, false); val b = lakeLook(LakeHour.NIGHT, false)
        assertEquals(a.sunX, a.mix(b, 0f).sunX, 0f); assertEquals(b.sunX, a.mix(b, 1f).sunX, 0.001f); assertEquals(b.sunY, a.mix(b, 1f).sunY, 0.001f)
        assertTrue("it rises over the hills on the way", a.mix(b, 0.5f).sunY < (a.sunY + b.sunY) / 2f)
    }

    @Test
    fun coloursStayInGamutAndCoversStayPut() {
        for (hue in 0..350 step 10) for (l in listOf(0.2f, 0.5f, 0.9f)) { val c = oklch(l, 0.3f, hue.toFloat()); assertTrue(listOf(c.red, c.green, c.blue).all { it in 0f..1f }) }
        assertEquals(coverOf("Tidewater"), coverOf("Tidewater"))
        assertTrue("a shelf should not repeat itself much", listOf("Tidewater", "Low Sun", "Driftwood", "Foxglove", "Marram", "Glass Harbour", "Night Swim").map { coverOf(it) }.toSet().size >= 6)
    }
}
