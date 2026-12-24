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
fun downloadProgress(downloaded: Long, total: Long): Float {
    if (total <= 0L) return 0f
    return (downloaded.toDouble() / total.toDouble()).toFloat().coerceIn(0f, 1f)
}

/** Queue summary counts. Pure, tested. */
data class QueueSummary(val queued: Int, val running: Int, val done: Int, val failed: Int)
fun summarizeQueue(states: List<DownloadState>): QueueSummary = QueueSummary(
    queued = states.count { it == DownloadState.QUEUED },
    running = states.count { it == DownloadState.RUNNING },
    done = states.count { it == DownloadState.DONE },
    failed = states.count { it == DownloadState.FAILED },
)

/** Filter log lines by level. Pure, tested. */
fun filterLogs(lines: List<Pair<String, String>>, minLevel: String): List<Pair<String, String>> {
    val order = listOf("DEBUG", "INFO", "WARN", "ERROR")
    val minIdx = order.indexOf(minLevel.uppercase()).let { if (it < 0) 0 else it }
    return lines.filter { (lvl, _) -> order.indexOf(lvl.uppercase()).let { if (it < 0) 0 else it } >= minIdx }
}


/** Download row. */
@Composable
fun DownloadRow(name: String, downloaded: Long, total: Long, state: DownloadState, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    val p = downloadProgress(downloaded, total)
    Column(modifier.fillMaxWidth().padding(vertical = 6.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(name, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
            Text(state.name.lowercase().replaceFirstChar { it.uppercase() }, style = MaterialTheme.typography.labelSmall, color = when(state){DownloadState.FAILED->colors.error; DownloadState.DONE->colors.primary; else->colors.onSurfaceVariant})
        }
        Spacer(Modifier.height(4.dp))
        LinearProgressIndicator(progress = { p }, modifier = Modifier.fillMaxWidth())
        Text("${(p*100).roundToInt()}% · ${formatBytes(downloaded)} / ${formatBytes(total)}", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
    }
}

/** Queue summary card. */
@Composable
fun QueueSummaryCard(summary: QueueSummary, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    Surface(shape = MaterialTheme.shapes.large, color = colors.surfaceContainerLow, modifier = modifier.fillMaxWidth()) {
        Row(Modifier.padding(16.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
            listOf("Queued" to summary.queued, "Running" to summary.running, "Done" to summary.done, "Failed" to summary.failed).forEach { (k,v) ->
                Column(horizontalAlignment = Alignment.CenterHorizontally) { Text("$v", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold); Text(k, style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant) }
            }
        }
    }
}

/** Permission rationale card. */
@Composable
fun PermissionRationale(title: String, reason: String, onAllow: () -> Unit, onDeny: () -> Unit, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    Surface(shape = MaterialTheme.shapes.large, color = colors.surfaceContainerLow, modifier = modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(6.dp))
            Text(reason, style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TextButton(onClick = onDeny) { Text("Not now") }
                TextButton(onClick = onAllow) { Text("Allow") }
            }
        }
    }
}

/** Release note card. */
@Composable
fun ReleaseNoteCard(version: String, notes: List<String>, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    Surface(shape = MaterialTheme.shapes.large, color = colors.surfaceContainerLow, modifier = modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Text("What's new in $version", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(8.dp))
            notes.forEach { n -> Text("• $n", style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant) }
        }
    }
}

/** Error log list. */
@Composable
fun LogList(lines: List<Pair<String, String>>, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    Surface(shape = MaterialTheme.shapes.medium, color = colors.surfaceContainerLow, modifier = modifier.fillMaxWidth()) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            lines.forEach { (lvl, msg) ->
                val c = when(lvl.uppercase()) { "ERROR" -> colors.error; "WARN" -> colors.tertiary; else -> colors.onSurfaceVariant }
                Text("[$lvl] $msg", style = MaterialTheme.typography.labelSmall, color = c)
            }
            if (lines.isEmpty()) Text("No log entries", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
        }
    }
}
