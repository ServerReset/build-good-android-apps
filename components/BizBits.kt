package com.lordreset.fnb58.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlin.math.max
import kotlin.math.roundToInt

/** Invoice/tax calc in cents. Pure, tested. */
data class InvoiceTotals(val subtotalCents: Int, val taxCents: Int, val discountCents: Int, val totalCents: Int)

fun calcInvoice(subtotalCents: Int, taxRatePercent: Float, discountCents: Int = 0) : InvoiceTotals = calcInvoiceBackend(subtotalCents = subtotalCents, taxRatePercent = taxRatePercent, discountCents = discountCents)

/** Bandwidth usage label/state. Pure, tested. */
data class BandwidthState(val fraction: Float, val label: String, val overLimit: Boolean)

fun bandwidthState(usedMbps: Float, limitMbps: Float) : BandwidthState = bandwidthStateBackend(usedMbps = usedMbps, limitMbps = limitMbps)

/** Promo badge text. Pure, tested. */
fun promoBadge(priceCents: Int, compareAtCents: Int) : String? = promoBadgeBackend(priceCents = priceCents, compareAtCents = compareAtCents)

/** Wizard state helper. Pure, tested. */
fun wizardCanProceed(step: Int, total: Int, stepValid: Boolean): Boolean = stepValid && step in 0 until total
fun wizardNext(step: Int, total: Int): Int = (step + 1).coerceAtMost((total - 1).coerceAtLeast(0))
fun wizardPrev(step: Int): Int = (step - 1).coerceAtLeast(0)

/** Comment thread flatten count. Pure, tested. */
data class CommentNode(val id: String, val author: String, val body: String, val replies: List<CommentNode> = emptyList())
fun countThread(node: CommentNode): Int = 1 + node.replies.sumOf { countThread(it) }

/** Invoice card. */
@Composable
fun InvoiceCard(subtotalCents: Int, taxRatePercent: Float, discountCents: Int = 0, modifier: Modifier = Modifier) = InvoiceCardBackend(subtotalCents = subtotalCents, taxRatePercent = taxRatePercent, discountCents = discountCents, modifier = modifier)

/** Bandwidth meter. */
@Composable
fun BandwidthMeter(usedMbps: Float, limitMbps: Float, modifier: Modifier = Modifier) = BandwidthMeterBackend(usedMbps = usedMbps, limitMbps = limitMbps, modifier = modifier)

/** Price badge. */
@Composable
fun PriceBadge(priceCents: Int, compareAtCents: Int, modifier: Modifier = Modifier) = PriceBadgeBackend(priceCents = priceCents, compareAtCents = compareAtCents, modifier = modifier)

/** Simple wizard. */
@Composable
fun MiniWizard(modifier: Modifier = Modifier) = MiniWizardBackend(modifier = modifier)

/** Collapsible comment thread. */
@Composable
fun CommentThread(node: CommentNode, modifier: Modifier = Modifier) = CommentThreadBackend(node = node, modifier = modifier)

// Backends: the bodies behind the one-line presets above.

@Composable
fun InvoiceCardBackend(subtotalCents: Int, taxRatePercent: Float, discountCents: Int, modifier: Modifier) {
    val t = calcInvoice(subtotalCents, taxRatePercent, discountCents)
    val colors = MaterialTheme.colorScheme
    Surface(shape = MaterialTheme.shapes.large, color = colors.surfaceContainerLow, modifier = modifier.fillMaxWidth()) {
        Column(Modifier.padding(Space.Roomy)) {
            Text("Invoice", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(Space.Small))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) { Text("Subtotal", color = colors.onSurfaceVariant); Text(formatCents(t.subtotalCents)) }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) { Text("Discount", color = colors.onSurfaceVariant); Text("-${formatCents(t.discountCents)}") }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) { Text("Tax (${taxRatePercent}%)", color = colors.onSurfaceVariant); Text(formatCents(t.taxCents)) }
            HorizontalDivider(Modifier.padding(vertical = Space.Small))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) { Text("Total", fontWeight = FontWeight.Bold); Text(formatCents(t.totalCents), fontWeight = FontWeight.Bold, color = colors.primary) }
        }
    }
}

@Composable
fun BandwidthMeterBackend(usedMbps: Float, limitMbps: Float, modifier: Modifier) {
    val state = bandwidthState(usedMbps, limitMbps)
    val colors = MaterialTheme.colorScheme
    val color = if (state.overLimit) colors.error else colors.primary
    Column(modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Bandwidth", style = MaterialTheme.typography.labelLarge)
            Text(if (state.overLimit) "Over limit" else "OK", style = MaterialTheme.typography.labelSmall, color = color)
        }
        Spacer(Modifier.height(Space.Cozy))
        LinearProgressIndicator(progress = { state.fraction }, modifier = Modifier.fillMaxWidth().height(Space.Compact), color = color, trackColor = colors.surfaceContainerHighest)
        Spacer(Modifier.height(Space.Snug))
        Text(state.label, style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
    }
}

