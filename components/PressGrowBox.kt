package com.lordreset.fnb58.ui.components

import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.ui.layout.Layout
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.Measurable
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt

/**
 * Standalone press-growth (BLOO `SafeExpansiveButton` outside a group): on
 * press the button re-measures wider — by up to [ExpressivePressGrowth] of its
 * resting width — and springs back, pushing neighbours along instead of
 * distorting via scale. With [fillOnPress] it instead grows toward the row's
 * room, capped at BLOO's single-button ceiling (max(480dp, 1.25x resting)).
 * The press fraction is read at layout time, so a press invalidates layout
 * only, never composition. Wire the same [interactionSource] into the inner
 * button so its press state drives the growth.
 */
@Composable
fun PressGrowBox(interactionSource: InteractionSource, modifier: Modifier = Modifier, enabled: Boolean = true, fillOnPress: Boolean = false, content: @Composable () -> Unit) = PressGrowBoxBackend(interactionSource = interactionSource, modifier = modifier, enabled = enabled, fillOnPress = fillOnPress, content = content)

private class NaturalWidthCache {
    var width: Int = 0
}

/** Target width while pressed: BLOO's standalone growth, capped by the room handed in. */
internal fun grownWidth(cached: Int, press: Float, room: Int, fillOnPress: Boolean, maxSinglePx: Int,) : Int = grownWidthBackend(cached = cached, press = press, room = room, fillOnPress = fillOnPress, maxSinglePx = maxSinglePx)

/** Convenience: a remembered interaction source + PressGrowBox pair for one button. */
@Composable
fun rememberPressGrowInteraction(): MutableInteractionSource = remember { MutableInteractionSource() }

// Backends: the bodies behind the one-line presets above.

@Composable
fun PressGrowBoxBackend(interactionSource: InteractionSource, modifier: Modifier, enabled: Boolean, fillOnPress: Boolean, content: @Composable () -> Unit) {
    val rawPress by expressivePressFraction(interactionSource, enabled)
    val press = { rawPress }
    val naturals = remember { NaturalWidthCache() }
    val maxSinglePx = with(LocalDensity.current) { 480.dp.roundToPx() }
    Layout(
        content = content,
        modifier = modifier,
        measurePolicy = { measurables: List<Measurable>, constraints: Constraints ->
            if (measurables.isEmpty()) return@Layout layout(0, 0) {}
            val p = press()
            val cached = naturals.width
            val naturalConstraints = constraints.copy(minWidth = 0)
            val placeables = if (p <= 0.001f || cached <= 0) {
                measurables.map { it.measure(naturalConstraints) }
                    .also { naturals.width = it.maxOf { pl -> pl.width } }
            } else {
                val room = if (constraints.hasBoundedWidth) constraints.maxWidth else Int.MAX_VALUE
                val target = grownWidth(cached, p, room, fillOnPress, maxSinglePx)
                measurables.map { it.measure(constraints.copy(minWidth = target, maxWidth = target)) }
            }
            val w = placeables.maxOf { it.width }.coerceIn(constraints.minWidth, constraints.maxWidth)
            val h = placeables.maxOf { it.height }.coerceIn(constraints.minHeight, constraints.maxHeight)
            layout(w, h) { placeables.forEach { it.placeRelative(0, 0) } }
        },
    )
}

// Backends: the bodies behind the one-line presets above.

internal fun grownWidthBackend(cached: Int, press: Float, room: Int, fillOnPress: Boolean, maxSinglePx: Int) : Int {
    val grown = if (fillOnPress && room != Int.MAX_VALUE) {
        val cap = minOf(maxOf(cached, maxSinglePx), (cached * 1.25f).roundToInt())
        (cached + ((room - cached) * press.coerceIn(0f, 1f)).roundToInt()).coerceAtMost(cap)
    } else {
        (cached * (1f + ExpressivePressGrowth * press)).roundToInt()
    }
    return grown.coerceAtMost(room).coerceAtLeast(0)
}
