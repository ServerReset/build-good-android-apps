package com.lordreset.fnb58.ui.components

import androidx.compose.foundation.layout.RowScope
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MediumFlexibleTopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable

/** Material 3 Expressive flexible top app bar shared by the three destinations. */
@Composable
fun StudioTopBar(
    title: String,
    subtitle: String,
    actions: @Composable RowScope.() -> Unit = {},
) = StudioTopBarBackend(title = title, subtitle = subtitle, actions = actions)

// Backends: the bodies behind the one-line presets above.

@Composable
fun StudioTopBarBackend(title: String, subtitle: String, actions: @Composable RowScope.() -> Unit) {
    val colors = MaterialTheme.colorScheme
    // Material always (owner direction): liquid glass touches only the FAB.
    MediumFlexibleTopAppBar(
        title = { RevealText(title) },
        subtitle = { RevealText(subtitle) },
        actions = actions,
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = colors.surface,
            scrolledContainerColor = colors.surface,
        ),
    )
}
