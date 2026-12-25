package com.lordreset.fnb58.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlin.math.max
import kotlin.math.roundToInt

/** Heart rate zone 1..5 from bpm and max HR. Pure, tested. */
fun hrZone(bpm: Int, maxHr: Int = 190) : Int = hrZoneBackend(bpm = bpm, maxHr = maxHr)

/** ROI percent. Pure, tested. */
fun roiPercent(gainCents: Int, costCents: Int) : Int = roiPercentBackend(gainCents = gainCents, costCents = costCents)

/** WPM. Pure, tested. */
fun wpm(words: Int, minutes: Float) : Int = wpmBackend(words = words, minutes = minutes)

/** Guess MIME from filename. Pure, tested. */
fun guessMime(name: String) : String = guessMimeBackend(name = name)

/** Simple average of ints. Pure, tested. */
fun averageInt(values: List<Int>) : Int = averageIntBackend(values = values)

@Composable
fun HrZoneCard(bpm: Int, maxHr: Int = 190, modifier: Modifier = Modifier) = HrZoneCardBackend(bpm = bpm, maxHr = maxHr, modifier = modifier)

@Composable
fun RoiWpmCard(gainCents: Int, costCents: Int, words: Int, minutes: Float, modifier: Modifier = Modifier) = RoiWpmCardBackend(gainCents = gainCents, costCents = costCents, words = words, minutes = minutes, modifier = modifier)

@Composable
fun MimeCard(names: List<String>, modifier: Modifier = Modifier) = MimeCardBackend(names = names, modifier = modifier)

// Backends: the bodies behind the one-line presets above.

@Composable
fun HrZoneCardBackend(bpm: Int, maxHr: Int, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    val z = hrZone(bpm, maxHr)
    Surface(shape = MaterialTheme.shapes.large, color = colors.surfaceContainerLow, modifier = modifier.fillMaxWidth()) {
        Column(Modifier.padding(Space.Roomy)) {
            Text("Heart rate $bpm bpm", style = MaterialTheme.typography.titleSmall)
            Text("Zone $z", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = colors.primary)
        }
    }
}

@Composable
fun RoiWpmCardBackend(gainCents: Int, costCents: Int, words: Int, minutes: Float, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    Surface(shape = MaterialTheme.shapes.large, color = colors.surfaceContainerLow, modifier = modifier.fillMaxWidth()) {
        Row(Modifier.padding(Space.Roomy), horizontalArrangement = Arrangement.SpaceBetween) {
            Column { Text("ROI ${roiPercent(gainCents, costCents)}%", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold); Text("gain vs cost", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant) }
            Column { Text("${wpm(words, minutes)} WPM", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold); Text("reading speed", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant) }
        }
    }
}

@Composable
fun MimeCardBackend(names: List<String>, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    Surface(shape = MaterialTheme.shapes.large, color = colors.surfaceContainerLow, modifier = modifier.fillMaxWidth()) {
        Column(Modifier.padding(Space.Roomy), verticalArrangement = Arrangement.spacedBy(Space.Snug)) {
            names.forEach { n -> Text("$n → ${guessMime(n)}", style = MaterialTheme.typography.labelSmall) }
        }
    }
}

// Backends: the bodies behind the one-line presets above.

fun hrZoneBackend(bpm: Int, maxHr: Int) : Int {
    val maxH = max(100, maxHr)
    val pct = (max(0, bpm) * 100f) / maxH
    return when {
        pct < 60f -> 1
        pct < 70f -> 2
        pct < 80f -> 3
        pct < 90f -> 4
        else -> 5
    }
}

fun roiPercentBackend(gainCents: Int, costCents: Int) : Int {
    if (costCents == 0) return 0
    return (((gainCents - costCents) * 100.0) / costCents).roundToInt()
}

fun wpmBackend(words: Int, minutes: Float) : Int {
    val m = minutes
    if (m <= 0f) return 0
    return (max(0, words) / m).roundToInt()
}

fun averageIntBackend(values: List<Int>) : Int {
    if (values.isEmpty()) return 0
    return (values.sum().toDouble() / values.size).roundToInt()
}

// Backends: the bodies behind the one-line presets above.

fun guessMimeBackend(name: String) : String = when (name.substringAfterLast('.', "").lowercase()) {
    "jpg", "jpeg" -> "image/jpeg"
    "png" -> "image/png"
    "gif" -> "image/gif"
    "webp" -> "image/webp"
    "mp4" -> "video/mp4"
    "mp3" -> "audio/mpeg"
    "wav" -> "audio/wav"
    "pdf" -> "application/pdf"
    "csv" -> "text/csv"
    "txt" -> "text/plain"
    "json" -> "application/json"
    "apk" -> "application/vnd.android.package-archive"
    else -> "application/octet-stream"
}
