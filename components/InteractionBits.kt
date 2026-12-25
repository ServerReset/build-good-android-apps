package com.lordreset.fnb58.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.isActive

/** Width share per segment of a stacked bar, normalized to 1. Pure, tested. */
fun segmentShares(values: List<Float>) : List<Float> = segmentSharesBackend(values = values)

/** Progress of a hold that completes at [holdMs], 0..1. Pure, tested. */
fun holdFraction(elapsedMs: Long, holdMs: Long): Float =
    if (holdMs <= 0L) 1f else (elapsedMs.toFloat() / holdMs).coerceIn(0f, 1f)

/**
 * A destructive action that needs a deliberate hold: the fill grows while the
 * finger is down (draw-phase only), releases reset it, and the callback fires
 * exactly when it completes. Reduced motion still requires the hold - the
 * safety matters more than the animation.
 */
@Composable
fun HoldToConfirmButton(label: String, onConfirm: () -> Unit, modifier: Modifier = Modifier, holdMs: Long = 1200, containerColor: Color = MaterialTheme.colorScheme.errorContainer, contentColor: Color = MaterialTheme.colorScheme.onErrorContainer, confirmLabel: String = "Hold to confirm") = HoldToConfirmButtonBackend(label = label, onConfirm = onConfirm, modifier = modifier, holdMs = holdMs, containerColor = containerColor, contentColor = contentColor, confirmLabel = confirmLabel)

/**
 * An animated success mark: the disc scales in and the check draws itself.
 * The animated value is read in the draw scope, so frames repaint without
 * recomposition.
 */
@Composable
fun SuccessCheck(shown: Boolean, modifier: Modifier = Modifier) = SuccessCheckBackend(shown = shown, modifier = modifier)

/** A multi-segment progress bar: one coloured segment per value, widths by share. */
@Composable
fun SegmentedProgress(values: List<Float>, modifier: Modifier = Modifier, height: androidx.compose.ui.unit.Dp = Space.Small) = SegmentedProgressBackend(values = values, modifier = modifier, height = height)

// Backends: the bodies behind the one-line presets above.

@Composable
fun HoldToConfirmButtonBackend(label: String, onConfirm: () -> Unit, modifier: Modifier, holdMs: Long, containerColor: Color, contentColor: Color, confirmLabel: String) {
    var holding by remember { mutableStateOf(false) }
    var fraction by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(holding) {
        if (!holding) {
            fraction = 0f
            return@LaunchedEffect
        }
        val start = withFrameNanos { it }
        while (isActive && holding) {
            val now = withFrameNanos { it }
            val elapsed = (now - start) / 1_000_000L
            fraction = holdFraction(elapsed, holdMs)
            if (fraction >= 1f) {
                onConfirm()
                holding = false
                break
            }
        }
    }
    Box(
        modifier
            .clip(CircleShape)
            .background(containerColor)
            .pointerInput(holdMs) {
                detectTapGestures(
                    onPress = {
                        holding = true
                        tryAwaitRelease()
                        holding = false
                    },
                )
            }
            .padding(horizontal = Space.Wide, vertical = Space.Medium),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            Modifier
                .matchParentSize()
                .graphicsLayer {
                    // draw-phase read: the fill never recomposes
                    scaleX = fraction
                    transformOrigin = TransformOrigin(0f, 0.5f)
                }
                .background(contentColor.copy(alpha = 0.22f), CircleShape),
        )
        Text(if (holding) label else confirmLabel, style = MaterialTheme.typography.labelLarge, color = contentColor)
    }
}

@Composable
fun SuccessCheckBackend(shown: Boolean, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    val progress = animateFloatAsState(
        targetValue = if (shown) 1f else 0f,
        animationSpec = MaterialTheme.motionScheme.defaultSpatialSpec(),
        label = "successCheck",
    )
    Canvas(modifier.size(Space.Vast)) {
        val p = progress.value
        if (p <= 0f) return@Canvas
        val r = size.minDimension / 2f * p
        drawCircle(colors.primary, r)
        if (p > 0.5f) {
            val checkProgress = ((p - 0.5f) / 0.5f).coerceIn(0f, 1f)
            val path = Path().apply {
                moveTo(size.width * 0.30f, size.height * 0.52f)
                lineTo(size.width * 0.30f + (size.width * 0.15f) * checkProgress.coerceAtMost(0.5f) * 2f, size.height * 0.52f + (size.height * 0.16f) * checkProgress.coerceAtMost(0.5f) * 2f)
                if (checkProgress > 0.5f) {
                    val q = (checkProgress - 0.5f) * 2f
                    lineTo(size.width * 0.45f, size.height * 0.68f)
                    lineTo(size.width * 0.45f + (size.width * 0.29f) * q, size.height * 0.68f - (size.height * 0.32f) * q)
                }
            }
            drawPath(path, colors.onPrimary, style = Stroke(5.dp.toPx(), cap = StrokeCap.Round))
        }
    }
}

@Composable
fun SegmentedProgressBackend(values: List<Float>, modifier: Modifier, height: androidx.compose.ui.unit.Dp) {
    val colors = MaterialTheme.colorScheme
    val palette = listOf(colors.primary, colors.secondary, colors.tertiary, colors.error, colors.primaryContainer)
    val shares = remember(values) { segmentShares(values) }
    androidx.compose.foundation.layout.Row(
        modifier.fillMaxWidth().height(height).clip(CircleShape),
    ) {
        shares.forEachIndexed { index, share ->
            Box(
                Modifier
                    .weight(share.coerceAtLeast(0.0001f))
                    .fillMaxHeight()
                    .background(palette[index % palette.size]),
            )
        }
    }
}

// Backends: the bodies behind the one-line presets above.

fun segmentSharesBackend(values: List<Float>) : List<Float> {
    val total = values.sum()
    return if (total <= 0f) values.map { 0f } else values.map { (it / total).coerceIn(0f, 1f) }
}
