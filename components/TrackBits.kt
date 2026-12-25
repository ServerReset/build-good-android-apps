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

/** Occupancy percent. Pure, tested. */
fun occupancyPercent(occupied: Int, capacity: Int) : Int = occupancyPercentBackend(occupied = occupied, capacity = capacity)

/** Battery minutes remaining estimate. Pure, tested. */
fun batteryMinutesRemaining(percent: Int, drainPercentPerHour: Float) : Int = batteryMinutesRemainingBackend(percent = percent, drainPercentPerHour = drainPercentPerHour)

/** ISBN-10 check digit ('0'-'9' or 'X'). Pure, tested. */
fun isbn10CheckDigit(first9: String) : Char? = isbn10CheckDigitBackend(first9 = first9)

/** Parse percent off from code like SAVE20 / 15%OFF. Pure, tested. */
fun parsePercentOff(code: String) : Int? = parsePercentOffBackend(code = code)

/** Tracking progress step index (0-based) clamped. Pure, tested. */
fun trackingStep(current: Int, totalSteps: Int) : Int = trackingStepBackend(current = current, totalSteps = totalSteps)

@Composable
fun OccupancyCard(occupied: Int, capacity: Int, modifier: Modifier = Modifier) = OccupancyCardBackend(occupied = occupied, capacity = capacity, modifier = modifier)

@Composable
fun BatteryEtaCard(percent: Int, drainPerHour: Float, modifier: Modifier = Modifier) = BatteryEtaCardBackend(percent = percent, drainPerHour = drainPerHour, modifier = modifier)

@Composable
fun IsbnCouponCard(first9: String, code: String, modifier: Modifier = Modifier) = IsbnCouponCardBackend(first9 = first9, code = code, modifier = modifier)

@Composable
fun TrackingStepCard(current: Int, total: Int, modifier: Modifier = Modifier) = TrackingStepCardBackend(current = current, total = total, modifier = modifier)

// Backends: the bodies behind the one-line presets above.

@Composable
fun OccupancyCardBackend(occupied: Int, capacity: Int, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    val pct = occupancyPercent(occupied, capacity)
    Surface(shape = MaterialTheme.shapes.large, color = colors.surfaceContainerLow, modifier = modifier.fillMaxWidth()) {
        Column(Modifier.padding(Space.Roomy)) {
            Text("Occupancy $pct%", style = MaterialTheme.typography.titleSmall, color = if (pct >= 90) colors.error else colors.primary)
            Text("$occupied / $capacity people", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
        }
    }
}

@Composable
fun BatteryEtaCardBackend(percent: Int, drainPerHour: Float, modifier: Modifier) {
    val mins = batteryMinutesRemaining(percent, drainPerHour)
    val colors = MaterialTheme.colorScheme
    Surface(shape = MaterialTheme.shapes.large, color = colors.surfaceContainerLow, modifier = modifier.fillMaxWidth()) {
        Column(Modifier.padding(Space.Roomy)) {
            Text("Battery $percent%", style = MaterialTheme.typography.titleSmall)
            Text(if (mins == Int.MAX_VALUE) "Remaining: unknown" else "Remaining: ${mins / 60}h ${mins % 60}m", style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
        }
    }
}

@Composable
fun IsbnCouponCardBackend(first9: String, code: String, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    val check = isbn10CheckDigit(first9)
    val off = parsePercentOff(code)
    Surface(shape = MaterialTheme.shapes.large, color = colors.surfaceContainerLow, modifier = modifier.fillMaxWidth()) {
        Column(Modifier.padding(Space.Roomy)) {
            Text("ISBN-10 check: ${check ?: "invalid"}", style = MaterialTheme.typography.bodyMedium)
            Text("Coupon ${code}: ${off?.let { "$it% off" } ?: "no discount"}", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
        }
    }
}

@Composable
fun TrackingStepCardBackend(current: Int, total: Int, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    val step = trackingStep(current, total)
    Surface(shape = MaterialTheme.shapes.large, color = colors.surfaceContainerLow, modifier = modifier.fillMaxWidth()) {
        Column(Modifier.padding(Space.Roomy)) {
            Text("Tracking step ${step + 1} of $total", style = MaterialTheme.typography.titleSmall)
            Text(if (total > 0 && step == total - 1) "Delivered" else "In transit", style = MaterialTheme.typography.labelSmall, color = colors.primary)
        }
    }
}

// Backends: the bodies behind the one-line presets above.

fun occupancyPercentBackend(occupied: Int, capacity: Int) : Int {
    if (capacity <= 0) return 0
    return ((max(0, occupied) * 100f) / capacity).roundToInt().coerceIn(0, 100)
}

fun batteryMinutesRemainingBackend(percent: Int, drainPercentPerHour: Float) : Int {
    val p = percent.coerceIn(0, 100)
    val drain = drainPercentPerHour
    if (drain <= 0f) return Int.MAX_VALUE
    return ((p / drain) * 60f).roundToInt()
}

fun isbn10CheckDigitBackend(first9: String) : Char? {
    val digits = first9.filter { it.isDigit() }
    if (digits.length != 9 || digits.length != first9.length) return null
    val sum = digits.mapIndexed { i, c -> (10 - i) * (c - '0') }.sum()
    val rem = (11 - (sum % 11)) % 11
    return if (rem == 10) 'X' else ('0' + rem)
}

fun parsePercentOffBackend(code: String) : Int? {
    val m = Regex("""(\d{1,2})""").find(code)
    val v = m?.groupValues?.get(1)?.toIntOrNull() ?: return null
    return if (v in 1..99) v else null
}

fun trackingStepBackend(current: Int, totalSteps: Int) : Int {
    if (totalSteps <= 0) return 0
    return current.coerceIn(0, totalSteps - 1)
}
