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

/** Curve a score by adding points but clamp 0..100. Pure, tested. */
fun curvedScore(score: Int, curvePoints: Int): Int = (score + curvePoints).coerceIn(0, 100)

/** Days remaining until renewal (can be negative). Pure, tested. */
fun daysRemaining(nowEpochDay: Long, renewalEpochDay: Long): Long = renewalEpochDay - nowEpochDay

/** Simple line diff stats. Pure, tested. */
data class DiffStats(val added: Int, val removed: Int, val unchanged: Int)
fun diffStats(oldLines: List<String>, newLines: List<String>) : DiffStats = diffStatsBackend(oldLines = oldLines, newLines = newLines)

/** Display-safe URL (strip scheme, trim trailing slash, ellipsis). Pure, tested. */
fun displayUrl(url: String, maxLen: Int = 40) : String = displayUrlBackend(url = url, maxLen = maxLen)

/** Capacity headroom percent. Pure, tested. */
fun headroomPercent(used: Int, capacity: Int) : Int = headroomPercentBackend(used = used, capacity = capacity)

@Composable
fun CurveCard(score: Int, curve: Int, modifier: Modifier = Modifier) = CurveCardBackend(score = score, curve = curve, modifier = modifier)

@Composable
fun RenewalDiffCard(nowDay: Long, renewalDay: Long, old: List<String>, new: List<String>, modifier: Modifier = Modifier) = RenewalDiffCardBackend(nowDay = nowDay, renewalDay = renewalDay, old = old, new = new, modifier = modifier)

@Composable
fun UrlHeadroomCard(url: String, used: Int, capacity: Int, modifier: Modifier = Modifier) = UrlHeadroomCardBackend(url = url, used = used, capacity = capacity, modifier = modifier)

// Backends: the bodies behind the one-line presets above.

@Composable
fun CurveCardBackend(score: Int, curve: Int, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    Surface(shape = MaterialTheme.shapes.large, color = colors.surfaceContainerLow, modifier = modifier.fillMaxWidth()) {
        Row(Modifier.padding(Space.Roomy), horizontalArrangement = Arrangement.SpaceBetween) {
            Column { Text("Score $score", style = MaterialTheme.typography.bodyMedium); Text("Curve +$curve", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant) }
            Text("${curvedScore(score, curve)}", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = colors.primary)
        }
    }
}

@Composable
fun RenewalDiffCardBackend(nowDay: Long, renewalDay: Long, old: List<String>, new: List<String>, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    val d = daysRemaining(nowDay, renewalDay)
    val ds = diffStats(old, new)
    Surface(shape = MaterialTheme.shapes.large, color = colors.surfaceContainerLow, modifier = modifier.fillMaxWidth()) {
        Column(Modifier.padding(Space.Roomy)) {
            Text(if (d >= 0) "$d days until renewal" else "${-d} days overdue", style = MaterialTheme.typography.titleSmall, color = if (d < 0) colors.error else colors.primary)
            Spacer(Modifier.height(Space.Cozy))
            Text("Diff +${ds.added} -${ds.removed} =${ds.unchanged}", style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
        }
    }
}

@Composable
fun UrlHeadroomCardBackend(url: String, used: Int, capacity: Int, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    val hr = headroomPercent(used, capacity)
    Surface(shape = MaterialTheme.shapes.large, color = colors.surfaceContainerLow, modifier = modifier.fillMaxWidth()) {
        Column(Modifier.padding(Space.Roomy)) {
            Text(displayUrl(url), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
            Spacer(Modifier.height(Space.Snug))
            Text("Headroom $hr% ($used/$capacity)", style = MaterialTheme.typography.labelSmall, color = if (hr < 20) colors.error else colors.onSurfaceVariant)
        }
    }
}

// Backends: the bodies behind the one-line presets above.

fun diffStatsBackend(oldLines: List<String>, newLines: List<String>) : DiffStats {
    val old = oldLines.toMutableList()
    var removed = 0
    var unchanged = 0
    for (line in newLines) {
        val idx = old.indexOf(line)
        if (idx >= 0) { unchanged++; old.removeAt(idx) } else { /* added */ }
    }
    val added = newLines.size - unchanged
    removed = old.size
    return DiffStats(added = added, removed = removed, unchanged = unchanged)
}

fun displayUrlBackend(url: String, maxLen: Int) : String {
    val stripped = url.trim().removePrefix("https://").removePrefix("http://").trimEnd('/')
    return middleEllipsis(stripped, maxLen)
}

fun headroomPercentBackend(used: Int, capacity: Int) : Int {
    if (capacity <= 0) return 0
    val free = (capacity - used).coerceIn(0, capacity)
    return ((free * 100f) / capacity).roundToInt()
}
