package com.lordreset.fnb58.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isAltPressed
import androidx.compose.ui.input.key.isCtrlPressed
import androidx.compose.ui.input.key.isMetaPressed
import androidx.compose.ui.input.key.isShiftPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.lordreset.fnb58.core.R

/**
 * Global, mouse/keyboard-friendly shortcuts. Attach to the root so Tab focus
 * navigation still works; only the combinations below are consumed.
 *
 *  Alt+1 / 1  Meter      Alt+2 / 2  Lab        Alt+3 / 3  Logs      Alt+4 / 4  Settings
 *  Ctrl/Cmd+P Pair / switch meter
 *  Ctrl/Cmd+L Start or stop logging
 *  Ctrl/Cmd+E Export newest log (when one exists)
 *  Ctrl/Cmd+Shift+D Disconnect
 *  Ctrl/Cmd+/ or ? (Shift+/)  This help dialog
 *  Esc        Close sheet/dialog, otherwise back to Meter
 */
@Composable
fun Modifier.studioKeyboardShortcuts(onSelectTab: (Int) -> Unit, onPair: () -> Unit, onToggleLogging: () -> Unit, onExportLatest: () -> Unit, onDisconnect: () -> Unit, onHelp: () -> Unit, onEscape: () -> Unit,) : Modifier = studioKeyboardShortcutsBackend(onSelectTab = onSelectTab, onPair = onPair, onToggleLogging = onToggleLogging, onExportLatest = onExportLatest, onDisconnect = onDisconnect, onHelp = onHelp, onEscape = onEscape)

private data class ShortcutRow(val keys: String, val action: String)

private val shortcutRows = listOf(
    ShortcutRow("1  ·  2  ·  3  ·  4   (or Alt+1…4)", "Meter · Lab · Logs · Settings"),
    ShortcutRow("Ctrl/⌘ + P", "Pair or switch meter"),
    ShortcutRow("Ctrl/⌘ + L", "Start or stop logging"),
    ShortcutRow("Ctrl/⌘ + E", "Export newest log as CSV"),
    ShortcutRow("Ctrl/⌘ + Shift + D", "Disconnect meter"),
    ShortcutRow("Ctrl/⌘ + /  or  ?", "This shortcuts dialog"),
    ShortcutRow("Esc", "Close sheet / dialog, else go to Meter"),
    ShortcutRow("Tab / Shift+Tab", "Move focus (mouse & keyboard)"),
    ShortcutRow("Enter / Space", "Activate focused control"),
    ShortcutRow("Mouse wheel / drag", "Scroll pages, lists and chart ranges"),
)

@Composable
fun ShortcutsDialog(onDismiss: () -> Unit) = ShortcutsDialogBackend(onDismiss = onDismiss)

// Backends: the bodies behind the one-line presets above.

@Composable
fun ShortcutsDialogBackend(onDismiss: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    GlassAlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Box(
                Modifier.size(Space.Ledge).clip(CircleShape).background(colors.primaryContainer),
                contentAlignment = Alignment.Center,
            ) {
                Icon(painterResource(R.drawable.ic_keyboard), contentDescription = null, Modifier.size(Space.Deep), tint = colors.onPrimaryContainer)
            }
        },
        title = "Keyboard & mouse",
        text = {
            Column {
                Text(
                    "Works with a Bluetooth/USB keyboard or mouse attached to your phone or tablet — handy on foldables and DeX-style desktops.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.onSurfaceVariant,
                )
                Spacer(Modifier.height(Space.Trim))
                shortcutRows.forEach { row ->
                    Row(
                        Modifier.fillMaxWidth().padding(vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Surface(
                            shape = MaterialTheme.shapes.extraSmall,
                            color = colors.surfaceContainerHighest,
                            contentColor = colors.onSurfaceVariant,
                        ) {
                            Text(
                                row.keys,
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                modifier = Modifier.padding(horizontal = Space.Small, vertical = Space.Snug),
                            )
                        }
                        Spacer(Modifier.width(Space.Medium))
                        Text(row.action, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                    }
                }
            }
        },
        buttons = {
            MorphButton(onClick = onDismiss, modifier = Modifier.fillMaxWidth()) { Text("Done") }
        },
    )
}

// Backends: the bodies behind the one-line presets above.

@Composable
fun Modifier.studioKeyboardShortcutsBackend(onSelectTab: (Int) -> Unit, onPair: () -> Unit, onToggleLogging: () -> Unit, onExportLatest: () -> Unit, onDisconnect: () -> Unit, onHelp: () -> Unit, onEscape: () -> Unit) : Modifier {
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
