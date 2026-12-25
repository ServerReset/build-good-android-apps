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

/** Latency quality label. Pure, tested. */
fun latencyLabel(ms: Int) : String = latencyLabelBackend(ms = ms)

/** Chunk count for a byte size. Pure, tested. */
fun chunkCount(totalBytes: Long, chunkBytes: Int) : Int = chunkCountBackend(totalBytes = totalBytes, chunkBytes = chunkBytes)

/** Milestones remaining count. Pure, tested. */
fun milestonesRemaining(done: Int, total: Int): Int = (max(0, total) - max(0, done)).coerceAtLeast(0)

/** Self-consumption percent. Pure, tested. */
fun selfConsumptionPercent(solarKwh: Float, usedKwh: Float) : Int = selfConsumptionPercentBackend(solarKwh = solarKwh, usedKwh = usedKwh)

/** Initials from email/name. Pure, tested. */
fun initialsFromEmail(email: String) : String = initialsFromEmailBackend(email = email)

@Composable
fun LatencyChunksCard(ms: Int, totalBytes: Long, chunkBytes: Int, modifier: Modifier = Modifier) = LatencyChunksCardBackend(ms = ms, totalBytes = totalBytes, chunkBytes = chunkBytes, modifier = modifier)

@Composable
fun SolarMilestoneCard(solarKwh: Float, usedKwh: Float, done: Int, total: Int, modifier: Modifier = Modifier) = SolarMilestoneCardBackend(solarKwh = solarKwh, usedKwh = usedKwh, done = done, total = total, modifier = modifier)

@Composable
fun InitialsCard(emails: List<String>, modifier: Modifier = Modifier) = InitialsCardBackend(emails = emails, modifier = modifier)

// Backends: the bodies behind the one-line presets above.

@Composable
fun LatencyChunksCardBackend(ms: Int, totalBytes: Long, chunkBytes: Int, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    Surface(shape = MaterialTheme.shapes.large, color = colors.surfaceContainerLow, modifier = modifier.fillMaxWidth()) {
        Row(Modifier.padding(Space.Roomy), horizontalArrangement = Arrangement.SpaceBetween) {
            Column { Text("${ms}ms ${latencyLabel(ms)}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold); Text("latency", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant) }
            Column { Text("${chunkCount(totalBytes, chunkBytes)} chunks", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold); Text("of ${chunkBytes / 1024} KB", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant) }
        }
    }
}

@Composable
fun SolarMilestoneCardBackend(solarKwh: Float, usedKwh: Float, done: Int, total: Int, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    Surface(shape = MaterialTheme.shapes.large, color = colors.surfaceContainerLow, modifier = modifier.fillMaxWidth()) {
        Column(Modifier.padding(Space.Roomy)) {
            Text("Self-consumption ${selfConsumptionPercent(solarKwh, usedKwh)}%", style = MaterialTheme.typography.titleSmall)
            Text("${milestonesRemaining(done, total)} milestones remaining", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
        }
    }
}

@Composable
fun InitialsCardBackend(emails: List<String>, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    Surface(shape = MaterialTheme.shapes.large, color = colors.surfaceContainerLow, modifier = modifier.fillMaxWidth()) {
        Column(Modifier.padding(Space.Roomy), verticalArrangement = Arrangement.spacedBy(Space.Snug)) {
            emails.forEach { e -> Text("$e -> ${initialsFromEmail(e)}", style = MaterialTheme.typography.bodySmall) }
        }
    }
}

// Backends: the bodies behind the one-line presets above.

fun chunkCountBackend(totalBytes: Long, chunkBytes: Int) : Int {
    val total = max(0L, totalBytes)
    val chunk = max(1, chunkBytes)
    return ceil(total.toDouble() / chunk.toDouble()).toInt()
}

fun selfConsumptionPercentBackend(solarKwh: Float, usedKwh: Float) : Int {
    val solar = max(0f, solarKwh)
    val used = max(0f, usedKwh)
    if (solar <= 0f) return 0
    return ((minOf(solar, used) / solar) * 100f).roundToInt().coerceIn(0, 100)
}

fun initialsFromEmailBackend(email: String) : String {
    val local = email.trim().substringBefore('@')
    val parts = local.split(Regex("[^A-Za-z0-9]+")).filter { it.isNotBlank() }
    val initials = parts.take(2).mapNotNull { it.firstOrNull()?.uppercaseChar() }.joinToString("")
    return initials.ifEmpty { "?" }
}

// Backends: the bodies behind the one-line presets above.

fun latencyLabelBackend(ms: Int) : String = when {
    ms < 0 -> "Unknown"
    ms <= 50 -> "Great"
    ms <= 100 -> "Good"
    ms <= 200 -> "Fair"
    else -> "Poor"
}
