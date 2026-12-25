package com.lordreset.fnb58.ui.components

import androidx.compose.foundation.background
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
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlin.math.max
import kotlin.math.roundToInt

/** BMI calc. Pure, tested. */
data class BmiResult(val bmi: Float, val label: String)
fun calcBmi(weightKg: Float, heightCm: Float) : BmiResult = calcBmiBackend(weightKg = weightKg, heightCm = heightCm)

/** Shipping ETA days/hours formatter. Pure, tested. */
fun formatEta(hoursRemaining: Int) : String = formatEtaBackend(hoursRemaining = hoursRemaining)

/** Poll percent for each option. Pure, tested. */
fun pollPercents(votes: List<Int>) : List<Int> = pollPercentsBackend(votes = votes)

/** Calendar heat bucket 0..4 from value/max. Pure, tested. */
fun heatBucket(value: Int, maxValue: Int, buckets: Int = 5) : Int = heatBucketBackend(value = value, maxValue = maxValue, buckets = buckets)

/** BMI card. */
@Composable
fun BmiCard(weightKg: Float, heightCm: Float, modifier: Modifier = Modifier) = BmiCardBackend(weightKg = weightKg, heightCm = heightCm, modifier = modifier)

/** Shipping ETA card. */
@Composable
fun ShippingEtaCard(status: String, hoursRemaining: Int, modifier: Modifier = Modifier) = ShippingEtaCardBackend(status = status, hoursRemaining = hoursRemaining, modifier = modifier)

/** Poll results. */
@Composable
fun PollResults(question: String, options: List<Pair<String, Int>>, modifier: Modifier = Modifier) = PollResultsBackend(question = question, options = options, modifier = modifier)

/** Calendar heatmap (simple 7x5 grid). */
@Composable
fun CalendarHeatmap(values: List<Int>, maxValue: Int, modifier: Modifier = Modifier) = CalendarHeatmapBackend(values = values, maxValue = maxValue, modifier = modifier)

/** Feature flags matrix. */
@Composable
fun FeatureFlags(flags: List<Pair<String, Boolean>>, onToggle: (Int, Boolean) -> Unit, modifier: Modifier = Modifier) = FeatureFlagsBackend(flags = flags, onToggle = onToggle, modifier = modifier)

// Backends: the bodies behind the one-line presets above.

@Composable
fun BmiCardBackend(weightKg: Float, heightCm: Float, modifier: Modifier) {
    val r = calcBmi(weightKg, heightCm)
    val colors = MaterialTheme.colorScheme
    Surface(shape = MaterialTheme.shapes.large, color = colors.surfaceContainerLow, modifier = modifier.fillMaxWidth()) {
        Column(Modifier.padding(Space.Roomy)) {
            Text("BMI", style = MaterialTheme.typography.labelLarge, color = colors.onSurfaceVariant)
            Text("%.1f".format(r.bmi), style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            Text(r.label, style = MaterialTheme.typography.bodyMedium, color = colors.primary)
            Spacer(Modifier.height(Space.Cozy))
            Text("${weightKg.roundToInt()} kg · ${heightCm.roundToInt()} cm", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
        }
    }
}

@Composable
fun ShippingEtaCardBackend(status: String, hoursRemaining: Int, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    Surface(shape = MaterialTheme.shapes.large, color = colors.surfaceContainerLow, modifier = modifier.fillMaxWidth()) {
        Row(Modifier.padding(Space.Roomy), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(status, style = MaterialTheme.typography.titleSmall)
                Text("ETA ${formatEta(hoursRemaining)}", style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
            }
            Surface(shape = MaterialTheme.shapes.small, color = colors.primaryContainer) {
                Text(formatEta(hoursRemaining), modifier = Modifier.padding(horizontal = Space.Compact, vertical = Space.Cozy), style = MaterialTheme.typography.labelLarge, color = colors.onPrimaryContainer)
            }
        }
    }
}

@Composable
fun PollResultsBackend(question: String, options: List<Pair<String, Int>>, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    val percents = pollPercents(options.map { it.second })
    Column(modifier.fillMaxWidth()) {
        Text(question, style = MaterialTheme.typography.titleSmall)
        Spacer(Modifier.height(Space.Small))
        options.forEachIndexed { i, (label, votes) ->
            val pct = percents.getOrElse(i) { 0 }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(label, style = MaterialTheme.typography.bodySmall)
                Text("$pct% ($votes)", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
            }
            LinearProgressIndicator(progress = { pct / 100f }, modifier = Modifier.fillMaxWidth().height(Space.Small).clip(MaterialTheme.shapes.small))
            Spacer(Modifier.height(Space.Small))
        }
    }
}

@Composable
fun CalendarHeatmapBackend(values: List<Int>, maxValue: Int, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    val palette = listOf(colors.surfaceContainerHighest, colors.primary.copy(alpha=0.25f), colors.primary.copy(alpha=0.45f), colors.primary.copy(alpha=0.7f), colors.primary)
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(Space.Snug)) {
        values.take(35).chunked(7).forEach { week ->
            Row(horizontalArrangement = Arrangement.spacedBy(Space.Snug)) {
                week.forEach { v ->
                    val b = heatBucket(v, maxValue)
                    Box(Modifier.size(18.dp).clip(MaterialTheme.shapes.extraSmall).background(palette[b]))
                }
            }
        }
    }
}

@Composable
fun FeatureFlagsBackend(flags: List<Pair<String, Boolean>>, onToggle: (Int, Boolean) -> Unit, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    Surface(shape = MaterialTheme.shapes.large, color = colors.surfaceContainerLow, modifier = modifier.fillMaxWidth()) {
        Column(Modifier.padding(Space.Medium)) {
            flags.forEachIndexed { i, (name, on) ->
                Row(Modifier.fillMaxWidth().padding(vertical = Space.Snug), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(name, style = MaterialTheme.typography.bodyMedium)
                    androidx.compose.material3.Switch(checked = on, onCheckedChange = { onToggle(i, it) })
                }
            }
        }
    }
}

// Backends: the bodies behind the one-line presets above.

fun calcBmiBackend(weightKg: Float, heightCm: Float) : BmiResult {
    val hM = heightCm / 100f
    if (weightKg <= 0f || hM <= 0f) return BmiResult(0f, "Invalid")
    val bmi = weightKg / (hM * hM)
    val label = when {
        bmi < 18.5f -> "Underweight"
        bmi < 25f -> "Normal"
        bmi < 30f -> "Overweight"
        else -> "Obese"
    }
    return BmiResult(bmi, label)
}

fun formatEtaBackend(hoursRemaining: Int) : String {
    val h = max(0, hoursRemaining)
    val days = h / 24
    val hrs = h % 24
    return when {
        h == 0 -> "Arriving now"
        days == 0 -> "${hrs}h"
        hrs == 0 -> "${days}d"
        else -> "${days}d ${hrs}h"
    }
}

fun pollPercentsBackend(votes: List<Int>) : List<Int> {
    val safe = votes.map { max(0, it) }
    val total = safe.sum().coerceAtLeast(1)
    return safe.map { ((it * 100f) / total).roundToInt() }
}

fun heatBucketBackend(value: Int, maxValue: Int, buckets: Int) : Int {
    if (value <= 0 || maxValue <= 0) return 0
    val b = max(2, buckets)
    val frac = value.toFloat() / maxValue.toFloat()
    return (frac * (b - 1)).roundToInt().coerceIn(1, b - 1)
}
