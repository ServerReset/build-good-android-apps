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
fun stepValue(current: Int, delta: Int, minValue: Int, maxValue: Int): Int {
    val lo = min(minValue, maxValue)
    val hi = max(minValue, maxValue)
    return (current + delta).coerceIn(lo, hi)
}

/** Toggle a chip in a multi-select set. Pure, tested. */
fun toggleChip(selected: Set<String>, chip: String): Set<String> =
    if (chip in selected) selected - chip else selected + chip

/** Stacked bar segments normalized to total width. Pure, tested. */
fun stackFractions(values: List<Float>): List<Float> {
    val safe = values.map { if (it.isFinite() && it > 0f) it else 0f }
    val total = safe.sum()
    if (total <= 0f) return List(values.size) { 0f }
    return safe.map { it / total }
}

/** Numeric stepper. */
@Composable
fun NumericStepper(
    value: Int,
    onValueChange: (Int) -> Unit,
    minValue: Int = 0,
    maxValue: Int = 99,
    label: String = "Quantity",
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    Row(modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(label, style = MaterialTheme.typography.labelMedium, color = colors.onSurfaceVariant)
            Text("$value", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        }
        Surface(shape = MaterialTheme.shapes.small, color = colors.surfaceContainerHigh) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = { onValueChange(stepValue(value, -1, minValue, maxValue)) }, enabled = value > minValue) { Text("−") }
                Text("$value", style = MaterialTheme.typography.titleMedium.copy(fontFeatureSettings = "tnum"), modifier = Modifier.width(28.dp), textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                TextButton(onClick = { onValueChange(stepValue(value, 1, minValue, maxValue)) }, enabled = value < maxValue) { Text("+") }
            }
        }
    }
}

/** Multi-select filter chips with clear-all. */
@Composable
fun FilterChipGroup(
    options: List<String>,
    selected: Set<String>,
    onSelectedChange: (Set<String>) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("Filters (${selected.size})", style = MaterialTheme.typography.labelLarge)
            TextButton(onClick = { onSelectedChange(emptySet()) }, enabled = selected.isNotEmpty()) { Text("Clear all") }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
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

/** Stacked bar with legend. */
@Composable
fun StackedBar(
    segments: List<Triple<String, Float, androidx.compose.ui.graphics.Color>>,
    modifier: Modifier = Modifier,
) {
    val fracs = stackFractions(segments.map { it.second })
    val colors = MaterialTheme.colorScheme
    Column(modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth().height(16.dp).clip(MaterialTheme.shapes.small)) {
            segments.forEachIndexed { i, seg ->
                val f = fracs.getOrElse(i) { 0f }
                if (f > 0f) Box(Modifier.weight(f).height(16.dp).background(seg.third))
            }
            if (fracs.all { it == 0f }) Box(Modifier.fillMaxWidth().height(16.dp).background(colors.surfaceContainerHighest))
        }
        Spacer(Modifier.height(8.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            segments.forEachIndexed { i, seg ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(10.dp).clip(MaterialTheme.shapes.extraSmall).background(seg.third))
                    Spacer(Modifier.width(4.dp))
                    Text("${seg.first} ${(fracs.getOrElse(i) { 0f } * 100).roundToInt()}%", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
                }
            }
        }
    }
}

/** Skeleton/shimmer placeholder lines (static, no animation dependency). */
@Composable
fun SkeletonList(
    rows: Int = 3,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        repeat(rows.coerceIn(1, 8)) { i ->
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(40.dp).clip(MaterialTheme.shapes.small).background(colors.surfaceContainerHighest))
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Box(Modifier.fillMaxWidth(if (i % 2 == 0) 0.7f else 0.5f).height(12.dp).clip(MaterialTheme.shapes.extraSmall).background(colors.surfaceContainerHighest))
                    Box(Modifier.fillMaxWidth(if (i % 2 == 0) 0.45f else 0.35f).height(10.dp).clip(MaterialTheme.shapes.extraSmall).background(colors.surfaceContainerHigh))
                }
            }
        }
    }
}
