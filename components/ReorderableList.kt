package com.lordreset.fnb58.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.lordreset.fnb58.core.R

/**
 * Moves the item at [from] to [to], keeping the rest in order. Out-of-range
 * moves return the list unchanged. Pure, tested.
 */
fun <T> moveItem(items: List<T>, from: Int, to: Int): List<T> {
    if (from !in items.indices || to !in items.indices || from == to) return items
    val result = items.toMutableList()
    val item = result.removeAt(from)
    result.add(to, item)
    return result
}

/**
 * A list whose order the user controls: each row has up/down actions (disabled
 * at the ends) and the caller owns the list, so it can persist the order.
 */
@Composable
fun <T> ReorderableList(
    items: List<T>,
    onMove: (from: Int, to: Int) -> Unit,
    modifier: Modifier = Modifier,
    label: (T) -> String = { it.toString() },
) {
    val colors = MaterialTheme.colorScheme
    Column(modifier.fillMaxWidth()) {
        items.forEachIndexed { index, item ->
            Surface(
                shape = MaterialTheme.shapes.medium,
                color = colors.surfaceContainerLow,
                modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
            ) {
                Row(Modifier.padding(horizontal = Space.Compact, vertical = Space.Tiny), verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "${index + 1}",
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.onSurfaceVariant,
                        modifier = Modifier.width(Space.Wide),
                    )
                    Text(label(item), Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
                    IconButton(onClick = { onMove(index, index - 1) }, enabled = index > 0) {
                        Icon(painterResource(R.drawable.ic_expand_more), "Move up", Modifier.padding(top = Space.None))
                    }
                    IconButton(onClick = { onMove(index, index + 1) }, enabled = index < items.lastIndex) {
                        Icon(
                            painterResource(R.drawable.ic_expand_more),
                            "Move down",
                            Modifier.graphicsLayer { rotationZ = 180f },
                        )
                    }
                }
            }
        }
    }
}
