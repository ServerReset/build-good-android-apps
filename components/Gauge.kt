package com.lordreset.fnb58.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt

/** Sweep angle of a gauge arc: the full 270 degrees scaled by value/max, clamped. Pure, for tests. */
fun gaugeSweep(value: Float, max: Float = 1f): Float =
    270f * ((value / if (max > 0f) max else 1f).coerceIn(0f, 1f))

/** Normalized polyline points for a sparkline of [values] in a [width] x [height] box. Pure, for tests. */
fun sparklinePoints(values: List<Float>, width: Float, height: Float) : List<Offset> = sparklinePointsBackend(values = values, width = width, height = height)

/**
 * A radial gauge with a large value in the middle. The animated fraction is a
 * [androidx.compose.runtime.State] read inside the draw lambda, so a frame
 * invalidates drawing only - never composition.
 */
@Composable
fun Gauge(value: Float, modifier: Modifier = Modifier, label: String = "", max: Float = 1f, valueText: String? = null) = GaugeBackend(value = value, modifier = modifier, label = label, max = max, valueText = valueText)

/** A bare trend line for cards and rows: no axes, no labels, just the shape of the data. */
@Composable
fun Sparkline(values: List<Float>, modifier: Modifier = Modifier) = SparklineBackend(values = values, modifier = modifier)

// Backends: the bodies behind the one-line presets above.

@Composable
fun GaugeBackend(value: Float, modifier: Modifier, label: String, max: Float, valueText: String?) {
    val colors = MaterialTheme.colorScheme
    val animated = animateFloatAsState(
        targetValue = value.coerceIn(0f, max),
        animationSpec = MaterialTheme.motionScheme.defaultSpatialSpec(),
        label = "gauge",
    )
    Box(modifier.size(150.dp), contentAlignment = Alignment.Center) {
        Canvas(Modifier.size(150.dp)) {
            val stroke = Space.Medium.toPx()
            val inset = stroke / 2
            val arcSize = Size(size.width - stroke, size.height - stroke)
            drawArc(
                color = colors.surfaceContainerHighest,
                startAngle = 135f,
                sweepAngle = 270f,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(stroke, cap = StrokeCap.Round),
            )
            drawArc(
                color = colors.primary,
                startAngle = 135f,
                sweepAngle = gaugeSweep(animated.value, max),
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(stroke, cap = StrokeCap.Round),
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(valueText ?: "${(value / if (max > 0f) max else 1f).coerceIn(0f, 1f).times(100).roundToInt()}%", style = MaterialTheme.typography.headlineMedium)
            if (label.isNotEmpty()) {
                Text(label, style = MaterialTheme.typography.labelMedium, color = colors.onSurfaceVariant)
            }
        }
    }
}

@Composable
fun SparklineBackend(values: List<Float>, modifier: Modifier) {
    val color = MaterialTheme.colorScheme.primary
    Canvas(modifier.fillMaxWidth().height(Space.Broad)) {
        val points = sparklinePoints(values, size.width, size.height)
        if (points.isEmpty()) return@Canvas
        val path = Path()
        points.forEachIndexed { index, point ->
            if (index == 0) path.moveTo(point.x, point.y) else path.lineTo(point.x, point.y)
        }
        drawPath(path, color, style = Stroke(Space.Tiny.toPx(), cap = StrokeCap.Round))
    }
}

// Backends: the bodies behind the one-line presets above.

fun sparklinePointsBackend(values: List<Float>, width: Float, height: Float) : List<Offset> {
    if (values.size < 2) return emptyList()
    val minV = values.min()
    val range = (values.max() - minV).takeIf { it > 0f } ?: 1f
    return values.mapIndexed { index, v ->
        Offset(
            x = width * index / (values.size - 1),
            y = height * (1f - (v - minV) / range),
        )
    }
}
