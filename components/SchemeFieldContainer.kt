// Shared component from the build-android-material3 skill (ServerReset/build-good-android-apps).
// Vendor-copy into your app: change the package line and the marked constants.

package com.example.m3e.components

import com.lordreset.fnb58.ui.components.Space

import com.lordreset.fnb58.ui.components.Timing
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * The custom field row container (fill + ring) on scheme roles: no bespoke
 * shadow lift. Use with a bare text field inside (see InlineSearchField for
 * the no-container standard form).
 */
@Composable
fun Modifier.m3FieldContainer(isFocused: Boolean, isError: Boolean = false, shape: Shape = MaterialTheme.shapes.extraLarge,) : Modifier = m3FieldContainerBackend(isFocused = isFocused, isError = isError, shape = shape)

// Backends: the bodies behind the one-line presets above.

@Composable
fun Modifier.m3FieldContainerBackend(isFocused: Boolean, isError: Boolean, shape: Shape) : Modifier {
    val scheme = MaterialTheme.colorScheme
    val borderColor by animateColorAsState(
        when {
            isError -> scheme.error
            isFocused -> scheme.primary
            else -> scheme.outlineVariant
        },
        tween(Timing.SNAP),
        label = "fieldBorder",
    )
    val borderWidth: Dp = if (isFocused) Space.Tiny else Space.Hairline
    return this
        .background(scheme.surfaceContainerHighest, shape)
        .border(borderWidth, borderColor, shape)
}
