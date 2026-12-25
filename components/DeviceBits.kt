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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/** Battery health percent and label. Pure, tested. */
data class BatteryHealth(val percent: Int, val label: String)
fun batteryHealth(designMah: Int, currentMah: Int) : BatteryHealth = batteryHealthBackend(designMah = designMah, currentMah = currentMah)

/** Wi-Fi signal bars 0..4 from dBm. Pure, tested. */
fun wifiBars(dbm: Int) : Int = wifiBarsBackend(dbm = dbm)

/** Formats serial/QR payload into grouped blocks. Pure, tested. */
fun formatSerial(raw: String, group: Int = 4) : String = formatSerialBackend(raw = raw, group = group)

/** CSV preview parse (simple, no quotes). Pure, tested. */
fun parseCsvPreview(text: String, maxRows: Int = 5): List<List<String>> =
    text.lines().filter { it.isNotBlank() }.take(max(0, maxRows)).map { it.split(",").map { c -> c.trim() } }

/** Subscription tier comparison row. */
data class Tier(val name: String, val price: String, val features: List<String>, val highlighted: Boolean = false)

/** Battery health card. */
@Composable
fun BatteryHealthCard(designMah: Int, currentMah: Int, modifier: Modifier = Modifier) = BatteryHealthCardBackend(designMah = designMah, currentMah = currentMah, modifier = modifier)

/** Wi-Fi signal card. */
@Composable
fun WifiSignalCard(ssid: String, dbm: Int, modifier: Modifier = Modifier) = WifiSignalCardBackend(ssid = ssid, dbm = dbm, modifier = modifier)

/** Serial/QR display. */
@Composable
fun SerialCard(label: String, raw: String, modifier: Modifier = Modifier) = SerialCardBackend(label = label, raw = raw, modifier = modifier)

/** CSV preview table. */
@Composable
fun CsvPreview(csv: String, modifier: Modifier = Modifier) = CsvPreviewBackend(csv = csv, modifier = modifier)

/** Subscription tier comparison. */
@Composable
fun TierComparison(tiers: List<Tier>, modifier: Modifier = Modifier) = TierComparisonBackend(tiers = tiers, modifier = modifier)

// Backends: the bodies behind the one-line presets above.

@Composable
fun BatteryHealthCardBackend(designMah: Int, currentMah: Int, modifier: Modifier) {
    val h = batteryHealth(designMah, currentMah)
    val colors = MaterialTheme.colorScheme
    Surface(shape = MaterialTheme.shapes.large, color = colors.surfaceContainerLow, modifier = modifier.fillMaxWidth()) {
        Column(Modifier.padding(Space.Roomy)) {
            Text("Battery health", style = MaterialTheme.typography.labelLarge, color = colors.onSurfaceVariant)
            Text("${h.percent}%", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            Text(h.label, style = MaterialTheme.typography.bodyMedium, color = if (h.percent >= 80) colors.primary else colors.error)
            Text("$currentMah / $designMah mAh", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
        }
    }
}

@Composable
fun WifiSignalCardBackend(ssid: String, dbm: Int, modifier: Modifier) {
    val bars = wifiBars(dbm)
    val colors = MaterialTheme.colorScheme
    Row(modifier.fillMaxWidth().padding(vertical = Space.Snug), verticalAlignment = Alignment.CenterVertically) {
        Row(horizontalArrangement = Arrangement.spacedBy(3.dp), verticalAlignment = Alignment.Bottom, modifier = Modifier.width(Space.Gap)) {
            (1..4).forEach { i ->
                val on = i <= bars
                Box(Modifier.width(Space.Cozy).height((6 + i * 5).dp).clip(MaterialTheme.shapes.extraSmall).background(if (on) colors.primary else colors.surfaceContainerHighest))
            }
        }
        Spacer(Modifier.width(Space.Compact))
        Column(Modifier.weight(1f)) {
            Text(ssid, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
            Text("$dbm dBm · $bars/4 bars", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
        }
    }
}

@Composable
fun SerialCardBackend(label: String, raw: String, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    Surface(shape = MaterialTheme.shapes.medium, color = colors.surfaceContainerHigh, modifier = modifier.fillMaxWidth()) {
        Column(Modifier.padding(Space.Trim)) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
            Spacer(Modifier.height(Space.Snug))
            Text(formatSerial(raw), style = MaterialTheme.typography.titleMedium.copy(fontFamily = FontFamily.Monospace), fontWeight = FontWeight.Bold)
            Text(raw, style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
        }
    }
}

@Composable
fun CsvPreviewBackend(csv: String, modifier: Modifier) {
    val rows = parseCsvPreview(csv, maxRows = 4)
    val colors = MaterialTheme.colorScheme
    Surface(shape = MaterialTheme.shapes.medium, color = colors.surfaceContainerLow, modifier = modifier.fillMaxWidth()) {
        Column(Modifier.padding(Space.Medium)) {
            rows.forEachIndexed { i, row ->
                Row(Modifier.fillMaxWidth()) {
                    row.forEach { cell ->
                        Text(cell, modifier = Modifier.weight(1f), style = if (i == 0) MaterialTheme.typography.labelLarge else MaterialTheme.typography.bodySmall, maxLines = 1)
                    }
                }
                if (i == 0 && rows.size > 1) Spacer(Modifier.height(Space.Snug))
            }
        }
    }
}

@Composable
fun TierComparisonBackend(tiers: List<Tier>, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(Space.Small)) {
        tiers.forEach { tier ->
            Surface(
                shape = MaterialTheme.shapes.large,
                color = if (tier.highlighted) colors.primaryContainer else colors.surfaceContainerLow,
                modifier = Modifier.weight(1f),
            ) {
                Column(Modifier.padding(Space.Medium)) {
                    Text(tier.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Text(tier.price, style = MaterialTheme.typography.labelLarge, color = if (tier.highlighted) colors.onPrimaryContainer else colors.primary)
                    Spacer(Modifier.height(Space.Small))
                    tier.features.forEach { f -> Text("• $f", style = MaterialTheme.typography.labelSmall) }
                }
            }
        }
    }
}

// Backends: the bodies behind the one-line presets above.

fun batteryHealthBackend(designMah: Int, currentMah: Int) : BatteryHealth {
    if (designMah <= 0) return BatteryHealth(0, "Unknown")
    val pct = ((currentMah.toFloat() / designMah.toFloat()) * 100f).roundToInt().coerceIn(0, 200)
    val label = when {
        pct >= 90 -> "Good"
        pct >= 80 -> "Fair"
        pct >= 60 -> "Degraded"
        else -> "Replace"
    }
    return BatteryHealth(pct, label)
}

fun formatSerialBackend(raw: String, group: Int) : String {
    val clean = raw.filter { it.isLetterOrDigit() }.uppercase()
    if (clean.isEmpty()) return ""
    val g = max(1, group)
    return clean.chunked(g).joinToString("-")
}

// Backends: the bodies behind the one-line presets above.

fun wifiBarsBackend(dbm: Int) : Int = when {
    dbm >= -55 -> 4
    dbm >= -67 -> 3
    dbm >= -75 -> 2
    dbm >= -85 -> 1
    else -> 0
}
