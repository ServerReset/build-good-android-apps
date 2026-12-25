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

/** Cost per day. Pure, tested. */
fun costPerDayCents(totalCents: Int, days: Int) : Int = costPerDayCentsBackend(totalCents = totalCents, days = days)

/** Bulk deal: which is cheaper per unit, or equal. Pure, tested. */
data class BulkPick(val cheaperIndex: Int, val savingsPerUnitCents: Int)
fun betterBulk(unitPriceCents: List<Int>) : BulkPick = betterBulkBackend(unitPriceCents = unitPriceCents)

/** Total weight from items. Pure, tested. */
fun totalWeightGrams(weights: List<Int>): Int = weights.sumOf { max(0, it) }

/** Bookshelf progress. Pure, tested. */
data class ShelfProgress(val booksDone: Int, val totalBooks: Int, val percent: Int)
fun shelfProgress(donePages: List<Int>, totalPages: List<Int>) : ShelfProgress = shelfProgressBackend(donePages = donePages, totalPages = totalPages)

@Composable
fun CostPerDayCard(totalCents: Int, days: Int, modifier: Modifier = Modifier) = CostPerDayCardBackend(totalCents = totalCents, days = days, modifier = modifier)

@Composable
fun BulkCard(prices: List<Pair<String, Int>>, modifier: Modifier = Modifier) = BulkCardBackend(prices = prices, modifier = modifier)

@Composable
fun ShelfCard(donePages: List<Int>, totalPages: List<Int>, weights: List<Int>, modifier: Modifier = Modifier) = ShelfCardBackend(donePages = donePages, totalPages = totalPages, weights = weights, modifier = modifier)

// Backends: the bodies behind the one-line presets above.

@Composable
fun CostPerDayCardBackend(totalCents: Int, days: Int, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    Surface(shape = MaterialTheme.shapes.large, color = colors.surfaceContainerLow, modifier = modifier.fillMaxWidth()) {
        Column(Modifier.padding(Space.Roomy)) {
            Text("Cost per day", style = MaterialTheme.typography.titleSmall)
            Text(formatCents(costPerDayCents(totalCents, days)), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text("${formatCents(totalCents)} over $days days", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
        }
    }
}

@Composable
fun BulkCardBackend(prices: List<Pair<String, Int>>, modifier: Modifier) {
    val pick = betterBulk(prices.map { it.second })
    val colors = MaterialTheme.colorScheme
    Surface(shape = MaterialTheme.shapes.large, color = colors.surfaceContainerLow, modifier = modifier.fillMaxWidth()) {
        Column(Modifier.padding(Space.Roomy)) {
            Text("Bulk compare", style = MaterialTheme.typography.titleSmall)
            prices.forEachIndexed { i, (name, price) ->
                Text("$name: ${formatCents(price)}/unit${if (i == pick.cheaperIndex) " (best)" else ""}", style = MaterialTheme.typography.bodySmall, color = if (i == pick.cheaperIndex) colors.primary else colors.onSurfaceVariant)
            }
            if (pick.savingsPerUnitCents > 0) Text("Save ${formatCents(pick.savingsPerUnitCents)}/unit", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
fun ShelfCardBackend(donePages: List<Int>, totalPages: List<Int>, weights: List<Int>, modifier: Modifier) {
    val p = shelfProgress(donePages, totalPages)
    val colors = MaterialTheme.colorScheme
    Surface(shape = MaterialTheme.shapes.large, color = colors.surfaceContainerLow, modifier = modifier.fillMaxWidth()) {
        Column(Modifier.padding(Space.Roomy)) {
            Text("Shelf ${p.booksDone}/${p.totalBooks} books · ${p.percent}%", style = MaterialTheme.typography.titleSmall)
            Text("Pack weight ${totalWeightGrams(weights)} g", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
        }
    }
}

// Backends: the bodies behind the one-line presets above.

fun costPerDayCentsBackend(totalCents: Int, days: Int) : Int {
    val d = max(1, days)
    return (max(0, totalCents).toDouble() / d).roundToInt()
}

fun betterBulkBackend(unitPriceCents: List<Int>) : BulkPick {
    if (unitPriceCents.isEmpty()) return BulkPick(-1, 0)
    val minIdx = unitPriceCents.indices.minByOrNull { unitPriceCents[it] } ?: -1
    val maxIdx = unitPriceCents.indices.maxByOrNull { unitPriceCents[it] } ?: minIdx
    val save = if (minIdx >= 0 && maxIdx >= 0) max(0, unitPriceCents[maxIdx] - unitPriceCents[minIdx]) else 0
    return BulkPick(minIdx, save)
}

fun shelfProgressBackend(donePages: List<Int>, totalPages: List<Int>) : ShelfProgress {
    val totalBooks = totalPages.size
    var doneBooks = 0
    var doneTotal = 0
    var allTotal = 0
    for (i in 0 until totalBooks) {
        val t = max(1, totalPages[i])
        val d = donePages.getOrElse(i) { 0 }.coerceIn(0, t)
        if (d >= t) doneBooks++
        doneTotal += d
        allTotal += t
    }
    val pct = if (allTotal == 0) 0 else ((doneTotal * 100f) / allTotal).roundToInt()
    return ShelfProgress(doneBooks, totalBooks, pct)
}
