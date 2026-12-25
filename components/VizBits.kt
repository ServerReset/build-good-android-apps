package com.lordreset.fnb58.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt

/** The next step index after [delta], clamped into 0 until [total]. Pure, tested. */
fun clampStep(index: Int, total: Int, delta: Int): Int =
    (index + delta).coerceIn(0, (total - 1).coerceAtLeast(0))

/**
 * Concentric activity rings (move / exercise / stand style): each ring an arc
 * of its value, ring 0 outermost, with a legend underneath. All arcs are drawn
 * in one draw pass.
 */
@Composable
fun ActivityRings(
    values: List<Float>,
    modifier: Modifier = Modifier,
    labels: List<String> = listOf("Move", "Exercise", "Stand"),
    showLegend: Boolean = true,
) = ActivityRingsBackend(values = values, modifier = modifier, labels = labels, showLegend = showLegend)

/** One row of a [ProgressList]. */
data class ProgressRow(val label: String, val value: Float, val caption: String = "")

/** Several labeled progress bars - storage, quotas, categories. */
@Composable
fun ProgressList(rows: List<ProgressRow>, modifier: Modifier = Modifier) = ProgressListBackend(rows = rows, modifier = modifier)

/**
 * A wizard: the step indicator, the current step's content and Back/Next.
 * Step changes are clamped by [clampStep], so the caller never sees -1 or past
 * the end.
 */
@Composable
fun WizardCard(
    steps: List<String>,
    current: Int,
    onStepChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    canAdvance: (Int) -> Boolean = { true },
    finishLabel: String = "Finish",
    onFinish: () -> Unit = {},
    content: @Composable (Int) -> Unit,
) = WizardCardBackend(steps = steps, current = current, onStepChange = onStepChange, modifier = modifier, canAdvance = canAdvance, finishLabel = finishLabel, onFinish = onFinish, content = content)

// Backends: the bodies behind the one-line presets above.

@Composable
fun ActivityRingsBackend(values: List<Float>, modifier: Modifier, labels: List<String>, showLegend: Boolean) {
    val colors = MaterialTheme.colorScheme
    val palette = listOf(colors.primary, colors.secondary, colors.tertiary, colors.error)
    // animate each ring's fraction; the states are read in the draw scope only
    val animated = values.map { value ->
        androidx.compose.animation.core.animateFloatAsState(
            targetValue = value.coerceIn(0f, 1f),
            animationSpec = MaterialTheme.motionScheme.defaultSpatialSpec(),
            label = "ring",
        )
    }
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Box(Modifier.size(130.dp), contentAlignment = Alignment.Center) {
            Canvas(Modifier.fillMaxSize()) {
                val stroke = 11.dp.toPx()
                val gap = 5.dp.toPx()
                animated.forEachIndexed { index, value ->
                    val inset = stroke / 2 + index * (stroke + gap)
                    val arcSize = Size(size.width - inset * 2, size.height - inset * 2)
                    drawArc(
                        color = colors.surfaceContainerHighest,
                        startAngle = -90f,
                        sweepAngle = 360f,
                        useCenter = false,
                        topLeft = Offset(inset, inset),
                        size = arcSize,
                        style = Stroke(stroke, cap = StrokeCap.Round),
                    )
                    drawArc(
                        color = palette[index % palette.size],
                        startAngle = -90f,
                        sweepAngle = 360f * value.value,
                        useCenter = false,
                        topLeft = Offset(inset, inset),
                        size = arcSize,
                        style = Stroke(stroke, cap = StrokeCap.Round),
                    )
                }
            }
            Text("${(values.average() * 100).roundToInt()}%", style = MaterialTheme.typography.titleMedium)
        }
        if (showLegend) {
        Spacer(Modifier.height(Space.Cozy))
        Row(horizontalArrangement = Arrangement.spacedBy(Space.Compact)) {
            values.forEachIndexed { index, value ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(Space.Small).padding(end = Space.Hairline))
                    Text(
                        labels.getOrElse(index) { "Ring" } + " " + (value * 100).roundToInt() + "%",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.onSurfaceVariant,
                    )
                }
            }
        }
        }
    }
}

@Composable
fun ProgressListBackend(rows: List<ProgressRow>, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(Space.Compact)) {
        rows.forEach { row ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(row.label, Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
                Text(
                    row.caption.ifEmpty { (row.value.coerceIn(0f, 1f) * 100).roundToInt().toString() + "%" },
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.onSurfaceVariant,
                )
            }
            LinearProgressIndicator(progress = { row.value.coerceIn(0f, 1f) }, modifier = Modifier.fillMaxWidth())
        }
    }
}

@Composable
fun WizardCardBackend(steps: List<String>, current: Int, onStepChange: (Int) -> Unit, modifier: Modifier, canAdvance: (Int) -> Boolean, finishLabel: String, onFinish: () -> Unit, content: @Composable (Int) -> Unit) {
    val colors = MaterialTheme.colorScheme
    Surface(shape = MaterialTheme.shapes.largeIncreased, color = colors.surfaceContainerLow, modifier = modifier.fillMaxWidth()) {
        Column(Modifier.padding(Space.Roomy)) {
            StepIndicator(steps = steps, current = current)
            Spacer(Modifier.height(Space.Medium))
            Box(Modifier.fillMaxWidth().heightIn(min = 72.dp)) { content(current) }
            Spacer(Modifier.height(Space.Medium))
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (current > 0) {
                    TextButton(onClick = { onStepChange(clampStep(current, steps.size, -1)) }) { Text("Back") }
                }
                Spacer(Modifier.weight(1f))
                val last = current >= steps.lastIndex
                MorphButton(
                    onClick = { if (last) onFinish() else onStepChange(clampStep(current, steps.size, 1)) },
                    enabled = canAdvance(current),
                ) {
                    Text(if (last) finishLabel else "Next")
                }
            }
        }
    }
}
