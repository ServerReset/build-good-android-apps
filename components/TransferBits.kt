package com.lordreset.fnb58.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.lordreset.fnb58.core.R

/** What a [SyncStatusRow] is doing right now. */
enum class SyncState { SYNCING, DONE, ERROR, IDLE }

/** The caption for a [SyncState]. Pure, tested. */
fun syncStateLabel(state: SyncState): String = when (state) {
    SyncState.SYNCING -> "Syncing…"
    SyncState.DONE -> "Up to date"
    SyncState.ERROR -> "Could not sync"
    SyncState.IDLE -> "Not synced yet"
}

/**
 * A file transfer row: leading file tile, name and size, a progress line and a
 * cancel action.
 */
@Composable
fun DownloadRow(
    name: String,
    sizeText: String,
    progress: Float,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier,
    icon: Int = R.drawable.ic_download,
) {
    val colors = MaterialTheme.colorScheme
    Surface(shape = MaterialTheme.shapes.medium, color = colors.surfaceContainerHigh, modifier = modifier.fillMaxWidth()) {
        Row(Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(40.dp).clip(MaterialTheme.shapes.small).background(colors.secondaryContainer),
                contentAlignment = Alignment.Center,
            ) {
                Icon(painterResource(icon), null, Modifier.size(20.dp), tint = colors.onSecondaryContainer)
            }
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text(name, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(
                    sizeText + " · " + (progress.coerceIn(0f, 1f) * 100).toInt() + "%",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                )
                Spacer(Modifier.height(4.dp))
                LinearProgressIndicator(progress = { progress.coerceIn(0f, 1f) }, modifier = Modifier.fillMaxWidth())
            }
            Spacer(Modifier.width(6.dp))
            MorphIconButton(onClick = onCancel, description = "Cancel download") {
                Icon(painterResource(R.drawable.ic_close), null)
            }
        }
    }
}

/**
 * The connection/sync status of a background job: spinner, tick, warning or a
 * dash, with a retry action only when it failed.
 */
@Composable
fun SyncStatusRow(
    state: SyncState,
    modifier: Modifier = Modifier,
    detail: String? = null,
    onRetry: (() -> Unit)? = null,
) {
    val colors = MaterialTheme.colorScheme
    Row(modifier.fillMaxWidth().padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(28.dp), contentAlignment = Alignment.Center) {
            when (state) {
                SyncState.SYNCING -> CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
                SyncState.DONE -> Icon(painterResource(R.drawable.ic_check_circle), null, Modifier.size(20.dp), tint = colors.primary)
                SyncState.ERROR -> Icon(painterResource(R.drawable.ic_warning), null, Modifier.size(20.dp), tint = colors.error)
                SyncState.IDLE -> Box(Modifier.size(8.dp).background(colors.outline, CircleShape))
            }
        }
        Spacer(Modifier.width(8.dp))
        Column(Modifier.weight(1f)) {
            Text(syncStateLabel(state), style = MaterialTheme.typography.bodyMedium)
            if (detail != null) {
                Text(detail, style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
            }
        }
        if (state == SyncState.ERROR && onRetry != null) {
            androidx.compose.material3.TextButton(onClick = onRetry) { Text("Retry") }
        }
    }
}
