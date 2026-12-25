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
fun syncStateLabel(state: SyncState) : String = syncStateLabelBackend(state = state)

/**
 * A file transfer row: leading file tile, name and size, a progress line and a
 * cancel action.
 */
@Composable
fun DownloadRow(name: String, sizeText: String, progress: Float, onCancel: () -> Unit, modifier: Modifier = Modifier, icon: Int = R.drawable.ic_download) = DownloadRowBackend(name = name, sizeText = sizeText, progress = progress, onCancel = onCancel, modifier = modifier, icon = icon)

/**
 * The connection/sync status of a background job: spinner, tick, warning or a
 * dash, with a retry action only when it failed.
 */
@Composable
fun SyncStatusRow(state: SyncState, modifier: Modifier = Modifier, detail: String? = null, onRetry: (() -> Unit)? = null) = SyncStatusRowBackend(state = state, modifier = modifier, detail = detail, onRetry = onRetry)

// Backends: the bodies behind the one-line presets above.

@Composable
fun DownloadRowBackend(name: String, sizeText: String, progress: Float, onCancel: () -> Unit, modifier: Modifier, icon: Int) {
    val colors = MaterialTheme.colorScheme
    Surface(shape = MaterialTheme.shapes.medium, color = colors.surfaceContainerHigh, modifier = modifier.fillMaxWidth()) {
        Row(Modifier.padding(Space.Compact), verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(Space.Gap).clip(MaterialTheme.shapes.small).background(colors.secondaryContainer),
                contentAlignment = Alignment.Center,
            ) {
                Icon(painterResource(icon), null, Modifier.size(Space.Wide), tint = colors.onSecondaryContainer)
            }
            Spacer(Modifier.width(Space.Compact))
            Column(Modifier.weight(1f)) {
                Text(name, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(
                    sizeText + " · " + (progress.coerceIn(0f, 1f) * 100).toInt() + "%",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                )
                Spacer(Modifier.height(Space.Snug))
                LinearProgressIndicator(progress = { progress.coerceIn(0f, 1f) }, modifier = Modifier.fillMaxWidth())
            }
            Spacer(Modifier.width(Space.Cozy))
            MorphIconButton(onClick = onCancel, description = "Cancel download") {
                Icon(painterResource(R.drawable.ic_close), null)
            }
        }
    }
}

@Composable
fun SyncStatusRowBackend(state: SyncState, modifier: Modifier, detail: String?, onRetry: (() -> Unit)?) {
    val colors = MaterialTheme.colorScheme
    Row(modifier.fillMaxWidth().padding(vertical = Space.Cozy), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(Space.Deep), contentAlignment = Alignment.Center) {
            when (state) {
                SyncState.SYNCING -> CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = Space.Tiny)
                SyncState.DONE -> Icon(painterResource(R.drawable.ic_check_circle), null, Modifier.size(Space.Wide), tint = colors.primary)
                SyncState.ERROR -> Icon(painterResource(R.drawable.ic_warning), null, Modifier.size(Space.Wide), tint = colors.error)
                SyncState.IDLE -> Box(Modifier.size(Space.Small).background(colors.outline, CircleShape))
            }
        }
        Spacer(Modifier.width(Space.Small))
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

// Backends: the bodies behind the one-line presets above.

fun syncStateLabelBackend(state: SyncState) : String = when (state) {
    SyncState.SYNCING -> "Syncing…"
    SyncState.DONE -> "Up to date"
    SyncState.ERROR -> "Could not sync"
    SyncState.IDLE -> "Not synced yet"
}
