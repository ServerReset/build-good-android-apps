package com.lordreset.fnb58.ui.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.material3.ColorScheme
import org.junit.Assert.assertTrue
import org.junit.Test

class PaletteTest {
    private fun contrast(a: Color, b: Color): Float {
        val (hi, lo) = if (a.luminance() > b.luminance()) a.luminance() to b.luminance() else b.luminance() to a.luminance()
        return (hi + 0.05f) / (lo + 0.05f)
    }

    private fun checkReadable(scheme: ColorScheme, label: String) {
        assertTrue("$label onSurface", contrast(scheme.onSurface, scheme.surface) >= 4.5f)
        assertTrue("$label onPrimary", contrast(scheme.onPrimary, scheme.primary) >= 4.5f)
        assertTrue("$label onPrimaryContainer", contrast(scheme.onPrimaryContainer, scheme.primaryContainer) >= 4.5f)
        assertTrue("$label onSecondaryContainer", contrast(scheme.onSecondaryContainer, scheme.secondaryContainer) >= 4.5f)
        assertTrue("$label onTertiaryContainer", contrast(scheme.onTertiaryContainer, scheme.tertiaryContainer) >= 4.5f)
    }

    /** Every hue the user can pick must give text that reads, in both modes. */
    @Test
    fun everyCustomHueReadsInLightAndDark() {
        for (hue in 0..360 step 6) {
            checkReadable(seededScheme(hue.toFloat(), dark = false), "light hue $hue")
            checkReadable(seededScheme(hue.toFloat(), dark = true), "dark hue $hue")
        }
    }

    @Test
    fun everyLakeHourReadsInLightAndDark() {
        for (hour in LakeHour.entries) {
            checkReadable(lakeScheme(hour, dark = false), "light $hour")
            checkReadable(lakeScheme(hour, dark = true), "dark $hour")
        }
    }

    @Test
    fun statusColorsStayVisibleOnTheSurface() {
        for (dark in listOf(false, true)) {
            val surface = if (dark) Color(0xFF1A1A1A) else Color.White
            assertTrue("good $dark", contrast(Status.good(dark), surface) >= 3f)
        }
    }
}
