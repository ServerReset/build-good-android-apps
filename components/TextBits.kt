package com.lordreset.fnb58.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

/**
 * A "for the minutes of it" marquee: the text scrolls left forever when it is
 * wider than the box (a long filename, a ticker), and sits still when it fits.
 * The offset is applied in the layout phase, so frames never recompose.
 */
@Composable
fun MarqueeText(
    text: String,
    modifier: Modifier = Modifier,
    speedDpPerSecond: Float = 30f,
) {
    val reduce = LocalReduceMotion.current
    val phase = if (!reduce) {
        rememberInfiniteTransition(label = "marquee").animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(6000, easing = LinearEasing)),
            label = "marqueePhase",
        )
    } else {
        null
    }
    Layout(
        content = { Text(text, style = MaterialTheme.typography.bodyMedium, maxLines = 1) },
        modifier = modifier.fillMaxWidth().clipToBounds(),
    ) { measurables, constraints ->
        val placeable = measurables.first().measure(constraints.copy(minWidth = 0, maxWidth = Int.MAX_VALUE))
        val width = constraints.maxWidth
        layout(width, placeable.height) {
            val overflow = (placeable.width - width).coerceAtLeast(0)
            val shift = if (overflow > 0 && phase != null) {
                (phase.value * overflow * 2).let { if (it > overflow) 2 * overflow - it else it }
            } else {
                0
            }
            placeable.placeRelative(-shift.toInt(), 0)
        }
    }
}

/** A divider with a word in the middle: "or continue with". */
@Composable
fun DividerWithLabel(label: String, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    Row(modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        HorizontalDivider(Modifier.weight(1f))
        Text(
            label,
            Modifier.padding(horizontal = 10.dp),
            style = MaterialTheme.typography.labelMedium,
            color = colors.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        HorizontalDivider(Modifier.weight(1f))
    }
}
