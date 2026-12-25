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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlin.math.max

/** Normalize values to 0..1 for bar heights. Pure, tested. */
fun normalizeBars(values: List<Float>) : List<Float> = normalizeBarsBackend(values = values)

/** Simple vertical bar chart. */
@Composable
fun SparkBarChart(values: List<Float>, labels: List<String> = emptyList(), modifier: Modifier = Modifier) = SparkBarChartBackend(values = values, labels = labels, modifier = modifier)

/** A file/download row. */
@Composable
fun FileRow(name: String, meta: String, size: String, modifier: Modifier = Modifier) = FileRowBackend(name = name, meta = meta, size = size, modifier = modifier)

// Backends: the bodies behind the one-line presets above.

@Composable
fun SparkBarChartBackend(values: List<Float>, labels: List<String>, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    val norm = normalizeBars(values)
    Column(modifier.fillMaxWidth()) {
        Row(
            Modifier.fillMaxWidth().height(120.dp),
            horizontalArrangement = Arrangement.spacedBy(Space.Cozy),
            verticalAlignment = Alignment.Bottom,
        ) {
            values.forEachIndexed { i, _ ->
                val h = norm.getOrElse(i) { 0f }
                Box(
                    Modifier
                        .weight(1f)
                        .height(max(4, (120 * h).toInt()).dp)
                        .clip(MaterialTheme.shapes.small)
                        .background(if (i == values.lastIndex) colors.primary else colors.primary.copy(alpha = 0.45f)),
                )
            }
        }
        if (labels.isNotEmpty()) {
            Spacer(Modifier.height(Space.Cozy))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(Space.Cozy)) {
                labels.take(values.size).forEach { label ->
                    Text(label, modifier = Modifier.weight(1f), style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant, maxLines = 1)
                }
            }
        }
    }
}

@Composable
fun FileRowBackend(name: String, meta: String, size: String, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    Surface(shape = MaterialTheme.shapes.medium, color = colors.surfaceContainerLow, modifier = modifier.fillMaxWidth()) {
        Row(Modifier.padding(Space.Medium), verticalAlignment = Alignment.CenterVertically) {
            Surface(shape = MaterialTheme.shapes.small, color = colors.secondaryContainer, modifier = Modifier.size(Space.Gap)) {
                Box(contentAlignment = Alignment.Center) { Text("📄", style = MaterialTheme.typography.bodyLarge) }
            }
            Spacer(Modifier.width(Space.Medium))
            Column(Modifier.weight(1f)) {
                Text(name, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium, maxLines = 1)
                Text(meta, style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant, maxLines = 1)
            }
            Text(size, style = MaterialTheme.typography.labelMedium, color = colors.onSurfaceVariant)
        }
    }
}

// Backends: the bodies behind the one-line presets above.

fun normalizeBarsBackend(values: List<Float>) : List<Float> {
    if (values.isEmpty()) return emptyList()
    val peak = values.filter { it.isFinite() && it > 0f }.maxOrNull() ?: 0f
    if (peak <= 0f) return List(values.size) { 0f }
    return values.map { v -> if (v.isFinite() && v > 0f) (v / peak).coerceIn(0f, 1f) else 0f }
}
