package com.example.app.ui.components

/**
 * Shared component from the build-android-material3 skill (ServerReset/build-good-android-apps).
 * Vendor-copy into your app: change the package line; depends on
 * LiquidGlass.kt + MorphButton.kt (MorphIconButton) from the same folder.
 * ONE glass pill assembly in both modes: destinations + primary action
 * share a single LiquidGlassSurface (null hazeState = veil+rim only when
 * glass is off - identical shapes, no backdrop passes). The primary
 * action is a flush glass pill end-cap segment, never a separate FAB.
 * Destination selection is a translucent glass disc + focus ring.
 */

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
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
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
import com.lordreset.fnb58.R
import dev.chrisbanes.haze.HazeState

/** The single primary action used by both floating bars. */
data class PrimaryAction(
    @DrawableRes val icon: Int,
    val label: String,
    val enabled: Boolean = true,
    val onClick: () -> Unit,
)

/**
 * Floating chrome (owner direction): ONE sheet of glass (BLOO's
 * search-pill pattern) in both modes - a single [LiquidGlassSurface]
 * pill carrying the destinations and the primary action inside it, no
 * separate FAB circle beside the bar. Glass off passes a null
 * [hazeState]: same pill, veil+rim only, no backdrop passes.
 */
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
    hazeState: HazeState? = null,
) {
    val colors = MaterialTheme.colorScheme
    // One docked assembly (owner direction): destinations + Bluetooth
    // (when connected) + the primary FAB share ONE glass surface. No
    // separate floating FAB circle stacked against the bar (that covered
    // the Logs destination in compact and duplicated Bluetooth in expanded).
        LiquidGlassSurface(
            shape = RoundedCornerShape(50),
            modifier = modifier,
            hazeState = hazeState,
            contentColor = colors.onSurface,
        ) {
            Row(
                // End/top/bottom padding 0: the FAB segment is a flush pill
                // end-cap (see PillEndFab); destinations center vertically.
                Modifier.padding(start = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                tabs.forEachIndexed { index, (label, icon) ->
                    DestinationButton(
                        label = label,
                        icon = icon,
                        selected = index == selectedTab,
                        onClick = { onSelectTab(index) },
                        unselectedTint = colors.onSurfaceVariant,
                        showBadge = recording && index == 2,
                    )
                }
                if (showPair) {
                    ToolbarIconButton(
                        icon = R.drawable.ic_bluetooth_searching,
                        label = "Pair or switch meter (Ctrl+P)",
                        enabled = true,
                        onClick = onPair,
                        tint = colors.onSurfaceVariant,
                    )
                }
                PillEndFab(primary = primary, modifier = Modifier.width(72.dp).height(68.dp))
            }
        }
}

/**
 * Vertical floating chrome for medium/expanded (and foldable) windows:
 * one glass sheet column (pair when connected / shortcuts / primary FAB
 * docked inside) in both modes, same contract as the horizontal bar.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalMaterial3Api::class)
@Composable
fun StudioVerticalFloatingBar(
    primary: PrimaryAction,
    showPair: Boolean,
    onPair: () -> Unit,
    onShowShortcuts: () -> Unit,
    modifier: Modifier = Modifier,
    hazeState: HazeState? = null,
) {
    val colors = MaterialTheme.colorScheme
    // One docked assembly: Bluetooth (when connected; when unpaired the FAB
    // itself is the Bluetooth pair action) + keyboard + primary FAB share
    // ONE glass surface.
        LiquidGlassSurface(
            shape = RoundedCornerShape(50),
            modifier = modifier,
            hazeState = hazeState,
            contentColor = colors.onSurface,
        ) {
            Column(
                // Bottom/side padding 0: the FAB segment is a flush pill
                // end-cap (same 68dp width + fully-round curvature as the pill).
                Modifier.padding(top = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                if (showPair) {
                    ToolbarIconButton(
                        icon = R.drawable.ic_bluetooth_searching,
                        label = "Pair or switch meter (Ctrl+P)",
                        enabled = true,
                        onClick = onPair,
                        tint = colors.onSurfaceVariant,
                    )
                }
                ToolbarIconButton(
                    icon = R.drawable.ic_keyboard,
                    label = "Keyboard shortcuts",
                    enabled = true,
                    onClick = onShowShortcuts,
                    tint = colors.onSurfaceVariant,
                )
                PillEndFab(primary = primary, modifier = Modifier.width(68.dp).height(72.dp))
            }
        }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DestinationButton(label: String, icon: Int, selected: Boolean, onClick: () -> Unit, unselectedTint: Color, showBadge: Boolean = false) {
    val colors = MaterialTheme.colorScheme
    val selectedBg by androidx.compose.animation.animateColorAsState(
        targetValue = if (selected) colors.onSurface.copy(alpha = 0.14f) else colors.surface.copy(alpha = 0f),
        animationSpec = spring(dampingRatio = 0.8f, stiffness = Spring.StiffnessMediumLow),
        label = "destinationSelectedBg",
    )
    // Press feedback without ripple (app-wide ripple is off, BLOO-style):
    // the selected circle scales down while held, like the glass press scale.
    val interaction = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val focused by interaction.collectIsFocusedAsState()
    val pressScale by androidx.compose.animation.core.animateFloatAsState(
        targetValue = if (pressed) 0.88f else 1f,
        animationSpec = if (LocalReduceMotion.current) androidx.compose.animation.core.tween(120)
            else spring(dampingRatio = 0.55f, stiffness = Spring.StiffnessMediumLow),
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
                .size(48.dp)
                .semantics {
                    contentDescription = label
                    this.selected = selected
                },
        ) {
            androidx.compose.material3.BadgedBox(badge = { if (showBadge) androidx.compose.material3.Badge() }) {
                Box(
                    Modifier
                        .size(40.dp)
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
                        tint = if (selected) colors.onSurface else unselectedTint,
                    )
                }
            }
        }
    }
}


/**
 * The primary action's icon, animated between states (pair / record / stop):
 * a crossfade+scale morph on icon change, a spring press-scale on the whole
 * button content, and a soft expanding halo while recording (stop state).
 * Shared by the glass sheet primary and the vibrant FAB.
 */
@Composable
private fun AnimatedPrimaryIcon(primary: PrimaryAction, tint: Color, modifier: Modifier = Modifier) {
    AnimatedContent(
        targetState = primary.icon,
        transitionSpec = {
            (fadeIn(animationSpec = spring(dampingRatio = 0.7f, stiffness = Spring.StiffnessMedium)) +
                scaleIn(initialScale = 0.6f, animationSpec = spring(dampingRatio = 0.6f, stiffness = Spring.StiffnessMediumLow))) togetherWith
                (fadeOut(animationSpec = tween(120)) + scaleOut(targetScale = 0.6f, animationSpec = tween(120)))
        },
        label = "primaryIcon",
        // Fixed intrinsic box: AnimatedContent otherwise measures to the loosest
        // incoming constraints (in a Column it balloons the FAB surface).
        modifier = modifier.size(24.dp),
    ) { icon ->
        Icon(painterResource(icon), contentDescription = null, tint = tint)
    }
}

@Composable
private fun RecordingPulse(color: Color) {
    // Ambient motion steps aside under the flat power tier or reduced motion (BLOO gates).
    if (LocalPowerTier.current == PowerTier.FLAT || LocalReduceMotion.current) {
        Box(Modifier.size(40.dp).alpha(0.35f).clip(CircleShape).background(color))
        return
    }
    val transition = rememberInfiniteTransition(label = "recordingPulse")
    val scale by transition.animateFloat(
        initialValue = 1f,
        targetValue = 1.45f,
        animationSpec = infiniteRepeatable(tween(1100)),
        label = "pulseScale",
    )
    val alpha by transition.animateFloat(
        initialValue = 0.45f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(tween(1100)),
        label = "pulseAlpha",
    )
    Box(
        Modifier
            .size(40.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
                this.alpha = alpha
            }
            .clip(CircleShape)
            .background(color),
    )
}


/**
 * Spring entrance scale for a docked FAB (shared by the solid glass-pill FAB
 * and the vibrant toolbar-slot FAB).
 */
@Composable
private fun Modifier.fabEntrance(): Modifier {
    var appeared by remember { androidx.compose.runtime.mutableStateOf(false) }
    LaunchedEffect(Unit) { appeared = true }
    val entranceScale by androidx.compose.animation.core.animateFloatAsState(
        targetValue = if (appeared) 1f else 0f,
        animationSpec = spring(dampingRatio = 0.62f, stiffness = Spring.StiffnessMediumLow),
        label = "fabEntranceScale",
    )
    return this.graphicsLayer {
        scaleX = entranceScale
        scaleY = entranceScale
    }
}

/**
 * The Liquid Glass FAB as a flush, fully-round pill END-CAP of the bar pill
 * (owner direction): a stadium segment filling the pill's end — its outer
 * edge shares the pill end's curvature (callers size it to the pill height/
 * width with no padding on the end sides) — tinted glass (primaryContainer
 * veil over the pill's refracted backdrop) with the frosted rim. Animated
 * icon morph, press spring, entrance spring, recording pulse. Non-glass
 * chrome uses [VibrantAnimatedFab] in the toolbar's FAB slot instead.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PillEndFab(primary: PrimaryAction, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val pressScale by androidx.compose.animation.core.animateFloatAsState(
        targetValue = if (pressed) 0.92f else 1f,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = Spring.StiffnessMediumLow),
        label = "pillFabPressScale",
    )
    val rim = Brush.verticalGradient(
        colors = listOf(colors.onSurface.copy(alpha = 0.45f), colors.onSurface.copy(alpha = 0.12f)),
    )
    Box(
        modifier
            .fabEntrance()
            .graphicsLayer {
                scaleX *= pressScale
                scaleY *= pressScale
            },
        contentAlignment = Alignment.Center,
    ) {
        if (primary.icon == R.drawable.ic_stop) RecordingPulse(colors.primary)
        Box(
            Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(50))
                .background(
                    if (primary.enabled) colors.onSurface.copy(alpha = 0.12f)
                    else colors.onSurface.copy(alpha = 0.05f),
                )
                .border(1.dp, rim, RoundedCornerShape(50))
                .clickable(
                    interactionSource = interaction,
                    indication = androidx.compose.material3.ripple(),
                    enabled = primary.enabled,
                    role = androidx.compose.ui.semantics.Role.Button,
                    onClickLabel = primary.label,
                    onClick = primary.onClick,
                )
                .semantics { contentDescription = primary.label },
            contentAlignment = Alignment.Center,
        ) {
            AnimatedPrimaryIcon(
                primary = primary,
                tint = if (primary.enabled) colors.onSurface else colors.onSurfaceVariant,
            )
        }
    }
}



@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ToolbarIconButton(icon: Int, label: String, enabled: Boolean, onClick: () -> Unit, tint: Color) {
    TooltipBox(
        positionProvider = TooltipDefaults.rememberTooltipPositionProvider(TooltipAnchorPosition.Above),
        tooltip = { PlainTooltip { Text(label) } },
        state = rememberTooltipState(),
    ) {
        MorphIconButton(onClick = onClick, description = label, enabled = enabled, modifier = Modifier.size(48.dp)) {
            Icon(painterResource(icon), contentDescription = null, tint = if (enabled) tint else tint.copy(alpha = 0.38f))
        }
    }
}
