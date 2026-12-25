package com.lordreset.fnb58.ui.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

/**
 * Where the app's colours come from. Phone pulls the wallpaper's Material 3
 * Expressive palette (Android 12+; falls back to Studio below that). Studio is
 * the starter's built-in scheme. Lake grows a scheme from the lake's hues. Your
 * hue grows one from a single colour the user picks.
 */
enum class PaletteSource(val label: String) {
    PHONE("Phone"),
    STUDIO("Studio"),
    LAKE("Lake"),
    CUSTOM("Your hue"),
}

/**
 * Good, warning and bad. These stay the same in every palette so a status never
 * changes meaning when the colours change. Pair them with an icon or words.
 */
object Status {
    fun good(dark: Boolean): Color = if (dark) Color(0xFF0AAC23) else Color(0xFF008A17)
    fun warning(dark: Boolean): Color = if (dark) Color(0xFFD28E05) else Color(0xFFF2A600)
    @Composable fun bad(): Color = MaterialTheme.colorScheme.error
}

/**
 * Fixed colours: art, temperature and the few places that must not follow the
 * palette (a QR code has to stay near black to scan). Everything here is named,
 * so no screen carries a colour literal of its own.
 */
object Art {
    /** Temperature: cool and warm, used for warmth, the pebbles and the lane gradients. */
    val Cool = Color(0xFF0A84FF)
    val Warm = Color(0xFFE5484D)
    /** Warmth readout, on a dark surface and a light one. */
    val WarmthOnDark = Color(0xFF7CC8FF) to Color(0xFFFF9D7A)
    val WarmthOnLight = Color(0xFF0B62C4) to Color(0xFFC2331F)

    /** The pebble level: dark and light stops of the same green. */
    val LevelGreen = Color(0xFF12A05C) to Color(0xFF3FD977)
    val PebbleGlow = Color(0xFFD6FF7A)

    /** The crown and its rays. */
    val Gold = listOf(Color(0xFFFFD84D), Color(0xFFF29A1F))
    val Ray = Color(0xFFFF5D73)

    /** Scene black for media art. */
    val Night = Color(0xFF101014)
    /** QR modules: near black, not the theme ink, so the code always scans. */
    val QrInk = Color(0xFF111111)

    /** Demo swatches shown in the gallery. */
    val Swatches = listOf(Color(0xFFE57373), Color(0xFFFFB74D), Color(0xFF81C784), Color(0xFF64B5F6), Color(0xFFBA68C8))

    /** Meter temperature: 20 C cool blue to 70 C red, dark-saturated for light themes and light for dark ones. */
    val TempLight = listOf(Color(0xFF1565C0), Color(0xFF2E7D32), Color(0xFFE65100), Color(0xFFB71C1C))
    val TempDark = listOf(Color(0xFF64B5F6), Color(0xFF81C784), Color(0xFFFFB74D), Color(0xFFE57373))

    /** The lamp's colours. */
    val LampTints = listOf("Amber" to Color(0xFFFF9A2E), "Coral" to Color(0xFFFF5470), "Lagoon" to Color(0xFF12B5A6), "Iris" to Color(0xFF7A5CFF), "Sky" to Color(0xFF2F95FF))
}
