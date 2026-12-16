package com.lordreset.fnb58.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.CircularWavyProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.lordreset.fnb58.R
import com.lordreset.fnb58.ui.components.AnimatedSlider
import com.lordreset.fnb58.ui.components.ExtendedFab
import com.lordreset.fnb58.ui.components.InfoTag
import com.lordreset.fnb58.ui.components.LocalGlassHazeState
import com.lordreset.fnb58.ui.components.MorphButton
import com.lordreset.fnb58.ui.components.MorphIconButton
import com.lordreset.fnb58.ui.components.PrimaryAction
import com.lordreset.fnb58.ui.components.PrimaryFab
import com.lordreset.fnb58.ui.components.SettingSwitchRow
import com.lordreset.fnb58.ui.components.SliderEnds
import com.lordreset.fnb58.ui.components.StudioTextField
import com.lordreset.fnb58.ui.theme.TileShape

/**
 * Component gallery (owner directive 2026-12-15): every standard component
 * the app ships, live and tappable in one scroll. Hidden entry: tap the
 * Settings version line 7 times. Everything here is the real component —
 * no mocks — so overnight polish happens against shipping code.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ComponentsGalleryScreen(onBack: () -> Unit, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    val hazeState = LocalGlassHazeState.current
    var glassOn by remember { mutableStateOf(true) }
    var fabState by remember { mutableIntStateOf(0) }
    var chipIndex by remember { mutableIntStateOf(0) }
    var switchA by remember { mutableStateOf(true) }
    var switchB by remember { mutableStateOf(false) }
    var volts by remember { mutableFloatStateOf(20f) }
    var text by remember { mutableStateOf("") }

    Column(
        modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            MorphButton(
                onClick = onBack,
                containerColor = colors.secondaryContainer,
                contentColor = colors.onSecondaryContainer,
            ) { Text("Back") }
            Spacer(Modifier.width(12.dp))
            Column {
                Text("Components", style = MaterialTheme.typography.headlineSmall)
                Text("Live gallery — tap everything", style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
            }
        }

        GallerySection("Buttons") {
            MorphButton(onClick = {}) { Text("Filled") }
            MorphButton(
                onClick = {}, containerColor = colors.secondaryContainer,
                contentColor = colors.onSecondaryContainer,
            ) { Text("Tonal") }
            MorphButton(
                onClick = {}, containerColor = androidx.compose.ui.graphics.Color.Transparent,
                activeContainerColor = androidx.compose.ui.graphics.Color.Transparent,
                border = BorderStroke(1.dp, colors.outline),
                contentColor = colors.primary,
            ) { Text("Outlined") }
            MorphButton(
                onClick = {}, containerColor = androidx.compose.ui.graphics.Color.Transparent,
                activeContainerColor = androidx.compose.ui.graphics.Color.Transparent,
                contentColor = colors.primary,
            ) { Text("Text") }
            MorphButton(onClick = {}, enabled = false) { Text("Disabled") }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MorphIconButton(onClick = {}, description = "Filled icon") {
                    Icon(painterResource(R.drawable.ic_flash_on), null)
                }
                MorphIconButton(onClick = {}, description = "Danger icon", filled = true, danger = true) {
                    Icon(painterResource(R.drawable.ic_stop), null)
                }
                BadgedBox(badge = { Badge { Text("3") } }) {
                    MorphIconButton(onClick = {}, description = "Badged") {
                        Icon(painterResource(R.drawable.ic_thermostat), null)
                    }
                }
            }
        }

        GallerySection("FABs — tap the FAB to cycle pair/record/stop") {
            SettingSwitchRow(
                icon = R.drawable.ic_flash_on, title = "Liquid glass",
                subtitle = "Applies to both FABs below", checked = glassOn,
                onCheckedChange = { glassOn = it },
            )
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                PrimaryFab(
                    primary = PrimaryAction(
                        icon = listOf(R.drawable.ic_bluetooth_searching, R.drawable.ic_fiber_manual_record, R.drawable.ic_stop)[fabState],
                        label = listOf("Pair", "Record", "Stop")[fabState],
                        onClick = { fabState = (fabState + 1) % 3 },
                    ),
                    glassFab = glassOn,
                    hazeState = if (glassOn) hazeState else null,
                )
                ExtendedFab(
                    primary = PrimaryAction(
                        icon = R.drawable.ic_fiber_manual_record, label = "Start logging",
                        onClick = { fabState = (fabState + 1) % 3 },
                    ),
                    glass = glassOn,
                    hazeState = if (glassOn) hazeState else null,
                )
            }
        }

        GallerySection("Chips & tags") {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("QC2", "QC3", "FCP").forEachIndexed { i, label ->
                    FilterChip(
                        selected = chipIndex == i,
                        onClick = { chipIndex = i },
                        label = { Text(label) },
                    )
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AssistChip(onClick = {}, label = { Text("Assist") })
                InfoTag("Live", R.drawable.ic_flash_on)
                InfoTag("USB", R.drawable.ic_usb)
            }
        }

        GallerySection("Switches & slider") {
            SettingSwitchRow(
                icon = R.drawable.ic_thermostat, title = "Temperature tint",
                subtitle = "Value colors follow the gradient", checked = switchA,
                onCheckedChange = { switchA = it },
            )
            SettingSwitchRow(
                icon = R.drawable.ic_flash_on, title = "Haptics",
                subtitle = null, checked = switchB,
                onCheckedChange = { switchB = it },
            )
            Text("VOLTAGE  ${volts.toInt()} V", style = MaterialTheme.typography.labelMedium, color = colors.onSurfaceVariant)
            AnimatedSlider(
                value = volts, onValueChange = { volts = it },
                valueRange = 0f..50f, steps = 49,
                modifier = Modifier.fillMaxWidth(),
            )
            SliderEnds("0 V", "50 V")
        }

        GallerySection("Text field") {
            StudioTextField(
                value = text, onValueChange = { text = it },
                label = "Device name", placeholder = "FNB58-XXXXXX",
                modifier = Modifier.fillMaxWidth(),
            )
        }

        GallerySection("Progress") {
            LinearWavyProgressIndicator(Modifier.fillMaxWidth())
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                CircularWavyProgressIndicator()
                Text("Streaming…", style = MaterialTheme.typography.bodyMedium, color = colors.onSurfaceVariant)
            }
        }
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun GallerySection(title: String, content: @Composable () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Text(title, style = MaterialTheme.typography.titleMedium, color = colors.onSurfaceVariant)
    androidx.compose.material3.Surface(shape = TileShape, color = colors.surfaceContainerLow, modifier = Modifier.fillMaxWidth()) {
        Column(
            Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) { content() }
    }
}