@Composable
fun PriceBadgeBackend(priceCents: Int, compareAtCents: Int, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    val badge = promoBadge(priceCents, compareAtCents)
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        Text(formatCents(priceCents), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        if (compareAtCents > priceCents) {
            Spacer(Modifier.width(Space.Small))
            Text(formatCents(compareAtCents), style = MaterialTheme.typography.bodyMedium, color = colors.onSurfaceVariant)
        }
        if (badge != null) {
            Spacer(Modifier.width(Space.Small))
            Surface(shape = MaterialTheme.shapes.small, color = colors.errorContainer) {
                Text(badge, modifier = Modifier.padding(horizontal = Space.Small, vertical = Space.Snug), style = MaterialTheme.typography.labelSmall, color = colors.onErrorContainer)
            }
        }
    }
}

@Composable
fun MiniWizardBackend(modifier: Modifier) {
    val steps = listOf("Account", "Plan", "Confirm")
    var step by remember { mutableStateOf(0) }
    val valid = true
    val colors = MaterialTheme.colorScheme
    Surface(shape = MaterialTheme.shapes.large, color = colors.surfaceContainerLow, modifier = modifier.fillMaxWidth()) {
        Column(Modifier.padding(Space.Roomy)) {
            Text("Step ${step + 1} of ${steps.size}: ${steps[step]}", style = MaterialTheme.typography.titleSmall)
            Spacer(Modifier.height(Space.Small))
            LinearProgressIndicator(progress = { (step + 1) / steps.size.toFloat() }, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(Space.Small))
            Text("Content for ${steps[step]} goes here.", style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
            Spacer(Modifier.height(Space.Small))
            Row(horizontalArrangement = Arrangement.spacedBy(Space.Small)) {
                TextButton(onClick = { step = wizardPrev(step) }, enabled = step > 0) { Text("Back") }
                TextButton(onClick = { if (wizardCanProceed(step, steps.size, valid)) step = wizardNext(step, steps.size) }, enabled = step < steps.lastIndex) { Text("Next") }
            }
        }
    }
}

@Composable
fun CommentThreadBackend(node: CommentNode, modifier: Modifier) {
    var expanded by remember { mutableStateOf(true) }
    val colors = MaterialTheme.colorScheme
    Column(modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(node.author, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
            Spacer(Modifier.width(Space.Small))
            Text("${countThread(node)} in thread", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
            Spacer(Modifier.weight(1f))
            TextButton(onClick = { expanded = !expanded }) { Text(if (expanded) "Collapse" else "Expand") }
        }
        if (expanded) {
            Text(node.body, style = MaterialTheme.typography.bodyMedium)
            node.replies.forEach { reply ->
                Surface(shape = MaterialTheme.shapes.small, color = colors.surfaceContainerHigh, modifier = Modifier.padding(start = Space.Roomy, top = Space.Small).fillMaxWidth()) {
                    Column(Modifier.padding(Space.Compact)) {
                        Text(reply.author, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Medium)
                        Text(reply.body, style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
                    }
                }
            }
        }
    }
}

// Backends: the bodies behind the one-line presets above.

fun calcInvoiceBackend(subtotalCents: Int, taxRatePercent: Float, discountCents: Int) : InvoiceTotals {
    val sub = max(0, subtotalCents)
    val discount = discountCents.coerceIn(0, sub)
    val taxedBase = sub - discount
    val tax = ((taxedBase * taxRatePercent.coerceAtLeast(0f)) / 100f).roundToInt()
    val total = max(0, taxedBase + tax)
    return InvoiceTotals(sub, tax, discount, total)
}

fun bandwidthStateBackend(usedMbps: Float, limitMbps: Float) : BandwidthState {
    val limit = if (limitMbps > 0f) limitMbps else 0f
    val used = if (usedMbps.isFinite() && usedMbps > 0f) usedMbps else 0f
    val frac = if (limit <= 0f) 0f else (used / limit).coerceIn(0f, 2f)
    val label = if (limit <= 0f) "No limit" else "%.1f / %.1f Mbps".format(used, limit)
    return BandwidthState(frac.coerceIn(0f, 1f), label, used > limit && limit > 0f)
}

fun promoBadgeBackend(priceCents: Int, compareAtCents: Int) : String? {
    if (priceCents < 0 || compareAtCents <= 0 || priceCents >= compareAtCents) return null
    val pct = ((compareAtCents - priceCents) * 100f / compareAtCents).roundToInt()
    return if (pct <= 0) null else "-$pct%"
}
