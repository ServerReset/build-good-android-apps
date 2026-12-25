package com.lordreset.fnb58.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.lordreset.fnb58.core.R

/** One entry of a [CommandPalette]. */
data class PaletteCommand(
    val id: String,
    val title: String,
    val hint: String = "",
    val keywords: List<String> = emptyList(),
)

/**
 * Case-insensitive match on the title, the hint or any keyword; an empty query
 * returns everything, order kept. Pure, so it is unit-tested.
 */
fun filterCommands(query: String, commands: List<PaletteCommand>) : List<PaletteCommand> = filterCommandsBackend(query = query, commands = commands)

/** A key cap, for shortcuts: the little rounded box around "Ctrl K". */
@Composable
fun KeyCap(text: String, modifier: Modifier = Modifier) = KeyCapBackend(text = text, modifier = modifier)

/** A row of [KeyCap]s with thin separators: "Ctrl" + "K". */
@Composable
fun KeyCapRow(keys: List<String>, modifier: Modifier = Modifier) = KeyCapRowBackend(keys = keys, modifier = modifier)

/**
 * The command palette (a "seamless popup"): a scrim over the app with a search
 * field and the filtered commands. Not a Dialog window on purpose - it lives in
 * the app's own composition so it animates with it, and it dims by scrim rather
 * than by a window.
 */
@Composable
fun CommandPalette(visible: Boolean, commands: List<PaletteCommand>, onDismiss: () -> Unit, onCommand: (PaletteCommand) -> Unit, modifier: Modifier = Modifier) = CommandPaletteBackend(visible = visible, commands = commands, onDismiss = onDismiss, onCommand = onCommand, modifier = modifier)

// Backends: the bodies behind the one-line presets above.

@Composable
fun KeyCapBackend(text: String, modifier: Modifier) {
    Surface(shape = MaterialTheme.shapes.small, color = MaterialTheme.colorScheme.surfaceContainerHighest, modifier = modifier) {
        Text(
            text,
            Modifier.padding(horizontal = Space.Cozy, vertical = Space.Tiny),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
fun KeyCapRowBackend(keys: List<String>, modifier: Modifier) {
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        keys.forEachIndexed { index, key ->
            KeyCap(key)
            if (index < keys.lastIndex) {
                Spacer(Modifier.width(Space.Snug))
            }
        }
    }
}

@Composable
fun CommandPaletteBackend(visible: Boolean, commands: List<PaletteCommand>, onDismiss: () -> Unit, onCommand: (PaletteCommand) -> Unit, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    AnimatedVisibility(visible = visible, enter = fadeIn(), exit = fadeOut(), modifier = modifier.fillMaxSize()) {
        Box(
            Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.45f))
                .clickable(onClick = onDismiss),
        ) {
            var query by remember { mutableStateOf("") }
            val results = remember(query, commands) { filterCommands(query, commands) }
            Surface(
                shape = MaterialTheme.shapes.largeIncreased,
                color = colors.surfaceContainerHigh,
                tonalElevation = Space.Cozy,
                // swallow clicks so tapping the card never dismisses
                modifier = Modifier
                    .padding(top = 88.dp, start = Space.Roomy, end = Space.Roomy)
                    .fillMaxWidth()
                    .clickable(enabled = false) {},
            ) {
                Column {
                    OutlinedTextField(
                        value = query,
                        onValueChange = { query = it },
                        placeholder = { Text("Search commands") },
                        leadingIcon = { Icon(painterResource(R.drawable.ic_search), null) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().padding(start = Space.Medium, end = Space.Medium, top = Space.Medium, bottom = Space.Snug),
                    )
                    LazyColumn(Modifier.heightIn(max = 280.dp)) {
                        items(results, key = { it.id }) { command ->
                            Row(
                                Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        onCommand(command)
                                        onDismiss()
                                    }
                                    .padding(horizontal = Space.Roomy, vertical = Space.Medium),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(painterResource(R.drawable.ic_bolt), null, Modifier.size(18.dp), tint = colors.primary)
                                Spacer(Modifier.width(Space.Compact))
                                Text(command.title, Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
                                if (command.hint.isNotEmpty()) KeyCap(command.hint)
                            }
                        }
                    }
                }
            }
        }
    }
}

// Backends: the bodies behind the one-line presets above.

fun filterCommandsBackend(query: String, commands: List<PaletteCommand>) : List<PaletteCommand> {
    val q = query.trim().lowercase()
    if (q.isEmpty()) return commands
    return commands.filter { command ->
        command.title.lowercase().contains(q) ||
            command.hint.lowercase().contains(q) ||
            command.keywords.any { it.lowercase().contains(q) }
    }
}
