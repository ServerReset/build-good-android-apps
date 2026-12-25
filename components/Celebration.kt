package com.lordreset.fnb58.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.dp

/**
 * The deterministic particle [index] of a confetti field at [phase] (0..1):
 * returns its x (0..1 across the width), its y (0..1 down), a speed and a spin.
 * A stable hash of the index keeps every piece in its own lane. Pure, tested.
 */
fun confettiParticle(index: Int, phase: Float) : Triple<Float, Float, Float> = confettiParticleBackend(index = index, phase = phase)

/**
 * A celebration burst over a strip: colored pieces falling and spinning. The
 * phase is read in the draw scope (no recomposition per frame) and the field
 * is deterministic per index, so a reduced-motion device shows a still scatter.
 */
@Composable
fun Confetti(modifier: Modifier = Modifier, count: Int = 36, active: Boolean = true) = ConfettiBackend(modifier = modifier, count = count, active = active)

// Backends: the bodies behind the one-line presets above.

@Composable
fun ConfettiBackend(modifier: Modifier, count: Int, active: Boolean) {
    val colors = MaterialTheme.colorScheme
    val palette = listOf(colors.primary, colors.secondary, colors.tertiary, colors.error)
    val reduce = LocalReduceMotion.current
    val phase = if (active && !reduce) {
        rememberInfiniteTransition(label = "confetti").animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(Timing.WAVE_SLOW, easing = LinearEasing)),
            label = "confettiPhase",
        )
    } else {
        null
    }
    Canvas(modifier.fillMaxWidth().height(110.dp)) {
        val p = phase?.value ?: 0.3f
        repeat(count) { index ->
            val (x, y, spin) = confettiParticle(index, p)
            val color = palette[index % palette.size]
            rotate(degrees = spin, pivot = Offset(x * size.width, y * size.height)) {
                drawRect(
                    color = color,
                    topLeft = Offset(x * size.width, y * size.height),
                    size = Size(5.dp.toPx(), 9.dp.toPx()),
                    alpha = 0.85f,
                )
            }
        }
    }
}

// Backends: the bodies behind the one-line presets above.

fun confettiParticleBackend(index: Int, phase: Float) : Triple<Float, Float, Float> {
    val seed = ((index * 2654435761L) and 0xFFFF).toFloat() / 0xFFFF
    val speed = 0.6f + ((index * 37) % 50) / 100f
    val x = seed
    val y = ((phase * speed + seed) % 1f)
    val spin = phase * 360f * (1 + index % 5)
    return Triple(x, y, spin)
}
