package com.lordreset.fnb58.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

/** Simple FAQ/accordion item. */
@Composable
fun AccordionItem(
    question: String,
    answer: String,
    expanded: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    Column(modifier.fillMaxWidth().clickable(onClick = onToggle).padding(vertical = 10.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(question, Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
            Text(if (expanded) "−" else "+", style = MaterialTheme.typography.titleMedium, color = colors.primary)
        }
        AnimatedVisibility(visible = expanded) {
            Text(answer, style = MaterialTheme.typography.bodyMedium, color = colors.onSurfaceVariant, modifier = Modifier.padding(top = 8.dp))
        }
    }
}

/** A small FAQ list. */
@Composable
fun FaqList(
    items: List<Pair<String, String>>,
    modifier: Modifier = Modifier,
) {
    var open by remember { mutableStateOf<Int?>(0) }
    Surface(shape = MaterialTheme.shapes.large, color = MaterialTheme.colorScheme.surfaceContainerLow, modifier = modifier.fillMaxWidth()) {
        Column(Modifier.padding(horizontal = 16.dp, vertical = 4.dp)) {
            items.forEachIndexed { i, (q, a) ->
                AccordionItem(question = q, answer = a, expanded = open == i, onToggle = { open = if (open == i) null else i })
                if (i != items.lastIndex) HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
            }
        }
    }
}

/** A grid of KPI metric tiles (2 columns). */
@Composable
fun MetricGrid(
    metrics: List<Pair<String, String>>,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        metrics.chunked(2).forEach { row ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                row.forEach { (label, value) ->
                    Surface(
                        shape = MaterialTheme.shapes.medium,
                        color = colors.surfaceContainerHigh,
                        modifier = Modifier.weight(1f),
                    ) {
                        Column(Modifier.padding(12.dp)) {
                            Text(label, style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
                            Spacer(Modifier.height(4.dp))
                            Text(value, style = MaterialTheme.typography.titleMedium.copy(fontFeatureSettings = "tnum"), fontWeight = FontWeight.Bold)
                        }
                    }
                }
                if (row.size == 1) Spacer(Modifier.weight(1f))
            }
        }
    }
}

/** Normalizes a tag: trims, collapses spaces, drops empties/dupes (case-insensitive). Pure, tested. */
fun normalizeTags(raw: List<String>): List<String> {
    val seen = linkedSetOf<String>()
    val out = mutableListOf<String>()
    for (t in raw) {
        val clean = t.trim().replace(Regex("\\s+"), " ")
        if (clean.isEmpty()) continue
        val key = clean.lowercase()
        if (seen.add(key)) out.add(clean)
    }
    return out
}

/** Adds a tag if valid and not duplicate. Pure, tested. */
fun addTag(existing: List<String>, candidate: String): List<String> {
    val clean = candidate.trim().replace(Regex("\\s+"), " ")
    if (clean.isEmpty()) return existing
    if (existing.any { it.equals(clean, ignoreCase = true) }) return existing
    return existing + clean
}

/** A tag/chip input display. */
@Composable
fun TagRow(
    tags: List<String>,
    onRemove: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        tags.forEach { tag ->
            Surface(shape = MaterialTheme.shapes.small, color = colors.secondaryContainer) {
                Row(Modifier.padding(horizontal = 10.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(tag, style = MaterialTheme.typography.labelMedium, color = colors.onSecondaryContainer)
                    Spacer(Modifier.width(6.dp))
                    Text("×", style = MaterialTheme.typography.labelMedium, color = colors.onSecondaryContainer, modifier = Modifier.clickable { onRemove(tag) })
                }
            }
        }
        if (tags.isEmpty()) {
            Text("No tags", style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
        }
    }
}
