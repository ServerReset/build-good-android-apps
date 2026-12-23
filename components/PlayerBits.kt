package com.lordreset.fnb58.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt

/** The wheel colour for a hue 0..360 at full saturation and value. Pure, tested. */
fun hueColor(hue: Float): Color =
    Color.hsv(((hue % 360f) + 360f) % 360f, 1f, 1f)

/**
 * A hue slider: a rainbow track with a thumb, reading a 0..360 hue. Uses the
 * stock slider for the gesture (so drags and a11y work) and paints the rainbow
 * behind it.
 */
@Composable
fun HueSlider(
    hue: Float,
    onHueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    label: String = "Accent",
) {
    val colors = MaterialTheme.colorScheme
    Column(modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(20.dp).clip(CircleShape).background(hueColor(hue)))
            Spacer(Modifier.width(8.dp))
            Text(label, Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
            Text("${hue.roundToInt()}°", style = MaterialTheme.typography.labelMedium, color = colors.onSurfaceVariant)
        }
        Box(Modifier.fillMaxWidth().height(28.dp), contentAlignment = Alignment.Center) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.horizontalGradient(
                            listOf(0f, 60f, 120f, 180f, 240f, 300f, 360f).map { hueColor(it) },
                        ),
                    ),
            )
            Slider(
                value = hue,
                onValueChange = onHueChange,
                valueRange = 0f..360f,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

/** A full player: artwork, title/artist, seek line with times, and the transport row. */
@Composable
fun FullPlayerControls(
    title: String,
    artist: String,
    positionSec: Int,
    durationSec: Int,
    playing: Boolean,
    onPlayPause: () -> Unit,
    modifier: Modifier = Modifier,
    onSeek: (Int) -> Unit = {},
) {
    val colors = MaterialTheme.colorScheme
    Column(modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            Modifier
                .fillMaxWidth()
                .height(140.dp)
                .clip(MaterialTheme.shapes.largeIncreased)
                .background(Brush.linearGradient(listOf(colors.secondaryContainer, colors.tertiaryContainer))),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                androidx.compose.ui.res.painterResource(com.lordreset.fnb58.core.R.drawable.ic_bolt),
                null,
                Modifier.size(46.dp),
                tint = colors.onSecondaryContainer,
            )
        }
        Spacer(Modifier.height(10.dp))
        Text(title, style = MaterialTheme.typography.titleMedium, maxLines = 1)
        Text(artist, style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant, maxLines = 1)
        Spacer(Modifier.height(6.dp))
        Slider(
            value = positionSec.toFloat(),
            onValueChange = { onSeek(it.roundToInt()) },
            valueRange = 0f..durationSec.coerceAtLeast(1).toFloat(),
            modifier = Modifier.fillMaxWidth(),
        )
        Row(Modifier.fillMaxWidth()) {
            Text(formatElapsed(positionSec * 1000L), style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
            Spacer(Modifier.weight(1f))
            Text(formatElapsed(durationSec * 1000L), style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
        }
        Spacer(Modifier.height(4.dp))
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            MorphIconButton(onClick = {}, description = "Shuffle") {
                Icon(androidx.compose.ui.res.painterResource(com.lordreset.fnb58.core.R.drawable.ic_arrow_forward), null)
            }
            MorphIconButton(onClick = {}, description = "Previous") {
                Icon(androidx.compose.ui.res.painterResource(com.lordreset.fnb58.core.R.drawable.ic_chevron_left), null)
            }
            MorphIconButton(onClick = onPlayPause, description = if (playing) "Pause" else "Play", filled = true) {
                Icon(
                    androidx.compose.ui.res.painterResource(
                        if (playing) com.lordreset.fnb58.core.R.drawable.ic_pause else com.lordreset.fnb58.core.R.drawable.ic_play,
                    ),
                    null,
                )
            }
            MorphIconButton(onClick = {}, description = "Next") {
                Icon(androidx.compose.ui.res.painterResource(com.lordreset.fnb58.core.R.drawable.ic_chevron_right), null)
            }
            MorphIconButton(onClick = {}, description = "Repeat") {
                Icon(androidx.compose.ui.res.painterResource(com.lordreset.fnb58.core.R.drawable.ic_refresh), null)
            }
        }
    }
}
