package com.example.app.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.clickable
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.Composable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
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

/**
 * The primary action's icon, animated between states: crossfade+scale morph
 * on change (expressive springs), spring press-scale on the button, and a
 * soft expanding halo while in its "active/stop" state. Shared by glass-sheet
 * primaries and vibrant FABs. Caller supplies the state icon + tint.
 */
@Composable
fun AnimatedPrimaryIcon(
    icon: ImageVector? = null,
    drawableRes: Int? = null,
    tint: Color,
    modifier: Modifier = Modifier,
) {
    val key = icon ?: drawableRes ?: 0
    AnimatedContent(
        targetState = key,
        transitionSpec = {
            (fadeIn(animationSpec = spring(dampingRatio = 0.7f, stiffness = Spring.StiffnessMedium)) +
                scaleIn(initialScale = 0.6f, animationSpec = spring(dampingRatio = 0.6f, stiffness = Spring.StiffnessMediumLow))) togetherWith
                (fadeOut(animationSpec = tween(120)) + scaleOut(targetScale = 0.6f, animationSpec = tween(120)))
        },
        label = "primaryIcon",
        // Fixed intrinsic box: AnimatedContent otherwise measures to the loosest
        // incoming constraints (in a Column it can balloon the FAB surface).
        modifier = modifier.size(24.dp),
    ) { target ->
        if (icon != null && target == icon) {
            Icon(icon, contentDescription = null, tint = tint)
        } else if (drawableRes != null) {
            Icon(painterResource(drawableRes), contentDescription = null, tint = tint)
        }
    }
}

/** Expanding halo behind the primary circle while recording/active. */
@Composable
fun RecordingPulse(color: Color) {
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

/** Primary action inside a glass sheet: a solid emphasis circle within the sheet, animated. */
@Composable
fun GlassSheetPrimary(
    label: String,
    icon: ImageVector? = null,
    drawableRes: Int? = null,
    enabled: Boolean = true,
    pulsing: Boolean = false,
    onClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val pressScale by animateFloatAsState(
        targetValue = if (pressed) 0.88f else 1f,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = Spring.StiffnessMediumLow),
        label = "primaryPressScale",
    )
    IconButton(
        onClick = onClick,
        enabled = enabled,
        interactionSource = interaction,
        modifier = Modifier
            .size(48.dp)
            .semantics { contentDescription = label },
    ) {
        Box(
            Modifier.graphicsLayer {
                scaleX = pressScale
                scaleY = pressScale
            },
            contentAlignment = Alignment.Center,
        ) {
            if (pulsing) RecordingPulse(colors.primary)
            Box(
                Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(if (enabled) colors.primary else colors.surfaceContainerHighest),
                contentAlignment = Alignment.Center,
            ) {
                AnimatedPrimaryIcon(
                    icon = icon,
                    drawableRes = drawableRes,
                    tint = if (enabled) colors.onPrimary else colors.onSurfaceVariant,
                )
            }
        }
    }
}

/**
 * The primary FAB DOCKED into the bar assembly (owner direction, FNB Studio
 * 2.1.15): inside the glass pill (solid emphasis circle) or in the floating
 * toolbar's own FAB slot (vibrant). "# Bluetooth part of the fab":
 * when unpaired the FAB's morph state IS the pair action; when connected a
 * Bluetooth utility button sits beside it in the same surface — never a
 * second identical icon stacked against the bar, and never a separate
 * overlapping circle covering destinations (the pre-2.1.15 floating FAB
 * covered the Logs tab in compact and duplicated Bluetooth/record in
 * expanded). Animated: spring entrance, icon morph, press spring, pulse.
 *
 * VibrantFloatingActionButton applies fillMaxSize() internally (built for
 * the toolbar FAB slot) — always pass Modifier.size(56.dp) so it is safe
 * in any parent (see JOURNAL 2026-12-14).
 */
@OptIn(androidx.compose.material3.ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun FloatingGlassFab(
    label: String,
    icon: ImageVector? = null,
    drawableRes: Int? = null,
    enabled: Boolean = true,
    pulsing: Boolean = false,
    hazeState: HazeState? = null,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    var appeared by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { appeared = true }
    val entranceScale by animateFloatAsState(
        targetValue = if (appeared) 1f else 0f,
        animationSpec = spring(dampingRatio = 0.62f, stiffness = Spring.StiffnessMediumLow),
        label = "fabEntranceScale",
    )
    val entranceModifier = modifier.graphicsLayer {
        scaleX = entranceScale
        scaleY = entranceScale
    }
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val pressScale by animateFloatAsState(
        targetValue = if (pressed) 0.9f else 1f,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = Spring.StiffnessMediumLow),
        label = "fabPressScale",
    )
    Box(
        entranceModifier
            .graphicsLayer {
                scaleX *= pressScale
                scaleY *= pressScale
            }
            ,
        contentAlignment = Alignment.Center,
    ) {
        if (pulsing) RecordingPulse(colors.primary)
        if (hazeState != null && liquidGlassCapable()) {
            // Docked inside a glass pill: a flush, fully-round pill END-CAP
            // segment (stadium filling the pill's end, sharing its curvature;
            // caller sizes it via modifier, e.g. Modifier.width(72.dp)
            // .height(68.dp) compact / width(68.dp).height(72.dp) expanded,
            // with no padding on the end sides). Glass-tinted veil over the
            // pill's refracted backdrop, not nested hazeGlass.
            Box(
                Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(50))
                    .background(
                        if (enabled) colors.primaryContainer.copy(alpha = 0.55f)
                        else colors.surfaceContainerHighest,
                    )
                    .border(
                        1.dp,
                        androidx.compose.ui.graphics.Brush.verticalGradient(
                            listOf(
                                androidx.compose.ui.graphics.Color.White.copy(alpha = 0.45f),
                                androidx.compose.ui.graphics.Color.White.copy(alpha = 0.12f),
                            ),
                        ),
                        RoundedCornerShape(50),
                    )
                    .clickable(
                        interactionSource = interaction,
                        indication = androidx.compose.material3.ripple(),
                        enabled = enabled,
                        role = androidx.compose.ui.semantics.Role.Button,
                        onClickLabel = label,
                        onClick = onClick,
                    )
                    .semantics { contentDescription = label },
                contentAlignment = Alignment.Center,
            ) {
                AnimatedPrimaryIcon(
                    icon = icon,
                    drawableRes = drawableRes,
                    tint = if (enabled) colors.onPrimaryContainer else colors.onSurfaceVariant,
                )
            }
        } else {
            androidx.compose.material3.FloatingToolbarDefaults.VibrantFloatingActionButton(
                onClick = onClick,
                interactionSource = interaction,
                modifier = Modifier.size(56.dp).semantics { contentDescription = label },
            ) {
                AnimatedPrimaryIcon(
                    icon = icon,
                    drawableRes = drawableRes,
                    tint = androidx.compose.ui.graphics.Color.Unspecified,
                )
            }
        }
    }
}

/** The compact glass sheet: destinations only (the FAB floats separately, overlapping its edge). */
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
        }
    }
}
