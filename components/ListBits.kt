package com.lordreset.fnb58.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.lordreset.fnb58.core.R

/**
 * A sectioned list with STICKY headers: each group's header pins to the top
 * while its rows scroll past. The header must paint an opaque background or
 * the rows show through it.
 */
@Composable
fun StickyHeaderList(
    groups: List<Pair<String, List<String>>>,
    modifier: Modifier = Modifier,
    onItemClick: (String) -> Unit = {},
) = StickyHeaderListBackend(groups = groups, modifier = modifier, onItemClick = onItemClick)

/**
 * A side panel that collapses to a rail: the width animates, its content fades
 * out, and the chevron turns. The content beside it keeps the rest of the room.
 */
@Composable
fun CollapsiblePanel(
    title: String,
    modifier: Modifier = Modifier,
    defaultOpen: Boolean = true,
    content: @Composable () -> Unit,
) = CollapsiblePanelBackend(title = title, modifier = modifier, defaultOpen = defaultOpen, content = content)

// Backends: the bodies behind the one-line presets above.

@Composable
fun StickyHeaderListBackend(groups: List<Pair<String, List<String>>>, modifier: Modifier, onItemClick: (String) -> Unit) {
    val colors = MaterialTheme.colorScheme
    LazyColumn(modifier) {
        groups.forEach { (header, entries) ->
            stickyHeader(key = "header:" + header) {
                Text(
                    header,
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = Space.Snug, vertical = Space.Cozy),
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.onSurfaceVariant,
                )
            }
            items(entries, key = { it }) { entry ->
                Surface(
                    onClick = { onItemClick(entry) },
                    shape = MaterialTheme.shapes.medium,
                    color = colors.surfaceContainerLow,
                    modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
                ) {
                    Text(entry, Modifier.padding(Space.Medium), style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
    }
}

@Composable
fun CollapsiblePanelBackend(title: String, modifier: Modifier, defaultOpen: Boolean, content: @Composable () -> Unit) {
    val colors = MaterialTheme.colorScheme
    var open by remember { mutableStateOf(defaultOpen) }
    val reduce = LocalReduceMotion.current
    val width by animateDpAsState(
        targetValue = if (open) 170.dp else 60.dp,
        animationSpec = if (reduce) androidx.compose.animation.core.tween(Timing.INSTANT) else MaterialTheme.motionScheme.defaultSpatialSpec(),
        label = "panelWidth",
    )
    Row(modifier.fillMaxWidth().fillMaxHeight(0.6f)) {
        Surface(shape = MaterialTheme.shapes.largeIncreased, color = colors.surfaceContainerHigh, modifier = Modifier.width(width).fillMaxHeight()) {
            Column(Modifier.padding(Space.Small)) {
                MorphIconButton(
                    onClick = { open = !open },
                    description = if (open) "Collapse panel" else "Expand panel",
                ) {
                    Icon(
                        painterResource(R.drawable.ic_chevron_left),
                        null,
                        Modifier.rotate(if (open) 0f else 180f),
                    )
                }
                AnimatedVisibility(visible = open) {
                    Column(verticalArrangement = Arrangement.spacedBy(Space.Cozy)) {
                        Text(title, style = MaterialTheme.typography.titleSmall)
                        content()
                    }
                }
            }
        }
        Box(Modifier.weight(1f).fillMaxHeight(), contentAlignment = Alignment.Center) {
            Text(
                "Content beside the panel",
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant,
            )
        }
    }
}
