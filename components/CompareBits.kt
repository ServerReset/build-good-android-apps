package com.lordreset.fnb58.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

data class ComparisonRow(val label: String, val values: List<Boolean>)

@Composable
fun ComparisonTable(
    plans: List<String>,
    rows: List<ComparisonRow>,
    modifier: Modifier = Modifier,
) = ComparisonTableBackend(plans = plans, rows = rows, modifier = modifier)

@Composable
fun SectionHeaderWithAction(
    title: String,
    actionLabel: String,
    onAction: () -> Unit,
    modifier: Modifier = Modifier,
) = SectionHeaderWithActionBackend(title = title, actionLabel = actionLabel, onAction = onAction, modifier = modifier)

data class Reaction(val emoji: String, val count: Int)

/** Total reaction count. Pure, tested. */
fun reactionTotal(reactions: List<Reaction>): Int = reactions.sumOf { it.count }

@Composable
fun ReactionRow(
    reactions: List<Reaction>,
    myReaction: String?,
    onToggle: (String) -> Unit,
    modifier: Modifier = Modifier,
) = ReactionRowBackend(reactions = reactions, myReaction = myReaction, onToggle = onToggle, modifier = modifier)

// Backends: the bodies behind the one-line presets above.

@Composable
fun ComparisonTableBackend(plans: List<String>, rows: List<ComparisonRow>, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    Surface(shape = MaterialTheme.shapes.large, color = colors.surfaceContainerLow, modifier = modifier.fillMaxWidth()) {
        Column(Modifier.padding(Space.Medium)) {
            Row(Modifier.fillMaxWidth()) {
                Text("Feature", modifier = Modifier.weight(1f), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                plans.forEach { p -> Text(p, modifier = Modifier.width(72.dp), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold) }
            }
            Spacer(Modifier.height(Space.Small))
            rows.forEach { row ->
                Row(Modifier.fillMaxWidth().padding(vertical = Space.Snug), verticalAlignment = Alignment.CenterVertically) {
                    Text(row.label, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodySmall)
                    row.values.forEach { v -> Text(if (v) "✓" else "—", modifier = Modifier.width(72.dp), color = if (v) colors.primary else colors.onSurfaceVariant) }
                }
            }
        }
    }
}

@Composable
fun SectionHeaderWithActionBackend(title: String, actionLabel: String, onAction: () -> Unit, modifier: Modifier) {
    Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
        TextButton(onClick = onAction) { Text(actionLabel) }
    }
}

@Composable
fun ReactionRowBackend(reactions: List<Reaction>, myReaction: String?, onToggle: (String) -> Unit, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(Space.Small)) {
        reactions.forEach { r ->
            val selected = myReaction == r.emoji
            Surface(shape = MaterialTheme.shapes.small, color = if (selected) colors.primaryContainer else colors.surfaceContainerHigh) {
                TextButton(onClick = { onToggle(r.emoji) }) { Text("${r.emoji} ${r.count}", color = if (selected) colors.onPrimaryContainer else colors.onSurface) }
            }
        }
    }
}
