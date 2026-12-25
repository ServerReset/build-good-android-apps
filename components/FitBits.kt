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
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.roundToInt

/** Epley 1RM estimate. Pure, tested. */
fun oneRepMaxKg(weightKg: Float, reps: Int) : Float = oneRepMaxKgBackend(weightKg = weightKg, reps = reps)

/** Yearly savings vs monthly (clamped at 0). Pure, tested. */
fun yearlySavingsCents(monthlyCents: Int, yearlyCents: Int): Int = max(0, max(0, monthlyCents) * 12 - max(0, yearlyCents))

/** Simple deterministic tags from words. Pure, tested. */
fun makeTags(text: String, maxTags: Int = 3) : List<String> = makeTagsBackend(text = text, maxTags = maxTags)

/** Charge time minutes estimate. Pure, tested. */
fun chargeMinutesRemaining(currentPercent: Int, targetPercent: Int, percentPerHour: Float) : Int = chargeMinutesRemainingBackend(currentPercent = currentPercent, targetPercent = targetPercent, percentPerHour = percentPerHour)

/** Waitlist count. Pure, tested. */
fun waitlistCount(signups: Int, capacity: Int): Int = max(0, signups - max(0, capacity))

@Composable
fun OneRmCard(weightKg: Float, reps: Int, modifier: Modifier = Modifier) = OneRmCardBackend(weightKg = weightKg, reps = reps, modifier = modifier)

@Composable
fun SubscriptionTagsCard(monthlyCents: Int, yearlyCents: Int, text: String, modifier: Modifier = Modifier) = SubscriptionTagsCardBackend(monthlyCents = monthlyCents, yearlyCents = yearlyCents, text = text, modifier = modifier)

@Composable
fun ChargeWaitCard(currentPercent: Int, targetPercent: Int, percentPerHour: Float, signups: Int, capacity: Int, modifier: Modifier = Modifier) = ChargeWaitCardBackend(currentPercent = currentPercent, targetPercent = targetPercent, percentPerHour = percentPerHour, signups = signups, capacity = capacity, modifier = modifier)

// Backends: the bodies behind the one-line presets above.

@Composable
fun OneRmCardBackend(weightKg: Float, reps: Int, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    Surface(shape = MaterialTheme.shapes.large, color = colors.surfaceContainerLow, modifier = modifier.fillMaxWidth()) {
        Column(Modifier.padding(Space.Roomy)) {
            Text("Estimated 1RM", style = MaterialTheme.typography.titleSmall)
            Text("%.1f kg".format(oneRepMaxKg(weightKg, reps)), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text("${weightKg}kg x $reps reps", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
        }
    }
}

@Composable
fun SubscriptionTagsCardBackend(monthlyCents: Int, yearlyCents: Int, text: String, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    val save = yearlySavingsCents(monthlyCents, yearlyCents)
    Surface(shape = MaterialTheme.shapes.large, color = colors.surfaceContainerLow, modifier = modifier.fillMaxWidth()) {
        Column(Modifier.padding(Space.Roomy)) {
            Text("Yearly saves ${formatCents(save)}", style = MaterialTheme.typography.titleSmall, color = if (save > 0) colors.primary else colors.onSurface)
            Text(makeTags(text).joinToString(" ").ifEmpty { "no tags" }, style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
        }
    }
}

@Composable
fun ChargeWaitCardBackend(currentPercent: Int, targetPercent: Int, percentPerHour: Float, signups: Int, capacity: Int, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    val mins = chargeMinutesRemaining(currentPercent, targetPercent, percentPerHour)
    Surface(shape = MaterialTheme.shapes.large, color = colors.surfaceContainerLow, modifier = modifier.fillMaxWidth()) {
        Row(Modifier.padding(Space.Roomy), horizontalArrangement = Arrangement.SpaceBetween) {
            Column { Text(if (mins == Int.MAX_VALUE) "Charge: unknown" else "Charge: ${mins}m", style = MaterialTheme.typography.titleSmall); Text("$currentPercent% -> $targetPercent%", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant) }
            Column { Text("Waitlist ${waitlistCount(signups, capacity)}", style = MaterialTheme.typography.titleSmall); Text("$signups / $capacity", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant) }
        }
    }
}

// Backends: the bodies behind the one-line presets above.

fun oneRepMaxKgBackend(weightKg: Float, reps: Int) : Float {
    val w = max(0f, weightKg)
    val r = max(1, reps)
    if (r == 1) return w
    return w * (1f + r / 30f)
}

fun makeTagsBackend(text: String, maxTags: Int) : List<String> {
    val words = text.lowercase().split(Regex("[^a-z0-9]+")).filter { it.length >= 4 }
    val seen = linkedSetOf<String>()
    for (w in words) { seen.add("#$w"); if (seen.size >= max(0, maxTags)) break }
    return seen.toList()
}

fun chargeMinutesRemainingBackend(currentPercent: Int, targetPercent: Int, percentPerHour: Float) : Int {
    val cur = currentPercent.coerceIn(0, 100)
    val tgt = targetPercent.coerceIn(cur, 100)
    val rate = percentPerHour
    if (rate <= 0f) return Int.MAX_VALUE
    return (((tgt - cur) / rate) * 60f).roundToInt()
}
