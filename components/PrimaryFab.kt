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
import androidx.compose.foundation.layout.Spacer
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

/**
 * The primary action's icon, animated between states (pair / record / stop):
 * a crossfade+scale morph on icon change, a spring press-scale on the whole
 * button content, and a soft expanding halo while recording (stop state).
 * Shared by the glass sheet primary and the vibrant FAB.
 */
@Composable
private fun AnimatedPrimaryIcon(primary: PrimaryAction, tint: Color, modifier: Modifier = Modifier) = AnimatedPrimaryIconBackend(primary = primary, tint = tint, modifier = modifier)

@Composable
private fun RecordingPulse(color: Color) = RecordingPulseBackend(color = color)


/**
 * Spring entrance scale for a docked FAB (shared by the solid glass-pill FAB
 * and the vibrant toolbar-slot FAB).
 */
@Composable
private fun Modifier.fabEntrance() : Modifier = fabEntranceBackend()

/**
 * The primary FAB in the toolbar slot: liquid glass ONLY here when the
 * glass preference is on (real backdrop refraction via [hazeState], veil+
 * rim while deferred), otherwise the standard Material Expressive vibrant
 * FAB at an explicit 56dp (the 2.1.14 balloon lesson). Recording pulse
 * halo over the surface, under the icon, in both materials.
 */
@Composable
fun PrimaryFab(primary: PrimaryAction, glassFab: Boolean, hazeState: HazeState?) = PrimaryFabBackend(primary = primary, glassFab = glassFab, hazeState = hazeState)

@Composable
private fun GlassFab(primary: PrimaryAction, hazeState: HazeState?) = GlassFabBackend(primary = primary, hazeState = hazeState)

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun VibrantFab(primary: PrimaryAction) = VibrantFabBackend(primary = primary)

/**
 * Extended FAB (M3 Expressive): icon + label in a stadium at FAB height,
 * for primary actions that deserve words. Same layering as [GlassFab] /
 * [VibrantFab]: surface, recording pulse over it, icon+label on top.
 */
@Composable
fun ExtendedFab(primary: PrimaryAction, glass: Boolean, hazeState: HazeState?, modifier: Modifier = Modifier) = ExtendedFabBackend(primary = primary, glass = glass, hazeState = hazeState, modifier = modifier)

// Backends: the bodies behind the one-line presets above.

@Composable
private fun AnimatedPrimaryIconBackend(primary: PrimaryAction, tint: Color, modifier: Modifier) {
    // Motion scheme specs are @Composable: hoist them out of transitionSpec.
    val enterSpatial = MaterialTheme.motionScheme.defaultSpatialSpec<Float>()
    val enterEffects = MaterialTheme.motionScheme.defaultEffectsSpec<Float>()
    val exitEffects = MaterialTheme.motionScheme.fastEffectsSpec<Float>()
    val exitSpatial = MaterialTheme.motionScheme.fastSpatialSpec<Float>()
    AnimatedContent(
        targetState = primary.icon,
        transitionSpec = {
            (fadeIn(animationSpec = enterEffects) +
                scaleIn(initialScale = 0.6f, animationSpec = enterSpatial)) togetherWith
                (fadeOut(animationSpec = exitEffects) + scaleOut(targetScale = 0.6f, animationSpec = exitSpatial))
        },
        label = "primaryIcon",
        // Fixed intrinsic box: AnimatedContent otherwise measures to the loosest
        // incoming constraints (in a Column it balloons the FAB surface).
        modifier = modifier.size(Space.Loose),
    ) { icon ->
        Icon(painterResource(icon), contentDescription = null, tint = tint)
    }
}

@Composable
private fun RecordingPulseBackend(color: Color) {
    // Ambient motion steps aside under the flat power tier or reduced motion (BLOO gates).
    if (LocalPowerTier.current == PowerTier.FLAT || LocalReduceMotion.current) {
        Box(Modifier.size(Space.Airy).alpha(0.35f).clip(CircleShape).background(color))
        return
    }
    val transition = rememberInfiniteTransition(label = "recordingPulse")
    // Capped so the halo (32dp * 1.2 = ~38dp) stays inside the 68dp pill
    // end-cap: at the old 40dp x 1.45 the pulse was clipped by the pill edge.
    val scale by transition.animateFloat(
        initialValue = 1f,
        targetValue = 1.2f,
        animationSpec = infiniteRepeatable(tween(Timing.BEAT)),
        label = "pulseScale",
    )
    val alpha by transition.animateFloat(
        initialValue = 0.45f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(tween(Timing.BEAT)),
        label = "pulseAlpha",
    )
    Box(
        Modifier
            .size(Space.Airy)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
                this.alpha = alpha
            }
            .clip(CircleShape)
            .background(color),
    )
}

