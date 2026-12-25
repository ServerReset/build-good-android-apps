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
import kotlin.math.ceil
import kotlin.math.max
import kotlin.math.roundToInt

/** Volumetric weight in kg (cm, divisor). Pure, tested. */
fun volumetricWeightKg(lengthCm: Float, widthCm: Float, heightCm: Float, divisor: Int = 5000) : Float = volumetricWeightKgBackend(lengthCm = lengthCm, widthCm = widthCm, heightCm = heightCm, divisor = divisor)

/** Billable shipping weight is max(actual, volumetric). Pure, tested. */
fun billableWeightKg(actualKg: Float, volumetricKg: Float): Float = max(max(0f, actualKg), max(0f, volumetricKg))

/** Price after successive discounts (percent). Pure, tested. */
fun applyDiscounts(cents: Int, discountsPercent: List<Int>) : Int = applyDiscountsBackend(cents = cents, discountsPercent = discountsPercent)

/** Reading progress percent and remaining pages. Pure, tested. */
data class ReadingProgress(val percent: Int, val remainingPages: Int)
fun readingProgress(currentPage: Int, totalPages: Int) : ReadingProgress = readingProgressBackend(currentPage = currentPage, totalPages = totalPages)

/** Sanitize filename to safe chars. Pure, tested. */
fun safeFilename(name: String) : String = safeFilenameBackend(name = name)

/** UTC offset label. Pure, tested. */
fun utcOffsetLabel(offsetMinutes: Int) : String = utcOffsetLabelBackend(offsetMinutes = offsetMinutes)

@Composable
fun ShippingWeightCard(actualKg: Float, l: Float, w: Float, h: Float, modifier: Modifier = Modifier) = ShippingWeightCardBackend(actualKg = actualKg, l = l, w = w, h = h, modifier = modifier)

@Composable
fun DiscountLadderCard(originalCents: Int, discounts: List<Int>, modifier: Modifier = Modifier) = DiscountLadderCardBackend(originalCents = originalCents, discounts = discounts, modifier = modifier)

@Composable
fun ReadingFilenameCard(currentPage: Int, totalPages: Int, filename: String, offsetMinutes: Int, modifier: Modifier = Modifier) = ReadingFilenameCardBackend(currentPage = currentPage, totalPages = totalPages, filename = filename, offsetMinutes = offsetMinutes, modifier = modifier)

// Backends: the bodies behind the one-line presets above.

@Composable
fun ShippingWeightCardBackend(actualKg: Float, l: Float, w: Float, h: Float, modifier: Modifier) {
    val vol = volumetricWeightKg(l, w, h)
    val bill = billableWeightKg(actualKg, vol)
    val colors = MaterialTheme.colorScheme
    Surface(shape = MaterialTheme.shapes.large, color = colors.surfaceContainerLow, modifier = modifier.fillMaxWidth()) {
        Column(Modifier.padding(Space.Roomy)) {
            Text("Shipping weight", style = MaterialTheme.typography.titleSmall)
            Text("Billable %.2f kg".format(bill), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text("Actual %.2f kg · Volumetric %.2f kg".format(actualKg, vol), style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
        }
    }
}

@Composable
fun DiscountLadderCardBackend(originalCents: Int, discounts: List<Int>, modifier: Modifier) {
    val final = applyDiscounts(originalCents, discounts)
    val colors = MaterialTheme.colorScheme
    Surface(shape = MaterialTheme.shapes.large, color = colors.surfaceContainerLow, modifier = modifier.fillMaxWidth()) {
        Column(Modifier.padding(Space.Roomy)) {
            Text("Discounts: ${discounts.joinToString { "$it%" }}", style = MaterialTheme.typography.bodySmall)
            Text("${formatCents(final)} (was ${formatCents(originalCents)})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = colors.primary)
        }
    }
}

@Composable
fun ReadingFilenameCardBackend(currentPage: Int, totalPages: Int, filename: String, offsetMinutes: Int, modifier: Modifier) {
    val p = readingProgress(currentPage, totalPages)
    val colors = MaterialTheme.colorScheme
    Surface(shape = MaterialTheme.shapes.large, color = colors.surfaceContainerLow, modifier = modifier.fillMaxWidth()) {
        Column(Modifier.padding(Space.Roomy)) {
            Text("Reading ${p.percent}% · ${p.remainingPages} pages left", style = MaterialTheme.typography.bodyMedium)
            Spacer(Modifier.height(Space.Cozy))
            Text(safeFilename(filename), style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
            Text(utcOffsetLabel(offsetMinutes), style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
        }
    }
}

// Backends: the bodies behind the one-line presets above.

fun volumetricWeightKgBackend(lengthCm: Float, widthCm: Float, heightCm: Float, divisor: Int) : Float {
    val l = max(0f, lengthCm); val w = max(0f, widthCm); val h = max(0f, heightCm)
    val d = max(1, divisor)
    return (l * w * h) / d
}

fun applyDiscountsBackend(cents: Int, discountsPercent: List<Int>) : Int {
    var price = max(0, cents).toDouble()
    for (p in discountsPercent) {
        val d = p.coerceIn(0, 100)
        price = price * (100 - d) / 100.0
    }
    return price.roundToInt()
}

fun readingProgressBackend(currentPage: Int, totalPages: Int) : ReadingProgress {
    val total = max(1, totalPages)
    val cur = currentPage.coerceIn(0, total)
    val pct = ((cur * 100f) / total).roundToInt().coerceIn(0, 100)
    return ReadingProgress(pct, total - cur)
}

fun safeFilenameBackend(name: String) : String {
    val cleaned = name.trim().map { c -> if (c.isLetterOrDigit() || c == '.' || c == '-' || c == '_') c else '_' }.joinToString("")
    val collapsed = cleaned.replace(Regex("_+"), "_").replace("_.", ".").replace("._", ".").trim('_', '.')
    return collapsed.ifEmpty { "file" }
}

fun utcOffsetLabelBackend(offsetMinutes: Int) : String {
    val sign = if (offsetMinutes >= 0) "+" else "-"
    val abs = abs(offsetMinutes)
    val h = abs / 60
    val m = abs % 60
    return "UTC%s%02d:%02d".format(sign, h, m)
}
