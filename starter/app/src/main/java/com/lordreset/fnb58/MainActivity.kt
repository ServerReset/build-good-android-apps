package com.lordreset.fnb58

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.lordreset.fnb58.data.AppSettings
import com.lordreset.fnb58.ui.screens.ComponentsGalleryScreen
import com.lordreset.fnb58.ui.theme.Fnb58Theme

/**
 * Starter host: boots straight into the component gallery.
 *
 * Scaffold a new app by copying this project, then replace this activity with
 * your own screens. Keep the gallery reachable behind a debug flag (here it is
 * the whole screen, so the starter shows everything on first run).
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Fnb58Theme(AppSettings()) {
                ComponentsGalleryScreen(onBack = { finish() }, onToast = {})
            }
        }
    }
}
