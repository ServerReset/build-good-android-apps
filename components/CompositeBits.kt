package com.lordreset.fnb58.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.lordreset.fnb58.core.R
import androidx.compose.ui.draw.rotate

/** A metric with its trend: value, delta and the sparkline shape of the series. */
@Composable
fun TrendCard(
    label: String,
    value: String,
    series: List<Float>,
    modifier: Modifier = Modifier,
    unit: String = "",
) = TrendCardBackend(label = label, value = value, series = series, modifier = modifier, unit = unit)

/** A voice recorder card: timer, live waveform and the record / stop control. */
@Composable
fun RecorderCard(
    recording: Boolean,
    onToggle: () -> Unit,
    elapsed: String,
    modifier: Modifier = Modifier,
) = RecorderCardBackend(recording = recording, onToggle = onToggle, elapsed = elapsed, modifier = modifier)

/** An hourly forecast: one column per hour (hour, glyph, temperature). */
@Composable
fun WeatherHourlyStrip(
    hours: List<Triple<String, Int, Int>>,
    modifier: Modifier = Modifier,
) = WeatherHourlyStripBackend(hours = hours, modifier = modifier)

// Backends: the bodies behind the one-line presets above.

@Composable
fun TrendCardBackend(label: String, value: String, series: List<Float>, modifier: Modifier, unit: String) {
    val colors = MaterialTheme.colorScheme
    val delta = if (series.size >= 2 && series.first() != 0f) {
        (series.last() - series.first()) / kotlin.math.abs(series.first())
    } else {
        0f
    }
    Surface(shape = MaterialTheme.shapes.largeIncreased, color = colors.surfaceContainerLow, modifier = modifier.fillMaxWidth()) {
        Column(Modifier.padding(Space.Trim)) {
            Text(label, style = MaterialTheme.typography.labelMedium, color = colors.onSurfaceVariant)
            Row(verticalAlignment = Alignment.Bottom) {
                Text(value, style = MaterialTheme.typography.headlineSmall.copy(fontFeatureSettings = "tnum"))
                if (unit.isNotEmpty()) {
                    Spacer(Modifier.width(Space.Snug))
                    Text(unit, style = MaterialTheme.typography.labelMedium, color = colors.onSurfaceVariant)
                }
                Spacer(Modifier.weight(1f))
                val up = delta >= 0f
                Icon(
                    painterResource(R.drawable.ic_expand_more),
                    null,
                    Modifier.size(Space.Trim).then(if (up) Modifier.rotate(180f) else Modifier),
                    tint = colors.primary,
                )
                Text(
                    (if (up) "+" else "") + "%.0f%%".format(delta * 100),
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.primary,
                )
            }
            Spacer(Modifier.height(Space.Snug))
            Sparkline(series)
        }
    }
}

@Composable
fun RecorderCardBackend(recording: Boolean, onToggle: () -> Unit, elapsed: String, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    Surface(shape = MaterialTheme.shapes.largeIncreased, color = colors.surfaceContainerLow, modifier = modifier.fillMaxWidth()) {
        Column(Modifier.padding(Space.Trim)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                LiveDot(label = if (recording) "Recording" else "Ready", live = recording)
                Spacer(Modifier.weight(1f))
                Text(elapsed, style = MaterialTheme.typography.titleMedium.copy(fontFeatureSettings = "tnum"))
            }
            Spacer(Modifier.height(Space.Cozy))
            Waveform(active = recording)
            Spacer(Modifier.height(Space.Compact))
            Row(horizontalArrangement = Arrangement.Center, modifier = Modifier.fillMaxWidth()) {
                MorphIconButton(
                    onClick = onToggle,
                    description = if (recording) "Stop recording" else "Start recording",
                    filled = true,
                ) {
                    Icon(
                        painterResource(if (recording) R.drawable.ic_stop else R.drawable.ic_mic),
                        null,
                    )
                }
            }
        }
    }
}

@Composable
fun WeatherHourlyStripBackend(hours: List<Triple<String, Int, Int>>, modifier: Modifier) {
    Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        hours.forEach { (hour, icon, temp) ->
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(hour, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Icon(
                    painterResource(icon),
                    null,
                    Modifier.size(18.dp),
                    tint = MaterialTheme.colorScheme.primary,
                )
                Text("$temp°", style = MaterialTheme.typography.labelMedium)
            }
        }
    }
}
