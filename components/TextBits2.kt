package com.lordreset.fnb58.ui.components

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/** A single-line horizontally scrollable text (marquee-like). */
@Composable
fun MarqueeText(
    text: String,
    modifier: Modifier = Modifier,
) = MarqueeTextBackend(text = text, modifier = modifier)

/** A horizontal divider with a centered label. */
@Composable
fun DividerWithLabel(
    label: String,
    modifier: Modifier = Modifier,
) = DividerWithLabelBackend(label = label, modifier = modifier)

// Backends: the bodies behind the one-line presets above.

@Composable
fun MarqueeTextBackend(text: String, modifier: Modifier) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodyMedium,
        maxLines = 1,
        modifier = modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
    )
}

@Composable
fun DividerWithLabelBackend(label: String, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    Row(modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        HorizontalDivider(modifier = Modifier.weight(1f))
        Text(label, style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant, modifier = Modifier.padding(horizontal = Space.Medium))
        HorizontalDivider(modifier = Modifier.weight(1f))
    }
}
