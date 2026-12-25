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

/** GPA from (gradePoints, credits). Pure, tested. */
fun gpa(points: List<Float>, credits: List<Int>) : Float = gpaBackend(points = points, credits = credits)

/** Simple interest total cents. Pure, tested. */
fun simpleInterestCents(principalCents: Int, annualRatePercent: Float, years: Int) : Int = simpleInterestCentsBackend(principalCents = principalCents, annualRatePercent = annualRatePercent, years = years)

/** Username rule check. Pure, tested. */
fun usernameIssues(name: String) : List<String> = usernameIssuesBackend(name = name)

/** Category sums. Pure, tested. */
fun categorySums(items: List<Pair<String, Int>>) : Map<String, Int> = categorySumsBackend(items = items)

/** Lighten/darken hex color by fraction (-1..1). Pure, tested. */
fun shiftHex(hex: String, fraction: Float) : String = shiftHexBackend(hex = hex, fraction = fraction)

@Composable
fun GpaInterestCard(points: List<Float>, credits: List<Int>, principalCents: Int, rate: Float, years: Int, modifier: Modifier = Modifier) = GpaInterestCardBackend(points = points, credits = credits, principalCents = principalCents, rate = rate, years = years, modifier = modifier)

@Composable
fun UsernameColorCard(name: String, hex: String, modifier: Modifier = Modifier) = UsernameColorCardBackend(name = name, hex = hex, modifier = modifier)

@Composable
fun CategorySumCard(items: List<Pair<String, Int>>, modifier: Modifier = Modifier) = CategorySumCardBackend(items = items, modifier = modifier)

// Backends: the bodies behind the one-line presets above.

@Composable
fun GpaInterestCardBackend(points: List<Float>, credits: List<Int>, principalCents: Int, rate: Float, years: Int, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    Surface(shape = MaterialTheme.shapes.large, color = colors.surfaceContainerLow, modifier = modifier.fillMaxWidth()) {
        Row(Modifier.padding(Space.Roomy), horizontalArrangement = Arrangement.SpaceBetween) {
            Column { Text("GPA %.2f".format(gpa(points, credits)), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold); Text("${credits.sum()} credits", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant) }
            Column { Text(formatCents(simpleInterestCents(principalCents, rate, years)), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold); Text("simple interest", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant) }
        }
    }
}

@Composable
fun UsernameColorCardBackend(name: String, hex: String, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    val issues = usernameIssues(name)
    Surface(shape = MaterialTheme.shapes.large, color = colors.surfaceContainerLow, modifier = modifier.fillMaxWidth()) {
        Column(Modifier.padding(Space.Roomy)) {
            Text("Username: $name", style = MaterialTheme.typography.bodyMedium)
            Text(if (issues.isEmpty()) "Valid" else issues.joinToString(" · "), style = MaterialTheme.typography.labelSmall, color = if (issues.isEmpty()) colors.primary else colors.error)
            Spacer(Modifier.height(Space.Cozy))
            Text("Color $hex -> ${shiftHex(hex, 0.2f)} / ${shiftHex(hex, -0.2f)}", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
        }
    }
}

@Composable
fun CategorySumCardBackend(items: List<Pair<String, Int>>, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    val sums = categorySums(items)
    Surface(shape = MaterialTheme.shapes.large, color = colors.surfaceContainerLow, modifier = modifier.fillMaxWidth()) {
        Column(Modifier.padding(Space.Roomy)) {
            Text("Category totals", style = MaterialTheme.typography.titleSmall)
            sums.forEach { (k,v) -> Text("$k: $v", style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant) }
        }
    }
}

// Backends: the bodies behind the one-line presets above.

fun gpaBackend(points: List<Float>, credits: List<Int>) : Float {
    val totalCredits = credits.sumOf { max(0, it) }
    if (totalCredits == 0) return 0f
    val weighted = points.indices.sumOf { i -> (points.getOrElse(i) { 0f } * max(0, credits.getOrElse(i) { 0 })).toDouble() }
    return (weighted / totalCredits).toFloat()
}

fun simpleInterestCentsBackend(principalCents: Int, annualRatePercent: Float, years: Int) : Int {
    val p = max(0, principalCents).toDouble()
    val r = annualRatePercent.coerceAtLeast(0f) / 100.0
    val y = max(0, years)
    return (p * (1.0 + r * y)).roundToInt()
}

fun usernameIssuesBackend(name: String) : List<String> {
    val n = name
    val issues = mutableListOf<String>()
    if (n.length < 3) issues += "Too short"
    if (n.length > 20) issues += "Too long"
    if (n.isNotEmpty() && !n.first().isLetter()) issues += "Must start with a letter"
    if (n.any { !it.isLetterOrDigit() && it != '_' }) issues += "Only letters, digits, underscore"
    return issues
}

fun categorySumsBackend(items: List<Pair<String, Int>>) : Map<String, Int> {
    val out = linkedMapOf<String, Int>()
    for ((cat, v) in items) out[cat] = (out[cat] ?: 0) + max(0, v)
    return out
}

fun shiftHexBackend(hex: String, fraction: Float) : String {
    val c = parseHexColor(hex) ?: return hex
    val f = fraction.coerceIn(-1f, 1f)
    fun ch(v: Float): Int {
        val out = if (f >= 0f) v + (1f - v) * f else v * (1f + f)
        return (out.coerceIn(0f, 1f) * 255).roundToInt()
    }
    return "#%02X%02X%02X".format(ch(c.red), ch(c.green), ch(c.blue))
}
