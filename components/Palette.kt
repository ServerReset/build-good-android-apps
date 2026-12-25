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
