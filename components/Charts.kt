package com.lordreset.fnb58.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.lordreset.fnb58.ui.theme.StudioShape

/** Sweep per segment of a donut: each value's share of the full circle. Pure, tested. */
fun donutArcs(values: List<Float>) : List<Float> = donutArcsBackend(values = values)

/** Height fraction per bar against the tallest value. Pure, tested. */
fun barFractions(values: List<Float>) : List<Float> = barFractionsBackend(values = values)

/**
 * A donut with a hole for a headline value: one round-capped arc per segment,
 * separated by a hairline gap so neighbouring segments read apart.
 */
@Composable
fun DonutChart(values: List<Float>, modifier: Modifier = Modifier, centerLabel: String? = null, size: Dp = 140.dp) = DonutChartBackend(values = values, modifier = modifier, centerLabel = centerLabel, size = size)

/**
 * A simple column chart: equal-width bars, heights normalized to the tallest,
 * rounded at the top only, with optional labels underneath.
 */
@Composable
fun BarChart(values: List<Float>, modifier: Modifier = Modifier, labels: List<String> = emptyList()) = BarChartBackend(values = values, modifier = modifier, labels = labels)

// Backends: the bodies behind the one-line presets above.

@Composable
fun DonutChartBackend(values: List<Float>, modifier: Modifier, centerLabel: String?, size: Dp) {
    val scheme = MaterialTheme.colorScheme
    val palette = listOf(scheme.primary, scheme.secondary, scheme.tertiary, scheme.error, scheme.primaryContainer)
    val arcs = remember(values) { donutArcs(values) }
    Box(modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val stroke = Space.Roomy.toPx()
            var start = -90f
            arcs.forEachIndexed { index, sweep ->
                if (sweep > 0f) {
                    drawArc(
                        color = palette[index % palette.size],
                        startAngle = start,
                        sweepAngle = (sweep - 3f).coerceAtLeast(1f),
                        useCenter = false,
                        topLeft = Offset(stroke / 2, stroke / 2),
                        size = Size(this.size.width - stroke, this.size.height - stroke),
                        style = Stroke(stroke, cap = StrokeCap.Round),
                    )
                }
                start += sweep
            }
        }
        if (centerLabel != null) {
            Text(centerLabel, style = MaterialTheme.typography.titleLarge)
        }
    }
}

@Composable
fun BarChartBackend(values: List<Float>, modifier: Modifier, labels: List<String>) {
    val colors = MaterialTheme.colorScheme
    val fractions = remember(values) { barFractions(values) }
    Row(
        modifier.fillMaxWidth().height(120.dp),
        horizontalArrangement = Arrangement.spacedBy(Space.Cozy),
        verticalAlignment = Alignment.Bottom,
    ) {
        fractions.forEachIndexed { index, fraction ->
            Column(
                Modifier.weight(1f).fillMaxHeight(),
                verticalArrangement = Arrangement.Bottom,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Box(
                    Modifier
                        .fillMaxWidth(0.65f)
                        .weight(1f)
                        .clip(RoundedCornerShape(topStart = StudioShape.Small, topEnd = StudioShape.Small))
                        .background(colors.surfaceContainerHighest),
                    contentAlignment = Alignment.BottomCenter,
                ) {
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .fillMaxHeight(fraction.coerceAtLeast(0.02f))
                            .clip(RoundedCornerShape(topStart = StudioShape.Small, topEnd = StudioShape.Small))
                            .background(if (index == fractions.lastIndex) colors.primary else colors.primary.copy(alpha = 0.55f)),
                    )
                }
                if (labels.getOrNull(index) != null) {
                    Spacer(Modifier.height(Space.Snug))
                    Text(labels[index], style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
                }
            }
        }
    }
}

// Backends: the bodies behind the one-line presets above.

fun donutArcsBackend(values: List<Float>) : List<Float> {
    val total = values.sum()
    if (total <= 0f) return values.map { 0f }
    return values.map { (it / total) * 360f }
}

fun barFractionsBackend(values: List<Float>) : List<Float> {
    val max = values.maxOrNull() ?: 0f
    return if (max <= 0f) values.map { 0f } else values.map { (it / max).coerceIn(0f, 1f) }
}
