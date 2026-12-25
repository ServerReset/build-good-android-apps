package com.lordreset.fnb58.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Checkbox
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
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.lordreset.fnb58.core.R
import com.lordreset.fnb58.ui.theme.StudioShape

/**
 * Overlapping round avatars with a surface-coloured ring, plus a +N disc when
 * the list is longer than [max].
 */
@Composable
fun AvatarStack(
    names: List<String>,
    modifier: Modifier = Modifier,
    size: Dp = 36.dp,
    max: Int = 4,
) = AvatarStackBackend(names = names, modifier = modifier, size = size, max = max)

/** An attachment: leading icon tile, name and size, optional remove action. */
@Composable
fun FileRow(
    name: String,
    sizeText: String,
    modifier: Modifier = Modifier,
    icon: Int = R.drawable.ic_code,
    onRemove: (() -> Unit)? = null,
) = FileRowBackend(name = name, sizeText = sizeText, modifier = modifier, icon = icon, onRemove = onRemove)

/** Label/value detail rows with hairline dividers - the "about this item" block. */
@Composable
fun DetailRows(rows: List<Pair<String, String>>, modifier: Modifier = Modifier) = DetailRowsBackend(rows = rows, modifier = modifier)

/** A path of ancestors; the last item is the current page and is not clickable. */
@Composable
fun Breadcrumbs(
    items: List<String>,
    modifier: Modifier = Modifier,
    onItemClick: (Int) -> Unit = {},
) = BreadcrumbsBackend(items = items, modifier = modifier, onItemClick = onItemClick)

/** A to-do row: checkbox, text that strikes through and mutes when done. */
@Composable
fun ChecklistRow(
    text: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) = ChecklistRowBackend(text = text, checked = checked, onCheckedChange = onCheckedChange, modifier = modifier)

// Backends: the bodies behind the one-line presets above.

@Composable
fun AvatarStackBackend(names: List<String>, modifier: Modifier, size: Dp, max: Int) {
    val colors = MaterialTheme.colorScheme
    val tones = listOf(colors.primaryContainer, colors.secondaryContainer, colors.tertiaryContainer)
    Row(modifier) {
        names.take(max).forEachIndexed { index, name ->
            Box(
                Modifier
                    .offset(x = (-10 * index).dp)
                    .size(size)
                    .background(tones[index % tones.size], CircleShape)
                    .border(Space.Tiny, colors.surface, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Text(avatarInitials(name), style = MaterialTheme.typography.labelMedium)
            }
        }
        if (names.size > max) {
            Box(
                Modifier
                    .offset(x = (-10 * max).dp)
                    .size(size)
                    .background(colors.surfaceContainerHighest, CircleShape)
                    .border(Space.Tiny, colors.surface, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Text("+${names.size - max}", style = MaterialTheme.typography.labelMedium)
            }
        }
    }
}

@Composable
fun FileRowBackend(name: String, sizeText: String, modifier: Modifier, icon: Int, onRemove: (() -> Unit)?) {
    val colors = MaterialTheme.colorScheme
    Surface(shape = MaterialTheme.shapes.medium, color = colors.surfaceContainerHigh, modifier = modifier.fillMaxWidth()) {
        Row(Modifier.padding(Space.Compact), verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(Space.Gap).clip(androidx.compose.foundation.shape.RoundedCornerShape(StudioShape.Small)).background(colors.primaryContainer),
                contentAlignment = Alignment.Center,
            ) {
                Icon(painterResource(icon), null, Modifier.size(Space.Wide), tint = colors.onPrimaryContainer)
            }
            Spacer(Modifier.width(Space.Compact))
            Column(Modifier.weight(1f)) {
                Text(name, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(sizeText, style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
            }
            if (onRemove != null) {
                MorphIconButton(onClick = onRemove, description = "Remove $name") {
                    Icon(painterResource(R.drawable.ic_close), null)
                }
            }
        }
    }
}

@Composable
fun DetailRowsBackend(rows: List<Pair<String, String>>, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    Column(modifier.fillMaxWidth()) {
        rows.forEachIndexed { index, (label, value) ->
            Row(Modifier.fillMaxWidth().padding(vertical = Space.Small), verticalAlignment = Alignment.CenterVertically) {
                Text(label, Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium, color = colors.onSurfaceVariant)
                Text(
                    value,
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            if (index < rows.lastIndex) {
                HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.5f))
            }
        }
    }
}

@Composable
fun BreadcrumbsBackend(items: List<String>, modifier: Modifier, onItemClick: (Int) -> Unit) {
    val colors = MaterialTheme.colorScheme
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        items.forEachIndexed { index, label ->
            val last = index == items.lastIndex
            Text(
                label,
                style = MaterialTheme.typography.labelMedium,
                color = if (last) colors.onSurface else colors.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .then(if (!last) Modifier.clickable { onItemClick(index) } else Modifier)
                    .padding(horizontal = Space.Tiny),
            )
            if (!last) {
                Icon(painterResource(R.drawable.ic_chevron_right), null, Modifier.size(Space.Roomy), tint = colors.onSurfaceVariant)
            }
        }
    }
}

@Composable
fun ChecklistRowBackend(text: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    Row(
        modifier.fillMaxWidth().clickable { onCheckedChange(!checked) }.padding(vertical = Space.Tiny),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Checkbox(checked = checked, onCheckedChange = onCheckedChange)
        Spacer(Modifier.width(Space.Snug))
        Text(
            text,
            style = MaterialTheme.typography.bodyMedium,
            color = if (checked) colors.onSurfaceVariant else colors.onSurface,
            textDecoration = if (checked) TextDecoration.LineThrough else null,
        )
    }
}
