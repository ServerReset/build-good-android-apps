package com.lordreset.fnb58.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.lordreset.fnb58.core.R

/**
 * Page numbers for [current] of [total] with at most [window] numbers in the
 * middle: always shows the first and the last page, with -1 standing for an
 * elided gap. Pure, tested.
 */
fun paginationWindow(current: Int, total: Int, window: Int = 5) : List<Int> = paginationWindowBackend(current = current, total = total, window = window)

/** A page control: previous, the windowed page pills, next. */
@Composable
fun Pagination(current: Int, total: Int, onSelect: (Int) -> Unit, modifier: Modifier = Modifier) = PaginationBackend(current = current, total = total, onSelect = onSelect, modifier = modifier)

/** A grid of emoji, one ringed when picked. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun EmojiPicker(emojis: List<String>, selected: String?, onSelect: (String) -> Unit, modifier: Modifier = Modifier) = EmojiPickerBackend(emojis = emojis, selected = selected, onSelect = onSelect, modifier = modifier)

// Backends: the bodies behind the one-line presets above.

@Composable
fun PaginationBackend(current: Int, total: Int, onSelect: (Int) -> Unit, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    Row(modifier, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Space.Snug)) {
        MorphIconButton(onClick = { onSelect((current - 1).coerceAtLeast(1)) }, description = "Previous page", enabled = current > 1) {
            Icon(painterResource(R.drawable.ic_chevron_left), null)
        }
        paginationWindow(current, total).forEach { page ->
            if (page == -1) {
                Text("…", style = MaterialTheme.typography.labelLarge, color = colors.onSurfaceVariant)
            } else {
                val active = page == current
                Box(
                    Modifier
                        .size(Space.Airy)
                        .clip(CircleShape)
                        .background(if (active) colors.primary else androidx.compose.ui.graphics.Color.Transparent)
                        .clickable { onSelect(page) },
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        "$page",
                        style = MaterialTheme.typography.labelLarge,
                        color = if (active) colors.onPrimary else colors.onSurfaceVariant,
                    )
                }
            }
        }
        MorphIconButton(onClick = { onSelect((current + 1).coerceAtMost(total)) }, description = "Next page", enabled = current < total) {
            Icon(painterResource(R.drawable.ic_chevron_right), null)
        }
    }
}

@Composable
fun EmojiPickerBackend(emojis: List<String>, selected: String?, onSelect: (String) -> Unit, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    FlowRow(modifier, horizontalArrangement = Arrangement.spacedBy(Space.Snug)) {
        emojis.forEach { emoji ->
            val active = emoji == selected
            Box(
                Modifier
                    .size(Space.Gap)
                    .clip(CircleShape)
                    .then(if (active) Modifier.border(Space.Tiny, colors.primary, CircleShape) else Modifier)
                    .clickable { onSelect(emoji) },
                contentAlignment = Alignment.Center,
            ) {
                Text(emoji, style = MaterialTheme.typography.titleMedium)
            }
        }
    }
}

// Backends: the bodies behind the one-line presets above.

fun paginationWindowBackend(current: Int, total: Int, window: Int) : List<Int> {
    if (total <= 0) return emptyList()
    if (window <= 0) return listOf(1) + if (total > 1) listOf(-1, total) else emptyList()
    if (total <= window + 2) return (1..total).toList()
    val page = current.coerceIn(1, total)
    val half = window / 2
    var start = (page - half).coerceAtLeast(1)
    var end = start + window - 1
    if (end > total) {
        end = total
        start = (end - window + 1).coerceAtLeast(1)
    }
    val out = mutableListOf<Int>()
    if (start > 1) {
        out.add(1)
        if (start > 2) out.add(-1)
    }
    out.addAll(start..end)
    if (end < total) {
        if (end < total - 1) out.add(-1)
        out.add(total)
    }
    return out
}
