package com.lordreset.fnb58.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.lordreset.fnb58.ui.theme.SmallTileShape

/** Resolved tile + value colors for [MetricTile]. Pure, tested. */
internal data class MetricTileColors(val tile: Color, val value: Color)

/**
 * Color resolution: alert tiles take the error container + error value
 * (alert outranks any tint); a specified [valueColor] is contrast-guarded
 * against the tile band; unspecified inherits the surface content color.
 */
internal fun metricTileColors(alert: Boolean, valueColor: Color, container: Color, errorContainer: Color, error: Color,) : MetricTileColors = metricTileColorsBackend(alert = alert, valueColor = valueColor, container = container, errorContainer = errorContainer, error = error)

/**
 * One live-reading stat tile (icon + label, tabular value + unit, footnote)
 * in the small-tile shape. Opaque material surface; [valueColor] carries
 * data tints (e.g. temperature) through the contrast guard.
 */
@Composable
fun MetricTile(@DrawableRes icon: Int, label: String, value: String, footnote: String, container: Color, modifier: Modifier = Modifier, unit: String = "", alert: Boolean = false, valueColor: Color = Color.Unspecified, trend: List<Float> = emptyList(),) = MetricTileBackend(icon = icon, label = label, value = value, footnote = footnote, container = container, modifier = modifier, unit = unit, alert = alert, valueColor = valueColor, trend = trend)

// Backends: the bodies behind the one-line presets above.

@Composable
fun MetricTileBackend(icon: Int, label: String, value: String, footnote: String, container: Color, modifier: Modifier, unit: String, alert: Boolean, valueColor: Color, trend: List<Float>) {
    val colors = MaterialTheme.colorScheme
    val resolved = metricTileColors(alert, valueColor, container, colors.errorContainer, colors.error)
    Surface(
        shape = SmallTileShape,
        color = resolved.tile,
        modifier = modifier,
    ) {
        Column(Modifier.padding(15.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(painterResource(icon), null, Modifier.size(18.dp), tint = colors.onSurfaceVariant)
                Spacer(Modifier.width(Space.Cozy))
                Text(label, style = MaterialTheme.typography.labelMedium, color = colors.onSurfaceVariant, modifier = Modifier.weight(1f), maxLines = 1)
            }
            Spacer(Modifier.height(Space.Small))
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    value,
                    style = MaterialTheme.typography.headlineSmall.copy(fontFeatureSettings = "tnum"),
                    color = resolved.value,
                    maxLines = 2,
                    modifier = Modifier.weight(1f, fill = false),
                )
                if (unit.isNotBlank()) {
                    Spacer(Modifier.width(5.dp))
                    Text(unit, style = MaterialTheme.typography.titleMedium, color = colors.onSurfaceVariant, modifier = Modifier.padding(bottom = 3.dp), maxLines = 1, softWrap = false)
                }
            }
            Spacer(Modifier.height(Space.Tiny))
            Text(footnote, style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant, maxLines = 2, overflow = TextOverflow.Ellipsis)
            if (trend.isNotEmpty()) {
                Spacer(Modifier.height(Space.Small))
                Sparkline(trend)
            }
        }
    }
}

// Backends: the bodies behind the one-line presets above.

internal fun metricTileColorsBackend(alert: Boolean, valueColor: Color, container: Color, errorContainer: Color, error: Color) : MetricTileColors {
    val tile = if (alert) errorContainer else container
    val value = when {
        alert -> error
        valueColor != Color.Unspecified -> valueColor.readableOn(bandOf(tile))
        else -> Color.Unspecified
    }
    return MetricTileColors(tile, value)
}
