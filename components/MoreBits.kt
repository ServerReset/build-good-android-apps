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
import kotlin.math.pow
import kotlin.math.roundToInt

/** Simple monthly payment (no fees), 0% handled. Pure, tested. */
fun monthlyPaymentCents(principalCents: Int, annualRatePercent: Float, months: Int) : Int = monthlyPaymentCentsBackend(principalCents = principalCents, annualRatePercent = annualRatePercent, months = months)

/** Age in whole years from year delta (simple). Pure, tested. */
fun ageYears(birthYear: Int, nowYear: Int): Int = max(0, nowYear - birthYear)

/** Slugify a string. Pure, tested. */
fun slugify(text: String) : String = slugifyBackend(text = text)

/** Stock status label. Pure, tested. */
fun stockStatus(onHand: Int, reorderPoint: Int = 5) : String = stockStatusBackend(onHand = onHand, reorderPoint = reorderPoint)

/** Format bytes-per-sec as human download speed. Pure, tested. */
fun formatSpeed(bytesPerSecond: Long) : String = formatSpeedBackend(bytesPerSecond = bytesPerSecond)

@Composable
fun LoanCard(principalCents: Int, annualRatePercent: Float, months: Int, modifier: Modifier = Modifier) = LoanCardBackend(principalCents = principalCents, annualRatePercent = annualRatePercent, months = months, modifier = modifier)

@Composable
fun SlugCard(input: String, modifier: Modifier = Modifier) = SlugCardBackend(input = input, modifier = modifier)

@Composable
fun StockCard(name: String, onHand: Int, reorderPoint: Int = 5, modifier: Modifier = Modifier) = StockCardBackend(name = name, onHand = onHand, reorderPoint = reorderPoint, modifier = modifier)

@Composable
fun AgeSpeedCard(birthYear: Int, nowYear: Int, bytesPerSecond: Long, modifier: Modifier = Modifier) = AgeSpeedCardBackend(birthYear = birthYear, nowYear = nowYear, bytesPerSecond = bytesPerSecond, modifier = modifier)

// Backends: the bodies behind the one-line presets above.

@Composable
fun LoanCardBackend(principalCents: Int, annualRatePercent: Float, months: Int, modifier: Modifier) {
    val pay = monthlyPaymentCents(principalCents, annualRatePercent, months)
    val colors = MaterialTheme.colorScheme
    Surface(shape = MaterialTheme.shapes.large, color = colors.surfaceContainerLow, modifier = modifier.fillMaxWidth()) {
        Column(Modifier.padding(Space.Roomy)) {
            Text("Loan estimate", style = MaterialTheme.typography.titleSmall)
            Spacer(Modifier.height(Space.Cozy))
            Text("${formatCents(pay)}/mo", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text("${formatCents(principalCents)} · ${annualRatePercent}% · ${months} mo", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
        }
    }
}

@Composable
fun SlugCardBackend(input: String, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    Surface(shape = MaterialTheme.shapes.large, color = colors.surfaceContainerLow, modifier = modifier.fillMaxWidth()) {
        Column(Modifier.padding(Space.Roomy)) {
            Text("Slug", style = MaterialTheme.typography.labelLarge, color = colors.onSurfaceVariant)
            Text(slugify(input).ifEmpty { "(empty)" }, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
        }
    }
}

@Composable
fun StockCardBackend(name: String, onHand: Int, reorderPoint: Int, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    val status = stockStatus(onHand, reorderPoint)
    val color = when (status) { "In stock" -> colors.primary; "Low stock" -> colors.tertiary; else -> colors.error }
    Surface(shape = MaterialTheme.shapes.large, color = colors.surfaceContainerLow, modifier = modifier.fillMaxWidth()) {
        Row(Modifier.padding(Space.Roomy), horizontalArrangement = Arrangement.SpaceBetween) {
            Column { Text(name, style = MaterialTheme.typography.titleSmall); Text("$onHand on hand", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant) }
            Text(status, style = MaterialTheme.typography.labelLarge, color = color, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun AgeSpeedCardBackend(birthYear: Int, nowYear: Int, bytesPerSecond: Long, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    Surface(shape = MaterialTheme.shapes.large, color = colors.surfaceContainerLow, modifier = modifier.fillMaxWidth()) {
        Row(Modifier.padding(Space.Roomy), horizontalArrangement = Arrangement.SpaceEvenly) {
            Column { Text("${ageYears(birthYear, nowYear)} yrs", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold); Text("Age", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant) }
            Column { Text(formatSpeed(bytesPerSecond), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold); Text("Speed", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant) }
        }
    }
}

// Backends: the bodies behind the one-line presets above.

fun monthlyPaymentCentsBackend(principalCents: Int, annualRatePercent: Float, months: Int) : Int {
    val p = max(0, principalCents).toDouble()
    val n = max(1, months)
    val r = (annualRatePercent.coerceAtLeast(0f) / 100.0) / 12.0
    if (r == 0.0) return (p / n).roundToInt()
    val payment = p * (r * (1 + r).pow(n)) / ((1 + r).pow(n) - 1)
    return payment.roundToInt()
}

fun slugifyBackend(text: String) : String {
    val lowered = text.trim().lowercase()
    val cleaned = lowered.map { c -> if (c.isLetterOrDigit()) c else '-' }.joinToString("")
    return cleaned.split("-").filter { it.isNotBlank() }.joinToString("-")
}

fun formatSpeedBackend(bytesPerSecond: Long) : String {
    val bps = max(0L, bytesPerSecond)
    val bits = bps * 8
    return when {
        bits < 1000 -> "$bits bps"
        bits < 1_000_000 -> "%.1f Kbps".format(bits / 1000.0)
        bits < 1_000_000_000 -> "%.1f Mbps".format(bits / 1_000_000.0)
        else -> "%.2f Gbps".format(bits / 1_000_000_000.0)
    }
}

// Backends: the bodies behind the one-line presets above.

fun stockStatusBackend(onHand: Int, reorderPoint: Int) : String = when {
    onHand <= 0 -> "Out of stock"
    onHand <= max(0, reorderPoint) -> "Low stock"
    else -> "In stock"
}
