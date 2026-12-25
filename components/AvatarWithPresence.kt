package com.lordreset.fnb58.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Avatar circle with initials and optional online presence dot. */
@Composable
fun AvatarWithPresence(
    name: String,
    online: Boolean = false,
    size: Dp = Space.Gap,
    modifier: Modifier = Modifier,
) = AvatarWithPresenceBackend(name = name, online = online, size = size, modifier = modifier)

// Backends: the bodies behind the one-line presets above.

@Composable
fun AvatarWithPresenceBackend(name: String, online: Boolean, size: Dp, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    val initials = name.split(" ").filter { it.isNotBlank() }.take(2).map { it.first().uppercaseChar() }.joinToString("")
    Box(modifier) {
        Surface(shape = CircleShape, color = colors.primaryContainer, modifier = Modifier.size(size)) {
            Box(contentAlignment = Alignment.Center) {
                Text(initials.ifEmpty { "?" }, style = MaterialTheme.typography.labelMedium, color = colors.onPrimaryContainer)
            }
        }
        if (online) {
            Box(
                Modifier
                    .size(size * 0.28f)
                    .align(Alignment.BottomEnd)
                    .offset(x = Space.Hairline, y = Space.Hairline)
                    .clip(CircleShape)
                    .background(colors.primary),
            )
        }
    }
}