@Composable
fun PrimaryFabBackend(primary: PrimaryAction, glassFab: Boolean, hazeState: HazeState?) {
    if (glassFab) GlassFab(primary, hazeState) else VibrantFab(primary)
}

@Composable
private fun GlassFabBackend(primary: PrimaryAction, hazeState: HazeState?) {
    val touch = rememberTouch()
    val colors = MaterialTheme.colorScheme
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val pressScale by androidx.compose.animation.core.animateFloatAsState(
        targetValue = if (pressed) 0.92f else 1f,
        animationSpec = motion(Feel.EXPRESSIVE),
        label = "glassFabPressScale",
    )
    Box(
        Modifier
            .size(BarMetrics.fabSize)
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
                    onClick = { touch(Touch.SELECT); primary.onClick() },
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

@Composable
private fun VibrantFabBackend(primary: PrimaryAction) {
    val touch = rememberTouch()
    val colors = MaterialTheme.colorScheme
    Box(Modifier.size(BarMetrics.fabSize).fabEntrance(), contentAlignment = Alignment.Center) {
        androidx.compose.material3.FloatingActionButton(
            onClick = { touch(Touch.SELECT); primary.onClick() },
            modifier = Modifier.size(BarMetrics.fabSize),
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

@Composable
fun ExtendedFabBackend(primary: PrimaryAction, glass: Boolean, hazeState: HazeState?, modifier: Modifier) {
    val touch = rememberTouch()
    val colors = MaterialTheme.colorScheme
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val pressScale by androidx.compose.animation.core.animateFloatAsState(
        targetValue = if (pressed) 0.94f else 1f,
        animationSpec = motion(Feel.EXPRESSIVE),
        label = "extFabPressScale",
    )
    Box(
        modifier
            .height(BarMetrics.fabSize)
            .fabEntrance()
            .graphicsLayer {
                scaleX *= pressScale
                scaleY *= pressScale
            },
        contentAlignment = Alignment.Center,
    ) {
        if (glass) {
            LiquidGlassSurface(
                shape = RoundedCornerShape(StudioShape.Pill),
                modifier = Modifier.matchParentSize(),
                hazeState = hazeState,
                tint = Color.Transparent,
                contentColor = colors.onSurface,
            ) {}
        } else {
            androidx.compose.material3.Surface(
                shape = RoundedCornerShape(StudioShape.Pill),
                color = if (primary.enabled) colors.primaryContainer else colors.primaryContainer.copy(alpha = 0.38f),
                modifier = Modifier.matchParentSize(),
            ) {}
        }
        if (primary.icon == R.drawable.ic_stop) RecordingPulse(colors.primary)
        Box(
            Modifier
                .clip(RoundedCornerShape(StudioShape.Pill))
                .clickable(
                    interactionSource = interaction,
                    indication = null,
                    enabled = primary.enabled,
                    role = androidx.compose.ui.semantics.Role.Button,
                    onClickLabel = primary.label,
                    onClick = { touch(Touch.SELECT); primary.onClick() },
                )
                .semantics { contentDescription = primary.label }
                .padding(horizontal = Space.Wide),
            contentAlignment = Alignment.Center,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                AnimatedPrimaryIcon(
                    primary = primary,
                    tint = if (glass) {
                        if (primary.enabled) colors.onSurface else colors.onSurfaceVariant
                    } else {
                        colors.onPrimaryContainer.copy(alpha = if (primary.enabled) 1f else 0.38f)
                    },
                )
                Spacer(Modifier.width(Space.Small))
                Text(
                    primary.label,
                    style = MaterialTheme.typography.titleMedium,
                    color = if (glass) colors.onSurface else colors.onPrimaryContainer,
                    maxLines = 1,
                    softWrap = false,
                )
            }
        }
    }
}

// Backends: the bodies behind the one-line presets above.

@Composable
private fun Modifier.fabEntranceBackend() : Modifier {
    var appeared by remember { androidx.compose.runtime.mutableStateOf(false) }
    LaunchedEffect(Unit) { appeared = true }
    val entranceScale by androidx.compose.animation.core.animateFloatAsState(
        targetValue = if (appeared) 1f else 0f,
        animationSpec = motion(Feel.EXPRESSIVE),
        label = "fabEntranceScale",
    )
    return this.graphicsLayer {
        scaleX = entranceScale
        scaleY = entranceScale
    }
}
