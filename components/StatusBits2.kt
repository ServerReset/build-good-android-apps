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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/** Uptime percent from booleans (true=up). Pure, tested. */
fun uptimePercent(samples: List<Boolean>) : Float = uptimePercentBackend(samples = samples)

/** Macro ring fractions (carb/protein/fat) normalized. Pure, tested. */
data class MacroSplit(val carbs: Float, val protein: Float, val fat: Float)
fun macroFractions(m: MacroSplit): List<Float> = normalizeSegments(listOf(m.carbs, m.protein, m.fat))

/** Seat grid state. Pure, tested. */
enum class SeatState { FREE, TAKEN, SELECTED }
fun toggleSeat(map: Map<String, SeatState>, seatId: String) : Map<String, SeatState> = toggleSeatBackend(map = map, seatId = seatId)
fun selectedSeats(map: Map<String, SeatState>): List<String> = map.filterValues { it == SeatState.SELECTED }.keys.sorted()

/** Kanban lane counts. Pure, tested. */
fun laneCounts(cards: List<Pair<String, String>>, lanes: List<String>) : Map<String, Int> = laneCountsBackend(cards = cards, lanes = lanes)

/** Audio level bars 0..bars from amplitude 0..1. Pure, tested. */
fun levelBars(amplitude: Float, bars: Int = 8) : Int = levelBarsBackend(amplitude = amplitude, bars = bars)

/** Uptime bar row. */
@Composable
fun UptimeBars(samples: List<Boolean>, modifier: Modifier = Modifier) = UptimeBarsBackend(samples = samples, modifier = modifier)

/** Macro summary. */
@Composable
fun MacroSummary(split: MacroSplit, modifier: Modifier = Modifier) = MacroSummaryBackend(split = split, modifier = modifier)

/** Seat picker. */
@Composable
fun SeatPicker(rows: Int = 3, cols: Int = 6, state: Map<String, SeatState>, onToggle: (String) -> Unit, modifier: Modifier = Modifier) = SeatPickerBackend(rows = rows, cols = cols, state = state, onToggle = onToggle, modifier = modifier)

/** Kanban lane summary. */
@Composable
fun KanbanSummary(lanes: List<String>, counts: Map<String, Int>, modifier: Modifier = Modifier) = KanbanSummaryBackend(lanes = lanes, counts = counts, modifier = modifier)

/** Audio level meter. */
@Composable
fun AudioLevelMeter(amplitude: Float, bars: Int = 10, modifier: Modifier = Modifier) = AudioLevelMeterBackend(amplitude = amplitude, bars = bars, modifier = modifier)

// Backends: the bodies behind the one-line presets above.

@Composable
fun UptimeBarsBackend(samples: List<Boolean>, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    val pct = uptimePercent(samples)
    Column(modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Uptime", style = MaterialTheme.typography.labelLarge)
            Text("%.2f%%".format(pct), style = MaterialTheme.typography.labelMedium, color = if (pct > 99f) colors.primary else colors.error)
        }
        Spacer(Modifier.height(Space.Cozy))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(Space.Tiny)) {
            samples.takeLast(30).forEach { up ->
                Box(Modifier.weight(1f).height(18.dp).clip(MaterialTheme.shapes.extraSmall).background(if (up) colors.primary else colors.error))
            }
        }
    }
}

@Composable
fun MacroSummaryBackend(split: MacroSplit, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    val fracs = macroFractions(split)
    val labels = listOf("Carbs", "Protein", "Fat")
    val cols = listOf(colors.primary, colors.secondary, colors.tertiary)
    Column(modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth().height(Space.Trim).clip(MaterialTheme.shapes.small)) {
            fracs.forEachIndexed { i, f -> if (f > 0f) Box(Modifier.weight(f).height(Space.Trim).background(cols[i])) }
        }
        Spacer(Modifier.height(Space.Small))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            labels.forEachIndexed { i, l ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(Space.Small).clip(CircleShape).background(cols[i]))
                    Spacer(Modifier.width(Space.Snug))
                    Text("$l ${(fracs[i] * 100).roundToInt()}%", style = MaterialTheme.typography.labelSmall)
                }
            }
        }
    }
}

@Composable
fun SeatPickerBackend(rows: Int, cols: Int, state: Map<String, SeatState>, onToggle: (String) -> Unit, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(Space.Cozy)) {
        repeat(rows) { r ->
            Row(horizontalArrangement = Arrangement.spacedBy(Space.Cozy)) {
                repeat(cols) { c ->
                    val id = "${('A' + r)}${c + 1}"
                    val st = state[id] ?: SeatState.FREE
                    val color = when (st) {
                        SeatState.FREE -> colors.surfaceContainerHigh
                        SeatState.TAKEN -> colors.outlineVariant
                        SeatState.SELECTED -> colors.primary
                    }
                    Box(
                        Modifier.size(Space.Deep).clip(MaterialTheme.shapes.extraSmall).background(color).clickable { onToggle(id) },
                        contentAlignment = Alignment.Center,
                    ) { Text(id.last().toString(), style = MaterialTheme.typography.labelSmall, color = if (st == SeatState.SELECTED) colors.onPrimary else colors.onSurfaceVariant) }
                }
            }
        }
        Text("Selected: ${selectedSeats(state).joinToString().ifEmpty { "none" }}", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
    }
}

@Composable
fun KanbanSummaryBackend(lanes: List<String>, counts: Map<String, Int>, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(Space.Small)) {
        lanes.forEach { lane ->
            Surface(shape = MaterialTheme.shapes.medium, color = colors.surfaceContainerLow, modifier = Modifier.weight(1f)) {
                Column(Modifier.padding(Space.Medium)) {
                    Text(lane, style = MaterialTheme.typography.labelMedium)
                    Text("${counts[lane] ?: 0}", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun AudioLevelMeterBackend(amplitude: Float, bars: Int, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    val active = levelBars(amplitude, bars)
    Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(3.dp), verticalAlignment = Alignment.Bottom) {
        repeat(max(1, bars)) { i ->
            val on = i < active
            val h = (8 + i * 3).dp
            val color = when {
                !on -> colors.surfaceContainerHighest
                i < bars * 0.6 -> colors.primary
                i < bars * 0.8 -> colors.tertiary
                else -> colors.error
            }
            Box(Modifier.weight(1f).height(h).clip(MaterialTheme.shapes.extraSmall).background(color))
        }
    }
}

// Backends: the bodies behind the one-line presets above.

fun uptimePercentBackend(samples: List<Boolean>) : Float {
    if (samples.isEmpty()) return 100f
    val up = samples.count { it }
    return (up * 100f) / samples.size
}

fun toggleSeatBackend(map: Map<String, SeatState>, seatId: String) : Map<String, SeatState> {
    val cur = map[seatId] ?: SeatState.FREE
    val next = when (cur) {
        SeatState.FREE -> SeatState.SELECTED
        SeatState.SELECTED -> SeatState.FREE
        SeatState.TAKEN -> SeatState.TAKEN
    }
    return map + (seatId to next)
}

fun laneCountsBackend(cards: List<Pair<String, String>>, lanes: List<String>) : Map<String, Int> {
    val base = lanes.associateWith { 0 }.toMutableMap()
    for ((_, lane) in cards) base[lane] = (base[lane] ?: 0) + 1
    return base
}

fun levelBarsBackend(amplitude: Float, bars: Int) : Int {
    val b = max(1, bars)
    val a = if (amplitude.isFinite()) amplitude.coerceIn(0f, 1f) else 0f
    return (a * b).roundToInt().coerceIn(0, b)
}
