package com.lordreset.fnb58.ui.components

import com.lordreset.fnb58.ui.theme.StudioShape

import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PlainTooltip
import androidx.compose.material3.Text
import androidx.compose.material3.TooltipAnchorPosition
import androidx.compose.material3.TooltipBox
import androidx.compose.material3.TooltipDefaults
import androidx.compose.material3.rememberTooltipState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.lordreset.fnb58.core.R
import dev.chrisbanes.haze.HazeState

/** The single primary action used by both floating bars. */
data class PrimaryAction(
    @DrawableRes val icon: Int,
    val label: String,
    val enabled: Boolean = true,
    val onClick: () -> Unit,
)

/**
 * Single source for bar/FAB geometry: the pill cross-size EQUALS the FAB
 * size in both orientations, so bar and button read as one row of
 * equal-height modules (owner: pill was 64dp vs 56dp FAB). Destinations
 * keep 48dp touch targets centered inside the 56dp pill.
 */
object BarMetrics {
    val fabSize = Space.Ledge
    val pillHeight = Space.Ledge
    val pillWidth = Space.Vast // vertical cross-size: fabSize + 4dp inset per side
    val gap = Space.Medium
    val contentPaddingHorizontal = Space.Small
    val contentPaddingVertical = Space.Small
    val itemSpacing = Space.Snug
    val destinationSize = Space.Broad
    val selectedDiscSize = Space.Gap
}

/**
 * Bar pill surface (owner direction 2026-12-15, latest): the pill and the
 * FAB are SEPARATE glass surfaces with a gap - a single border drawn on
 * the whole toolbar bounds slices behind the FAB disc and reads as a
 * broken outline around it. Glass on: clear [LiquidGlassSurface] in every
 * power tier (flat = veil + rim, still glassy); glass off: standard
 * material pill. The FAB beside it carries its own complete rim.
 */
@Composable
private fun BarPillSurface(
    glass: Boolean,
    hazeState: HazeState?,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) = BarPillSurfaceBackend(glass = glass, hazeState = hazeState, modifier = modifier, content = content)

@OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalMaterial3Api::class)
@Composable
fun StudioHorizontalFloatingBar(
    tabs: List<Pair<String, Int>>,
    selectedTab: Int,
    onSelectTab: (Int) -> Unit,
    primary: PrimaryAction,
    showPair: Boolean,
    onPair: () -> Unit,
    recording: Boolean = false,
    modifier: Modifier = Modifier,
    glass: Boolean = false,
    hazeState: HazeState? = null,
) = StudioHorizontalFloatingBarBackend(tabs = tabs, selectedTab = selectedTab, onSelectTab = onSelectTab, primary = primary, showPair = showPair, onPair = onPair, recording = recording, modifier = modifier, glass = glass, hazeState = hazeState)

