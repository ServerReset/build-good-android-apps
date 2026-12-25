package com.lordreset.fnb58.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt

/** Sort direction for a table column. */
enum class SortDir { NONE, ASC, DESC }

/** Toggles sort: NONE/other -> ASC, ASC -> DESC, DESC -> ASC. Pure, tested. */
fun nextSort(current: SortDir, tapped: SortDir) : SortDir = nextSortBackend(current = current, tapped = tapped)

/** Sorts rows by a string key; NONE returns the original order. Pure, tested. */
fun <T> sortRows(rows: List<T>, dir: SortDir, key: (T) -> String): List<T> = when (dir) {
    SortDir.NONE -> rows
    SortDir.ASC -> rows.sortedBy { key(it).lowercase() }
    SortDir.DESC -> rows.sortedByDescending { key(it).lowercase() }
}

/** A tiny sortable two-column table. */
@Composable
fun SortableTable(headers: Pair<String, String>, rows: List<Pair<String, String>>, sortColumn: Int, sortDir: SortDir, onSort: (Int, SortDir) -> Unit, modifier: Modifier = Modifier) = SortableTableBackend(headers = headers, rows = rows, sortColumn = sortColumn, sortDir = sortDir, onSort = onSort, modifier = modifier)

/** Percent (0..100) for each star bucket 5 down to 1. Pure, tested. */
fun ratingPercents(countsByStar: Map<Int, Int>) : List<Pair<Int, Int>> = ratingPercentsBackend(countsByStar = countsByStar)

/** Average rating from a star->count map. Pure, tested. */
fun ratingAverage(countsByStar: Map<Int, Int>) : Float = ratingAverageBackend(countsByStar = countsByStar)

/** A 5-star rating histogram with average. */
@Composable
fun RatingBreakdown(countsByStar: Map<Int, Int>, modifier: Modifier = Modifier) = RatingBreakdownBackend(countsByStar = countsByStar, modifier = modifier)

// Backends: the bodies behind the one-line presets above.

@Composable
fun SortableTableBackend(headers: Pair<String, String>, rows: List<Pair<String, String>>, sortColumn: Int, sortDir: SortDir, onSort: (Int, SortDir) -> Unit, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    fun arrow(col: Int): String = if (sortColumn != col || sortDir == SortDir.NONE) "" else if (sortDir == SortDir.ASC) " ▲" else " ▼"
    Surface(shape = MaterialTheme.shapes.large, color = colors.surfaceContainerLow, modifier = modifier.fillMaxWidth()) {
        Column {
            Row(Modifier.fillMaxWidth().background(colors.surfaceContainerHigh).padding(horizontal = Space.Medium, vertical = Space.Compact)) {
                Text(
                    headers.first + arrow(0),
                    Modifier.weight(1f).clickable { onSort(0, nextSort(if (sortColumn == 0) sortDir else SortDir.NONE, SortDir.ASC)) },
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = if (sortColumn == 0) FontWeight.Bold else FontWeight.Normal,
                )
                Text(
                    headers.second + arrow(1),
                    Modifier.weight(1f).clickable { onSort(1, nextSort(if (sortColumn == 1) sortDir else SortDir.NONE, SortDir.ASC)) },
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = if (sortColumn == 1) FontWeight.Bold else FontWeight.Normal,
                )
            }
            HorizontalDivider()
            rows.forEachIndexed { i, row ->
                Row(Modifier.fillMaxWidth().padding(horizontal = Space.Medium, vertical = Space.Compact)) {
                    Text(row.first, Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(row.second, Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium, color = colors.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                if (i != rows.lastIndex) HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.4f))
            }
        }
    }
}

@Composable
fun RatingBreakdownBackend(countsByStar: Map<Int, Int>, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    val avg = ratingAverage(countsByStar)
    val percents = ratingPercents(countsByStar)
    Row(modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.width(72.dp)) {
            Text("%.1f".format(avg), style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            Text("★".repeat(avg.roundToInt().coerceIn(0, 5)), color = colors.primary, style = MaterialTheme.typography.labelMedium)
            Text("${countsByStar.values.sum()}", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
        }
        Spacer(Modifier.width(Space.Small))
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(Space.Snug)) {
            percents.forEach { (star, pct) ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("$star", style = MaterialTheme.typography.labelSmall, modifier = Modifier.width(Space.Medium))
                    Spacer(Modifier.width(Space.Cozy))
                    LinearProgressIndicator(
                        progress = { pct / 100f },
                        modifier = Modifier.weight(1f).height(Space.Small).clip(MaterialTheme.shapes.small),
                        color = colors.primary,
                        trackColor = colors.surfaceContainerHighest,
                    )
                    Spacer(Modifier.width(Space.Cozy))
                    Text("$pct%", style = MaterialTheme.typography.labelSmall, modifier = Modifier.width(Space.Airy), color = colors.onSurfaceVariant)
                }
            }
        }
    }
}

// Backends: the bodies behind the one-line presets above.

fun ratingPercentsBackend(countsByStar: Map<Int, Int>) : List<Pair<Int, Int>> {
    val total = countsByStar.values.sum().coerceAtLeast(1)
    return (5 downTo 1).map { star ->
        val count = countsByStar[star] ?: 0
        star to ((count * 100f) / total).roundToInt()
    }
}

fun ratingAverageBackend(countsByStar: Map<Int, Int>) : Float {
    val total = countsByStar.values.sum()
    if (total == 0) return 0f
    val sum = countsByStar.entries.sumOf { (star, count) -> star * count }
    return sum.toFloat() / total
}

// Backends: the bodies behind the one-line presets above.

fun nextSortBackend(current: SortDir, tapped: SortDir) : SortDir = when {
    current == SortDir.NONE || current != tapped -> SortDir.ASC
    tapped == SortDir.ASC -> SortDir.DESC
    else -> SortDir.ASC
}
