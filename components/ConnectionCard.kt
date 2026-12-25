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

/** A connected-device card showing transport, signal and battery. */
@Composable
fun ConnectionCard(
    name: String,
    transport: String,
    rssi: Int,
    battery: Float,
    charging: Boolean,
    onDisconnect: () -> Unit,
    modifier: Modifier = Modifier,
) = ConnectionCardBackend(name = name, transport = transport, rssi = rssi, battery = battery, charging = charging, onDisconnect = onDisconnect, modifier = modifier)

// Backends: the bodies behind the one-line presets above.

@Composable
fun ConnectionCardBackend(name: String, transport: String, rssi: Int, battery: Float, charging: Boolean, onDisconnect: () -> Unit, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    Surface(shape = MaterialTheme.shapes.large, color = colors.surfaceContainerLow, modifier = modifier.fillMaxWidth()) {
        Column(Modifier.padding(Space.Roomy)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(transport, style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
                }
                TextButton(onClick = onDisconnect) { Text("Disconnect") }
            }
            Spacer(Modifier.height(Space.Compact))
            Row(verticalAlignment = Alignment.CenterVertically) {
                SignalBars(rssi = rssi)
                Spacer(Modifier.width(Space.Medium))
                BatteryChip(level = battery, charging = charging)
                Spacer(Modifier.width(Space.Medium))
                Text("$rssi dBm", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
            }
        }
    }
}
