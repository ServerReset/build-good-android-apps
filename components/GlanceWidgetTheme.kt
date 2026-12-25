// Shared component from the build-android-material3 skill (ServerReset/build-good-android-apps).
// Vendor-copy into your app: change the package line and the marked constants.

package com.example.m3e.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.glance.GlanceTheme
import androidx.glance.color.ColorProvider

/** Widget colors, always from GlanceTheme's Material You roles (no curated branch). */
class WidgetColors(
    val canvas: ColorProvider,
    val card: ColorProvider,
    val border: ColorProvider,
    val text: ColorProvider,
    val secondaryText: ColorProvider,
    val tertiaryText: ColorProvider,
    val primary: ColorProvider,
    val onPrimary: ColorProvider,
    val danger: ColorProvider,
)

private val LocalWidgetColors = staticCompositionLocalOf<WidgetColors> { error("WidgetTheme is missing") }

val widgetColors: WidgetColors
    @Composable get() = LocalWidgetColors.current

@Composable
fun WidgetTheme(content: @Composable () -> Unit) = WidgetThemeBackend(content = content)

// Backends: the bodies behind the one-line presets above.

@Composable
fun WidgetThemeBackend(content: @Composable () -> Unit) {
    val colors = GlanceTheme.colors
    val theme = WidgetColors(
        canvas = colors.widgetBackground,
        card = colors.surfaceVariant,
        border = colors.outline,
        text = colors.onSurface,
        secondaryText = colors.onSurfaceVariant,
        tertiaryText = colors.outline,
        primary = colors.primary,
        onPrimary = colors.onPrimary,
        danger = colors.error,
    )
    CompositionLocalProvider(LocalWidgetColors provides theme, content = content)
}
