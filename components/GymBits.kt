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
import kotlin.math.log2
import kotlin.math.max
import kotlin.math.roundToInt

/** Workout volume (sets*reps*weight). Pure, tested. */
fun workoutVolumeKg(sets: Int, reps: Int, weightKg: Float): Float = max(0, sets) * max(0, reps) * max(0f, weightKg)

/** Rough password entropy bits. Pure, tested. */
fun passwordEntropyBits(password: String) : Int = passwordEntropyBitsBackend(password = password)

/** RSVP tally. Pure, tested. */
data class RsvpTally(val yes: Int, val no: Int, val maybe: Int)
fun rsvpTally(responses: List<String>) : RsvpTally = rsvpTallyBackend(responses = responses)

/** Price per 100g in cents. Pure, tested. */
fun pricePer100gCents(priceCents: Int, grams: Int) : Int = pricePer100gCentsBackend(priceCents = priceCents, grams = grams)

/** Linear ETA: remaining units / rate per day. Pure, tested. */
fun linearEtaDays(done: Int, total: Int, ratePerDay: Float) : Int = linearEtaDaysBackend(done = done, total = total, ratePerDay = ratePerDay)

@Composable
fun GymCard(sets: Int, reps: Int, weightKg: Float, modifier: Modifier = Modifier) = GymCardBackend(sets = sets, reps = reps, weightKg = weightKg, modifier = modifier)

@Composable
fun EntropyRsvpCard(password: String, responses: List<String>, modifier: Modifier = Modifier) = EntropyRsvpCardBackend(password = password, responses = responses, modifier = modifier)

@Composable
fun UnitEtaCard(priceCents: Int, grams: Int, done: Int, total: Int, ratePerDay: Float, modifier: Modifier = Modifier) = UnitEtaCardBackend(priceCents = priceCents, grams = grams, done = done, total = total, ratePerDay = ratePerDay, modifier = modifier)

// Backends: the bodies behind the one-line presets above.

@Composable
fun GymCardBackend(sets: Int, reps: Int, weightKg: Float, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    Surface(shape = MaterialTheme.shapes.large, color = colors.surfaceContainerLow, modifier = modifier.fillMaxWidth()) {
        Column(Modifier.padding(Space.Roomy)) {
            Text("Workout volume", style = MaterialTheme.typography.titleSmall)
            Text("%.0f kg".format(workoutVolumeKg(sets, reps, weightKg)), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text("$sets x $reps @ ${weightKg}kg", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
        }
    }
}

@Composable
fun EntropyRsvpCardBackend(password: String, responses: List<String>, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    val t = rsvpTally(responses)
    Surface(shape = MaterialTheme.shapes.large, color = colors.surfaceContainerLow, modifier = modifier.fillMaxWidth()) {
        Column(Modifier.padding(Space.Roomy)) {
            Text("Password entropy ~${passwordEntropyBits(password)} bits", style = MaterialTheme.typography.bodyMedium)
            Spacer(Modifier.height(Space.Cozy))
            Text("RSVP Yes ${t.yes} · No ${t.no} · Maybe ${t.maybe}", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
        }
    }
}

@Composable
fun UnitEtaCardBackend(priceCents: Int, grams: Int, done: Int, total: Int, ratePerDay: Float, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    val eta = linearEtaDays(done, total, ratePerDay)
    Surface(shape = MaterialTheme.shapes.large, color = colors.surfaceContainerLow, modifier = modifier.fillMaxWidth()) {
        Column(Modifier.padding(Space.Roomy)) {
            Text("${formatCents(pricePer100gCents(priceCents, grams))} / 100g", style = MaterialTheme.typography.titleSmall)
            Text(if (eta == Int.MAX_VALUE) "ETA: unknown" else "ETA: $eta days", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
        }
    }
}

// Backends: the bodies behind the one-line presets above.

fun passwordEntropyBitsBackend(password: String) : Int {
    if (password.isEmpty()) return 0
    var pool = 0
    if (password.any { it.isLowerCase() }) pool += 26
    if (password.any { it.isUpperCase() }) pool += 26
    if (password.any { it.isDigit() }) pool += 10
    if (password.any { !it.isLetterOrDigit() }) pool += 32
    if (pool == 0) pool = 1
    return (password.length * log2(pool.toDouble())).roundToInt()
}

fun rsvpTallyBackend(responses: List<String>) : RsvpTally {
    var y=0; var n=0; var m=0
    responses.forEach { when (it.lowercase().trim()) { "yes" -> y++; "no" -> n++; "maybe" -> m++; else -> {} } }
    return RsvpTally(y,n,m)
}

fun pricePer100gCentsBackend(priceCents: Int, grams: Int) : Int {
    val g = max(1, grams)
    return ((max(0, priceCents) * 100.0) / g).roundToInt()
}

fun linearEtaDaysBackend(done: Int, total: Int, ratePerDay: Float) : Int {
    val t = max(0, total); val d = done.coerceIn(0, t)
    val remaining = t - d
    val r = if (ratePerDay > 0f) ratePerDay else return Int.MAX_VALUE
    return kotlin.math.ceil(remaining / r).toInt()
}
