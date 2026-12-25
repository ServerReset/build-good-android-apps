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

/** Lease mileage overage charge. Pure, tested. */
fun mileageOverageCents(allowedMiles: Int, drivenMiles: Int, centsPerMile: Int) : Int = mileageOverageCentsBackend(allowedMiles = allowedMiles, drivenMiles = drivenMiles, centsPerMile = centsPerMile)

/** Grocery total with tax. Pure, tested. */
data class GroceryTotal(val subtotalCents: Int, val taxCents: Int, val totalCents: Int)
fun groceryTotal(subtotalCents: Int, taxPercent: Float) : GroceryTotal = groceryTotalBackend(subtotalCents = subtotalCents, taxPercent = taxPercent)

/** Water intake progress. Pure, tested. */
fun waterPercent(mlDrunk: Int, goalMl: Int) : Int = waterPercentBackend(mlDrunk = mlDrunk, goalMl = goalMl)

/** Simple scoreboard. Pure, tested. */
data class Scoreboard(val home: Int, val away: Int)
fun applyScore(board: Scoreboard, homeDelta: Int, awayDelta: Int): Scoreboard =
    Scoreboard(max(0, board.home + homeDelta), max(0, board.away + awayDelta))

/** Decimal vs binary size label. Pure, tested. */
fun decimalSize(bytes: Long) : String = decimalSizeBackend(bytes = bytes)

@Composable
fun LeaseCard(allowed: Int, driven: Int, centsPerMile: Int, modifier: Modifier = Modifier) = LeaseCardBackend(allowed = allowed, driven = driven, centsPerMile = centsPerMile, modifier = modifier)

@Composable
fun GroceryCard(subtotalCents: Int, taxPercent: Float, modifier: Modifier = Modifier) = GroceryCardBackend(subtotalCents = subtotalCents, taxPercent = taxPercent, modifier = modifier)

@Composable
fun WaterScoreCard(mlDrunk: Int, goalMl: Int, home: Int, away: Int, modifier: Modifier = Modifier) = WaterScoreCardBackend(mlDrunk = mlDrunk, goalMl = goalMl, home = home, away = away, modifier = modifier)

@Composable
fun SizeCard(bytes: Long, modifier: Modifier = Modifier) = SizeCardBackend(bytes = bytes, modifier = modifier)

// Backends: the bodies behind the one-line presets above.

@Composable
fun LeaseCardBackend(allowed: Int, driven: Int, centsPerMile: Int, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    val over = mileageOverageCents(allowed, driven, centsPerMile)
    Surface(shape = MaterialTheme.shapes.large, color = colors.surfaceContainerLow, modifier = modifier.fillMaxWidth()) {
        Column(Modifier.padding(Space.Roomy)) {
            Text("Lease mileage", style = MaterialTheme.typography.titleSmall)
            Text(if (over == 0) "Within limit" else "Overage ${formatCents(over)}", style = MaterialTheme.typography.bodyMedium, color = if (over == 0) colors.primary else colors.error)
            Text("$driven / $allowed mi", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
        }
    }
}

@Composable
fun GroceryCardBackend(subtotalCents: Int, taxPercent: Float, modifier: Modifier) {
    val t = groceryTotal(subtotalCents, taxPercent)
    val colors = MaterialTheme.colorScheme
    Surface(shape = MaterialTheme.shapes.large, color = colors.surfaceContainerLow, modifier = modifier.fillMaxWidth()) {
        Column(Modifier.padding(Space.Roomy)) {
            Text("Grocery total", style = MaterialTheme.typography.titleSmall)
            Text(formatCents(t.totalCents), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text("Subtotal ${formatCents(t.subtotalCents)} + tax ${formatCents(t.taxCents)}", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
        }
    }
}

@Composable
fun WaterScoreCardBackend(mlDrunk: Int, goalMl: Int, home: Int, away: Int, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    Surface(shape = MaterialTheme.shapes.large, color = colors.surfaceContainerLow, modifier = modifier.fillMaxWidth()) {
        Row(Modifier.padding(Space.Roomy), horizontalArrangement = Arrangement.SpaceBetween) {
            Column { Text("Water ${waterPercent(mlDrunk, goalMl)}%", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold); Text("$mlDrunk / $goalMl ml", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant) }
            Column { Text("$home - $away", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold); Text("Score", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant) }
        }
    }
}

@Composable
fun SizeCardBackend(bytes: Long, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    Surface(shape = MaterialTheme.shapes.large, color = colors.surfaceContainerLow, modifier = modifier.fillMaxWidth()) {
        Row(Modifier.padding(Space.Roomy), horizontalArrangement = Arrangement.SpaceBetween) {
            Column { Text(formatBytes(bytes), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold); Text("Binary (KiB/MiB)", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant) }
            Column { Text(decimalSize(bytes), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold); Text("Decimal (KB/MB)", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant) }
        }
    }
}

// Backends: the bodies behind the one-line presets above.

fun mileageOverageCentsBackend(allowedMiles: Int, drivenMiles: Int, centsPerMile: Int) : Int {
    val over = max(0, drivenMiles - max(0, allowedMiles))
    return over * max(0, centsPerMile)
}

fun groceryTotalBackend(subtotalCents: Int, taxPercent: Float) : GroceryTotal {
    val sub = max(0, subtotalCents)
    val tax = ((sub * taxPercent.coerceAtLeast(0f)) / 100f).roundToInt()
    return GroceryTotal(sub, tax, sub + tax)
}

fun waterPercentBackend(mlDrunk: Int, goalMl: Int) : Int {
    if (goalMl <= 0) return 0
    return ((max(0, mlDrunk) * 100f) / goalMl).roundToInt().coerceIn(0, 200)
}

fun decimalSizeBackend(bytes: Long) : String {
    val b = max(0L, bytes).toDouble()
    return when {
        b < 1000 -> "${b.toLong()} B"
        b < 1_000_000 -> "%.1f KB".format(b / 1000)
        b < 1_000_000_000 -> "%.1f MB".format(b / 1_000_000)
        else -> "%.2f GB".format(b / 1_000_000_000)
    }
}
