package com.lordreset.fnb58.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.roundToInt

/** Formats seconds delta as "just now", "Nm ago", "Nh ago", "Nd ago". Pure, tested. */
fun timeAgo(secondsAgo: Long) : String = timeAgoBackend(secondsAgo = secondsAgo)

/** Receipt line total calculation. Pure, tested. */
data class ReceiptLine(val label: String, val amountCents: Int, val isTotal: Boolean = false)

fun receiptSubtotal(lines: List<ReceiptLine>): Int = lines.filter { !it.isTotal }.sumOf { it.amountCents }
fun formatCents(cents: Int) : String = formatCentsBackend(cents = cents)

/** Quota fraction 0..1 clamped. Pure, tested. */
fun quotaFraction(used: Long, total: Long) : Float = quotaFractionBackend(used = used, total = total)

/** Quota label like "3.2 GB of 10 GB used". Pure, tested. */
fun quotaLabel(usedBytes: Long, totalBytes: Long): String =
    "${formatBytes(usedBytes)} of ${formatBytes(totalBytes)} used"

/** Star rating clamp 0..max. Pure, tested. */
fun clampRating(value: Int, maxStars: Int = 5): Int = value.coerceIn(0, max(maxStars, 0))

/** Simple address validation. Pure, tested. */
data class AddressInput(val line1: String, val city: String, val state: String, val zip: String)

fun validateAddress(a: AddressInput) : List<String> = validateAddressBackend(a = a)

/** Receipt/breakdown card. */
@Composable
fun ReceiptCard(lines: List<ReceiptLine>, modifier: Modifier = Modifier,) = ReceiptCardBackend(lines = lines, modifier = modifier)

/** Quota/usage bar. */
@Composable
fun QuotaBar(usedBytes: Long, totalBytes: Long, modifier: Modifier = Modifier,) = QuotaBarBackend(usedBytes = usedBytes, totalBytes = totalBytes, modifier = modifier)

/** Rating input (stars as buttons). */
@Composable
fun RatingInput(value: Int, onValueChange: (Int) -> Unit, maxStars: Int = 5, modifier: Modifier = Modifier,) = RatingInputBackend(value = value, onValueChange = onValueChange, maxStars = maxStars, modifier = modifier)

/** Address form with inline validation. */
@Composable
fun AddressForm(address: AddressInput, onAddressChange: (AddressInput) -> Unit, modifier: Modifier = Modifier,) = AddressFormBackend(address = address, onAddressChange = onAddressChange, modifier = modifier)

/** Checkout summary. */
@Composable
fun CheckoutSummary(items: List<Pair<String, String>>, total: String, modifier: Modifier = Modifier,) = CheckoutSummaryBackend(items = items, total = total, modifier = modifier)

// Backends: the bodies behind the one-line presets above.

