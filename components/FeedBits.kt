package com.lordreset.fnb58.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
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

/** Vote share per option, 0..1. Pure, tested (empty and all-zero votes stay at 0). */
fun pollFractions(votes: List<Int>) : List<Float> = pollFractionsBackend(votes = votes)

/**
 * A notification row: tinted icon disc (a dot when unread), title and body,
 * the time, and an optional dismiss action.
 */
@Composable
fun NotificationRow(title: String, body: String, time: String, modifier: Modifier = Modifier, icon: Int = R.drawable.ic_bolt, unread: Boolean = true, onDismiss: (() -> Unit)? = null) = NotificationRowBackend(title = title, body = body, time = time, modifier = modifier, icon = icon, unread = unread, onDismiss = onDismiss)

/** A commerce row: thumbnail, title/subtitle, price and a trailing slot. */
@Composable
fun ProductRow(title: String, subtitle: String, price: String, modifier: Modifier = Modifier, icon: Int = R.drawable.ic_usb, trailing: @Composable (() -> Unit)? = null) = ProductRowBackend(title = title, subtitle = subtitle, price = price, modifier = modifier, icon = icon, trailing = trailing)

/** A poll answer: the label with its share as a background fill and the percentage. */
@Composable
fun PollOption(label: String, fraction: Float, modifier: Modifier = Modifier, selected: Boolean = false, onClick: (() -> Unit)? = null) = PollOptionBackend(label = label, fraction = fraction, modifier = modifier, selected = selected, onClick = onClick)

/** A row of big numbers with small captions - a profile or dashboard header. */
@Composable
fun ProfileStats(stats: List<Pair<String, String>>, modifier: Modifier = Modifier) = ProfileStatsBackend(stats = stats, modifier = modifier)

// Backends: the bodies behind the one-line presets above.

@Composable
fun NotificationRowBackend(title: String, body: String, time: String, modifier: Modifier, icon: Int, unread: Boolean, onDismiss: (() -> Unit)?) {
    val colors = MaterialTheme.colorScheme
    Row(
        modifier.fillMaxWidth().padding(vertical = Space.Compact),
        verticalAlignment = Alignment.Top,
    ) {
        Box(
            Modifier.size(Space.Gap).background(colors.primaryContainer, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(painterResource(icon), null, Modifier.size(Space.Wide), tint = colors.onPrimaryContainer)
        }
        Spacer(Modifier.width(Space.Medium))
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(title, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f, fill = false))
                if (unread) {
                    Spacer(Modifier.width(Space.Cozy))
                    Box(Modifier.size(7.dp).background(colors.primary, CircleShape))
                }
                Spacer(Modifier.weight(1f))
                Text(time, style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
            }
            Text(body, style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant, maxLines = 2, overflow = TextOverflow.Ellipsis)
        }
        if (onDismiss != null) {
            MorphIconButton(onClick = onDismiss, description = "Dismiss notification") {
                Icon(painterResource(R.drawable.ic_close), null, Modifier.size(18.dp))
            }
        }
    }
}

@Composable
fun ProductRowBackend(title: String, subtitle: String, price: String, modifier: Modifier, icon: Int, trailing: @Composable (() -> Unit)?) {
    val colors = MaterialTheme.colorScheme
    Row(modifier.fillMaxWidth().padding(vertical = Space.Small), verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier.size(52.dp).clip(MaterialTheme.shapes.small).background(colors.secondaryContainer),
            contentAlignment = Alignment.Center,
        ) {
            Icon(painterResource(icon), null, Modifier.size(Space.Loose), tint = colors.onSecondaryContainer)
        }
        Spacer(Modifier.width(Space.Medium))
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(price, style = MaterialTheme.typography.titleSmall, color = colors.primary)
        }
        trailing?.invoke()
    }
}

@Composable
fun PollOptionBackend(label: String, fraction: Float, modifier: Modifier, selected: Boolean, onClick: (() -> Unit)?) {
    val colors = MaterialTheme.colorScheme
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = colors.surfaceContainerHigh,
        modifier = modifier.fillMaxWidth(),
    ) {
        Box(
            Modifier
                .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
                .padding(horizontal = Space.Trim, vertical = Space.Compact),
        ) {
            Box(
                Modifier
                    .matchParentSize()
                    .background(
                        if (selected) colors.primaryContainer.copy(alpha = 0.85f) else colors.secondaryContainer.copy(alpha = 0.6f),
                        MaterialTheme.shapes.medium,
                    ),
            )
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.fillMaxWidth(fraction.coerceIn(0f, 1f)).height(Space.Tiny))
                Text(label, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                Text(
                    (fraction * 100).toInt().toString() + "%",
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
fun ProfileStatsBackend(stats: List<Pair<String, String>>, modifier: Modifier) {
    Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
        stats.forEach { (count, label) ->
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(count, style = MaterialTheme.typography.titleLarge)
                Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

// Backends: the bodies behind the one-line presets above.

fun pollFractionsBackend(votes: List<Int>) : List<Float> {
    val total = votes.sum()
    if (total <= 0) return votes.map { 0f }
    return votes.map { it.toFloat() / total }
}
