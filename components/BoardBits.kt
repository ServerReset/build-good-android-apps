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
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.ui.res.painterResource
import com.lordreset.fnb58.core.R
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

/** One task card of a [KanbanColumn]. */
data class BoardCard(val title: String, val tag: String = "", val count: Int = 0)

/**
 * A kanban column: a header with the status and its count, then the cards
 * stacked. Pair several in a horizontally scrollable Row for a board.
 */
@Composable
fun KanbanColumn(
    title: String,
    cards: List<BoardCard>,
    modifier: Modifier = Modifier,
    accent: Color = MaterialTheme.colorScheme.primary,
    onCardClick: (BoardCard) -> Unit = {},
    onAdd: (() -> Unit)? = null,
) = KanbanColumnBackend(title = title, cards = cards, modifier = modifier, accent = accent, onCardClick = onCardClick, onAdd = onAdd)

/** The separator a chat uses between days, or the "new messages" line. */
@Composable
fun ChatSeparator(label: String, modifier: Modifier = Modifier, unread: Boolean = false) = ChatSeparatorBackend(label = label, modifier = modifier, unread = unread)

/** A calendar event: time column, title/location, and a colour bar for its calendar. */
@Composable
fun EventRow(
    time: String,
    title: String,
    location: String,
    modifier: Modifier = Modifier,
    accent: Color = MaterialTheme.colorScheme.tertiary,
) = EventRowBackend(time = time, title = title, location = location, modifier = modifier, accent = accent)

// Backends: the bodies behind the one-line presets above.

@Composable
fun KanbanColumnBackend(title: String, cards: List<BoardCard>, modifier: Modifier, accent: Color, onCardClick: (BoardCard) -> Unit, onAdd: (() -> Unit)?) {
    val colors = MaterialTheme.colorScheme
    Column(modifier.width(230.dp)) {
        Row(Modifier.fillMaxWidth().padding(horizontal = Space.Snug, vertical = Space.Cozy), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(Space.Small).background(accent, CircleShape))
            Spacer(Modifier.width(Space.Cozy))
            Text(title, Modifier.weight(1f), style = MaterialTheme.typography.titleSmall)
            Text("${cards.size}", style = MaterialTheme.typography.labelMedium, color = colors.onSurfaceVariant)
            if (onAdd != null) {
                MorphIconButton(onClick = onAdd, description = "Add to $title") {
                    Icon(painterResource(R.drawable.ic_add), null, Modifier.size(Space.Roomy))
                }
            }
        }
        Column(verticalArrangement = Arrangement.spacedBy(Space.Small)) {
            cards.forEach { card ->
                Surface(onClick = { onCardClick(card) }, shape = MaterialTheme.shapes.medium, color = colors.surfaceContainerLow, modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(Space.Compact)) {
                        Text(card.title, style = MaterialTheme.typography.bodyMedium, maxLines = 2, overflow = TextOverflow.Ellipsis)
                        if (card.tag.isNotEmpty() || card.count > 0) {
                            Spacer(Modifier.height(Space.Cozy))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (card.tag.isNotEmpty()) {
                                    Surface(shape = CircleShape, color = colors.secondaryContainer) {
                                        Text(
                                            card.tag,
                                            Modifier.padding(horizontal = Space.Small, vertical = Space.Tiny),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = colors.onSecondaryContainer,
                                        )
                                    }
                                }
                                Spacer(Modifier.weight(1f))
                                if (card.count > 0) {
                                    Text("${card.count} comments", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ChatSeparatorBackend(label: String, modifier: Modifier, unread: Boolean) {
    val colors = MaterialTheme.colorScheme
    Row(modifier.fillMaxWidth().padding(vertical = Space.Cozy), verticalAlignment = Alignment.CenterVertically) {
        if (!unread) Spacer(Modifier.weight(1f))
        if (unread) HorizontalDivider(Modifier.weight(1f), color = colors.primary.copy(alpha = 0.4f))
        Text(
            label,
            Modifier.padding(horizontal = Space.Compact),
            style = MaterialTheme.typography.labelSmall,
            color = if (unread) colors.primary else colors.onSurfaceVariant,
        )
        if (unread) HorizontalDivider(Modifier.weight(1f), color = colors.primary.copy(alpha = 0.4f))
        if (!unread) Spacer(Modifier.weight(1f))
    }
}

@Composable
fun EventRowBackend(time: String, title: String, location: String, modifier: Modifier, accent: Color) {
    val colors = MaterialTheme.colorScheme
    Row(modifier.fillMaxWidth().padding(vertical = Space.Cozy)) {
        Column(Modifier.width(Space.Ledge)) {
            Text(time, style = MaterialTheme.typography.titleSmall.copy(fontFeatureSettings = "tnum"))
        }
        Box(Modifier.width(Space.Snug).height(Space.Gap).background(accent, CircleShape))
        Spacer(Modifier.width(Space.Compact))
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(location, style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}
