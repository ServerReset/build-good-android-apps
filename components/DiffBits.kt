package com.lordreset.fnb58.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp

/** What a diff line is: unchanged context, an addition or a removal. */
enum class DiffKind { CONTEXT, ADDED, REMOVED }

/** One line of a diff. */
data class DiffLine(val kind: DiffKind, val text: String)

/** Counts of added and removed lines - what "＋12 −3" shows. Pure, tested. */
fun diffCounts(lines: List<DiffLine>): Pair<Int, Int> =
    lines.count { it.kind == DiffKind.ADDED } to lines.count { it.kind == DiffKind.REMOVED }

/**
 * A unified diff: monospace lines with a +/-/space gutter, additions in the
 * primary tone and removals in the error tone, one line each (ellipsized).
 */
@Composable
fun DiffBlock(lines: List<DiffLine>, modifier: Modifier = Modifier) = DiffBlockBackend(lines = lines, modifier = modifier)

/** A review summary: the average, the star row and how many votes per star. */
@Composable
fun RatingSummary(
    average: Float,
    distribution: List<Int>,
    modifier: Modifier = Modifier,
) = RatingSummaryBackend(average = average, distribution = distribution, modifier = modifier)

/** A multi-segment ring (storage, categories): each segment's arc, gapped. */
@Composable
fun SegmentedRing(
    values: List<Float>,
    modifier: Modifier = Modifier,
    ringWidth: androidx.compose.ui.unit.Dp = Space.Trim,
    center: @Composable () -> Unit = {},
) = SegmentedRingBackend(values = values, modifier = modifier, ringWidth = ringWidth, center = center)

// Backends: the bodies behind the one-line presets above.

@Composable
fun DiffBlockBackend(lines: List<DiffLine>, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    val (added, removed) = diffCounts(lines)
    Surface(shape = MaterialTheme.shapes.medium, color = colors.surfaceContainerHighest, modifier = modifier.fillMaxWidth()) {
        Column(Modifier.padding(vertical = Space.Cozy)) {
            Row(Modifier.padding(horizontal = Space.Medium, vertical = Space.Tiny)) {
                Text(
                    "diff",
                    Modifier.weight(1f),
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace),
                    color = colors.onSurfaceVariant,
                )
                Text(
                    "+$added  −$removed",
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace),
                    color = colors.onSurfaceVariant,
                )
            }
            lines.forEach { line ->
                val (bg, fg, mark) = when (line.kind) {
                    DiffKind.CONTEXT -> Triple(colors.surfaceContainerHighest, colors.onSurfaceVariant, " ")
                    DiffKind.ADDED -> Triple(colors.primaryContainer.copy(alpha = 0.5f), colors.onSurface, "+")
                    DiffKind.REMOVED -> Triple(colors.errorContainer.copy(alpha = 0.5f), colors.onSurface, "−")
                }
                Row(Modifier.fillMaxWidth().background(bg).padding(horizontal = Space.Medium, vertical = Space.Hairline)) {
                    Text(
                        mark,
                        Modifier.width(Space.Trim),
                        style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                        color = fg,
                    )
                    Text(
                        line.text,
                        style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                        color = fg,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

@Composable
fun RatingSummaryBackend(average: Float, distribution: List<Int>, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    val total = distribution.sum().coerceAtLeast(1)
    Row(modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("%.1f".format(average), style = MaterialTheme.typography.displaySmall.copy(fontFeatureSettings = "tnum"))
            Text("$total votes", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
        }
        Spacer(Modifier.width(Space.Roomy))
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            distribution.forEachIndexed { index, count ->
                val stars = distribution.size - index
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("$stars", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
                    Spacer(Modifier.width(Space.Snug))
                    Box(Modifier.weight(1f).height(Space.Cozy).background(colors.surfaceContainerHighest, MaterialTheme.shapes.extraSmall)) {
                        Box(
                            Modifier
                                .fillMaxSize(fraction = count.toFloat() / total)
                                .background(if (stars >= average.toInt()) colors.primary else colors.primary.copy(alpha = 0.55f)),
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SegmentedRingBackend(values: List<Float>, modifier: Modifier, ringWidth: androidx.compose.ui.unit.Dp, center: @Composable () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val palette = listOf(colors.primary, colors.secondary, colors.tertiary, colors.error, colors.primaryContainer)
    val shares = segmentShares(values)
    Box(modifier.size(140.dp), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val stroke = ringWidth.toPx()
            var start = -90f
            shares.forEachIndexed { index, share ->
                if (share > 0f) {
                    drawArc(
                        color = palette[index % palette.size],
                        startAngle = start,
                        sweepAngle = (share * 360f - 4f).coerceAtLeast(1f),
                        useCenter = false,
                        topLeft = Offset(stroke / 2, stroke / 2),
                        size = Size(size.width - stroke, size.height - stroke),
                        style = Stroke(stroke, cap = StrokeCap.Round),
                    )
                }
                start += share * 360f
            }
        }
        center()
    }
}
