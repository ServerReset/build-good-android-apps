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
import kotlin.math.pow
import kotlin.math.roundToInt

/** Parse Roman numeral (1..3999) or null. Pure, tested. */
fun fromRoman(s: String): Int? {
    val t = s.trim().uppercase()
    if (t.isEmpty() || !Regex("""[IVXLCDM]+""").matches(t)) return null
    val map = mapOf('I' to 1, 'V' to 5, 'X' to 10, 'L' to 50, 'C' to 100, 'D' to 500, 'M' to 1000)
    var total = 0
    var i = 0
    while (i < t.length) {
        val v = map[t[i]] ?: return null
        val next = if (i + 1 < t.length) map[t[i + 1]] ?: return null else 0
        if (v < next) { total += next - v; i += 2 } else { total += v; i++ }
    }
    if (total !in 1..3999) return null
    // round-trip validation
    return if (toRoman(total) == t) total else null
}

/** Compound interest future value in cents. Pure, tested. */
fun compoundCents(principalCents: Int, annualRatePercent: Float, years: Int, compoundsPerYear: Int = 12): Int {
    val p = max(0, principalCents).toDouble()
    val r = annualRatePercent.coerceAtLeast(0f) / 100.0
    val n = max(1, compoundsPerYear)
    val t = max(0, years)
    val amount = p * (1.0 + r / n).pow(n * t)
    return amount.roundToInt()
}

/** Extract @mentions. Pure, tested. */
fun extractMentions(text: String): List<String> {
    return Regex("""(^|[^A-Za-z0-9_])@([A-Za-z][A-Za-z0-9_]{0,30})""")
        .findAll(text).map { it.groupValues[2] }.distinct().toList()
}

/** Delivery window label. Pure, tested. */
fun deliveryWindow(startHour: Int, endHour: Int): String {
    fun fmt(h: Int): String {
        val hh = ((h % 24) + 24) % 24
        val ampm = if (hh < 12) "AM" else "PM"
        val h12 = when (val x = hh % 12) { 0 -> 12; else -> x }
        return "$h12 $ampm"
    }
    val s = startHour.coerceIn(0, 23)
    val e = endHour.coerceIn(0, 23)
    return "${fmt(s)} – ${fmt(e)}"
}

/** Temperature delta label. Pure, tested. */
fun tempDeltaLabel(todayC: Float, yesterdayC: Float): String {
    val delta = todayC - yesterdayC
    val sign = if (delta > 0) "+" else ""
    return "%s%.1f°C vs yesterday".format(sign, delta)
}

@Composable
fun RomanRoundTripCard(value: Int, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    val roman = toRoman(value)
    val back = fromRoman(roman)
    Surface(shape = MaterialTheme.shapes.large, color = colors.surfaceContainerLow, modifier = modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Text("$value -> $roman -> $back", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(if (back == value) "Round trip OK" else "Mismatch", style = MaterialTheme.typography.labelSmall, color = if (back == value) colors.primary else colors.error)
        }
    }
}

@Composable
fun CompoundMentionCard(principalCents: Int, rate: Float, years: Int, text: String, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    val future = compoundCents(principalCents, rate, years)
    val mentions = extractMentions(text)
    Surface(shape = MaterialTheme.shapes.large, color = colors.surfaceContainerLow, modifier = modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Text("${formatCents(principalCents)} -> ${formatCents(future)} in ${years}y", style = MaterialTheme.typography.titleSmall)
            Text(if (mentions.isEmpty()) "No mentions" else "Mentions: ${mentions.joinToString { "@$it" }}", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
        }
    }
}

@Composable
fun DeliveryTempCard(startHour: Int, endHour: Int, todayC: Float, yesterdayC: Float, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    Surface(shape = MaterialTheme.shapes.large, color = colors.surfaceContainerLow, modifier = modifier.fillMaxWidth()) {
        Row(Modifier.padding(16.dp), horizontalArrangement = Arrangement.SpaceBetween) {
            Column { Text(deliveryWindow(startHour, endHour), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold); Text("delivery window", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant) }
            Column { Text("%.1f°C".format(todayC), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold); Text(tempDeltaLabel(todayC, yesterdayC), style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant) }
        }
    }
}
