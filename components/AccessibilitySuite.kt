package com.lordreset.fnb58.ui.components

import android.view.accessibility.AccessibilityManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext

/**
 * Whether a screen reader (TalkBack or another touch-exploration service)
 * is on, kept current while the app is open (BLOO AccessibilitySuite).
 * Reported to the user in Settings; by design it changes no setting by
 * itself — reduce-motion resolution stays animator-scale + Battery Saver.
 */
@Composable
fun rememberTouchExplorationEnabled() : Boolean = rememberTouchExplorationEnabledBackend()

// Backends: the bodies behind the one-line presets above.

@Composable
fun rememberTouchExplorationEnabledBackend() : Boolean {
    val context = LocalContext.current
    val manager = remember(context) { context.getSystemService(AccessibilityManager::class.java) }
    var on by remember(manager) { mutableStateOf(manager?.isTouchExplorationEnabled == true) }
    DisposableEffect(manager) {
        val listener = AccessibilityManager.TouchExplorationStateChangeListener { enabled -> on = enabled }
        manager?.addTouchExplorationStateChangeListener(listener)
        onDispose { manager?.removeTouchExplorationStateChangeListener(listener) }
    }
    return on
}