/**
 * Vertical floating chrome for medium/expanded (and foldable) windows:
 * Material Expressive vertical toolbar geometry; clear glass on the pill
 * and FAB when the setting is on (same contract as the horizontal bar).
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalMaterial3Api::class)
@Composable
fun StudioVerticalFloatingBar(
    primary: PrimaryAction,
    showPair: Boolean,
    onPair: () -> Unit,
    onShowShortcuts: () -> Unit,
    modifier: Modifier = Modifier,
    glass: Boolean = false,
    hazeState: HazeState? = null,
) = StudioVerticalFloatingBarBackend(primary = primary, showPair = showPair, onPair = onPair, onShowShortcuts = onShowShortcuts, modifier = modifier, glass = glass, hazeState = hazeState)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DestinationButton(label: String, icon: Int, selected: Boolean, onClick: () -> Unit, unselectedTint: Color, showBadge: Boolean = false) = DestinationButtonBackend(label = label, icon = icon, selected = selected, onClick = onClick, unselectedTint = unselectedTint, showBadge = showBadge)


@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ToolbarIconButton(icon: Int, label: String, enabled: Boolean, onClick: () -> Unit, tint: Color) = ToolbarIconButtonBackend(icon = icon, label = label, enabled = enabled, onClick = onClick, tint = tint)

// Backends: the bodies behind the one-line presets above.

@Composable
private fun BarPillSurfaceBackend(glass: Boolean, hazeState: HazeState?, modifier: Modifier, content: @Composable () -> Unit) {
    if (glass) {
        LiquidGlassSurface(
            shape = RoundedCornerShape(StudioShape.Pill),
            modifier = modifier,
            hazeState = hazeState,
            tint = Color.Transparent,
        ) { content() }
    } else {
        androidx.compose.material3.Surface(
            shape = RoundedCornerShape(StudioShape.Pill),
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            shadowElevation = Space.Cozy,
            modifier = modifier,
        ) { content() }
    }
}

@Composable
fun StudioHorizontalFloatingBarBackend(tabs: List<Pair<String, Int>>, selectedTab: Int, onSelectTab: (Int) -> Unit, primary: PrimaryAction, showPair: Boolean, onPair: () -> Unit, recording: Boolean, modifier: Modifier, glass: Boolean, hazeState: HazeState?) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(BarMetrics.gap),
    ) {
        BarPillSurface(glass = glass, hazeState = hazeState) {
            Row(
                Modifier.height(BarMetrics.pillHeight).padding(horizontal = BarMetrics.contentPaddingHorizontal),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(BarMetrics.itemSpacing),
            ) {
            tabs.forEachIndexed { index, (label, icon) ->
                DestinationButton(
                    label = label,
                    icon = icon,
                    selected = index == selectedTab,
                    onClick = { onSelectTab(index) },
                    unselectedTint = MaterialTheme.colorScheme.onSurfaceVariant,
                    showBadge = recording && index == 2,
                )
            }
            if (showPair) {
                ToolbarIconButton(
                    icon = R.drawable.ic_bluetooth_searching,
                    label = "Pair or switch meter (Ctrl+P)",
                    enabled = true,
                    onClick = onPair,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            }
        }
        PrimaryFab(primary = primary, glassFab = glass, hazeState = hazeState)
    }
}

@Composable
fun StudioVerticalFloatingBarBackend(primary: PrimaryAction, showPair: Boolean, onPair: () -> Unit, onShowShortcuts: () -> Unit, modifier: Modifier, glass: Boolean, hazeState: HazeState?) {
    // One surface, one outline: buttons + FAB read as a single vertical
    // module (the split pill/FAB islands read as trash in landscape).
    BarPillSurface(glass = glass, hazeState = hazeState, modifier = modifier) {
        Column(
            Modifier.width(BarMetrics.pillWidth)
                .padding(horizontal = Space.Snug, vertical = BarMetrics.contentPaddingVertical),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(Space.Small),
        ) {
            if (showPair) {
                ToolbarIconButton(
                    icon = R.drawable.ic_bluetooth_searching,
                    label = "Pair or switch meter (Ctrl+P)",
                    enabled = true,
                    onClick = onPair,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            ToolbarIconButton(
                icon = R.drawable.ic_keyboard,
                label = "Keyboard shortcuts",
                enabled = true,
                onClick = onShowShortcuts,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            PrimaryFab(primary = primary, glassFab = glass, hazeState = hazeState)
        }
    }
}

@Composable
private fun DestinationButtonBackend(label: String, icon: Int, selected: Boolean, onClick: () -> Unit, unselectedTint: Color, showBadge: Boolean) {
    val colors = MaterialTheme.colorScheme
    val selectedBg by androidx.compose.animation.animateColorAsState(
        targetValue = if (selected) colors.secondaryContainer else colors.surface.copy(alpha = 0f),
        animationSpec = motion(Feel.STANDARD),
        label = "destinationSelectedBg",
    )
    // Press feedback without ripple (app-wide ripple is off, BLOO-style):
    // the selected circle scales down while held, like the glass press scale.
    val interaction = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val focused by interaction.collectIsFocusedAsState()
    val pressScale by androidx.compose.animation.core.animateFloatAsState(
        targetValue = if (pressed) 0.88f else 1f,
        animationSpec = if (LocalReduceMotion.current) androidx.compose.animation.core.tween(Timing.PRESS)
            else MaterialTheme.motionScheme.fastSpatialSpec<Float>(),
        label = "destinationPressScale",
    )
    TooltipBox(
        positionProvider = TooltipDefaults.rememberTooltipPositionProvider(TooltipAnchorPosition.Above),
        tooltip = { PlainTooltip { Text(label) } },
        state = rememberTooltipState(),
    ) {
        IconButton(
            onClick = onClick,
            interactionSource = interaction,
            modifier = Modifier
                .size(BarMetrics.destinationSize)
                .semantics {
                    contentDescription = label
                    this.selected = selected
                },
        ) {
            // Badge nudged onto the circle so the dot reads as on the icon, not clipped at its edge.
            androidx.compose.material3.BadgedBox(badge = {
                if (showBadge) {
                    androidx.compose.material3.Badge(modifier = Modifier.offset(x = (-3).dp, y = 3.dp))
                }
            }) {
                Box(
                    Modifier
                        .size(BarMetrics.selectedDiscSize)
                        .clip(CircleShape)
                        .background(selectedBg)
                        .focusRing(focused, CircleShape)
                        .graphicsLayer {
                            scaleX = pressScale
                            scaleY = pressScale
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        painterResource(icon),
                        contentDescription = null,
                        tint = if (selected) colors.onSecondaryContainer else unselectedTint,
                    )
                }
            }
        }
    }
}

@Composable
private fun ToolbarIconButtonBackend(icon: Int, label: String, enabled: Boolean, onClick: () -> Unit, tint: Color) {
    TooltipBox(
        positionProvider = TooltipDefaults.rememberTooltipPositionProvider(TooltipAnchorPosition.Above),
        tooltip = { PlainTooltip { Text(label) } },
        state = rememberTooltipState(),
    ) {
        MorphIconButton(onClick = onClick, description = label, enabled = enabled, modifier = Modifier.size(BarMetrics.destinationSize)) {
            Icon(painterResource(icon), contentDescription = null, tint = if (enabled) tint else tint.copy(alpha = 0.38f))
        }
    }
}
