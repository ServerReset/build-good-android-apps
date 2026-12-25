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
import kotlin.math.ceil
import kotlin.math.max
import kotlin.math.roundToInt

data class TextStats(val chars: Int, val words: Int, val lines: Int)

/** Basic text stats. Pure, tested. */
fun textStats(text: String) : TextStats = textStatsBackend(text = text)

/** Scale a quantity. Pure, tested. */
fun scaleQuantity(amount: Float, fromServings: Int, toServings: Int) : Float = scaleQuantityBackend(amount = amount, fromServings = fromServings, toServings = toServings)

/** Carbon kg CO2 estimate for km by mode. Pure, tested. */
fun carbonKg(distanceKm: Float, mode: String) : Float = carbonKgBackend(distanceKm = distanceKm, mode = mode)

/** Word-boundary truncation. Pure, tested. */
fun truncateWords(text: String, maxChars: Int) : String = truncateWordsBackend(text = text, maxChars = maxChars)

/** Dose schedule hours (24h) starting at startHour. Pure, tested. */
fun doseHours(startHour: Int, timesPerDay: Int) : List<Int> = doseHoursBackend(startHour = startHour, timesPerDay = timesPerDay)

@Composable
fun TextStatsCard(text: String, modifier: Modifier = Modifier) = TextStatsCardBackend(text = text, modifier = modifier)

@Composable
fun RecipeCarbonCard(amount: Float, from: Int, to: Int, distanceKm: Float, mode: String, modifier: Modifier = Modifier) = RecipeCarbonCardBackend(amount = amount, from = from, to = to, distanceKm = distanceKm, mode = mode, modifier = modifier)

@Composable
fun TruncateDoseCard(text: String, startHour: Int, timesPerDay: Int, modifier: Modifier = Modifier) = TruncateDoseCardBackend(text = text, startHour = startHour, timesPerDay = timesPerDay, modifier = modifier)

// Backends: the bodies behind the one-line presets above.

@Composable
fun TextStatsCardBackend(text: String, modifier: Modifier) {
    val s = textStats(text)
    val colors = MaterialTheme.colorScheme
    Surface(shape = MaterialTheme.shapes.large, color = colors.surfaceContainerLow, modifier = modifier.fillMaxWidth()) {
        Row(Modifier.padding(Space.Roomy), horizontalArrangement = Arrangement.SpaceEvenly) {
            listOf("Chars" to s.chars, "Words" to s.words, "Lines" to s.lines).forEach { (k,v) ->
                Column { Text("$v", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold); Text(k, style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant) }
            }
        }
    }
}

@Composable
fun RecipeCarbonCardBackend(amount: Float, from: Int, to: Int, distanceKm: Float, mode: String, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    Surface(shape = MaterialTheme.shapes.large, color = colors.surfaceContainerLow, modifier = modifier.fillMaxWidth()) {
        Column(Modifier.padding(Space.Roomy)) {
            Text("Recipe: %.1f -> %.1f".format(amount, scaleQuantity(amount, from, to)), style = MaterialTheme.typography.bodyMedium)
            Text("Carbon: %.2f kg CO2 ($mode)".format(carbonKg(distanceKm, mode)), style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
        }
    }
}

@Composable
fun TruncateDoseCardBackend(text: String, startHour: Int, timesPerDay: Int, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    Surface(shape = MaterialTheme.shapes.large, color = colors.surfaceContainerLow, modifier = modifier.fillMaxWidth()) {
        Column(Modifier.padding(Space.Roomy)) {
            Text(truncateWords(text, 48), style = MaterialTheme.typography.bodyMedium)
            Spacer(Modifier.height(Space.Cozy))
            Text("Dose hours: ${doseHours(startHour, timesPerDay).joinToString()}", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
        }
    }
}

// Backends: the bodies behind the one-line presets above.

fun textStatsBackend(text: String) : TextStats {
    val chars = text.length
    val words = text.trim().split(Regex("\\s+")).filter { it.isNotBlank() }.size
    val lines = if (text.isEmpty()) 0 else text.lines().size
    return TextStats(chars, words, lines)
}

fun scaleQuantityBackend(amount: Float, fromServings: Int, toServings: Int) : Float {
    val from = max(1, fromServings)
    val to = max(0, toServings)
    return amount * (to.toFloat() / from.toFloat())
}

fun carbonKgBackend(distanceKm: Float, mode: String) : Float {
    val d = max(0f, distanceKm)
    val factor = when (mode.lowercase()) {
        "car" -> 0.192f
        "bus" -> 0.105f
        "train" -> 0.041f
        "bike", "walk" -> 0f
        else -> 0.1f
    }
    return d * factor
}

fun truncateWordsBackend(text: String, maxChars: Int) : String {
    if (maxChars <= 0) return ""
    if (text.length <= maxChars) return text
    val cut = text.take(maxChars).trimEnd()
    val lastSpace = cut.lastIndexOf(' ')
    val base = if (lastSpace > maxChars / 2) cut.take(lastSpace) else cut
    return base.trimEnd() + "…"
}

fun doseHoursBackend(startHour: Int, timesPerDay: Int) : List<Int> {
    val n = max(1, timesPerDay)
    val step = 24 / n
    val start = ((startHour % 24) + 24) % 24
    return List(n) { i -> (start + i * step) % 24 }
}
