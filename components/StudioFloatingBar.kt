package com.lordreset.fnb58.ui.components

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
import androidx.compose.material3.FloatingToolbarDefaults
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
 * Floating chrome (owner direction 2026-12-15, latest): Material Expressive
 * floating toolbar geometry; with the liquid-glass setting ON the bar pill
 * itself and the FAB both carry the clear glass profile (transparent
 * container + [glassBarEffect]); with it OFF (or a flat power tier) the
 * bar is standard material and the FAB is the standard vibrant FAB.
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
    glass: Boolean = false,
    hazeState: HazeState? = null,
) {
    val barShape = RoundedCornerShape(50)
    val glassBar = barGlassActive(
        glass, hazeState != null,
        effectiveTier(LocalPowerTier.current, LocalGlassFrozen.current),
    )
    androidx.compose.material3.HorizontalFloatingToolbar(
        expanded = true,
        modifier = modifier.then(
            if (glassBar) Modifier.glassBarEffect(hazeState, barShape) else Modifier,
        ),
        colors = if (glassBar) {
            FloatingToolbarDefaults.standardFloatingToolbarColors()
                .copy(toolbarContainerColor = Color.Transparent)
        } else {
            FloatingToolbarDefaults.standardFloatingToolbarColors()
        },
        shape = barShape,
        floatingActionButtonPosition = androidx.compose.material3.FloatingToolbarHorizontalFabPosition.End,
        floatingActionButton = { PrimaryFab(primary = primary, glassFab = glass, hazeState = hazeState) },
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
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
}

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
) {
    val barShape = RoundedCornerShape(50)
    val glassBar = barGlassActive(
        glass, hazeState != null,
        effectiveTier(LocalPowerTier.current, LocalGlassFrozen.current),
    )
    androidx.compose.material3.VerticalFloatingToolbar(
        expanded = true,
        modifier = modifier.then(
            if (glassBar) Modifier.glassBarEffect(hazeState, barShape) else Modifier,
        ),
        colors = if (glassBar) {
            FloatingToolbarDefaults.standardFloatingToolbarColors()
                .copy(toolbarContainerColor = Color.Transparent)
        } else {
            FloatingToolbarDefaults.standardFloatingToolbarColors()
        },
        shape = barShape,
        floatingActionButton = { PrimaryFab(primary = primary, glassFab = glass, hazeState = hazeState) },
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp),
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
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DestinationButton(label: String, icon: Int, selected: Boolean, onClick: () -> Unit, unselectedTint: Color, showBadge: Boolean = false) {
    val colors = MaterialTheme.colorScheme
    val selectedBg by androidx.compose.animation.animateColorAsState(
        targetValue = if (selected) colors.secondaryContainer else colors.surface.copy(alpha = 0f),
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
            // Badge nudged onto the circle so the dot reads as on the icon, not clipped at its edge.
            androidx.compose.material3.BadgedBox(badge = {
                if (showBadge) {
                    androidx.compose.material3.Badge(modifier = Modifier.offset(x = (-3).dp, y = 3.dp))
                }
            }) {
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
                        tint = if (selected) colors.onSecondaryContainer else unselectedTint,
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
        Box(Modifier.size(32.dp).alpha(0.35f).clip(CircleShape).background(color))
        return
    }
    val transition = rememberInfiniteTransition(label = "recordingPulse")
    // Capped so the halo (32dp * 1.2 = ~38dp) stays inside the 68dp pill
    // end-cap: at the old 40dp x 1.45 the pulse was clipped by the pill edge.
    val scale by transition.animateFloat(
        initialValue = 1f,
        targetValue = 1.2f,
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
            .size(32.dp)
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
 * The primary FAB in the toolbar slot: liquid glass ONLY here when the
 * glass preference is on (real backdrop refraction via [hazeState], veil+
 * rim while deferred), otherwise the standard Material Expressive vibrant
 * FAB at an explicit 56dp (the 2.1.14 balloon lesson). Recording pulse
 * halo over the surface, under the icon, in both materials.
 */
@Composable
private fun PrimaryFab(primary: PrimaryAction, glassFab: Boolean, hazeState: HazeState?) {
    if (glassFab) GlassFab(primary, hazeState) else VibrantFab(primary)
}

@Composable
private fun GlassFab(primary: PrimaryAction, hazeState: HazeState?) {
    val colors = MaterialTheme.colorScheme
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val pressScale by androidx.compose.animation.core.animateFloatAsState(
        targetValue = if (pressed) 0.92f else 1f,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = Spring.StiffnessMediumLow),
        label = "glassFabPressScale",
    )
    Box(
        Modifier
            .size(56.dp)
            .fabEntrance()
            .graphicsLayer {
                scaleX *= pressScale
                scaleY *= pressScale
            },
        contentAlignment = Alignment.Center,
    ) {
        LiquidGlassSurface(
            shape = CircleShape,
            modifier = Modifier.fillMaxSize(),
            hazeState = hazeState,
            // Clear glass (owner direction): no veil tint and the clarity-1.0
            // profile - refraction, rim and sheen carry the whole FAB surface
            // in every primary state (pair/record/stop); backdrop shows through.
            tint = Color.Transparent,
            contentColor = colors.onSurface,
        ) {}
        // Recording halo OVER the glass (under the icon): drawn behind the
        // surface it was fully covered by the 56dp FAB.
        if (primary.icon == R.drawable.ic_stop) RecordingPulse(colors.primary)
        Box(
            Modifier
                .fillMaxSize()
                .clip(CircleShape)
                .clickable(
                    interactionSource = interaction,
                    indication = null,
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

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun VibrantFab(primary: PrimaryAction) {
    val colors = MaterialTheme.colorScheme
    Box(Modifier.size(56.dp).fabEntrance(), contentAlignment = Alignment.Center) {
        androidx.compose.material3.FloatingActionButton(
            onClick = primary.onClick,
            modifier = Modifier.size(56.dp),
            containerColor = if (primary.enabled) colors.primaryContainer else colors.primaryContainer.copy(alpha = 0.38f),
            contentColor = colors.onPrimaryContainer,
        ) {}
        // Same layering as GlassFab: pulse over the surface, icon on top.
        if (primary.icon == R.drawable.ic_stop) RecordingPulse(colors.primary)
        Box(Modifier.fillMaxSize().clip(CircleShape), contentAlignment = Alignment.Center) {
            AnimatedPrimaryIcon(
                primary = primary,
                tint = colors.onPrimaryContainer.copy(
                    alpha = if (primary.enabled) 1f else 0.38f,
                ),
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
