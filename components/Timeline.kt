package com.lordreset.fnb58.ui.components

import androidx.compose.foundation.background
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
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp

/** One entry of a [Timeline]. */
data class TimelineEntry(
    val title: String,
    val time: String,
    val detail: String? = null,
    val icon: Int? = null,
    val done: Boolean = true,
)

/**
 * A vertical activity feed: a dot (or icon) per entry joined by a line, the
 * title and its supporting line, and the time. The last entry's line stops, so
 * the feed reads as ended rather than cut.
 */
@Composable
fun Timeline(entries: List<TimelineEntry>, modifier: Modifier = Modifier) = TimelineBackend(entries = entries, modifier = modifier)

// Backends: the bodies behind the one-line presets above.

@Composable
fun TimelineBackend(entries: List<TimelineEntry>, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    Column(modifier.fillMaxWidth()) {
        entries.forEachIndexed { index, entry ->
            Row {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        Modifier
                            .size(Space.Deep)
                            .background(
                                if (entry.done) colors.primaryContainer else colors.surfaceContainerHighest,
                                CircleShape,
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (entry.icon != null) {
                            Icon(
                                painterResource(entry.icon),
                                null,
                                Modifier.size(15.dp),
                                tint = if (entry.done) colors.onPrimaryContainer else colors.onSurfaceVariant,
                            )
                        } else {
                            Box(
                                Modifier.size(Space.Compact).background(
                                    if (entry.done) colors.primary else colors.outline,
                                    CircleShape,
                                ),
                            )
                        }
                    }
                    if (index < entries.lastIndex) {
                        Box(Modifier.width(Space.Tiny).height(44.dp).background(colors.outlineVariant))
                    }
                }
                Spacer(Modifier.width(Space.Medium))
                Column(Modifier.weight(1f).padding(bottom = if (index < entries.lastIndex) Space.Medium else Space.None)) {
                    Text(entry.title, style = MaterialTheme.typography.titleSmall)
                    if (entry.detail != null) {
                        Text(entry.detail, style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
                    }
                    Text(entry.time, style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
                }
            }
        }
    }
}
