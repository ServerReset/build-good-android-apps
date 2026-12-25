package com.lordreset.fnb58.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Checkbox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/**
 * The "select all" toggle: everything selected clears the set, otherwise the
 * whole set is selected. Pure, tested.
 */
fun toggleAll(selected: Set<Int>, all: Set<Int>): Set<Int> =
    if (all.isNotEmpty() && selected.containsAll(all)) selected - all else selected + all

/**
 * A checkbox list with a select-all header and a live count - the multi-select
 * every list screen needs. The caller owns the selection.
 */
@Composable
fun SelectionList(
    items: List<String>,
    selected: Set<Int>,
    onSelectionChange: (Set<Int>) -> Unit,
    modifier: Modifier = Modifier,
) = SelectionListBackend(items = items, selected = selected, onSelectionChange = onSelectionChange, modifier = modifier)

// Backends: the bodies behind the one-line presets above.

@Composable
fun SelectionListBackend(items: List<String>, selected: Set<Int>, onSelectionChange: (Set<Int>) -> Unit, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    val all = items.indices.toSet()
    Surface(shape = MaterialTheme.shapes.largeIncreased, color = colors.surfaceContainerLow, modifier = modifier.fillMaxWidth()) {
        Column {
            Row(Modifier.fillMaxWidth().padding(horizontal = Space.Small, vertical = Space.Tiny), verticalAlignment = Alignment.CenterVertically) {
                Checkbox(
                    checked = all.isNotEmpty() && selected.containsAll(all),
                    onCheckedChange = { onSelectionChange(toggleAll(selected, all)) },
                )
                Text("Select all", Modifier.weight(1f), style = MaterialTheme.typography.labelLarge)
                Text("${selected.size}/${items.size}", style = MaterialTheme.typography.labelMedium, color = colors.onSurfaceVariant)
                Spacer(Modifier.width(Space.Cozy))
                TextButton(
                    onClick = { onSelectionChange(emptySet()) },
                    enabled = selected.isNotEmpty(),
                ) { Text("Clear") }
            }
            HorizontalDivider()
            items.forEachIndexed { index, label ->
                Row(
                    Modifier.fillMaxWidth().clickable {
                        onSelectionChange(if (index in selected) selected - index else selected + index)
                    }.padding(horizontal = Space.Small, vertical = Space.Tiny),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Checkbox(
                        checked = index in selected,
                        onCheckedChange = {
                            onSelectionChange(if (index in selected) selected - index else selected + index)
                        },
                    )
                    Text(label, style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
    }
}
