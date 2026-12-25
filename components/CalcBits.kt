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

/** Risk score 0..100 mapped to label. Pure, tested. */
data class RiskScore(val score: Int, val label: String)
fun riskScore(value: Int) : RiskScore = riskScoreBackend(value = value)

/** Split total cents across people with remainder distributed. Pure, tested. */
fun splitCents(totalCents: Int, people: Int) : List<Int> = splitCentsBackend(totalCents = totalCents, people = people)

/** Mask promo code keeping last 3 chars. Pure, tested. */
fun maskPromo(code: String) : String = maskPromoBackend(code = code)

/** Weighted progress percent. Pure, tested. */
data class WeightedItem(val weight: Int, val done: Boolean)
fun weightedPercent(items: List<WeightedItem>) : Int = weightedPercentBackend(items = items)

/** Device compatibility: returns missing required features. Pure, tested. */
fun missingFeatures(required: Set<String>, available: Set<String>): List<String> =
    required.map { it.trim().lowercase() }.filter { it.isNotEmpty() }.filterNot { req -> available.any { it.equals(req, ignoreCase = true) } }.sorted()

/** Risk card. */
@Composable
fun RiskCard(value: Int, modifier: Modifier = Modifier) = RiskCardBackend(value = value, modifier = modifier)

/** Split bill card. */
@Composable
fun SplitBillCard(totalCents: Int, people: Int, modifier: Modifier = Modifier) = SplitBillCardBackend(totalCents = totalCents, people = people, modifier = modifier)

/** Promo/compatibility card. */
@Composable
fun PromoCompatCard(promo: String, required: Set<String>, available: Set<String>, modifier: Modifier = Modifier) = PromoCompatCardBackend(promo = promo, required = required, available = available, modifier = modifier)

/** Weighted checklist card. */
@Composable
fun WeightedChecklist(items: List<WeightedItem>, labels: List<String>, modifier: Modifier = Modifier) = WeightedChecklistBackend(items = items, labels = labels, modifier = modifier)

// Backends: the bodies behind the one-line presets above.

@Composable
fun RiskCardBackend(value: Int, modifier: Modifier) {
    val r = riskScore(value)
    val colors = MaterialTheme.colorScheme
    Surface(shape = MaterialTheme.shapes.large, color = colors.surfaceContainerLow, modifier = modifier.fillMaxWidth()) {
        Column(Modifier.padding(Space.Roomy)) {
            Text("Risk score", style = MaterialTheme.typography.labelLarge, color = colors.onSurfaceVariant)
            Text("${r.score}", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            Text(r.label, style = MaterialTheme.typography.bodyMedium, color = if (r.score >= 75) colors.error else colors.primary)
        }
    }
}

@Composable
fun SplitBillCardBackend(totalCents: Int, people: Int, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    val parts = splitCents(totalCents, people)
    Surface(shape = MaterialTheme.shapes.large, color = colors.surfaceContainerLow, modifier = modifier.fillMaxWidth()) {
        Column(Modifier.padding(Space.Roomy)) {
            Text("Split ${formatCents(totalCents)} between $people", style = MaterialTheme.typography.titleSmall)
            Spacer(Modifier.height(Space.Cozy))
            parts.forEachIndexed { i, p -> Text("Person ${i + 1}: ${formatCents(p)}", style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant) }
        }
    }
}

@Composable
fun PromoCompatCardBackend(promo: String, required: Set<String>, available: Set<String>, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    val missing = missingFeatures(required, available)
    Surface(shape = MaterialTheme.shapes.large, color = colors.surfaceContainerLow, modifier = modifier.fillMaxWidth()) {
        Column(Modifier.padding(Space.Roomy)) {
            Text("Promo: ${maskPromo(promo)}", style = MaterialTheme.typography.bodyMedium)
            Spacer(Modifier.height(Space.Cozy))
            Text(if (missing.isEmpty()) "All required features available" else "Missing: ${missing.joinToString(", ")}", style = MaterialTheme.typography.bodySmall, color = if (missing.isEmpty()) colors.primary else colors.error)
        }
    }
}

@Composable
fun WeightedChecklistBackend(items: List<WeightedItem>, labels: List<String>, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    val pct = weightedPercent(items)
    Surface(shape = MaterialTheme.shapes.large, color = colors.surfaceContainerLow, modifier = modifier.fillMaxWidth()) {
        Column(Modifier.padding(Space.Roomy)) {
            Text("Weighted progress $pct%", style = MaterialTheme.typography.titleSmall)
            Spacer(Modifier.height(Space.Cozy))
            items.forEachIndexed { i, item ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(labels.getOrElse(i) { "Item ${i + 1}" }, style = MaterialTheme.typography.bodySmall)
                    Text("${if (item.done) "done" else "todo"} · w${item.weight}", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
                }
            }
        }
    }
}

// Backends: the bodies behind the one-line presets above.

fun riskScoreBackend(value: Int) : RiskScore {
    val s = value.coerceIn(0, 100)
    val label = when {
        s < 25 -> "Low"
        s < 50 -> "Moderate"
        s < 75 -> "High"
        else -> "Critical"
    }
    return RiskScore(s, label)
}

fun splitCentsBackend(totalCents: Int, people: Int) : List<Int> {
    val n = max(1, people)
    val total = max(0, totalCents)
    val base = total / n
    val rem = total % n
    return List(n) { i -> base + if (i < rem) 1 else 0 }
}

fun maskPromoBackend(code: String) : String {
    val clean = code.trim()
    if (clean.length <= 3) return clean
    return "•".repeat(clean.length - 3) + clean.takeLast(3)
}

fun weightedPercentBackend(items: List<WeightedItem>) : Int {
    val total = items.sumOf { max(0, it.weight) }
    if (total == 0) return 0
    val done = items.filter { it.done }.sumOf { max(0, it.weight) }
    return ((done * 100f) / total).roundToInt().coerceIn(0, 100)
}
