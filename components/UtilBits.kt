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

/** Tip and total in cents. Pure, tested. */
data class TipResult(val tipCents: Int, val totalCents: Int, val perPersonCents: Int)
fun calcTip(billCents: Int, tipPercent: Int, people: Int = 1) : TipResult = calcTipBackend(billCents = billCents, tipPercent = tipPercent, people = people)

/** Pass/fail by threshold. Pure, tested. */
fun passFail(score: Int, threshold: Int = 60): String = if (score >= threshold) "Pass" else "Fail"

/** File kind from extension. Pure, tested. */
fun fileKind(name: String) : String = fileKindBackend(name = name)

/** Availability count. Pure, tested. */
fun availableSlots(slots: List<Boolean>): Int = slots.count { it }

/** km <-> miles. Pure, tested. */
fun kmToMiles(km: Float): Float = km * 0.621371f
fun milesToKm(miles: Float): Float = miles * 1.60934f

@Composable
fun TipCard(billCents: Int, tipPercent: Int, people: Int, modifier: Modifier = Modifier) = TipCardBackend(billCents = billCents, tipPercent = tipPercent, people = people, modifier = modifier)

@Composable
fun PassFailCard(score: Int, threshold: Int = 60, modifier: Modifier = Modifier) = PassFailCardBackend(score = score, threshold = threshold, modifier = modifier)

@Composable
fun FileKindCard(names: List<String>, modifier: Modifier = Modifier) = FileKindCardBackend(names = names, modifier = modifier)

@Composable
fun AvailabilityCard(slots: List<Boolean>, modifier: Modifier = Modifier) = AvailabilityCardBackend(slots = slots, modifier = modifier)

@Composable
fun DistanceCard(km: Float, modifier: Modifier = Modifier) = DistanceCardBackend(km = km, modifier = modifier)

// Backends: the bodies behind the one-line presets above.

@Composable
fun TipCardBackend(billCents: Int, tipPercent: Int, people: Int, modifier: Modifier) {
    val r = calcTip(billCents, tipPercent, people)
    val colors = MaterialTheme.colorScheme
    Surface(shape = MaterialTheme.shapes.large, color = colors.surfaceContainerLow, modifier = modifier.fillMaxWidth()) {
        Column(Modifier.padding(Space.Roomy)) {
            Text("Tip calculator", style = MaterialTheme.typography.titleSmall)
            Spacer(Modifier.height(Space.Cozy))
            Text("Tip ${formatCents(r.tipCents)} · Total ${formatCents(r.totalCents)}", style = MaterialTheme.typography.bodyMedium)
            Text("${formatCents(r.perPersonCents)} per person ($people)", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
        }
    }
}

@Composable
fun PassFailCardBackend(score: Int, threshold: Int, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    val pass = passFail(score, threshold) == "Pass"
    Surface(shape = MaterialTheme.shapes.large, color = if (pass) colors.primaryContainer else colors.errorContainer, modifier = modifier.fillMaxWidth()) {
        Row(Modifier.padding(Space.Roomy), horizontalArrangement = Arrangement.SpaceBetween) {
            Column {
                Text("Score $score / 100", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Text("Threshold $threshold", style = MaterialTheme.typography.labelSmall)
            }
            Text(passFail(score, threshold), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun FileKindCardBackend(names: List<String>, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    Surface(shape = MaterialTheme.shapes.large, color = colors.surfaceContainerLow, modifier = modifier.fillMaxWidth()) {
        Column(Modifier.padding(Space.Roomy), verticalArrangement = Arrangement.spacedBy(Space.Snug)) {
            names.forEach { n -> Text("$n → ${fileKind(n)}", style = MaterialTheme.typography.bodySmall) }
        }
    }
}

@Composable
fun AvailabilityCardBackend(slots: List<Boolean>, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    val open = availableSlots(slots)
    Surface(shape = MaterialTheme.shapes.large, color = colors.surfaceContainerLow, modifier = modifier.fillMaxWidth()) {
        Column(Modifier.padding(Space.Roomy)) {
            Text("$open of ${slots.size} slots available", style = MaterialTheme.typography.titleSmall)
            Text(if (open == 0) "Fully booked" else "Book now", style = MaterialTheme.typography.labelSmall, color = if (open == 0) colors.error else colors.primary)
        }
    }
}

@Composable
fun DistanceCardBackend(km: Float, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    Surface(shape = MaterialTheme.shapes.large, color = colors.surfaceContainerLow, modifier = modifier.fillMaxWidth()) {
        Row(Modifier.padding(Space.Roomy), horizontalArrangement = Arrangement.SpaceBetween) {
            Column { Text("%.1f km".format(km), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold); Text("kilometers", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant) }
            Column { Text("%.1f mi".format(kmToMiles(km)), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold); Text("miles", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant) }
        }
    }
}

// Backends: the bodies behind the one-line presets above.

fun calcTipBackend(billCents: Int, tipPercent: Int, people: Int) : TipResult {
    val bill = max(0, billCents)
    val pct = tipPercent.coerceIn(0, 100)
    val n = max(1, people)
    val tip = ((bill * pct) / 100f).roundToInt()
    val total = bill + tip
    val per = ((total + n - 1) / n) // ceil divide
    return TipResult(tip, total, per)
}

fun fileKindBackend(name: String) : String {
    val ext = name.substringAfterLast('.', "").lowercase().trim()
    return when (ext) {
        "jpg", "jpeg", "png", "gif", "webp" -> "Image"
        "mp4", "mov", "mkv", "webm" -> "Video"
        "mp3", "wav", "aac", "flac" -> "Audio"
        "pdf" -> "PDF"
        "csv", "tsv" -> "Data"
        "apk" -> "App"
        "zip", "tar", "gz" -> "Archive"
        "" -> "Unknown"
        else -> "File"
    }
}
