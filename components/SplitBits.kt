package com.lordreset.fnb58.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt

/** Split fraction for a divider at [x] of [width], keeping both panes >= [minFraction]. Pure, tested. */
fun splitFraction(x: Float, width: Float, minFraction: Float = 0.2f) : Float = splitFractionBackend(x = x, width = width, minFraction = minFraction)

/** A trim window clamped to the clip: start >= 0, end <= duration, end - start >= [minLength]. Pure, tested. */
fun trimRange(start: Float, end: Float, duration: Float, minLength: Float = 1f) : Pair<Float, Float> = trimRangeBackend(start = start, end = end, duration = duration, minLength = minLength)

/** Two panes with a draggable divider between them (the classic resizable split). */
@Composable
fun SplitPane(modifier: Modifier = Modifier, initialFraction: Float = 0.5f, left: @Composable () -> Unit, right: @Composable () -> Unit) = SplitPaneBackend(modifier = modifier, initialFraction = initialFraction, left = left, right = right)

/** Accumulates per-event drag deltas inside one gesture. */
private class DragAccumulator {
    private var total = 0f
    fun add(delta: Float): Float {
        total += delta
        return total
    }
}

/**
 * A media trim bar: a film-strip track, the kept window highlighted, the rest
 * dimmed, and two draggable handles that respect [trimRange].
 */
@Composable
fun TrimBar(start: Float, end: Float, duration: Float, onRangeChange: (Float, Float) -> Unit, modifier: Modifier = Modifier) = TrimBarBackend(start = start, end = end, duration = duration, onRangeChange = onRangeChange, modifier = modifier)

// Backends: the bodies behind the one-line presets above.

@Composable
fun SplitPaneBackend(modifier: Modifier, initialFraction: Float, left: @Composable () -> Unit, right: @Composable () -> Unit) {
    val colors = MaterialTheme.colorScheme
    var fraction by remember { mutableFloatStateOf(initialFraction) }
    var widthPx by remember { mutableFloatStateOf(0f) }
    Row(modifier.fillMaxWidth().height(170.dp).onSizeChanged { widthPx = it.width.toFloat() }) {
        Box(Modifier.weight(fraction).fillMaxHeight().padding(end = Space.Cozy), contentAlignment = Alignment.Center) { left() }
        Box(
            Modifier
                .width(Space.Roomy)
                .fillMaxHeight()
                .pointerInput(Unit) {
                    detectHorizontalDragGestures { _, drag ->
                        fraction = splitFraction(fraction * widthPx + drag, widthPx)
                    }
                },
            contentAlignment = Alignment.Center,
        ) {
            Box(Modifier.width(Space.Snug).height(44.dp).background(colors.outlineVariant, CircleShape))
        }
        Box(Modifier.weight(1f - fraction).fillMaxHeight().padding(start = Space.Cozy), contentAlignment = Alignment.Center) { right() }
    }
}

@Composable
fun TrimBarBackend(start: Float, end: Float, duration: Float, onRangeChange: (Float, Float) -> Unit, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    val latestStart by rememberUpdatedState(start)
    val latestEnd by rememberUpdatedState(end)
    Column(modifier.fillMaxWidth()) {
        BoxWithConstraints(Modifier.fillMaxWidth().height(52.dp)) {
            val widthPx = constraints.maxWidth.toFloat().coerceAtLeast(1f)
            val secPerPx = duration / widthPx
            Box(Modifier.matchParentSize().clip(MaterialTheme.shapes.small).background(colors.surfaceContainerHighest)) {
                Row(Modifier.matchParentSize()) {
                    repeat(10) { index ->
                        Box(
                            Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .background(if (index % 2 == 0) colors.surfaceContainerHigh else colors.tertiaryContainer),
                        )
                    }
                }
                Box(Modifier.fillMaxWidth((start / duration).coerceIn(0f, 1f)).fillMaxHeight().background(colors.scrim.copy(alpha = 0.45f)))
                Box(
                    Modifier
                        .align(Alignment.CenterEnd)
                        .fillMaxWidth((1f - end / duration).coerceIn(0f, 1f))
                        .fillMaxHeight()
                        .background(colors.scrim.copy(alpha = 0.45f)),
                )
                listOf(true, false).forEach { isStart ->
                    val fraction = (if (isStart) start / duration else end / duration).coerceIn(0f, 1f)
                    Box(
                        Modifier
                            .offset { IntOffset((fraction * widthPx).roundToInt() - (if (isStart) 0 else Space.Cozy.roundToPx()), 0) }
                            .width(Space.Cozy)
                            .fillMaxHeight()
                            .background(colors.primary)
                            .pointerInput(isStart) {
                                var acc = DragAccumulator()
                                var baseStart = latestStart
                                var baseEnd = latestEnd
                                detectHorizontalDragGestures(
                                    onDragStart = {
                                        acc = DragAccumulator()
                                        baseStart = latestStart
                                        baseEnd = latestEnd
                                    },
                                    onHorizontalDrag = { _, drag ->
                                        val deltaSec = acc.add(drag) * secPerPx
                                        val (ns, ne) = if (isStart) {
                                            trimRange(baseStart + deltaSec, baseEnd, duration)
                                        } else {
                                            trimRange(baseStart, baseEnd + deltaSec, duration)
                                        }
                                        onRangeChange(ns, ne)
                                    },
                                )
                            },
                    )
                }
            }
        }
        Spacer(Modifier.height(Space.Snug))
        Text(
            "%.1fs - %.1fs of %.1fs".format(start, end, duration),
            style = MaterialTheme.typography.labelSmall,
            color = colors.onSurfaceVariant,
        )
    }
}

// Backends: the bodies behind the one-line presets above.

fun splitFractionBackend(x: Float, width: Float, minFraction: Float) : Float {
    if (width <= 0f) return 0.5f
    return (x / width).coerceIn(minFraction, 1f - minFraction)
}

fun trimRangeBackend(start: Float, end: Float, duration: Float, minLength: Float) : Pair<Float, Float> {
    val safeDuration = duration.coerceAtLeast(minLength)
    val s = start.coerceIn(0f, safeDuration - minLength)
    val e = end.coerceIn(s + minLength, safeDuration)
    return s to e
}
