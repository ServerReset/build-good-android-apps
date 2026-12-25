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
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.lordreset.fnb58.core.R

/** One searchable settings entry. */
data class SettingsEntry(val title: String, val subtitle: String = "", val icon: Int = R.drawable.ic_settings)

/**
 * Settings matching [query] in their title or subtitle, case-insensitive; an
 * empty query keeps everything in order. Pure, tested.
 */
fun filterSettings(query: String, entries: List<SettingsEntry>) : List<SettingsEntry> = filterSettingsBackend(query = query, entries = entries)

/**
 * A settings card with a search field on top: typing filters the rows live,
 * and a no-match line appears instead of an empty card.
 */
@Composable
fun SearchableSettings(entries: List<SettingsEntry>, modifier: Modifier = Modifier, onEntryClick: (SettingsEntry) -> Unit = {}) = SearchableSettingsBackend(entries = entries, modifier = modifier, onEntryClick = onEntryClick)

/**
 * A group of switch rows over one card, each toggling independently - the
 * "notification preferences" block every settings screen has.
 */
@Composable
fun ToggleRowGroup(title: String, items: List<Pair<String, Boolean>>, onToggle: (index: Int, checked: Boolean) -> Unit, modifier: Modifier = Modifier) = ToggleRowGroupBackend(title = title, items = items, onToggle = onToggle, modifier = modifier)

// Backends: the bodies behind the one-line presets above.

@Composable
fun SearchableSettingsBackend(entries: List<SettingsEntry>, modifier: Modifier, onEntryClick: (SettingsEntry) -> Unit) {
    val colors = MaterialTheme.colorScheme
    var query by remember { mutableStateOf("") }
    val shown = remember(query, entries) { filterSettings(query, entries) }
    Column(modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            placeholder = { Text("Search settings") },
            leadingIcon = { Icon(painterResource(R.drawable.ic_search), null) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(Space.Small))
        Surface(shape = MaterialTheme.shapes.largeIncreased, color = colors.surfaceContainerLow, modifier = Modifier.fillMaxWidth()) {
            Column {
                if (shown.isEmpty()) {
                    Text(
                        "No settings match “$query”",
                        Modifier.padding(Space.Roomy),
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.onSurfaceVariant,
                    )
                }
                shown.forEachIndexed { index, entry ->
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .padding(horizontal = Space.Roomy, vertical = Space.Medium)
                            .let { m -> m },
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(painterResource(entry.icon), null, Modifier.size(22.dp), tint = colors.primary)
                        Spacer(Modifier.width(Space.Medium))
                        Column(Modifier.weight(1f)) {
                            Text(entry.title, style = MaterialTheme.typography.bodyLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            if (entry.subtitle.isNotEmpty()) {
                                Text(entry.subtitle, style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                        Icon(painterResource(R.drawable.ic_chevron_right), null, Modifier.size(Space.Roomy), tint = colors.onSurfaceVariant)
                    }
                    if (index < shown.lastIndex) HorizontalDivider()
                }
            }
        }
    }
}

@Composable
fun ToggleRowGroupBackend(title: String, items: List<Pair<String, Boolean>>, onToggle: (index: Int, checked: Boolean) -> Unit, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    Column(modifier.fillMaxWidth()) {
        Text(title, style = MaterialTheme.typography.labelMedium, color = colors.onSurfaceVariant, modifier = Modifier.padding(start = Space.Snug, bottom = Space.Cozy))
        Surface(shape = MaterialTheme.shapes.largeIncreased, color = colors.surfaceContainerLow, modifier = Modifier.fillMaxWidth()) {
            Column {
                items.forEachIndexed { index, (label, checked) ->
                    Row(
                        Modifier.fillMaxWidth().padding(horizontal = Space.Roomy, vertical = Space.Cozy),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(label, Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge)
                        Switch(checked = checked, onCheckedChange = { onToggle(index, it) })
                    }
                    if (index < items.lastIndex) HorizontalDivider()
                }
            }
        }
    }
}

// Backends: the bodies behind the one-line presets above.

fun filterSettingsBackend(query: String, entries: List<SettingsEntry>) : List<SettingsEntry> {
    val q = query.trim().lowercase()
    if (q.isEmpty()) return entries
    return entries.filter { it.title.lowercase().contains(q) || it.subtitle.lowercase().contains(q) }
}
