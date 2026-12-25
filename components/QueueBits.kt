package com.lordreset.fnb58.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlin.math.max
import kotlin.math.roundToInt

/** Download queue item state. */
enum class DownloadState { QUEUED, RUNNING, DONE, FAILED }

/** Progress 0..1 clamped. Pure, tested. */
fun downloadProgress(downloaded: Long, total: Long) : Float = downloadProgressBackend(downloaded = downloaded, total = total)

/** Queue summary counts. Pure, tested. */
data class QueueSummary(val queued: Int, val running: Int, val done: Int, val failed: Int)
fun summarizeQueue(states: List<DownloadState>) : QueueSummary = summarizeQueueBackend(states = states)

/** Filter log lines by level. Pure, tested. */
fun filterLogs(lines: List<Pair<String, String>>, minLevel: String) : List<Pair<String, String>> = filterLogsBackend(lines = lines, minLevel = minLevel)


/** Download row. */
@Composable
fun DownloadRow(name: String, downloaded: Long, total: Long, state: DownloadState, modifier: Modifier = Modifier) = DownloadRowBackend(name = name, downloaded = downloaded, total = total, state = state, modifier = modifier)

/** Queue summary card. */
@Composable
fun QueueSummaryCard(summary: QueueSummary, modifier: Modifier = Modifier) = QueueSummaryCardBackend(summary = summary, modifier = modifier)

/** Permission rationale card. */
@Composable
fun PermissionRationale(title: String, reason: String, onAllow: () -> Unit, onDeny: () -> Unit, modifier: Modifier = Modifier) = PermissionRationaleBackend(title = title, reason = reason, onAllow = onAllow, onDeny = onDeny, modifier = modifier)

/** Release note card. */
@Composable
fun ReleaseNoteCard(version: String, notes: List<String>, modifier: Modifier = Modifier) = ReleaseNoteCardBackend(version = version, notes = notes, modifier = modifier)

/** Error log list. */
@Composable
fun LogList(lines: List<Pair<String, String>>, modifier: Modifier = Modifier) = LogListBackend(lines = lines, modifier = modifier)

// Backends: the bodies behind the one-line presets above.

@Composable
fun DownloadRowBackend(name: String, downloaded: Long, total: Long, state: DownloadState, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    val p = downloadProgress(downloaded, total)
    Column(modifier.fillMaxWidth().padding(vertical = Space.Cozy)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(name, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
            Text(state.name.lowercase().replaceFirstChar { it.uppercase() }, style = MaterialTheme.typography.labelSmall, color = when(state){DownloadState.FAILED->colors.error; DownloadState.DONE->colors.primary; else->colors.onSurfaceVariant})
        }
        Spacer(Modifier.height(Space.Snug))
        LinearProgressIndicator(progress = { p }, modifier = Modifier.fillMaxWidth())
        Text("${(p*100).roundToInt()}% · ${formatBytes(downloaded)} / ${formatBytes(total)}", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
    }
}

@Composable
fun QueueSummaryCardBackend(summary: QueueSummary, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    Surface(shape = MaterialTheme.shapes.large, color = colors.surfaceContainerLow, modifier = modifier.fillMaxWidth()) {
        Row(Modifier.padding(Space.Roomy), horizontalArrangement = Arrangement.SpaceEvenly) {
            listOf("Queued" to summary.queued, "Running" to summary.running, "Done" to summary.done, "Failed" to summary.failed).forEach { (k,v) ->
                Column(horizontalAlignment = Alignment.CenterHorizontally) { Text("$v", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold); Text(k, style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant) }
            }
        }
    }
}

@Composable
fun PermissionRationaleBackend(title: String, reason: String, onAllow: () -> Unit, onDeny: () -> Unit, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    Surface(shape = MaterialTheme.shapes.large, color = colors.surfaceContainerLow, modifier = modifier.fillMaxWidth()) {
        Column(Modifier.padding(Space.Roomy)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(Space.Cozy))
            Text(reason, style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
            Spacer(Modifier.height(Space.Compact))
            Row(horizontalArrangement = Arrangement.spacedBy(Space.Small)) {
                TextButton(onClick = onDeny) { Text("Not now") }
                TextButton(onClick = onAllow) { Text("Allow") }
            }
        }
    }
}

@Composable
fun ReleaseNoteCardBackend(version: String, notes: List<String>, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    Surface(shape = MaterialTheme.shapes.large, color = colors.surfaceContainerLow, modifier = modifier.fillMaxWidth()) {
        Column(Modifier.padding(Space.Roomy)) {
            Text("What's new in $version", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(Space.Small))
            notes.forEach { n -> Text("• $n", style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant) }
        }
    }
}

@Composable
fun LogListBackend(lines: List<Pair<String, String>>, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    Surface(shape = MaterialTheme.shapes.medium, color = colors.surfaceContainerLow, modifier = modifier.fillMaxWidth()) {
        Column(Modifier.padding(Space.Medium), verticalArrangement = Arrangement.spacedBy(Space.Snug)) {
            lines.forEach { (lvl, msg) ->
                val c = when(lvl.uppercase()) { "ERROR" -> colors.error; "WARN" -> colors.tertiary; else -> colors.onSurfaceVariant }
                Text("[$lvl] $msg", style = MaterialTheme.typography.labelSmall, color = c)
            }
            if (lines.isEmpty()) Text("No log entries", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
        }
    }
}

// Backends: the bodies behind the one-line presets above.

fun downloadProgressBackend(downloaded: Long, total: Long) : Float {
    if (total <= 0L) return 0f
    return (downloaded.toDouble() / total.toDouble()).toFloat().coerceIn(0f, 1f)
}

fun filterLogsBackend(lines: List<Pair<String, String>>, minLevel: String) : List<Pair<String, String>> {
    val order = listOf("DEBUG", "INFO", "WARN", "ERROR")
    val minIdx = order.indexOf(minLevel.uppercase()).let { if (it < 0) 0 else it }
    return lines.filter { (lvl, _) -> order.indexOf(lvl.uppercase()).let { if (it < 0) 0 else it } >= minIdx }
}

// Backends: the bodies behind the one-line presets above.

fun summarizeQueueBackend(states: List<DownloadState>) : QueueSummary = QueueSummary(
    queued = states.count { it == DownloadState.QUEUED },
    running = states.count { it == DownloadState.RUNNING },
    done = states.count { it == DownloadState.DONE },
    failed = states.count { it == DownloadState.FAILED },
)
