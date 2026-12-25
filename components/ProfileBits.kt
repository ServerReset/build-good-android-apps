package com.lordreset.fnb58.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.lordreset.fnb58.core.R

/**
 * A profile header with a cover: the gradient cover, the avatar overlapping
 * its bottom edge, the name and subtitle, and trailing actions.
 */
@Composable
fun ProfileCoverHeader(
    name: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    actions: @Composable (() -> Unit)? = null,
) = ProfileCoverHeaderBackend(name = name, subtitle = subtitle, modifier = modifier, actions = actions)

/** A named colour scheme a [ThemeSwitcher] can pick. */
data class ThemeSwatch(val name: String, val primary: Color, val secondary: Color, val tertiary: Color)

/**
 * A palette picker: each theme's three colours in a ring, the chosen one
 * outlined. The caller applies the theme.
 */
@Composable
fun ThemeSwitcher(
    swatches: List<ThemeSwatch>,
    selected: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) = ThemeSwitcherBackend(swatches = swatches, selected = selected, onSelect = onSelect, modifier = modifier)

// Backends: the bodies behind the one-line presets above.

@Composable
fun ProfileCoverHeaderBackend(name: String, subtitle: String, modifier: Modifier, actions: @Composable (() -> Unit)?) {
    val colors = MaterialTheme.colorScheme
    Column(modifier.fillMaxWidth()) {
        Box(
            Modifier
                .fillMaxWidth()
                .height(90.dp)
                .background(Brush.linearGradient(listOf(colors.primaryContainer, colors.tertiaryContainer))),
        )
        Row(
            Modifier.fillMaxWidth().padding(horizontal = Space.Roomy),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                Modifier
                    .offset(y = (-24).dp)
                    .size(Space.Vast)
                    .background(colors.primary, CircleShape)
                    .border(3.dp, colors.surface, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Text(avatarInitials(name), style = MaterialTheme.typography.titleLarge, color = colors.onPrimary)
            }
            Spacer(Modifier.width(Space.Medium))
            Column(Modifier.weight(1f).offset(y = (-12).dp)) {
                Text(name, style = MaterialTheme.typography.titleLarge)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
            }
            actions?.invoke()
        }
    }
}

@Composable
fun ThemeSwitcherBackend(swatches: List<ThemeSwatch>, selected: Int, onSelect: (Int) -> Unit, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    Row(modifier, horizontalArrangement = Arrangement.spacedBy(Space.Trim)) {
        swatches.forEachIndexed { index, swatch ->
            val active = index == selected
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    Modifier
                        .size(42.dp)
                        .background(swatch.primary, CircleShape)
                        .then(if (active) Modifier.border(3.dp, colors.onSurface, CircleShape) else Modifier)
                        .clickable { onSelect(index) },
                    contentAlignment = Alignment.Center,
                ) {
                    Row {
                        Box(Modifier.size(Space.Medium).background(swatch.secondary, CircleShape))
                        Spacer(Modifier.width(Space.Tiny))
                        Box(Modifier.size(Space.Medium).background(swatch.tertiary, CircleShape))
                    }
                }
                Spacer(Modifier.height(Space.Snug))
                Text(swatch.name, style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
            }
        }
    }
}
