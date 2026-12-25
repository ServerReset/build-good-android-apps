package com.lordreset.fnb58.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlin.math.abs
import kotlin.math.roundToInt

/** Formats milliseconds as mm:ss.cc (centiseconds). Pure, tested. */
fun formatStopwatch(ms: Long) : String = formatStopwatchBackend(ms = ms)

/** Formats a lap delta as +m:ss.cc / -m:ss.cc. Pure, tested. */
fun formatLapDelta(deltaMs: Long) : String = formatLapDeltaBackend(deltaMs = deltaMs)

/** Human-readable bytes (B/KB/MB/GB). Pure, tested. */
fun formatBytes(bytes: Long) : String = formatBytesBackend(bytes = bytes)

/** Human-readable bit rate (bps/Kbps/Mbps/Gbps). Pure, tested. */
fun formatBitrate(bitsPerSecond: Long) : String = formatBitrateBackend(bitsPerSecond = bitsPerSecond)

/** Color to #RRGGBB hex. Pure, tested. */
fun colorToHex(color: Color) : String = colorToHexBackend(color = color)

/** Parse #RRGGBB or RRGGBB to Color, or null. Pure, tested. */
fun parseHexColor(hex: String) : Color? = parseHexColorBackend(hex = hex)

/** Normalize segment weights to fractions summing to 1. Pure, tested. */
fun normalizeSegments(weights: List<Float>) : List<Float> = normalizeSegmentsBackend(weights = weights)

/** A stopwatch readout card. */
@Composable
fun StopwatchCard(elapsedMs: Long, laps: List<Long>, running: Boolean, modifier: Modifier = Modifier) = StopwatchCardBackend(elapsedMs = elapsedMs, laps = laps, running = running, modifier = modifier)

/** A transfer stats row. */
@Composable
fun TransferStatsCard(bytes: Long, bitrate: Long, modifier: Modifier = Modifier) = TransferStatsCardBackend(bytes = bytes, bitrate = bitrate, modifier = modifier)

/** A row of color swatches with hex labels. */
@Composable
fun SwatchRow(colors: List<Color>, selected: Int, onSelect: (Int) -> Unit, modifier: Modifier = Modifier) = SwatchRowBackend(colors = colors, selected = selected, onSelect = onSelect, modifier = modifier)

/** A multi-segment progress bar. */
@Composable
fun SegmentedProgress(segments: List<Pair<Float, Color>>, modifier: Modifier = Modifier) = SegmentedProgressBackend(segments = segments, modifier = modifier)

// Backends: the bodies behind the one-line presets above.

@Composable
fun StopwatchCardBackend(elapsedMs: Long, laps: List<Long>, running: Boolean, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    Surface(shape = MaterialTheme.shapes.large, color = colors.surfaceContainerLow, modifier = modifier.fillMaxWidth()) {
        Column(Modifier.padding(Space.Roomy), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                formatStopwatch(elapsedMs),
                style = MaterialTheme.typography.displaySmall.copy(fontFeatureSettings = "tnum"),
                fontWeight = FontWeight.Bold,
            )
            Text(if (running) "Running" else "Paused", style = MaterialTheme.typography.labelMedium, color = colors.onSurfaceVariant)
            if (laps.isNotEmpty()) {
                Spacer(Modifier.height(Space.Compact))
                laps.takeLast(3).reversed().forEachIndexed { i, lap ->
                    val prev = laps.getOrNull(laps.size - 1 - i - 1) ?: 0L
                    val delta = lap - prev
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Lap ${laps.size - i}", style = MaterialTheme.typography.bodySmall)
                        Text(formatLapDelta(delta), style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"), color = colors.onSurfaceVariant)
                    }
                }
            }
        }
    }
}

