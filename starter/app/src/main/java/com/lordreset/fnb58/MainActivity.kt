package com.lordreset.fnb58

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.runtime.CompositionLocalProvider
import com.lordreset.fnb58.concepts.ConceptHub
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.lordreset.fnb58.ui.components.GlassGalleryScreen
import com.lordreset.fnb58.ui.components.LocalGlassEnabled
import com.lordreset.fnb58.ui.components.LocalReduceMotion
import androidx.compose.runtime.LaunchedEffect
import com.lordreset.fnb58.ui.components.systemReduceMotion
import dev.chrisbanes.haze.HazeFeatureFlags
import androidx.activity.enableEdgeToEdge
import com.lordreset.fnb58.data.AppSettings
import com.lordreset.fnb58.ui.screens.ComponentsGalleryScreen
import com.lordreset.fnb58.ui.theme.Fnb58Theme

/**
 * Starter host: boots into the concept hub (15 app concepts). The glass gallery (five small apps and every kit
 * component), with the full component library one tap away on its Parts tab.
 *
 * Scaffold a new app by copying this project, then replace the gallery with
 * your own screens inside a [GlassHost]. Keep the gallery behind a debug flag.
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Let glass sample the real pixels behind it, before any glass attaches.
        HazeFeatureFlags.isPlatformBackdropEnabled = true
        enableEdgeToEdge()
        setContent {
            // The look survives a restart; everything else here is a demo.
            val saved = remember { getSharedPreferences("look", MODE_PRIVATE) }
            var settings by remember { mutableStateOf(AppSettings(liquidGlass = saved.getBoolean("glass", true))) }
            LaunchedEffect(settings.liquidGlass) {
                saved.edit().putBoolean("glass", settings.liquidGlass).apply()
            }
            var classic by rememberSaveable { mutableStateOf(false) }
            var gallery by rememberSaveable { mutableStateOf(false) }
            Fnb58Theme(settings) {
                CompositionLocalProvider(
                    LocalReduceMotion provides (settings.reduceMotion || systemReduceMotion(this)),
                    LocalGlassEnabled provides settings.liquidGlass,
                ) {
                    if (classic) {
                        BackHandler { classic = false }
                        ComponentsGalleryScreen(onBack = { classic = false }, settings = settings, onSettingsChange = { settings = it })
                    } else if (gallery) {
                        BackHandler { gallery = false }
                        GlassGalleryScreen(
                            glass = settings.liquidGlass,
                            onGlassChange = { settings = settings.copy(liquidGlass = it) },
                            onOpenClassic = { classic = true },
                        )
                    } else {
                        ConceptHub(onOpenGallery = { gallery = true })
                    }
                }
            }
        }
    }
}