@Composable
fun ReceiptCardBackend(lines: List<ReceiptLine>, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    Surface(shape = MaterialTheme.shapes.large, color = colors.surfaceContainerLow, modifier = modifier.fillMaxWidth()) {
        Column(Modifier.padding(Space.Roomy)) {
            Text("Summary", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(Space.Compact))
            lines.forEach { line ->
                if (line.isTotal) {
                    HorizontalDivider(Modifier.padding(vertical = Space.Small))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(line.label, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text(formatCents(line.amountCents), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    }
                } else {
                    Row(Modifier.fillMaxWidth().padding(vertical = 3.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(line.label, style = MaterialTheme.typography.bodyMedium, color = colors.onSurfaceVariant)
                        Text(formatCents(line.amountCents), style = MaterialTheme.typography.bodyMedium.copy(fontFeatureSettings = "tnum"))
                    }
                }
            }
        }
    }
}

@Composable
fun QuotaBarBackend(usedBytes: Long, totalBytes: Long, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    val frac = quotaFraction(usedBytes, totalBytes)
    val barColor = when {
        frac >= 0.9f -> colors.error
        frac >= 0.75f -> colors.tertiary
        else -> colors.primary
    }
    Column(modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Storage", style = MaterialTheme.typography.labelLarge)
            Text("${(frac * 100).roundToInt()}%", style = MaterialTheme.typography.labelMedium, color = barColor)
        }
        Spacer(Modifier.height(Space.Cozy))
        LinearProgressIndicator(progress = { frac }, modifier = Modifier.fillMaxWidth().height(Space.Compact), color = barColor, trackColor = colors.surfaceContainerHighest)
        Spacer(Modifier.height(Space.Snug))
        Text(quotaLabel(usedBytes, totalBytes), style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
    }
}

@Composable
fun RatingInputBackend(value: Int, onValueChange: (Int) -> Unit, maxStars: Int, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    val v = clampRating(value, maxStars)
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        (1..maxStars).forEach { i ->
            TextButton(onClick = { onValueChange(i) }) {
                Text(if (i <= v) "★" else "☆", style = MaterialTheme.typography.headlineSmall, color = if (i <= v) colors.primary else colors.onSurfaceVariant)
            }
        }
        Spacer(Modifier.width(Space.Snug))
        Text("$v/$maxStars", style = MaterialTheme.typography.labelMedium, color = colors.onSurfaceVariant)
    }
}

@Composable
fun AddressFormBackend(address: AddressInput, onAddressChange: (AddressInput) -> Unit, modifier: Modifier) {
    val errors = validateAddress(address)
    Column(modifier.fillMaxWidth()) {
        androidx.compose.material3.OutlinedTextField(value = address.line1, onValueChange = { onAddressChange(address.copy(line1 = it)) }, label = { Text("Address line") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(Space.Small))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(Space.Small)) {
            androidx.compose.material3.OutlinedTextField(value = address.city, onValueChange = { onAddressChange(address.copy(city = it)) }, label = { Text("City") }, singleLine = true, modifier = Modifier.weight(1f))
            androidx.compose.material3.OutlinedTextField(value = address.state, onValueChange = { onAddressChange(address.copy(state = it)) }, label = { Text("State") }, singleLine = true, modifier = Modifier.weight(0.7f))
        }
        Spacer(Modifier.height(Space.Small))
        androidx.compose.material3.OutlinedTextField(value = address.zip, onValueChange = { onAddressChange(address.copy(zip = it)) }, label = { Text("ZIP") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(Space.Cozy))
        Text(
            if (errors.isEmpty()) "Address looks good" else errors.joinToString(" · "),
            style = MaterialTheme.typography.labelSmall,
            color = if (errors.isEmpty()) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
        )
    }
}

@Composable
fun CheckoutSummaryBackend(items: List<Pair<String, String>>, total: String, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    Surface(shape = MaterialTheme.shapes.large, color = colors.surfaceContainerLow, modifier = modifier.fillMaxWidth()) {
        Column(Modifier.padding(Space.Roomy)) {
            Text("Checkout", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(Space.Small))
            items.forEach { (k, v) ->
                Row(Modifier.fillMaxWidth().padding(vertical = Space.Tiny), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(k, style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
                    Text(v, style = MaterialTheme.typography.bodySmall)
                }
            }
            HorizontalDivider(Modifier.padding(vertical = Space.Small))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Total", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Text(total, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = colors.primary)
            }
        }
    }
}

// Backends: the bodies behind the one-line presets above.

fun timeAgoBackend(secondsAgo: Long) : String {
    val s = abs(secondsAgo)
    return when {
        s < 45 -> "just now"
        s < 90 -> "1m ago"
        s < 3600 -> "${(s / 60)}m ago"
        s < 5400 -> "1h ago"
        s < 86400 -> "${(s / 3600)}h ago"
        s < 172800 -> "1d ago"
        else -> "${(s / 86400)}d ago"
    }
}

fun formatCentsBackend(cents: Int) : String {
    val sign = if (cents < 0) "-" else ""
    val a = abs(cents)
    return "%s$%d.%02d".format(sign, a / 100, a % 100)
}

fun quotaFractionBackend(used: Long, total: Long) : Float {
    if (total <= 0L) return 0f
    return (used.toDouble() / total.toDouble()).toFloat().coerceIn(0f, 1f)
}

fun validateAddressBackend(a: AddressInput) : List<String> {
    val errors = mutableListOf<String>()
    if (a.line1.trim().length < 4) errors += "Address line required"
    if (a.city.trim().length < 2) errors += "City required"
    if (a.state.trim().length !in 2..32) errors += "State required"
    val zip = a.zip.trim()
    if (!Regex("""^\d{5}(-\d{4})?$""").matches(zip)) errors += "ZIP must be 12345 or 12345-6789"
    return errors
}
