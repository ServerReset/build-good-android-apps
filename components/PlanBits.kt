package com.lordreset.fnb58.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Checkbox
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlin.math.max
import kotlin.math.roundToInt

/** Milestone completion percent. Pure, tested. */
fun milestonePercent(done: Int, total: Int) : Int = milestonePercentBackend(done = done, total = total)

/** Severity mapping. Pure, tested. */
enum class Severity { INFO, WARN, CRITICAL }
fun severityFromCode(code: Int) : Severity = severityFromCodeBackend(code = code)

/** Storage breakdown row. */
data class StorageSlice(val label: String, val bytes: Long)

/** Percent for a slice. Pure, tested. */
fun slicePercent(bytes: Long, totalBytes: Long) : Int = slicePercentBackend(bytes = bytes, totalBytes = totalBytes)

/** Meeting agenda duration label. Pure, tested. */
fun durationLabel(minutes: Int) : String = durationLabelBackend(minutes = minutes)

/** Milestone checklist card. */
@Composable
fun MilestoneCard(title: String, items: List<Pair<String, Boolean>>, onToggle: (Int, Boolean) -> Unit, modifier: Modifier = Modifier) = MilestoneCardBackend(title = title, items = items, onToggle = onToggle, modifier = modifier)

/** Severity banner. */
@Composable
fun SeverityBanner(code: Int, message: String, modifier: Modifier = Modifier) = SeverityBannerBackend(code = code, message = message, modifier = modifier)

/** Storage breakdown card. */
@Composable
fun StorageBreakdown(slices: List<StorageSlice>, modifier: Modifier = Modifier) = StorageBreakdownBackend(slices = slices, modifier = modifier)

/** Meeting agenda. */
@Composable
fun AgendaCard(items: List<Pair<String, Int>>, modifier: Modifier = Modifier) = AgendaCardBackend(items = items, modifier = modifier)

/** Empty/search state card. */
@Composable
fun EmptyStateCard(title: String, body: String, action: String, modifier: Modifier = Modifier) = EmptyStateCardBackend(title = title, body = body, action = action, modifier = modifier)

// Backends: the bodies behind the one-line presets above.

@Composable
fun MilestoneCardBackend(title: String, items: List<Pair<String, Boolean>>, onToggle: (Int, Boolean) -> Unit, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    val done = items.count { it.second }
    val pct = milestonePercent(done, items.size)
    Surface(shape = MaterialTheme.shapes.large, color = colors.surfaceContainerLow, modifier = modifier.fillMaxWidth()) {
        Column(Modifier.padding(Space.Roomy)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Text("$pct%", style = MaterialTheme.typography.labelMedium, color = colors.primary)
            }
            Spacer(Modifier.height(Space.Small))
            LinearProgressIndicator(progress = { pct / 100f }, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(Space.Small))
            items.forEachIndexed { i, (label, checked) ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = checked, onCheckedChange = { onToggle(i, it) })
                    Text(label, style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}

@Composable
fun SeverityBannerBackend(code: Int, message: String, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    val sev = severityFromCode(code)
    val (bg, fg, label) = when (sev) {
        Severity.INFO -> Triple(colors.primaryContainer, colors.onPrimaryContainer, "INFO")
        Severity.WARN -> Triple(colors.tertiaryContainer, colors.onTertiaryContainer, "WARN")
        Severity.CRITICAL -> Triple(colors.errorContainer, colors.onErrorContainer, "CRITICAL")
    }
    Surface(shape = MaterialTheme.shapes.medium, color = bg, modifier = modifier.fillMaxWidth()) {
        Row(Modifier.padding(Space.Medium), verticalAlignment = Alignment.CenterVertically) {
            Text(label, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = fg)
            Spacer(Modifier.width(Space.Compact))
            Text(message, style = MaterialTheme.typography.bodySmall, color = fg)
        }
    }
}

@Composable
fun StorageBreakdownBackend(slices: List<StorageSlice>, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    val total = slices.sumOf { max(0L, it.bytes) }.coerceAtLeast(1L)
    Surface(shape = MaterialTheme.shapes.large, color = colors.surfaceContainerLow, modifier = modifier.fillMaxWidth()) {
        Column(Modifier.padding(Space.Roomy)) {
            Text("Storage", style = MaterialTheme.typography.titleSmall)
            Spacer(Modifier.height(Space.Small))
            slices.forEach { s ->
                val pct = slicePercent(s.bytes, total)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(s.label, style = MaterialTheme.typography.bodySmall)
                    Text("${formatBytes(s.bytes)} ($pct%)", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
                }
                LinearProgressIndicator(progress = { pct / 100f }, modifier = Modifier.fillMaxWidth().height(Space.Cozy))
                Spacer(Modifier.height(Space.Cozy))
            }
        }
    }
}

@Composable
fun AgendaCardBackend(items: List<Pair<String, Int>>, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    Surface(shape = MaterialTheme.shapes.large, color = colors.surfaceContainerLow, modifier = modifier.fillMaxWidth()) {
        Column(Modifier.padding(Space.Roomy)) {
            Text("Agenda", style = MaterialTheme.typography.titleSmall)
            Spacer(Modifier.height(Space.Small))
            items.forEach { (title, mins) ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(title, style = MaterialTheme.typography.bodySmall)
                    Text(durationLabel(mins), style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
                }
                Spacer(Modifier.height(Space.Snug))
            }
            Text("Total ${durationLabel(items.sumOf { max(0, it.second) })}", style = MaterialTheme.typography.labelMedium, color = colors.primary)
        }
    }
}

@Composable
fun EmptyStateCardBackend(title: String, body: String, action: String, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    Surface(shape = MaterialTheme.shapes.large, color = colors.surfaceContainerLow, modifier = modifier.fillMaxWidth()) {
        Column(Modifier.padding(Space.Wide), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(Space.Cozy))
            Text(body, style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
            Spacer(Modifier.height(Space.Compact))
            Surface(shape = MaterialTheme.shapes.small, color = colors.primaryContainer) {
                Text(action, modifier = Modifier.padding(horizontal = Space.Trim, vertical = Space.Small), style = MaterialTheme.typography.labelLarge, color = colors.onPrimaryContainer)
            }
        }
    }
}

// Backends: the bodies behind the one-line presets above.

fun milestonePercentBackend(done: Int, total: Int) : Int {
    if (total <= 0) return 0
    val d = done.coerceIn(0, total)
    return ((d * 100f) / total).roundToInt()
}

fun slicePercentBackend(bytes: Long, totalBytes: Long) : Int {
    if (totalBytes <= 0L) return 0
    val b = max(0L, bytes)
    return ((b * 100f) / totalBytes).roundToInt().coerceIn(0, 100)
}

fun durationLabelBackend(minutes: Int) : String {
    val m = max(0, minutes)
    val h = m / 60
    val rem = m % 60
    return when {
        h == 0 -> "${rem}m"
        rem == 0 -> "${h}h"
        else -> "${h}h ${rem}m"
    }
}

// Backends: the bodies behind the one-line presets above.

fun severityFromCodeBackend(code: Int) : Severity = when {
    code >= 500 -> Severity.CRITICAL
    code >= 400 -> Severity.WARN
    else -> Severity.INFO
}
