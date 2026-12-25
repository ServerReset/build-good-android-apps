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
import kotlin.math.roundToInt

/** Fuel cost for a trip. Pure, tested. */
fun fuelCostCents(distanceKm: Float, kmPerLiter: Float, priceCentsPerLiter: Int) : Int = fuelCostCentsBackend(distanceKm = distanceKm, kmPerLiter = kmPerLiter, priceCentsPerLiter = priceCentsPerLiter)

/** Data cap remaining percent. Pure, tested. */
fun capRemainingPercent(usedMb: Int, capMb: Int) : Int = capRemainingPercentBackend(usedMb = usedMb, capMb = capMb)

/** Priority label. Pure, tested. */
fun priorityLabel(priority: Int) : String = priorityLabelBackend(priority = priority)

/** Deterministic color index from name (for avatar backgrounds). Pure, tested. */
fun nameColorIndex(name: String, paletteSize: Int) : Int = nameColorIndexBackend(name = name, paletteSize = paletteSize)

/** Rest timer preset label. Pure, tested. */
fun restPresetLabel(seconds: Int) : String = restPresetLabelBackend(seconds = seconds)

@Composable
fun FuelCard(distanceKm: Float, kmPerLiter: Float, priceCentsPerLiter: Int, modifier: Modifier = Modifier) = FuelCardBackend(distanceKm = distanceKm, kmPerLiter = kmPerLiter, priceCentsPerLiter = priceCentsPerLiter, modifier = modifier)

@Composable
fun DataCapCard(usedMb: Int, capMb: Int, modifier: Modifier = Modifier) = DataCapCardBackend(usedMb = usedMb, capMb = capMb, modifier = modifier)

@Composable
fun PriorityPresetCard(priorities: List<Int>, presets: List<Int>, modifier: Modifier = Modifier) = PriorityPresetCardBackend(priorities = priorities, presets = presets, modifier = modifier)

@Composable
fun NameColorCard(names: List<String>, modifier: Modifier = Modifier) = NameColorCardBackend(names = names, modifier = modifier)

// Backends: the bodies behind the one-line presets above.

@Composable
fun FuelCardBackend(distanceKm: Float, kmPerLiter: Float, priceCentsPerLiter: Int, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    Surface(shape = MaterialTheme.shapes.large, color = colors.surfaceContainerLow, modifier = modifier.fillMaxWidth()) {
        Column(Modifier.padding(Space.Roomy)) {
            Text("Fuel estimate", style = MaterialTheme.typography.titleSmall)
            Text(formatCents(fuelCostCents(distanceKm, kmPerLiter, priceCentsPerLiter)), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text("%.0f km · %.1f km/L".format(distanceKm, kmPerLiter), style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
        }
    }
}

@Composable
fun DataCapCardBackend(usedMb: Int, capMb: Int, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    val rem = capRemainingPercent(usedMb, capMb)
    Surface(shape = MaterialTheme.shapes.large, color = colors.surfaceContainerLow, modifier = modifier.fillMaxWidth()) {
        Column(Modifier.padding(Space.Roomy)) {
            Text("Data cap", style = MaterialTheme.typography.titleSmall)
            Text("$rem% remaining", style = MaterialTheme.typography.titleMedium, color = if (rem < 20) colors.error else colors.primary)
            Text("$usedMb / $capMb MB used", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
        }
    }
}

@Composable
fun PriorityPresetCardBackend(priorities: List<Int>, presets: List<Int>, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    Surface(shape = MaterialTheme.shapes.large, color = colors.surfaceContainerLow, modifier = modifier.fillMaxWidth()) {
        Column(Modifier.padding(Space.Roomy)) {
            Text("Priorities: ${priorities.joinToString { priorityLabel(it) }}", style = MaterialTheme.typography.bodySmall)
            Spacer(Modifier.height(Space.Cozy))
            Text("Rest presets: ${presets.joinToString { restPresetLabel(it) }}", style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
        }
    }
}

@Composable
fun NameColorCardBackend(names: List<String>, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    val palette = listOf("plum", "teal", "amber", "blue")
    Surface(shape = MaterialTheme.shapes.large, color = colors.surfaceContainerLow, modifier = modifier.fillMaxWidth()) {
        Column(Modifier.padding(Space.Roomy), verticalArrangement = Arrangement.spacedBy(Space.Snug)) {
            names.forEach { n -> Text("$n -> ${palette[nameColorIndex(n, palette.size)]}", style = MaterialTheme.typography.bodySmall) }
        }
    }
}

// Backends: the bodies behind the one-line presets above.

fun fuelCostCentsBackend(distanceKm: Float, kmPerLiter: Float, priceCentsPerLiter: Int) : Int {
    val d = max(0f, distanceKm)
    val eff = if (kmPerLiter > 0f) kmPerLiter else 1f
    val price = max(0, priceCentsPerLiter)
    return ((d / eff) * price).roundToInt()
}

fun capRemainingPercentBackend(usedMb: Int, capMb: Int) : Int {
    if (capMb <= 0) return 0
    val used = usedMb.coerceIn(0, capMb)
    return (((capMb - used) * 100f) / capMb).roundToInt()
}

fun nameColorIndexBackend(name: String, paletteSize: Int) : Int {
    val n = max(1, paletteSize)
    val sum = name.trim().fold(0) { acc, c -> acc + c.code }
    return abs(sum) % n
}

fun restPresetLabelBackend(seconds: Int) : String {
    val s = max(0, seconds)
    return if (s % 60 == 0) "${s / 60}:00" else "${s / 60}:${"%02d".format(s % 60)}"
}

// Backends: the bodies behind the one-line presets above.

fun priorityLabelBackend(priority: Int) : String = when (priority.coerceIn(0, 4)) {
    0 -> "None"
    1 -> "Low"
    2 -> "Medium"
    3 -> "High"
    else -> "Urgent"
}
