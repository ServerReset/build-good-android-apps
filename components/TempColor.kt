package com.lordreset.fnb58.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance

/**
 * Temperature -> accent color (BLOO tempColor, adapted from a climate-setpoint
 * gradient to meter temperatures). Stops over 20-70 C: cool blue (20) -> green
 * (40) -> orange (55) -> red (70), in dark-saturated variants for light themes
 * and light variants for dark themes. Null temp -> [Color.Unspecified] so the
 * caller keeps its default content color. Pure; unit-tested.
 */
fun tempColorFor(celsius: Double?, dark: Boolean) : Color = tempColorForBackend(celsius = celsius, dark = dark)

/**
 * Animated temp color for a live reading: springs toward the target stop
 * color (snaps under reduced motion), keyed light/dark off the resolved
 * scheme background so it follows the app theme, not the system setting.
 * Returns [Color.Unspecified] when there is no reading.
 */
@Composable
fun rememberTempColor(celsius: Double?) : Color = rememberTempColorBackend(celsius = celsius)

// Backends: the bodies behind the one-line presets above.

@Composable
fun rememberTempColorBackend(celsius: Double?) : Color {
    val scheme = MaterialTheme.colorScheme
    val dark = scheme.background.luminance() < 0.5f
    val target = tempColorFor(celsius, dark)
    val animated by animateColorAsState(
        targetValue = if (target == Color.Unspecified) scheme.onSurface else target,
        animationSpec = if (LocalReduceMotion.current) {
            androidx.compose.animation.core.snap()
        } else {
            motion(Feel.STANDARD)
        },
        label = "tempColor",
    )
    return if (target == Color.Unspecified) Color.Unspecified else animated
}

// Backends: the bodies behind the one-line presets above.

fun tempColorForBackend(celsius: Double?, dark: Boolean) : Color {
    if (celsius == null) return Color.Unspecified
    val t = ((celsius - 20.0) / 50.0).coerceIn(0.0, 1.0).toFloat()
    val stops = if (dark) Art.TempDark else Art.TempLight
    return when {
        t < 0.4f -> lerp(stops[0], stops[1], t / 0.4f)
        t < 0.7f -> lerp(stops[1], stops[2], (t - 0.4f) / 0.3f)
        else -> lerp(stops[2], stops[3], (t - 0.7f) / 0.3f)
    }
}
