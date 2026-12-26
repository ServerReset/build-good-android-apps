package com.lordreset.fnb58.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlin.math.ceil
import kotlin.math.max
import kotlin.math.roundToInt

/** Score needed on final to reach target. Pure, tested. */
fun neededOnFinal(currentAvg: Float, finalWeightPercent: Float, target: Float): Float {
    val w = (finalWeightPercent / 100f).coerceIn(0.01f, 1f)
    val needed = (target - currentAvg * (1f - w)) / w
    return needed
}

/** Wind chill label (simple). Pure, tested. */
fun windChillLabel(tempC: Float, windKmh: Float): String {
    val t = tempC
    val w = max(0f, windKmh)
    // simple wind chill approximation for cold conditions
    val wc = if (t <= 10f && w > 4.8f) 13.12f + 0.6215f * t - 11.37f * Math.pow(w.toDouble(), 0.16).toFloat() + 0.3965f * t * Math.pow(w.toDouble(), 0.16).toFloat() else t
    return when {
        wc <= -28f -> "Extreme"
        wc <= -20f -> "Very cold"
        wc <= -10f -> "Cold"
        wc <= 0f -> "Chilly"
        else -> "Mild"
    }
}

/** Basename of a path. Pure, tested. */
fun basename(path: String): String = path.trimEnd('/', '\\').substringAfterLast('/').substringAfterLast('\\').ifEmpty { path }

/** Path depth (segments). Pure, tested. */
fun pathDepth(path: String): Int = path.trim('/','\\').split('/', '\\').filter { it.isNotBlank() }.size

/** Count booking conflicts (overlaps) in interval list. Pure, tested. */
fun conflictCount(intervals: List<Pair<Int, Int>>): Int {
    val sorted = intervals.map { (a,b) -> minOf(a,b) to maxOf(a,b) }.sortedBy { it.first }
    var conflicts = 0
    var end = Int.MIN_VALUE
    for ((s,e) in sorted) {
        if (s < end) conflicts++ else end = e
        if (e > end) end = e
    }
    return conflicts
}

@Composable
fun ExamCard(currentAvg: Float, finalWeight: Float, target: Float, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    val need = neededOnFinal(currentAvg, finalWeight, target)
    Surface(shape = MaterialTheme.shapes.large, color = colors.surfaceContainerLow, modifier = modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Text("Need %.1f%% on final".format(need), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = if (need > 100f) colors.error else colors.primary)
            Text("Current ${"%.1f".format(currentAvg)}% · final weight ${"%.0f".format(finalWeight)}% · target ${"%.0f".format(target)}%", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
        }
    }
}

@Composable
fun WindPathCard(tempC: Float, windKmh: Float, path: String, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    Surface(shape = MaterialTheme.shapes.large, color = colors.surfaceContainerLow, modifier = modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Text("Wind chill: ${windChillLabel(tempC, windKmh)}", style = MaterialTheme.typography.titleSmall)
            Text("${basename(path)} (depth ${pathDepth(path)})", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
        }
    }
}

@Composable
fun ConflictCard(intervals: List<Pair<Int, Int>>, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    val c = conflictCount(intervals)
    Surface(shape = MaterialTheme.shapes.large, color = colors.surfaceContainerLow, modifier = modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Text("$c conflicts", style = MaterialTheme.typography.titleSmall, color = if (c > 0) colors.error else colors.primary)
            Text("${intervals.size} bookings", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
        }
    }
}
