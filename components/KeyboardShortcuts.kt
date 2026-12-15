package com.example.app.ui.input

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isAltPressed
import androidx.compose.ui.input.key.isCtrlPressed
import androidx.compose.ui.input.key.isMetaPressed
import androidx.compose.ui.input.key.isShiftPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type

/**
 * Shared component from the build-android-material3 skill (ServerReset/build-good-android-apps).
 * Vendor-copy into your app: change the package line and any marked APP-SPECIFIC constants.
 * Learned from BLOO (ServerReset/Bloo) + FNB Studio. See SKILL.md §§6–10.
 */
@Composable
fun Modifier.keyboardShortcuts(
    onSelectTab: (Int) -> Unit,
    onPair: () -> Unit,
    onToggleLogging: () -> Unit,
    onExportLatest: () -> Unit,
    onDisconnect: () -> Unit,
    onHelp: () -> Unit,
    onEscape: () -> Unit,
): Modifier {
    val tab by rememberUpdatedState(onSelectTab)
    val pair by rememberUpdatedState(onPair)
    val toggleLogging by rememberUpdatedState(onToggleLogging)
    val exportLatest by rememberUpdatedState(onExportLatest)
    val disconnect by rememberUpdatedState(onDisconnect)
    val help by rememberUpdatedState(onHelp)
    val escape by rememberUpdatedState(onEscape)
    var ctrlDown by androidx.compose.runtime.remember { mutableStateOf(false) }
    var altDown by androidx.compose.runtime.remember { mutableStateOf(false) }
    return onPreviewKeyEvent { event ->
        when (event.key) {
            Key.CtrlLeft, Key.CtrlRight -> {
                ctrlDown = event.type == KeyEventType.KeyDown
                false
            }
            Key.AltLeft, Key.AltRight -> {
                altDown = event.type == KeyEventType.KeyDown
                false
            }
            else -> {
                if (event.type != KeyEventType.KeyDown) {
                    false
                } else {
                    val ctrlOrMeta = event.isCtrlPressed || event.isMetaPressed || ctrlDown
                    val alt = event.isAltPressed || altDown
                    @Suppress("UNUSED_EXPRESSION") ctrlOrMeta
                    when {
                        ctrlOrMeta && event.key == Key.P -> { pair(); true }
                        ctrlOrMeta && event.key == Key.L -> { toggleLogging(); true }
                        ctrlOrMeta && event.key == Key.E -> { exportLatest(); true }
                        ctrlOrMeta && event.isShiftPressed && event.key == Key.D -> { disconnect(); true }
                        ctrlOrMeta && event.key == Key.Slash -> { help(); true }
                        !ctrlOrMeta && event.isShiftPressed && event.key == Key.Slash -> { help(); true }
                        !ctrlOrMeta && !alt && event.key == Key.Escape -> { escape(); true }
                        alt && (event.key == Key.One || event.key == Key.NumPad1) -> { tab(0); true }
                        alt && (event.key == Key.Two || event.key == Key.NumPad2) -> { tab(1); true }
                        alt && (event.key == Key.Three || event.key == Key.NumPad3) -> { tab(2); true }
                        alt && (event.key == Key.Four || event.key == Key.NumPad4) -> { tab(3); true }
                        !ctrlOrMeta && !alt && !event.isMetaPressed &&
                            (event.key == Key.One || event.key == Key.NumPad1) -> { tab(0); true }
                        !ctrlOrMeta && !alt && !event.isMetaPressed &&
                            (event.key == Key.Two || event.key == Key.NumPad2) -> { tab(1); true }
                        !ctrlOrMeta && !alt && !event.isMetaPressed &&
                            (event.key == Key.Three || event.key == Key.NumPad3) -> { tab(2); true }
                        !ctrlOrMeta && !alt && !event.isMetaPressed &&
                            (event.key == Key.Four || event.key == Key.NumPad4) -> { tab(3); true }
                        else -> false
                    }
                }
            }
        }
    }
}

