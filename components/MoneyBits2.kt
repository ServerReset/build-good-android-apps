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

/** Loan-to-value percent. Pure, tested. */
fun ltvPercent(loanCents: Int, valueCents: Int) : Int = ltvPercentBackend(loanCents = loanCents, valueCents = valueCents)

/** Majority winner index or -1 for tie/empty. Pure, tested. */
fun majorityIndex(votes: List<Int>) : Int = majorityIndexBackend(votes = votes)

/** Hour overlap count between [startA,startA+durA) and [startB,startB+durB) in 24h. Pure, tested. */
fun hourOverlap(startA: Int, durA: Int, startB: Int, durB: Int) : Int = hourOverlapBackend(startA = startA, durA = durA, startB = startB, durB = durB)

/** Box volume in liters. Pure, tested. */
fun volumeLiters(lengthCm: Float, widthCm: Float, heightCm: Float): Float = max(0f, lengthCm) * max(0f, widthCm) * max(0f, heightCm) / 1000f

/** Rough readability score bucket. Pure, tested. */
fun readabilityLabel(words: Int, sentences: Int, syllables: Int) : String = readabilityLabelBackend(words = words, sentences = sentences, syllables = syllables)

@Composable
fun LtvMajorityCard(loanCents: Int, valueCents: Int, modifier: Modifier = Modifier) = LtvMajorityCardBackend(loanCents = loanCents, valueCents = valueCents, modifier = modifier)

@Composable
fun OverlapVolumeCard(startA: Int, durA: Int, startB: Int, durB: Int, l: Float, w: Float, h: Float, modifier: Modifier = Modifier) = OverlapVolumeCardBackend(startA = startA, durA = durA, startB = startB, durB = durB, l = l, w = w, h = h, modifier = modifier)

@Composable
fun ReadabilityCard(words: Int, sentences: Int, syllables: Int, votes: List<Int>, modifier: Modifier = Modifier) = ReadabilityCardBackend(words = words, sentences = sentences, syllables = syllables, votes = votes, modifier = modifier)

// Backends: the bodies behind the one-line presets above.

@Composable
fun LtvMajorityCardBackend(loanCents: Int, valueCents: Int, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    Surface(shape = MaterialTheme.shapes.large, color = colors.surfaceContainerLow, modifier = modifier.fillMaxWidth()) {
        Column(Modifier.padding(Space.Roomy)) {
            Text("LTV ${ltvPercent(loanCents, valueCents)}%", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text("Loan ${formatCents(loanCents)} / Value ${formatCents(valueCents)}", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
        }
    }
}

@Composable
fun OverlapVolumeCardBackend(startA: Int, durA: Int, startB: Int, durB: Int, l: Float, w: Float, h: Float, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    Surface(shape = MaterialTheme.shapes.large, color = colors.surfaceContainerLow, modifier = modifier.fillMaxWidth()) {
        Row(Modifier.padding(Space.Roomy), horizontalArrangement = Arrangement.SpaceBetween) {
            Column { Text("Overlap ${hourOverlap(startA, durA, startB, durB)}h", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold); Text("meeting hours", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant) }
            Column { Text("%.1f L".format(volumeLiters(l, w, h)), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold); Text("box volume", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant) }
        }
    }
}

@Composable
fun ReadabilityCardBackend(words: Int, sentences: Int, syllables: Int, votes: List<Int>, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    val maj = majorityIndex(votes)
    Surface(shape = MaterialTheme.shapes.large, color = colors.surfaceContainerLow, modifier = modifier.fillMaxWidth()) {
        Column(Modifier.padding(Space.Roomy)) {
            Text("Readability: ${readabilityLabel(words, sentences, syllables)}", style = MaterialTheme.typography.titleSmall)
            Spacer(Modifier.height(Space.Snug))
            Text(if (maj >= 0) "Majority option #${maj + 1}" else "No majority", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
        }
    }
}

// Backends: the bodies behind the one-line presets above.

fun ltvPercentBackend(loanCents: Int, valueCents: Int) : Int {
    if (valueCents <= 0) return 0
    return ((max(0, loanCents) * 100f) / valueCents).roundToInt().coerceIn(0, 200)
}

fun majorityIndexBackend(votes: List<Int>) : Int {
    if (votes.isEmpty()) return -1
    val maxV = votes.maxOrNull() ?: return -1
    val winners = votes.indices.filter { votes[it] == maxV }
    return if (winners.size == 1) winners[0] else -1
}

fun hourOverlapBackend(startA: Int, durA: Int, startB: Int, durB: Int) : Int {
    val a0 = startA.coerceIn(0, 24); val a1 = (a0 + max(0, durA)).coerceAtMost(24)
    val b0 = startB.coerceIn(0, 24); val b1 = (b0 + max(0, durB)).coerceAtMost(24)
    return max(0, min(a1, b1) - max(a0, b0))
}

fun readabilityLabelBackend(words: Int, sentences: Int, syllables: Int) : String {
    val w = max(1, words)
    val s = max(1, sentences)
    val syl = max(w, syllables)
    val score = 206.835 - 1.015 * (w.toDouble() / s) - 84.6 * (syl.toDouble() / w)
    return when {
        score >= 70 -> "Easy"
        score >= 50 -> "Medium"
        else -> "Hard"
    }
}
