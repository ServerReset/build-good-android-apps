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
import kotlin.math.max
import kotlin.math.roundToInt

/** Split by share weights; remainder distributed to first. Pure, tested. */
fun splitByShares(totalCents: Int, shares: List<Int>): List<Int> {
    val safe = shares.map { max(0, it) }
    val sum = safe.sum()
    if (sum == 0) return List(shares.size) { 0 }
    val total = max(0, totalCents)
    val base = safe.map { ((total.toLong() * it) / sum).toInt() }
    var rem = total - base.sum()
    val out = base.toMutableList()
    var i = 0
    while (rem > 0 && out.isNotEmpty()) { out[i % out.size] = out[i % out.size] + 1; rem--; i++ }
    return out
}

/** UV index label. Pure, tested. */
fun uvLabel(uv: Float): String = when {
    uv < 0f -> "Unknown"
    uv < 3f -> "Low"
    uv < 6f -> "Moderate"
    uv < 8f -> "High"
    uv < 11f -> "Very high"
    else -> "Extreme"
}

/** Simple moving average (window). Pure, tested. */
fun movingAverage(values: List<Float>, window: Int): List<Float> {
    val w = max(1, window)
    if (values.isEmpty()) return emptyList()
    return values.indices.map { i ->
        val start = max(0, i - w + 1)
        val slice = values.subList(start, i + 1)
        slice.sum() / slice.size
    }
}

/** Quota warning level. Pure, tested. */
fun quotaWarning(used: Long, total: Long): String {
    val pct = (quotaFraction(used, total) * 100).roundToInt()
    return when {
        total <= 0L -> "Unknown"
        pct >= 100 -> "Full"
        pct >= 90 -> "Critical"
        pct >= 75 -> "Warning"
        else -> "OK"
    }
}

/** Swim pace per 100m in seconds. Pure, tested. */
fun pacePer100mSec(distanceM: Float, seconds: Int): Int {
    val d = distanceM
    val s = max(0, seconds)
    if (d <= 0f) return 0
    return ((s * 100f) / d).roundToInt()
}

@Composable
fun ShareSplitCard(totalCents: Int, names: List<String>, shares: List<Int>, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    val parts = splitByShares(totalCents, shares)
    Surface(shape = MaterialTheme.shapes.large, color = colors.surfaceContainerLow, modifier = modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Text("Split ${formatCents(totalCents)}", style = MaterialTheme.typography.titleSmall)
            names.forEachIndexed { i, n -> Text("$n: ${formatCents(parts.getOrElse(i) { 0 })} (${shares.getOrElse(i){0}} sh)", style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant) }
        }
    }
}

@Composable
fun UvQuotaCard(uv: Float, used: Long, total: Long, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    Surface(shape = MaterialTheme.shapes.large, color = colors.surfaceContainerLow, modifier = modifier.fillMaxWidth()) {
        Row(Modifier.padding(16.dp), horizontalArrangement = Arrangement.SpaceBetween) {
            Column { Text("UV ${"%.1f".format(uv)}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold); Text(uvLabel(uv), style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant) }
            Column { Text(quotaWarning(used, total), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold); Text("storage", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant) }
        }
    }
}

@Composable
fun MovingAvgPaceCard(values: List<Float>, distanceM: Float, seconds: Int, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    val avg = movingAverage(values, 3)
    val pace = pacePer100mSec(distanceM, seconds)
    Surface(shape = MaterialTheme.shapes.large, color = colors.surfaceContainerLow, modifier = modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Text("MA(3): ${avg.takeLast(3).joinToString { "%.1f".format(it) }}", style = MaterialTheme.typography.bodyMedium)
            Text("Swim pace: ${pace}s / 100m", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
        }
    }
}
