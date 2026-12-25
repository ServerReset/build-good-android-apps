// Shared component from the build-android-material3 skill (ServerReset/build-good-android-apps).
// Vendor-copy into your app: change the package line and the marked constants.

package com.example.m3e.components

import com.lordreset.fnb58.ui.components.Space

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingToolbarDefaults
import androidx.compose.material3.HorizontalFloatingToolbar
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.Text
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp

data class FloatingDestination(
    val label: String,
    val icon: ImageVector,
    val onClick: () -> Unit,
)

/**
 * Compact-window navigation: a docked [HorizontalFloatingToolbar] with a vibrant
 * FAB in its own slot. Reserve the bar's height as bottom padding on the content
 * behind it, so nothing hides underneath.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun FloatingToolbarShell(
    destinations: List<FloatingDestination>,
    fabLabel: String,
    fabIcon: ImageVector,
    onFabClick: () -> Unit,
    modifier: Modifier = Modifier,
) = FloatingToolbarShellBackend(destinations = destinations, fabLabel = fabLabel, fabIcon = fabIcon, onFabClick = onFabClick, modifier = modifier)

// Backends: the bodies behind the one-line presets above.

@Composable
fun FloatingToolbarShellBackend(destinations: List<FloatingDestination>, fabLabel: String, fabIcon: ImageVector, onFabClick: () -> Unit, modifier: Modifier) {
    HorizontalFloatingToolbar(
        expanded = true,
        modifier = modifier.padding(bottom = Space.Medium),
        colors = FloatingToolbarDefaults.vibrantFloatingToolbarColors(),
        floatingActionButton = {
            FloatingActionButton(
                onClick = onFabClick,
                shape = MaterialShapes.Cookie9Sided.toShape(),
            ) {
                Icon(fabIcon, contentDescription = fabLabel)
            }
        },
    ) {
        destinations.forEach { destination ->
            IconButton(onClick = destination.onClick) {
                Icon(destination.icon, contentDescription = destination.label)
            }
        }
    }
}