@Composable
fun TransferStatsCardBackend(bytes: Long, bitrate: Long, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    Surface(shape = MaterialTheme.shapes.large, color = colors.surfaceContainerLow, modifier = modifier.fillMaxWidth()) {
        Row(Modifier.padding(Space.Roomy), horizontalArrangement = Arrangement.SpaceEvenly) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(formatBytes(bytes), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text("Transferred", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(formatBitrate(bitrate), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text("Speed", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
            }
        }
    }
}

@Composable
fun SwatchRowBackend(colors: List<Color>, selected: Int, onSelect: (Int) -> Unit, modifier: Modifier) {
    val scheme = MaterialTheme.colorScheme
    Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(Space.Compact)) {
        colors.forEachIndexed { i, c ->
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.clickable { onSelect(i) }) {
                Box(
                    Modifier.size(if (i == selected) Space.Gap else 34.dp).clip(CircleShape).background(c),
                )
                Spacer(Modifier.height(Space.Snug))
                Text(colorToHex(c), style = MaterialTheme.typography.labelSmall, color = if (i == selected) scheme.primary else scheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
fun SegmentedProgressBackend(segments: List<Pair<Float, Color>>, modifier: Modifier) {
    val fracs = normalizeSegments(segments.map { it.first })
    Row(modifier.fillMaxWidth().height(Space.Medium).clip(MaterialTheme.shapes.small)) {
        segments.forEachIndexed { i, (_, color) ->
            val f = fracs.getOrElse(i) { 0f }
            if (f > 0f) Box(Modifier.weight(f).height(Space.Medium).background(color))
        }
    }
}

// Backends: the bodies behind the one-line presets above.

fun formatStopwatchBackend(ms: Long) : String {
    val total = abs(ms)
    val centis = (total % 1000) / 10
    val seconds = (total / 1000) % 60
    val minutes = (total / 60000) % 60
    val hours = total / 3600000
    val sign = if (ms < 0) "-" else ""
    return if (hours > 0) "%s%d:%02d:%02d.%02d".format(sign, hours, minutes, seconds, centis)
    else "%s%02d:%02d.%02d".format(sign, minutes, seconds, centis)
}

fun formatLapDeltaBackend(deltaMs: Long) : String {
    val sign = if (deltaMs >= 0) "+" else "-"
    return sign + formatStopwatch(abs(deltaMs))
}

fun formatBytesBackend(bytes: Long) : String {
    val b = abs(bytes).toDouble()
    val sign = if (bytes < 0) "-" else ""
    return when {
        b < 1024 -> "$sign${bytes} B"
        b < 1024 * 1024 -> "%s%.1f KB".format(sign, b / 1024)
        b < 1024 * 1024 * 1024 -> "%s%.1f MB".format(sign, b / (1024 * 1024))
        else -> "%s%.2f GB".format(sign, b / (1024 * 1024 * 1024))
    }
}

fun formatBitrateBackend(bitsPerSecond: Long) : String {
    val b = abs(bitsPerSecond).toDouble()
    val sign = if (bitsPerSecond < 0) "-" else ""
    return when {
        b < 1000 -> "$sign${bitsPerSecond} bps"
        b < 1_000_000 -> "%s%.1f Kbps".format(sign, b / 1000)
        b < 1_000_000_000 -> "%s%.1f Mbps".format(sign, b / 1_000_000)
        else -> "%s%.2f Gbps".format(sign, b / 1_000_000_000)
    }
}

fun colorToHexBackend(color: Color) : String {
    val r = (color.red.coerceIn(0f, 1f) * 255).roundToInt()
    val g = (color.green.coerceIn(0f, 1f) * 255).roundToInt()
    val b = (color.blue.coerceIn(0f, 1f) * 255).roundToInt()
    return "#%02X%02X%02X".format(r, g, b)
}

fun parseHexColorBackend(hex: String) : Color? {
    val clean = hex.trim().removePrefix("#")
    if (clean.length != 6 || clean.any { !it.isDigit() && it.lowercaseChar() !in 'a'..'f' }) return null
    val r = clean.substring(0, 2).toInt(16)
    val g = clean.substring(2, 4).toInt(16)
    val b = clean.substring(4, 6).toInt(16)
    return Color(r, g, b)
}

fun normalizeSegmentsBackend(weights: List<Float>) : List<Float> {
    val safe = weights.map { if (it.isFinite() && it > 0f) it else 0f }
    val total = safe.sum()
    if (total <= 0f) return List(weights.size) { 0f }
    return safe.map { it / total }
}
