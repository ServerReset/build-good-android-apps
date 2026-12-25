package com.lordreset.fnb58

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.foundation.background
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.unit.dp
import com.lordreset.fnb58.data.AppSettings
import com.lordreset.fnb58.data.ThemeMode
import com.lordreset.fnb58.ui.components.PaletteSource
import com.lordreset.fnb58.ui.components.Status
import com.lordreset.fnb58.ui.theme.Fnb58Theme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import androidx.compose.ui.test.*

/** One sample screen per palette, light and dark, so the palettes can be looked at side by side. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "w411dp-h800dp-xhdpi")
class PaletteShotsTest {
    @get:Rule val rule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun palettes() {
        var source by mutableStateOf(PaletteSource.PHONE)
        var dark by mutableStateOf(false)
        rule.setContent {
            run {
                Fnb58Theme(AppSettings(themeMode = if (dark) ThemeMode.DARK else ThemeMode.LIGHT, palette = source, customHue = 150f)) {
                    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(source.label, style = MaterialTheme.typography.headlineMedium)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(onClick = {}) { Text("Primary") }
                            FilledTonalButton(onClick = {}) { Text("Tonal") }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf(
                                MaterialTheme.colorScheme.primaryContainer, MaterialTheme.colorScheme.secondaryContainer,
                                MaterialTheme.colorScheme.tertiaryContainer, Status.good(dark), Status.warning(dark), MaterialTheme.colorScheme.error,
                            ).forEach { Box(Modifier.size(42.dp).background(it, androidx.compose.foundation.shape.CircleShape)) }
                        }
                        Card(Modifier.fillMaxWidth()) { Text("Surface card with body text", Modifier.padding(16.dp)) }
                    }
                }
            }
        }
        for (s in PaletteSource.entries) for (d in listOf(false, true)) {
            rule.runOnIdle { source = s; dark = d }
            rule.waitForIdle()
            rule.onRoot().shoot("palette-${s.name.lowercase()}-${if (d) "dark" else "light"}")
        }
    }
}
