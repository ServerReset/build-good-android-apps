package com.lordreset.fnb58.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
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

/** Battery cycle health estimate. Pure, tested. */
data class CycleEstimate(val remainingPercent: Int, val label: String)
fun cycleEstimate(cycles: Int, ratedCycles: Int = 500) : CycleEstimate = cycleEstimateBackend(cycles = cycles, ratedCycles = ratedCycles)

/** Download ETA in seconds. Pure, tested. */
fun etaSeconds(remainingBytes: Long, bytesPerSecond: Long) : Long = etaSecondsBackend(remainingBytes = remainingBytes, bytesPerSecond = bytesPerSecond)

/** Human ETA label. Pure, tested. */
fun etaLabel(seconds: Long) : String = etaLabelBackend(seconds = seconds)

/** Calendar agenda row model. */
data class AgendaEvent(val time: String, val title: String, val location: String? = null)

/** Groups agenda events by non-blank time prefix hour (simple). Pure, tested. */
fun agendaByHour(events: List<AgendaEvent>): Map<String, List<AgendaEvent>> =
    events.groupBy { it.time.substringBefore(":").trim().ifEmpty { "?" } }

/** Dedupe recent searches preserving newest-first. Pure, tested. */
fun dedupeRecent(items: List<String>, maxItems: Int = 10) : List<String> = dedupeRecentBackend(items = items, maxItems = maxItems)

/** Tone for status label. Pure, tested. */
fun statusTone(text: String) : String = statusToneBackend(text = text)

/** Cycle/ETA card. */
@Composable
fun CycleEtaCard(cycles: Int, remainingBytes: Long, bytesPerSecond: Long, modifier: Modifier = Modifier) = CycleEtaCardBackend(cycles = cycles, remainingBytes = remainingBytes, bytesPerSecond = bytesPerSecond, modifier = modifier)

/** Agenda list. */
@Composable
fun AgendaList(events: List<AgendaEvent>, modifier: Modifier = Modifier) = AgendaListBackend(events = events, modifier = modifier)

/** Recent searches card. */
@Composable
fun RecentSearches(items: List<String>, modifier: Modifier = Modifier) = RecentSearchesBackend(items = items, modifier = modifier)

/** Status tone row. */
@Composable
fun StatusToneRow(statuses: List<String>, modifier: Modifier = Modifier) = StatusToneRowBackend(statuses = statuses, modifier = modifier)

// Backends: the bodies behind the one-line presets above.

@Composable
fun CycleEtaCardBackend(cycles: Int, remainingBytes: Long, bytesPerSecond: Long, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    val c = cycleEstimate(cycles)
    Surface(shape = MaterialTheme.shapes.large, color = colors.surfaceContainerLow, modifier = modifier.fillMaxWidth()) {
        Column(Modifier.padding(Space.Roomy)) {
            Text("Battery cycles: $cycles", style = MaterialTheme.typography.titleSmall)
            Text("${c.remainingPercent}% remaining · ${c.label}", style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
            Spacer(Modifier.height(Space.Small))
            Text("Download ETA: ${etaLabel(etaSeconds(remainingBytes, bytesPerSecond))}", style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
fun AgendaListBackend(events: List<AgendaEvent>, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    Surface(shape = MaterialTheme.shapes.large, color = colors.surfaceContainerLow, modifier = modifier.fillMaxWidth()) {
        Column(Modifier.padding(Space.Roomy), verticalArrangement = Arrangement.spacedBy(Space.Small)) {
            Text("Today's agenda", style = MaterialTheme.typography.titleSmall)
            events.forEach { e ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(e.time, style = MaterialTheme.typography.labelMedium, color = colors.primary)
                    Spacer(Modifier.width(Space.Compact))
                    Column(Modifier.weight(1f)) {
                        Text(e.title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                        if (!e.location.isNullOrBlank()) Text(e.location, style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
                    }
                }
            }
        }
    }
}

@Composable
fun RecentSearchesBackend(items: List<String>, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    val clean = dedupeRecent(items)
    Column(modifier.fillMaxWidth()) {
        Text("Recent searches", style = MaterialTheme.typography.titleSmall)
        Spacer(Modifier.height(Space.Small))
        clean.forEach { s ->
            Surface(shape = MaterialTheme.shapes.small, color = colors.surfaceContainerHigh, modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp)) {
                Text(s, modifier = Modifier.padding(Space.Compact), style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

@Composable
fun StatusToneRowBackend(statuses: List<String>, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(Space.Small)) {
        statuses.forEach { s ->
            val tone = statusTone(s)
            val bg = when (tone) { "positive" -> colors.primaryContainer; "warning" -> colors.tertiaryContainer; "negative" -> colors.errorContainer; else -> colors.surfaceContainerHigh }
            Surface(shape = MaterialTheme.shapes.small, color = bg) {
                Text(s, modifier = Modifier.padding(horizontal = Space.Compact, vertical = Space.Cozy), style = MaterialTheme.typography.labelSmall)
            }
        }
    }
}

// Backends: the bodies behind the one-line presets above.

fun cycleEstimateBackend(cycles: Int, ratedCycles: Int) : CycleEstimate {
    val rated = max(1, ratedCycles)
    val used = max(0, cycles)
    val remaining = ((1f - (used.toFloat() / rated.toFloat())) * 100f).roundToInt().coerceIn(0, 100)
    val label = when {
        remaining >= 80 -> "Healthy"
        remaining >= 50 -> "Aging"
        remaining > 0 -> "Low"
        else -> "End of life"
    }
    return CycleEstimate(remaining, label)
}

fun etaSecondsBackend(remainingBytes: Long, bytesPerSecond: Long) : Long {
    if (bytesPerSecond <= 0L) return Long.MAX_VALUE
    val rem = max(0L, remainingBytes)
    return ceil(rem.toDouble() / bytesPerSecond.toDouble()).toLong()
}

fun etaLabelBackend(seconds: Long) : String {
    if (seconds == Long.MAX_VALUE) return "unknown"
    val s = max(0L, seconds)
    val m = s / 60
    val r = s % 60
    return when {
        s == 0L -> "done"
        m == 0L -> "${r}s"
        m < 60 -> "${m}m ${r}s"
        else -> "${m / 60}h ${m % 60}m"
    }
}

fun dedupeRecentBackend(items: List<String>, maxItems: Int) : List<String> {
    val out = mutableListOf<String>()
    val seen = linkedSetOf<String>()
    for (item in items) {
        val clean = item.trim()
        if (clean.isEmpty()) continue
        val key = clean.lowercase()
        if (seen.add(key)) out.add(clean)
        if (out.size >= max(0, maxItems)) break
    }
    return out
}

// Backends: the bodies behind the one-line presets above.

fun statusToneBackend(text: String) : String = when (text.lowercase().trim()) {
    "active", "online", "success", "paid", "done" -> "positive"
    "pending", "warning", "degraded", "paused" -> "warning"
    "failed", "error", "offline", "cancelled" -> "negative"
    else -> "neutral"
}
