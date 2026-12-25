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
import kotlin.math.min
import kotlin.math.roundToInt

/** Int to Roman numerals 1..3999, else empty. Pure, tested. */
fun toRoman(n: Int) : String = toRomanBackend(n = n)

/** Celsius/Fahrenheit conversion. Pure, tested. */
fun cToF(c: Float): Float = c * 9f / 5f + 32f
fun fToC(f: Float): Float = (f - 32f) * 5f / 9f

/** Middle ellipsis for long strings. Pure, tested. */
fun middleEllipsis(text: String, maxLen: Int = 20) : String = middleEllipsisBackend(text = text, maxLen = maxLen)

/** Percentile rank label. Pure, tested. */
fun percentileLabel(rank: Int, total: Int) : String = percentileLabelBackend(rank = rank, total = total)

/** Streak label. Pure, tested. */
fun streakLabel(days: Int) : String = streakLabelBackend(days = days)

@Composable
fun RomanCard(number: Int, modifier: Modifier = Modifier) = RomanCardBackend(number = number, modifier = modifier)

@Composable
fun TempCard(celsius: Float, modifier: Modifier = Modifier) = TempCardBackend(celsius = celsius, modifier = modifier)

@Composable
fun EllipsisCard(text: String, modifier: Modifier = Modifier) = EllipsisCardBackend(text = text, modifier = modifier)

@Composable
fun RankStreakCard(rank: Int, total: Int, streakDays: Int, modifier: Modifier = Modifier) = RankStreakCardBackend(rank = rank, total = total, streakDays = streakDays, modifier = modifier)

// Backends: the bodies behind the one-line presets above.

@Composable
fun RomanCardBackend(number: Int, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    Surface(shape = MaterialTheme.shapes.large, color = colors.surfaceContainerLow, modifier = modifier.fillMaxWidth()) {
        Row(Modifier.padding(Space.Roomy), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("$number", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text(toRoman(number).ifEmpty { "—" }, style = MaterialTheme.typography.headlineSmall, color = colors.primary)
        }
    }
}

@Composable
fun TempCardBackend(celsius: Float, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    Surface(shape = MaterialTheme.shapes.large, color = colors.surfaceContainerLow, modifier = modifier.fillMaxWidth()) {
        Row(Modifier.padding(Space.Roomy), horizontalArrangement = Arrangement.SpaceEvenly) {
            Column { Text("%.1f°C".format(celsius), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold); Text("Celsius", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant) }
            Column { Text("%.1f°F".format(cToF(celsius)), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold); Text("Fahrenheit", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant) }
        }
    }
}

@Composable
fun EllipsisCardBackend(text: String, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    Surface(shape = MaterialTheme.shapes.large, color = colors.surfaceContainerLow, modifier = modifier.fillMaxWidth()) {
        Column(Modifier.padding(Space.Roomy)) {
            Text("Middle ellipsis", style = MaterialTheme.typography.labelLarge, color = colors.onSurfaceVariant)
            Spacer(Modifier.height(Space.Cozy))
            Text(middleEllipsis(text, 28), style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
fun RankStreakCardBackend(rank: Int, total: Int, streakDays: Int, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    Surface(shape = MaterialTheme.shapes.large, color = colors.surfaceContainerLow, modifier = modifier.fillMaxWidth()) {
        Row(Modifier.padding(Space.Roomy), horizontalArrangement = Arrangement.SpaceBetween) {
            Column { Text(percentileLabel(rank, total), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold); Text("Rank $rank of $total", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant) }
            Column { Text(streakLabel(streakDays), style = MaterialTheme.typography.titleSmall, color = colors.primary); Text("keep it up", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant) }
        }
    }
}

// Backends: the bodies behind the one-line presets above.

fun toRomanBackend(n: Int) : String {
    if (n !in 1..3999) return ""
    val vals = listOf(1000,900,500,400,100,90,50,40,10,9,5,4,1)
    val syms = listOf("M","CM","D","CD","C","XC","L","XL","X","IX","V","IV","I")
    var rem = n
    val out = StringBuilder()
    for (i in vals.indices) {
        while (rem >= vals[i]) { out.append(syms[i]); rem -= vals[i] }
    }
    return out.toString()
}

fun middleEllipsisBackend(text: String, maxLen: Int) : String {
    if (maxLen < 5) return text.take(maxLen)
    if (text.length <= maxLen) return text
    val keep = maxLen - 1
    val head = keep / 2
    val tail = keep - head
    return text.take(head) + "…" + text.takeLast(tail)
}

fun percentileLabelBackend(rank: Int, total: Int) : String {
    if (total <= 0) return "N/A"
    val r = rank.coerceIn(1, total)
    val pct = (((total - r) * 100f) / total).roundToInt().coerceIn(0, 100)
    return "Top ${max(1, 100 - pct)}%"
}

fun streakLabelBackend(days: Int) : String {
    val d = max(0, days)
    return when {
        d == 0 -> "No streak"
        d == 1 -> "1 day streak"
        else -> "$d day streak"
    }
}
