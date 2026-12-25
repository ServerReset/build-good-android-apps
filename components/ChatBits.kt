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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

/**
 * An unread badge count, capped: 7 stays 7, 120 becomes "99+". Pure, tested.
 */
fun clampUnread(count: Int, max: Int = 99): String =
    if (count > max) "$max+" else count.coerceAtLeast(0).toString()

/**
 * One row of a chat list: avatar, name, the last message (or a draft marker),
 * time and the unread badge.
 */
@Composable
fun ChatListRow(
    name: String,
    snippet: String,
    time: String,
    modifier: Modifier = Modifier,
    unread: Int = 0,
    online: Boolean = false,
    onClick: () -> Unit = {},
) = ChatListRowBackend(name = name, snippet = snippet, time = time, modifier = modifier, unread = unread, online = online, onClick = onClick)

/** The quoted message a reply is answering, with an accent edge. */
@Composable
fun ReplyPreview(
    author: String,
    excerpt: String,
    modifier: Modifier = Modifier,
) = ReplyPreviewBackend(author = author, excerpt = excerpt, modifier = modifier)

// Backends: the bodies behind the one-line presets above.

@Composable
fun ChatListRowBackend(name: String, snippet: String, time: String, modifier: Modifier, unread: Int, online: Boolean, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Surface(onClick = onClick, color = colors.surface, modifier = modifier.fillMaxWidth()) {
        Row(Modifier.padding(horizontal = Space.Roomy, vertical = Space.Compact), verticalAlignment = Alignment.CenterVertically) {
            AvatarWithPresence(name = name, online = online, size = 44.dp)
            Spacer(Modifier.width(Space.Medium))
            Column(Modifier.weight(1f)) {
                Text(name, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(
                    snippet,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(Modifier.width(Space.Small))
            Column(horizontalAlignment = Alignment.End) {
                Text(time, style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
                if (unread > 0) {
                    Spacer(Modifier.height(3.dp))
                    Box(Modifier.background(colors.primary, CircleShape).padding(horizontal = Space.Cozy, vertical = Space.Hairline)) {
                        Text(clampUnread(unread), style = MaterialTheme.typography.labelSmall, color = colors.onPrimary)
                    }
                }
            }
        }
    }
}

@Composable
fun ReplyPreviewBackend(author: String, excerpt: String, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    Row(
        modifier
            .fillMaxWidth()
            .background(colors.surfaceContainerHigh, MaterialTheme.shapes.small)
            .padding(Space.Small),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Space.Small),
    ) {
        Box(Modifier.width(3.dp).height(Space.Airy).background(colors.primary, CircleShape))
        Column(Modifier.weight(1f)) {
            Text(author, style = MaterialTheme.typography.labelMedium, color = colors.primary)
            Text(
                excerpt,
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
