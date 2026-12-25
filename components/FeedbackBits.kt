package com.lordreset.fnb58.ui.components

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.sin

/**
 * The "someone is typing" bubble: three dots bouncing out of phase. The phase
 * is read in the draw scope, so frames repaint without recomposition; under
 * reduced motion the dots are simply still.
 */
@Composable
fun TypingIndicator(modifier: Modifier = Modifier) = TypingIndicatorBackend(modifier = modifier)

/** A button that swaps its label for a spinner while [loading] - no double submits. */
@Composable
fun LoadingButton(
    label: String,
    loading: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) = LoadingButtonBackend(label = label, loading = loading, onClick = onClick, modifier = modifier)

// Backends: the bodies behind the one-line presets above.

@Composable
fun TypingIndicatorBackend(modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    val reduce = LocalReduceMotion.current
    val phase = if (!reduce) {
        rememberInfiniteTransition(label = "typing").animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(Timing.SWAY, easing = LinearEasing)),
            label = "typingPhase",
        )
    } else {
        null
    }
    Surface(shape = CircleShape, color = colors.surfaceContainerHigh, modifier = modifier) {
        Canvas(Modifier.padding(horizontal = Space.Trim, vertical = Space.Compact).size(width = Space.Gap, height = Space.Medium)) {
            repeat(3) { index ->
                val bounce = if (phase == null) {
                    0.3f
                } else {
                    val wave = sin((phase.value * 2 * PI + index * 0.9).toFloat())
                    (wave * 0.5f + 0.5f)
                }
                drawCircle(
                    color = colors.onSurfaceVariant.copy(alpha = 0.35f + 0.65f * bounce),
                    radius = 3.dp.toPx(),
                    center = Offset(
                        x = 5.dp.toPx() + index * 13.dp.toPx(),
                        y = size.height / 2f - bounce * 3.dp.toPx(),
                    ),
                )
            }
        }
    }
}

@Composable
fun LoadingButtonBackend(label: String, loading: Boolean, onClick: () -> Unit, modifier: Modifier) {
    MorphButton(onClick = onClick, enabled = !loading, modifier = modifier) {
        Crossfade(targetState = loading, label = "loadingButton") { isLoading ->
            if (isLoading) {
                CircularProgressIndicator(
                    Modifier.size(18.dp),
                    strokeWidth = Space.Tiny,
                    color = LocalContentColor.current,
                )
            } else {
                Text(label)
            }
        }
    }
}
