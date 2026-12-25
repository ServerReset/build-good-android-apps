package com.lordreset.fnb58.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.lordreset.fnb58.core.R
import com.lordreset.fnb58.ui.theme.StudioShape

/**
 * A camera preview frame: dark surface, corner brackets, and a shutter button -
 * the layout any camera screen starts from.
 */
@Composable
fun CameraViewfinder(
    modifier: Modifier = Modifier,
    onCapture: () -> Unit = {},
    onFlip: () -> Unit = {},
) = CameraViewfinderBackend(modifier = modifier, onCapture = onCapture, onFlip = onFlip)

/** A voice-note bubble: play button, a small waveform and the duration. */
@Composable
fun AudioMessageBubble(
    durationSec: Int,
    modifier: Modifier = Modifier,
    playing: Boolean = false,
    onPlay: () -> Unit = {},
) = AudioMessageBubbleBackend(durationSec = durationSec, modifier = modifier, playing = playing, onPlay = onPlay)

/** A video card: thumbnail stand-in with a play badge and the duration. */
@Composable
fun VideoCard(
    title: String,
    durationSec: Int,
    modifier: Modifier = Modifier,
    onPlay: () -> Unit = {},
) = VideoCardBackend(title = title, durationSec = durationSec, modifier = modifier, onPlay = onPlay)

// Backends: the bodies behind the one-line presets above.

@Composable
fun CameraViewfinderBackend(modifier: Modifier, onCapture: () -> Unit, onFlip: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Box(
        modifier
            .fillMaxWidth()
            .aspectRatio(3f / 4f)
            .clip(MaterialTheme.shapes.largeIncreased)
            .background(Art.Night)
            .drawBehind {
                val len = Space.Deep.toPx()
                val inset = Space.Roomy.toPx()
                val stroke = 3.dp.toPx()
                val w = size.width
                val h = size.height
                listOf(
                    Offset(inset, inset) to Pair(1f, 1f),
                    Offset(w - inset, inset) to Pair(-1f, 1f),
                    Offset(inset, h - inset) to Pair(1f, -1f),
                    Offset(w - inset, h - inset) to Pair(-1f, -1f),
                ).forEach { (corner, dir) ->
                    drawLine(colors.onSurface, corner, corner + Offset(len * dir.first, 0f), stroke, StrokeCap.Round)
                    drawLine(colors.onSurface, corner, corner + Offset(0f, len * dir.second), stroke, StrokeCap.Round)
                }
            },
    ) {
        Row(
            Modifier.align(Alignment.BottomCenter).padding(Space.Wide),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Space.Deep),
        ) {
            Box(
                Modifier.size(44.dp).clip(CircleShape).background(colors.surfaceContainerHigh),
                contentAlignment = Alignment.Center,
            ) {
                Icon(painterResource(R.drawable.ic_flag), "Flip camera", Modifier.size(Space.Wide))
            }
            Box(
                Modifier.size(68.dp).clip(CircleShape).background(colors.onSurface).padding(Space.Cozy),
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    Modifier.fillMaxSize().clip(CircleShape).background(colors.primary),
                ) {
                    Text(
                        "Shutter",
                        Modifier.align(Alignment.Center),
                        color = colors.onPrimary,
                        style = MaterialTheme.typography.labelSmall,
                    )
                }
            }
            Spacer(Modifier.width(44.dp))
        }
    }
}

@Composable
fun AudioMessageBubbleBackend(durationSec: Int, modifier: Modifier, playing: Boolean, onPlay: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Surface(shape = MaterialTheme.shapes.medium, color = colors.surfaceContainerHigh, modifier = modifier) {
        Row(Modifier.padding(horizontal = Space.Compact, vertical = Space.Small), verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(36.dp).clip(CircleShape).background(colors.primary),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painterResource(if (playing) R.drawable.ic_pause else R.drawable.ic_play),
                    if (playing) "Pause" else "Play",
                    Modifier.size(18.dp),
                    tint = colors.onPrimary,
                )
            }
            Spacer(Modifier.width(Space.Compact))
            Waveform(Modifier.weight(1f), bars = 18, active = playing)
            Spacer(Modifier.width(Space.Small))
            Text(formatElapsed(durationSec * 1000L), style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
        }
    }
}

@Composable
fun VideoCardBackend(title: String, durationSec: Int, modifier: Modifier, onPlay: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Surface(shape = MaterialTheme.shapes.largeIncreased, color = colors.surfaceContainerLow, modifier = modifier.fillMaxWidth()) {
        Column {
            Box(
                Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
                    .background(colors.tertiaryContainer),
            ) {
                Box(
                    Modifier.align(Alignment.Center).size(Space.Broad).clip(CircleShape).background(colors.surface.copy(alpha = 0.85f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(painterResource(R.drawable.ic_play), "Play video", Modifier.size(Space.Loose), tint = colors.primary)
                }
                Text(
                    formatElapsed(durationSec * 1000L),
                    Modifier.align(Alignment.BottomEnd).padding(Space.Small).background(colors.scrim, RoundedCornerShape(StudioShape.Tiny)).padding(horizontal = Space.Cozy, vertical = Space.Tiny),
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.onSurface,
                )
            }
            Text(title, Modifier.padding(Space.Medium), style = MaterialTheme.typography.titleSmall)
        }
    }
}
