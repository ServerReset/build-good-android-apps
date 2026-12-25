package com.lordreset.fnb58.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.lordreset.fnb58.ui.theme.StudioShape

/**
 * A chat message. [mine] flips the alignment, the container colour and the
 * tail corner (the one square corner points at the sender, BLOO-style).
 */
@Composable
fun MessageBubble(
    text: String,
    mine: Boolean,
    modifier: Modifier = Modifier,
    time: String? = null,
) = MessageBubbleBackend(text = text, mine = mine, modifier = modifier, time = time)

// Backends: the bodies behind the one-line presets above.

@Composable
fun MessageBubbleBackend(text: String, mine: Boolean, modifier: Modifier, time: String?) {
    val colors = MaterialTheme.colorScheme
    val bubbleShape = if (mine) {
        androidx.compose.foundation.shape.RoundedCornerShape(
            topStart = StudioShape.Large, topEnd = StudioShape.Large,
            bottomStart = StudioShape.Large, bottomEnd = StudioShape.Small,
        )
    } else {
        androidx.compose.foundation.shape.RoundedCornerShape(
            topStart = StudioShape.Large, topEnd = StudioShape.Large,
            bottomStart = StudioShape.Small, bottomEnd = StudioShape.Large,
        )
    }
    Row(modifier.fillMaxWidth(), horizontalArrangement = if (mine) Arrangement.End else Arrangement.Start) {
        Column(
            horizontalAlignment = if (mine) Alignment.End else Alignment.Start,
            modifier = Modifier.widthIn(max = 300.dp),
        ) {
            Surface(
                shape = bubbleShape,
                color = if (mine) colors.primaryContainer else colors.surfaceContainerHigh,
                contentColor = if (mine) colors.onPrimaryContainer else colors.onSurface,
            ) {
                Text(text, Modifier.padding(horizontal = Space.Trim, vertical = Space.Compact), style = MaterialTheme.typography.bodyMedium)
            }
            if (time != null) {
                Spacer(Modifier.height(Space.Tiny))
                Text(time, style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
            }
        }
    }
}
