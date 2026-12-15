package com.example.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import dev.chrisbanes.haze.HazeState

/**
 * Shared component from the build-android-material3 skill (ServerReset/build-good-android-apps).
 * Vendor-copy into your app: change the package line.
 *
 * BLOO search-pill pattern: when liquid glass is on, floating chrome is ONE
 * continuous sheet of glass ([LiquidGlassSurface], surfaceContainerHigh tint
 * at BLOO's 0.66 alpha, pill corner radius 50) carrying destinations and the
 * primary action inside it — no separate FAB blob beside the bar. When glass
 * is off, use the real Material3 floating toolbar + vibrant FAB instead
 * (see SKILL.md §10). Backdrop sources ([GlassBackdrop]) stay restricted to
 * the bar zones, and glass enables only after the first frame settles.
 */

/** One destination button inside a glass sheet (48dp target, selected pill highlight). */
@Composable
fun GlassSheetDestination(
    label: String,
    icon: ImageVector? = null,
    drawableRes: Int? = null,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    IconButton(
        onClick = onClick,
        modifier = Modifier
            .size(48.dp)
            .semantics {
                contentDescription = label
                this.selected = selected
            },
    ) {
        Box(
            Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(if (selected) colors.secondaryContainer else Color.Transparent),
            contentAlignment = Alignment.Center,
        ) {
            val tint = if (selected) colors.onSecondaryContainer else colors.onSurfaceVariant
            if (icon != null) {
                Icon(icon, contentDescription = null, tint = tint)
            } else if (drawableRes != null) {
                Icon(painterResource(drawableRes), contentDescription = null, tint = tint)
            }
        }
    }
}

/** Primary action inside a glass sheet: a solid emphasis circle within the sheet. */
@Composable
fun GlassSheetPrimary(
    label: String,
    icon: ImageVector? = null,
    drawableRes: Int? = null,
    enabled: Boolean = true,
    onClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    IconButton(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier
            .size(48.dp)
            .semantics { contentDescription = label },
    ) {
        Box(
            Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(if (enabled) colors.primary else colors.surfaceContainerHighest),
            contentAlignment = Alignment.Center,
        ) {
            val tint = if (enabled) colors.onPrimary else colors.onSurfaceVariant
            if (icon != null) {
                Icon(icon, contentDescription = null, tint = tint)
            } else if (drawableRes != null) {
                Icon(painterResource(drawableRes), contentDescription = null, tint = tint)
            }
        }
    }
}

/** The compact glass sheet: destinations, flexible space, divider, primary action — one pill. */
@Composable
fun GlassSheetBar(
    hazeState: HazeState?,
    modifier: Modifier = Modifier,
    destinations: @Composable () -> Unit,
    primary: @Composable () -> Unit,
) {
    LiquidGlassSurface(
        shape = RoundedCornerShape(50),
        modifier = modifier,
        hazeState = hazeState,
        tint = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.66f),
        contentColor = MaterialTheme.colorScheme.onSurface,
    ) {
        Row(
            Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            destinations()
            Spacer(Modifier.weight(1f))
            Box(Modifier.width(1.dp).height(32.dp).background(MaterialTheme.colorScheme.outlineVariant))
            Spacer(Modifier.width(4.dp))
            primary()
        }
    }
}
