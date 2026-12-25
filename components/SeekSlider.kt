// Shared component from the build-android-material3 skill (ServerReset/build-good-android-apps).
// Vendor-copy into your app: change the package line and the marked constants.

package com.example.m3e.components

import com.lordreset.fnb58.ui.components.Space

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.roundToIntPx
import kotlin.math.roundToInt

/**
 * Media seek bar on the stock [Slider]: scrub hooks bracket the drag (pause +
 * scrubbing mode on the first change, resume on finish), the held time rides
 * over the thumb, and position/duration stay in the semantics. Wire
 * [onScrubStart]/[onScrub]/[onScrubEnd] to the player (e.g. ExoPlayer:
 * pause + `isScrubbingModeEnabled`, `seekTo`, restore on end).
 */
@Composable
fun SeekSlider(
    fraction: Float,
    durationText: String,
    positionDescription: String,
    enabled: Boolean,
    onScrubStart: () -> Unit,
    onScrub: (Float) -> Unit,
    onScrubEnd: () -> Unit,
    modifier: Modifier = Modifier,
    positionText: String = "",
) = SeekSliderBackend(fraction = fraction, durationText = durationText, positionDescription = positionDescription, enabled = enabled, onScrubStart = onScrubStart, onScrub = onScrub, onScrubEnd = onScrubEnd, modifier = modifier, positionText = positionText)

// Backends: the bodies behind the one-line presets above.

@Composable
fun SeekSliderBackend(fraction: Float, durationText: String, positionDescription: String, enabled: Boolean, onScrubStart: () -> Unit, onScrub: (Float) -> Unit, onScrubEnd: () -> Unit, modifier: Modifier, positionText: String) {
    var scrub by remember { mutableStateOf<Float?>(null) }
    var width by remember { mutableStateOf(0f) }
    val held = scrub != null
    val shown = scrub ?: fraction
    Column(modifier.fillMaxWidth().padding(horizontal = Space.Wide).onSizeChanged { width = it.width.toFloat() }) {
        androidx.compose.foundation.layout.Box(Modifier.fillMaxWidth().height(Space.Deep)) {
            if (held) {
                Text(
                    positionText,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold, fontFeatureSettings = "tnum"),
                    modifier = Modifier.align(Alignment.BottomStart).offset {
                        IntOffset((shown * width - 18.dp.toPx()).roundToInt().coerceAtLeast(0), 0)
                    },
                )
            }
        }
        Slider(
            value = shown,
            onValueChange = { value ->
                if (scrub == null) onScrubStart()
                scrub = value
                onScrub(value)
            },
            onValueChangeFinished = {
                onScrubEnd()
                scrub = null
            },
            enabled = enabled,
            valueRange = 0f..1f,
            modifier = Modifier
                .fillMaxWidth()
                .semantics {
                    contentDescription = positionDescription
                    stateDescription = "$positionText / $durationText"
                },
        )
        Row(Modifier.fillMaxWidth().padding(top = Space.Tiny)) {
            Text(positionText, style = MaterialTheme.typography.labelSmall, modifier = Modifier.weight(1f))
            Text(durationText, style = MaterialTheme.typography.labelSmall)
        }
    }
}
