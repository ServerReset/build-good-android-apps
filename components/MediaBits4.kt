package com.lordreset.fnb58.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.rememberTransformableState
import androidx.compose.foundation.gestures.transformable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.lordreset.fnb58.core.R
import com.lordreset.fnb58.ui.theme.StudioShape

/** Zoom clamped into its allowed range. Pure, tested. */
fun clampZoom(zoom: Float, min: Float = 1f, max: Float = 4f): Float = zoom.coerceIn(min, max)

/** A 2-column call grid: initials tile per participant, a mute badge and the name. */
@Composable
fun VideoCallGrid(
    participants: List<String>,
    modifier: Modifier = Modifier,
    muted: Set<String> = emptySet(),
) = VideoCallGridBackend(participants = participants, modifier = modifier, muted = muted)

/** Now playing plus the upcoming tracks: the queue every music app shows. */
@Composable
fun MusicQueue(
    nowPlaying: String,
    artist: String,
    upcoming: List<String>,
    modifier: Modifier = Modifier,
) = MusicQueueBackend(nowPlaying = nowPlaying, artist = artist, upcoming = upcoming, modifier = modifier)

/**
 * A pinch-to-zoom / pan surface (a stand-in image here): the zoom is clamped by
 * [clampZoom] and applied in graphicsLayer, so gesture frames never recompose.
 */
@Composable
fun ZoomableImage(modifier: Modifier = Modifier) = ZoomableImageBackend(modifier = modifier)

// Backends: the bodies behind the one-line presets above.

@Composable
fun VideoCallGridBackend(participants: List<String>, modifier: Modifier, muted: Set<String>) {
    val colors = MaterialTheme.colorScheme
    val tones = listOf(colors.primaryContainer, colors.secondaryContainer, colors.tertiaryContainer)
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(Space.Small)) {
        participants.chunked(2).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(Space.Small)) {
                row.forEachIndexed { index, name ->
                    Box(
                        Modifier
                            .weight(1f)
                            .aspectRatio(4f / 3f)
                            .clip(MaterialTheme.shapes.medium)
                            .background(tones[(index + row.size) % tones.size]),
                    ) {
                        Text(
                            avatarInitials(name),
                            Modifier.align(Alignment.Center),
                            style = MaterialTheme.typography.headlineSmall,
                        )
                        Text(
                            name.substringBefore(' '),
                            Modifier.align(Alignment.BottomStart).padding(Space.Small),
                            style = MaterialTheme.typography.labelSmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        if (name in muted) {
                            Box(
                                Modifier.align(Alignment.TopEnd).padding(Space.Cozy).size(22.dp).background(colors.error, CircleShape),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(painterResource(R.drawable.ic_mic), "Muted", Modifier.size(Space.Medium), tint = colors.onError)
                            }
                        }
                    }
                }
                if (row.size == 1) Spacer(Modifier.weight(1f))
            }
        }
    }
}

@Composable
fun MusicQueueBackend(nowPlaying: String, artist: String, upcoming: List<String>, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    Column(modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(Space.Broad).clip(MaterialTheme.shapes.small).background(colors.secondaryContainer),
                contentAlignment = Alignment.Center,
            ) {
                Icon(painterResource(R.drawable.ic_bolt), null, Modifier.size(22.dp), tint = colors.onSecondaryContainer)
            }
            Spacer(Modifier.width(Space.Medium))
            Column(Modifier.weight(1f)) {
                Text(nowPlaying, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(artist, style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            IconButton(onClick = {}) { Icon(painterResource(R.drawable.ic_pause), "Pause") }
        }
        Spacer(Modifier.height(Space.Cozy))
        HorizontalDivider()
        Text(
            "Up next",
            Modifier.padding(top = Space.Cozy, bottom = Space.Tiny),
            style = MaterialTheme.typography.labelMedium,
            color = colors.onSurfaceVariant,
        )
        upcoming.forEachIndexed { index, track ->
            Row(Modifier.fillMaxWidth().padding(vertical = 5.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "${index + 1}",
                    Modifier.width(Space.Wide),
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.onSurfaceVariant,
                )
                Text(track, Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Icon(painterResource(R.drawable.ic_drag_handle), "Reorder", Modifier.size(Space.Roomy), tint = colors.onSurfaceVariant)
            }
        }
    }
}

@Composable
fun ZoomableImageBackend(modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    var zoom by remember { mutableFloatStateOf(1f) }
    var pan by remember { mutableStateOf(Offset.Zero) }
    val transformable = rememberTransformableState { zoomChange, panChange, _ ->
        zoom = clampZoom(zoom * zoomChange)
        pan += panChange
    }
    Box(
        modifier
            .fillMaxWidth()
            .height(200.dp)
            .clip(MaterialTheme.shapes.largeIncreased)
            .background(colors.tertiaryContainer)
            .transformable(transformable),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            Modifier
                .size(120.dp)
                .graphicsLayer {
                    scaleX = zoom
                    scaleY = zoom
                    translationX = pan.x
                    translationY = pan.y
                }
                .background(colors.tertiary, RoundedCornerShape(StudioShape.Standard)),
            contentAlignment = Alignment.Center,
        ) {
            Text("Pinch me", color = colors.onTertiary, style = MaterialTheme.typography.labelMedium)
        }
        Text(
            (zoom * 100).toInt().toString() + "%",
            Modifier.align(Alignment.BottomEnd).padding(Space.Small),
            style = MaterialTheme.typography.labelSmall,
            color = colors.onTertiaryContainer,
        )
    }
}
