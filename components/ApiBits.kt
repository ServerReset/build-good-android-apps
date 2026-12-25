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
import kotlin.math.roundToInt

/** Rate limit remaining percent. Pure, tested. */
fun rateLimitRemainingPercent(used: Int, limit: Int) : Int = rateLimitRemainingPercentBackend(used = used, limit = limit)

/** Extract domain from email or return null. Pure, tested. */
fun emailDomain(email: String) : String? = emailDomainBackend(email = email)

/** Comfort label from Celsius. Pure, tested. */
fun comfortLabel(celsius: Float) : String = comfortLabelBackend(celsius = celsius)

/** Budget burn rate per day in cents. Pure, tested. */
fun burnRateCents(spentCents: Int, daysElapsed: Int) : Int = burnRateCentsBackend(spentCents = spentCents, daysElapsed = daysElapsed)

/** Seat label like A1, B3. Pure, tested. */
fun seatLabel(row: Int, col: Int) : String = seatLabelBackend(row = row, col = col)

@Composable
fun RateLimitCard(used: Int, limit: Int, modifier: Modifier = Modifier) = RateLimitCardBackend(used = used, limit = limit, modifier = modifier)

@Composable
fun EmailComfortCard(email: String, celsius: Float, modifier: Modifier = Modifier) = EmailComfortCardBackend(email = email, celsius = celsius, modifier = modifier)

@Composable
fun BurnSeatCard(spentCents: Int, daysElapsed: Int, row: Int, col: Int, modifier: Modifier = Modifier) = BurnSeatCardBackend(spentCents = spentCents, daysElapsed = daysElapsed, row = row, col = col, modifier = modifier)

// Backends: the bodies behind the one-line presets above.

@Composable
fun RateLimitCardBackend(used: Int, limit: Int, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    val rem = rateLimitRemainingPercent(used, limit)
    Surface(shape = MaterialTheme.shapes.large, color = colors.surfaceContainerLow, modifier = modifier.fillMaxWidth()) {
        Column(Modifier.padding(Space.Roomy)) {
            Text("API rate limit", style = MaterialTheme.typography.titleSmall)
            Text("$rem% remaining", style = MaterialTheme.typography.titleMedium, color = if (rem < 20) colors.error else colors.primary)
            Text("$used / $limit requests used", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
        }
    }
}

@Composable
fun EmailComfortCardBackend(email: String, celsius: Float, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    Surface(shape = MaterialTheme.shapes.large, color = colors.surfaceContainerLow, modifier = modifier.fillMaxWidth()) {
        Column(Modifier.padding(Space.Roomy)) {
            Text(emailDomain(email) ?: "invalid email", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
            Text("${"%.0f".format(celsius)}°C · ${comfortLabel(celsius)}", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
        }
    }
}

@Composable
fun BurnSeatCardBackend(spentCents: Int, daysElapsed: Int, row: Int, col: Int, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    Surface(shape = MaterialTheme.shapes.large, color = colors.surfaceContainerLow, modifier = modifier.fillMaxWidth()) {
        Row(Modifier.padding(Space.Roomy), horizontalArrangement = Arrangement.SpaceBetween) {
            Column { Text("${formatCents(burnRateCents(spentCents, daysElapsed))}/day", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold); Text("burn rate", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant) }
            Column { Text(seatLabel(row, col), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold); Text("seat", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant) }
        }
    }
}

// Backends: the bodies behind the one-line presets above.

fun rateLimitRemainingPercentBackend(used: Int, limit: Int) : Int {
    if (limit <= 0) return 0
    val rem = (limit - max(0, used)).coerceIn(0, limit)
    return ((rem * 100f) / limit).roundToInt()
}

fun emailDomainBackend(email: String) : String? {
    val e = email.trim()
    val at = e.indexOf('@')
    if (at <= 0 || at == e.lastIndex) return null
    val domain = e.substring(at + 1).lowercase()
    return if (domain.contains('.')) domain else null
}

fun burnRateCentsBackend(spentCents: Int, daysElapsed: Int) : Int {
    val d = max(1, daysElapsed)
    return (max(0, spentCents).toDouble() / d).roundToInt()
}

fun seatLabelBackend(row: Int, col: Int) : String {
    val r = row.coerceIn(0, 25)
    val c = max(1, col)
    return "${('A' + r)}$c"
}

// Backends: the bodies behind the one-line presets above.

fun comfortLabelBackend(celsius: Float) : String = when {
    celsius < 0f -> "Freezing"
    celsius < 10f -> "Cold"
    celsius < 20f -> "Cool"
    celsius < 28f -> "Comfortable"
    celsius < 35f -> "Warm"
    else -> "Hot"
}
