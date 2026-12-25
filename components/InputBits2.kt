package com.lordreset.fnb58.ui.components

import androidx.compose.foundation.background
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
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/** Clamp a numeric stepper value. Pure, tested. */
fun stepValue(current: Int, delta: Int, minValue: Int, maxValue: Int) : Int = stepValueBackend(current = current, delta = delta, minValue = minValue, maxValue = maxValue)

/** Toggle a chip in a multi-select set. Pure, tested. */
fun toggleChip(selected: Set<String>, chip: String): Set<String> =
    if (chip in selected) selected - chip else selected + chip

/** Stacked bar segments normalized to total width. Pure, tested. */
fun stackFractions(values: List<Float>) : List<Float> = stackFractionsBackend(values = values)

/** Numeric stepper. */
@Composable
fun NumericStepper(value: Int, onValueChange: (Int) -> Unit, minValue: Int = 0, maxValue: Int = 99, label: String = "Quantity", modifier: Modifier = Modifier) = NumericStepperBackend(value = value, onValueChange = onValueChange, minValue = minValue, maxValue = maxValue, label = label, modifier = modifier)

/** Multi-select filter chips with clear-all. */
@Composable
fun FilterChipGroup(options: List<String>, selected: Set<String>, onSelectedChange: (Set<String>) -> Unit, modifier: Modifier = Modifier) = FilterChipGroupBackend(options = options, selected = selected, onSelectedChange = onSelectedChange, modifier = modifier)

/** Stacked bar with legend. */
@Composable
fun StackedBar(segments: List<Triple<String, Float, androidx.compose.ui.graphics.Color>>, modifier: Modifier = Modifier) = StackedBarBackend(segments = segments, modifier = modifier)

/** Skeleton/shimmer placeholder lines (static, no animation dependency). */
@Composable
fun SkeletonList(rows: Int = 3, modifier: Modifier = Modifier) = SkeletonListBackend(rows = rows, modifier = modifier)

// Backends: the bodies behind the one-line presets above.

@Composable
fun NumericStepperBackend(value: Int, onValueChange: (Int) -> Unit, minValue: Int, maxValue: Int, label: String, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    Row(modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(label, style = MaterialTheme.typography.labelMedium, color = colors.onSurfaceVariant)
            Text("$value", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        }
        Surface(shape = MaterialTheme.shapes.small, color = colors.surfaceContainerHigh) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = { onValueChange(stepValue(value, -1, minValue, maxValue)) }, enabled = value > minValue) { Text("−") }
                Text("$value", style = MaterialTheme.typography.titleMedium.copy(fontFeatureSettings = "tnum"), modifier = Modifier.width(Space.Deep), textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                TextButton(onClick = { onValueChange(stepValue(value, 1, minValue, maxValue)) }, enabled = value < maxValue) { Text("+") }
            }
        }
    }
}

@Composable
fun FilterChipGroupBackend(options: List<String>, selected: Set<String>, onSelectedChange: (Set<String>) -> Unit, modifier: Modifier) {
    Column(modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("Filters (${selected.size})", style = MaterialTheme.typography.labelLarge)
            TextButton(onClick = { onSelectedChange(emptySet()) }, enabled = selected.isNotEmpty()) { Text("Clear all") }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(Space.Small)) {
            options.forEach { opt ->
                FilterChip(
                    selected = opt in selected,
                    onClick = { onSelectedChange(toggleChip(selected, opt)) },
                    label = { Text(opt) },
                )
            }
        }
    }
}

@Composable
fun StackedBarBackend(segments: List<Triple<String, Float, androidx.compose.ui.graphics.Color>>, modifier: Modifier) {
    val fracs = stackFractions(segments.map { it.second })
    val colors = MaterialTheme.colorScheme
    Column(modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth().height(Space.Roomy).clip(MaterialTheme.shapes.small)) {
            segments.forEachIndexed { i, seg ->
                val f = fracs.getOrElse(i) { 0f }
                if (f > 0f) Box(Modifier.weight(f).height(Space.Roomy).background(seg.third))
            }
            if (fracs.all { it == 0f }) Box(Modifier.fillMaxWidth().height(Space.Roomy).background(colors.surfaceContainerHighest))
        }
        Spacer(Modifier.height(Space.Small))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(Space.Medium)) {
            segments.forEachIndexed { i, seg ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(Space.Compact).clip(MaterialTheme.shapes.extraSmall).background(seg.third))
                    Spacer(Modifier.width(Space.Snug))
                    Text("${seg.first} ${(fracs.getOrElse(i) { 0f } * 100).roundToInt()}%", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
                }
            }
        }
    }
}

@Composable
fun SkeletonListBackend(rows: Int, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(Space.Compact)) {
        repeat(rows.coerceIn(1, 8)) { i ->
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(Space.Gap).clip(MaterialTheme.shapes.small).background(colors.surfaceContainerHighest))
                Spacer(Modifier.width(Space.Compact))
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(Space.Cozy)) {
                    Box(Modifier.fillMaxWidth(if (i % 2 == 0) 0.7f else 0.5f).height(Space.Medium).clip(MaterialTheme.shapes.extraSmall).background(colors.surfaceContainerHighest))
                    Box(Modifier.fillMaxWidth(if (i % 2 == 0) 0.45f else 0.35f).height(Space.Compact).clip(MaterialTheme.shapes.extraSmall).background(colors.surfaceContainerHigh))
                }
            }
        }
    }
}

// Backends: the bodies behind the one-line presets above.

fun stepValueBackend(current: Int, delta: Int, minValue: Int, maxValue: Int) : Int {
    val lo = min(minValue, maxValue)
    val hi = max(minValue, maxValue)
    return (current + delta).coerceIn(lo, hi)
}

fun stackFractionsBackend(values: List<Float>) : List<Float> {
    val safe = values.map { if (it.isFinite() && it > 0f) it else 0f }
    val total = safe.sum()
    if (total <= 0f) return List(values.size) { 0f }
    return safe.map { it / total }
}
