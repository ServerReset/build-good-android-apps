package com.lordreset.fnb58.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.lordreset.fnb58.core.R

/** One line of an [OrderSummary]. */
data class OrderLine(val label: String, val amountCents: Long, val quantity: Int = 1)

/** Sum of quantity × amount over the lines, in cents. Pure, tested. */
fun orderTotal(lines: List<OrderLine>): Long = lines.sumOf { it.amountCents * it.quantity }

/** Formats cents as "$12.34". Pure, tested. */
fun formatCents(cents: Long): String = "$%d.%02d".format(cents / 100, kotlin.math.abs(cents % 100))

/**
 * A pricing tier: plan name, the price with its period, a short feature list
 * with check marks, and a call to action. [highlighted] promotes it with a
 * filled surface and a filled CTA.
 */
@Composable
fun PlanCard(title: String, price: String, period: String, features: List<String>, onChoose: () -> Unit, modifier: Modifier = Modifier, highlighted: Boolean = false, cta: String = "") = PlanCardBackend(title = title, price = price, period = period, features = features, onChoose = onChoose, modifier = modifier, highlighted = highlighted, cta = cta)

/** Line items with a divider and the total - the checkout block. */
@Composable
fun OrderSummary(lines: List<OrderLine>, modifier: Modifier = Modifier, taxCents: Long = 0) = OrderSummaryBackend(lines = lines, modifier = modifier, taxCents = taxCents)

// Backends: the bodies behind the one-line presets above.

@Composable
fun PlanCardBackend(title: String, price: String, period: String, features: List<String>, onChoose: () -> Unit, modifier: Modifier, highlighted: Boolean, cta: String) {
    val colors = MaterialTheme.colorScheme
    Surface(
        shape = MaterialTheme.shapes.largeIncreased,
        color = if (highlighted) colors.primaryContainer else colors.surfaceContainerLow,
        contentColor = if (highlighted) colors.onPrimaryContainer else colors.onSurface,
        modifier = modifier,
    ) {
        Column(Modifier.padding(18.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(Space.Cozy))
            Row(verticalAlignment = Alignment.Bottom) {
                Text(price, style = MaterialTheme.typography.headlineMedium)
                Spacer(Modifier.width(Space.Snug))
                Text(period, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(bottom = Space.Snug))
            }
            Spacer(Modifier.height(Space.Medium))
            features.forEach { feature ->
                Row(Modifier.padding(vertical = 3.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        painterResource(R.drawable.ic_check),
                        null,
                        Modifier.size(Space.Roomy),
                        tint = if (highlighted) colors.onPrimaryContainer else colors.primary,
                    )
                    Spacer(Modifier.width(Space.Small))
                    Text(feature, style = MaterialTheme.typography.bodySmall)
                }
            }
            Spacer(Modifier.height(Space.Trim))
            MorphButton(
                onClick = onChoose,
                modifier = Modifier.fillMaxWidth(),
                containerColor = if (highlighted) colors.primary else colors.secondaryContainer,
                contentColor = if (highlighted) colors.onPrimary else colors.onSecondaryContainer,
            ) { Text(cta.ifBlank { if (highlighted) "Choose Pro" else "Choose Basic" }) }
        }
    }
}

@Composable
fun OrderSummaryBackend(lines: List<OrderLine>, modifier: Modifier, taxCents: Long) {
    val colors = MaterialTheme.colorScheme
    Surface(shape = MaterialTheme.shapes.largeIncreased, color = colors.surfaceContainerLow, modifier = modifier.fillMaxWidth()) {
        Column(Modifier.padding(Space.Roomy)) {
            lines.forEach { line ->
                Row(Modifier.fillMaxWidth().padding(vertical = Space.Snug)) {
                    Text(
                        if (line.quantity > 1) "${line.label} × ${line.quantity}" else line.label,
                        Modifier.weight(1f),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    Text(formatCents(line.amountCents * line.quantity), style = MaterialTheme.typography.bodyMedium)
                }
            }
            if (taxCents > 0) {
                Row(Modifier.fillMaxWidth().padding(vertical = Space.Snug)) {
                    Text("Tax", Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium, color = colors.onSurfaceVariant)
                    Text(formatCents(taxCents), style = MaterialTheme.typography.bodyMedium, color = colors.onSurfaceVariant)
                }
            }
            HorizontalDivider(Modifier.padding(vertical = Space.Small))
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text("Total", Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
                Text(
                    formatCents(orderTotal(lines) + taxCents),
                    style = MaterialTheme.typography.titleMedium.copy(fontFeatureSettings = "tnum"),
                )
            }
        }
    }
}
