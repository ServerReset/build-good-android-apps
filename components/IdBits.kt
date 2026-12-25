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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlin.math.max
import kotlin.math.roundToInt

/** Shorten an ID keeping prefix/suffix. Pure, tested. */
fun shortId(id: String, head: Int = 6, tail: Int = 4) : String = shortIdBackend(id = id, head = head, tail = tail)

/** Pace minutes per km from distance+duration. Pure, tested. */
fun paceMinPerKm(distanceKm: Float, durationMinutes: Int) : Float = paceMinPerKmBackend(distanceKm = distanceKm, durationMinutes = durationMinutes)

/** Format pace as m:ss /km. Pure, tested. */
fun formatPace(distanceKm: Float, durationMinutes: Int) : String = formatPaceBackend(distanceKm = distanceKm, durationMinutes = durationMinutes)

/** Savings amount/percent. Pure, tested. */
data class Savings(val saveCents: Int, val percentOff: Int)
fun calcSavings(originalCents: Int, saleCents: Int) : Savings = calcSavingsBackend(originalCents = originalCents, saleCents = saleCents)

/** HTTP status short label. Pure, tested. */
fun httpStatusLabel(code: Int) : String = httpStatusLabelBackend(code = code)

@Composable
fun IdCard(id: String, modifier: Modifier = Modifier) = IdCardBackend(id = id, modifier = modifier)

@Composable
fun PaceCard(distanceKm: Float, durationMinutes: Int, modifier: Modifier = Modifier) = PaceCardBackend(distanceKm = distanceKm, durationMinutes = durationMinutes, modifier = modifier)

@Composable
fun SavingsCard(originalCents: Int, saleCents: Int, modifier: Modifier = Modifier) = SavingsCardBackend(originalCents = originalCents, saleCents = saleCents, modifier = modifier)

@Composable
fun HttpStatusCard(codes: List<Int>, modifier: Modifier = Modifier) = HttpStatusCardBackend(codes = codes, modifier = modifier)

// Backends: the bodies behind the one-line presets above.

@Composable
fun IdCardBackend(id: String, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    Surface(shape = MaterialTheme.shapes.large, color = colors.surfaceContainerLow, modifier = modifier.fillMaxWidth()) {
        Column(Modifier.padding(Space.Roomy)) {
            Text("Transaction", style = MaterialTheme.typography.labelLarge, color = colors.onSurfaceVariant)
            Text(shortId(id), style = MaterialTheme.typography.titleMedium.copy(fontFamily = FontFamily.Monospace), fontWeight = FontWeight.Bold)
            Text(id, style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
        }
    }
}

@Composable
fun PaceCardBackend(distanceKm: Float, durationMinutes: Int, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    Surface(shape = MaterialTheme.shapes.large, color = colors.surfaceContainerLow, modifier = modifier.fillMaxWidth()) {
        Row(Modifier.padding(Space.Roomy), horizontalArrangement = Arrangement.SpaceBetween) {
            Column { Text("%.2f km".format(distanceKm), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold); Text("${durationMinutes} min", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant) }
            Text(formatPace(distanceKm, durationMinutes), style = MaterialTheme.typography.titleMedium, color = colors.primary)
        }
    }
}

@Composable
fun SavingsCardBackend(originalCents: Int, saleCents: Int, modifier: Modifier) {
    val s = calcSavings(originalCents, saleCents)
    val colors = MaterialTheme.colorScheme
    Surface(shape = MaterialTheme.shapes.large, color = colors.surfaceContainerLow, modifier = modifier.fillMaxWidth()) {
        Column(Modifier.padding(Space.Roomy)) {
            Text("You save ${formatCents(s.saveCents)} (${s.percentOff}% off)", style = MaterialTheme.typography.titleSmall, color = colors.primary)
            Text("${formatCents(saleCents)} was ${formatCents(originalCents)}", style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
        }
    }
}

@Composable
fun HttpStatusCardBackend(codes: List<Int>, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    Surface(shape = MaterialTheme.shapes.large, color = colors.surfaceContainerLow, modifier = modifier.fillMaxWidth()) {
        Column(Modifier.padding(Space.Roomy), verticalArrangement = Arrangement.spacedBy(Space.Snug)) {
            codes.forEach { c -> Text(httpStatusLabel(c), style = MaterialTheme.typography.bodySmall) }
        }
    }
}

// Backends: the bodies behind the one-line presets above.

fun shortIdBackend(id: String, head: Int, tail: Int) : String {
    val clean = id.trim()
    if (clean.length <= head + tail + 1) return clean
    return clean.take(max(1, head)) + "…" + clean.takeLast(max(1, tail))
}

fun paceMinPerKmBackend(distanceKm: Float, durationMinutes: Int) : Float {
    val d = distanceKm
    val t = max(0, durationMinutes)
    if (d <= 0f) return 0f
    return t.toFloat() / d
}

fun formatPaceBackend(distanceKm: Float, durationMinutes: Int) : String {
    val pace = paceMinPerKm(distanceKm, durationMinutes)
    if (pace <= 0f) return "--:-- /km"
    val mins = pace.toInt()
    val secs = ((pace - mins) * 60).roundToInt().coerceIn(0, 59)
    return "%d:%02d /km".format(mins, secs)
}

fun calcSavingsBackend(originalCents: Int, saleCents: Int) : Savings {
    val orig = max(0, originalCents)
    val sale = saleCents.coerceIn(0, orig)
    val save = orig - sale
    val pct = if (orig == 0) 0 else ((save * 100f) / orig).roundToInt().coerceIn(0, 100)
    return Savings(save, pct)
}

// Backends: the bodies behind the one-line presets above.

fun httpStatusLabelBackend(code: Int) : String = when (code) {
    200 -> "200 OK"
    201 -> "201 Created"
    204 -> "204 No Content"
    400 -> "400 Bad Request"
    401 -> "401 Unauthorized"
    403 -> "403 Forbidden"
    404 -> "404 Not Found"
    429 -> "429 Too Many Requests"
    500 -> "500 Server Error"
    503 -> "503 Unavailable"
    else -> when {
        code in 100..199 -> "$code Informational"
        code in 200..299 -> "$code Success"
        code in 300..399 -> "$code Redirect"
        code in 400..499 -> "$code Client Error"
        code in 500..599 -> "$code Server Error"
        else -> "$code Unknown"
    }
}
