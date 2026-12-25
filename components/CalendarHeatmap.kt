package com.lordreset.fnb58.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.lordreset.fnb58.ui.theme.StudioShape
import kotlin.math.roundToInt

/**
 * Intensity bucket 0..4 for [count] against the busiest cell [max]: zero is
 * empty, anything else at least level 1. Pure, so it is unit-tested.
 */
fun heatLevel(count: Int, max: Int) : Int = heatLevelBackend(count = count, max = max)

/**
 * A contribution-style heat grid (weeks across, days down): one rounded cell
 * per day, shaded by [heatLevel]. A Canvas would need text/legend plumbing;
 * this is plain boxes and therefore cheap at any size.
 */
@Composable
fun CalendarHeatmap(counts: List<Int>, modifier: Modifier = Modifier, weeks: Int = 10) = CalendarHeatmapBackend(counts = counts, modifier = modifier, weeks = weeks)

// Backends: the bodies behind the one-line presets above.

@Composable
fun CalendarHeatmapBackend(counts: List<Int>, modifier: Modifier, weeks: Int) {
    val colors = MaterialTheme.colorScheme
    val max = counts.maxOrNull() ?: 0
    val cellShape = RoundedCornerShape(StudioShape.Hairline)
    fun cellColor(level: Int) = when (level) {
        0 -> colors.surfaceContainerHigh
        1 -> colors.primary.copy(alpha = 0.25f)
        2 -> colors.primary.copy(alpha = 0.45f)
        3 -> colors.primary.copy(alpha = 0.7f)
        else -> colors.primary
    }
    Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(Space.Snug)) {
        for (week in 0 until weeks) {
            Column(verticalArrangement = Arrangement.spacedBy(Space.Snug)) {
                for (day in 0 until 7) {
                    val index = week * 7 + day
                    val count = counts.getOrElse(index) { 0 }
                    Box(Modifier.size(Space.Trim).background(cellColor(heatLevel(count, max)), cellShape))
                }
            }
        }
    }
    Spacer(Modifier.height(Space.Snug))
}

// Backends: the bodies behind the one-line presets above.

fun heatLevelBackend(count: Int, max: Int) : Int {
    if (count <= 0 || max <= 0) return 0
    return ((count.toFloat() / max) * 4f).roundToInt().coerceIn(1, 4)
}
