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
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.lordreset.fnb58.core.R

/**
 * A compact media row (the mini player): artwork stand-in, title/artist,
 * play-pause and a thin progress line. One line each, so it survives any
 * width, and the whole row is bounded to the card.
 */
@Composable
fun MediaPlayerBar(
    title: String,
    artist: String,
    playing: Boolean,
    onPlayPause: () -> Unit,
    modifier: Modifier = Modifier,
    progress: Float = 0.3f,
) = MediaPlayerBarBackend(title = title, artist = artist, playing = playing, onPlayPause = onPlayPause, modifier = modifier, progress = progress)

// Backends: the bodies behind the one-line presets above.

@Composable
fun MediaPlayerBarBackend(title: String, artist: String, playing: Boolean, onPlayPause: () -> Unit, modifier: Modifier, progress: Float) {
    val colors = MaterialTheme.colorScheme
    Surface(shape = MaterialTheme.shapes.largeIncreased, color = colors.surfaceContainerHigh, modifier = modifier.fillMaxWidth()) {
        Column(Modifier.padding(horizontal = Space.Trim, vertical = Space.Compact)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier.size(Space.Broad).clip(MaterialTheme.shapes.small).background(colors.primaryContainer),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(painterResource(R.drawable.ic_bolt), null, Modifier.size(22.dp), tint = colors.onPrimaryContainer)
                }
                Spacer(Modifier.width(Space.Medium))
                Column(Modifier.weight(1f)) {
                    Text(title, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(artist, style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                MorphIconButton(onClick = onPlayPause, description = if (playing) "Pause" else "Play") {
                    Icon(painterResource(if (playing) R.drawable.ic_pause else R.drawable.ic_play), null)
                }
            }
            Spacer(Modifier.height(Space.Small))
            LinearProgressIndicator(
                progress = { progress.coerceIn(0f, 1f) },
                modifier = Modifier.fillMaxWidth().height(3.dp),
            )
        }
    }
}
