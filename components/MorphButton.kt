package com.example.app.ui.components

/**
 * Shared component from the build-android-material3 skill (ServerReset/build-good-android-apps).
 * Vendor-copy into your app: change the package line. Ported from BLOO
 * (ServerReset/Bloo MorphButtonCore/MorphChrome + MorphControls): press/active
 * morphs corner percent pill 50% -> 28% and container -> active color on soft
 * springs, resting shape remembered, ripple clipped to the morphing shape,
 * optional BorderStroke drawn in the chrome, semantics on the outer box.
 * Pair with PressGrowBox.kt (same interactionSource) for BLOO's growth +
 * morph press feedback together. MorphIconButton is the icon-only form
 * (transparent or tonal-filled, required description). Under
 * LocalReduceMotion the morph snaps (1ms).
 */

import androidx.compose.animation.core.Spring
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt

/**
 * BLOO's morphing press chrome (`MorphButtonCore`/`MorphChrome` in
 * ServerReset/Bloo), ported condensed: the clickable half is a background
 * layer under stable content. On press (or when [active]) the corner percent
 * morphs pill 50% → 28% on a soft spring (damping 0.82, StiffnessLow) and the
 * fill animates container → active color; the resting shape is a remembered
 * instance so an idle button never dirties its clip layer. Semantics (role +
 * labeled click) live on the outer box; the chrome clears its own.
 * Pair with [PressGrowBox] (same interactionSource) for BLOO's full
 * growth + morph press feedback.
 */
@Composable
fun MorphButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    active: Boolean = false,
    containerColor: Color = MaterialTheme.colorScheme.primary,
    activeContainerColor: Color = containerColor,
    disabledContainerColor: Color? = null,
    border: BorderStroke? = null,
    contentColor: Color = MaterialTheme.colorScheme.onPrimary,
    pillCornerPercent: Float = 50f,
    morphedCornerPercent: Float = 28f,
    contentPadding: PaddingValues = PaddingValues(horizontal = 24.dp, vertical = 10.dp),
    interactionSource: MutableInteractionSource? = null,
    content: @Composable RowScope.() -> Unit,
) {
    val interaction = interactionSource ?: remember { MutableInteractionSource() }
    Box(
        modifier = modifier.semantics(mergeDescendants = true) {
            role = Role.Button
            if (!enabled) disabled() else onClick { onClick(); true }
        },
        contentAlignment = Alignment.Center,
    ) {
        MorphChrome(
            active = active,
            interactionSource = interaction,
            pillCornerPercent = pillCornerPercent,
            morphedCornerPercent = morphedCornerPercent,
            containerColor = containerColor,
            activeContainerColor = activeContainerColor,
            disabledContainerColor = disabledContainerColor,
            border = border,
            enabled = enabled,
            onClick = onClick,
        )
        Row(
            modifier = Modifier.padding(contentPadding),
            horizontalArrangement = androidx.compose.foundation.layout.Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            CompositionLocalProvider(LocalContentColor provides contentColor) {
                content()
            }
        }
    }
}

/**
 * BLOO MorphIconButton: an icon-only [MorphButton] — press morph feedback
 * with no ripple dependency. [description] is required: an icon has no
 * words of its own.
 */
@Composable
fun MorphIconButton(
    onClick: () -> Unit,
    description: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
    filled: Boolean = false,
    border: BorderStroke? = null,
    content: @Composable RowScope.() -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    MorphButton(
        onClick = onClick,
        modifier = modifier
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .semantics(mergeDescendants = true) { contentDescription = description },
        enabled = enabled,
        interactionSource = interactionSource,
        containerColor = if (filled) scheme.secondaryContainer else Color.Transparent,
        activeContainerColor = if (filled) scheme.secondaryContainer else Color.Transparent,
        border = border ?: if (filled) BorderStroke(1.dp, scheme.outline.copy(alpha = 0.18f)) else null,
        contentColor = if (filled) scheme.onSecondaryContainer else LocalContentColor.current,
        contentPadding = PaddingValues(0.dp),
    ) { content() }
}

@Composable
private fun BoxScope.MorphChrome(
    active: Boolean,
    interactionSource: MutableInteractionSource,
    pillCornerPercent: Float,
    morphedCornerPercent: Float,
    containerColor: Color,
    activeContainerColor: Color,
    disabledContainerColor: Color?,
    border: BorderStroke?,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    val pressed by interactionSource.collectIsPressedAsState()
    // Reduced motion: the morph snaps instead of springing (BLOO RollingGlyph pattern).
    val reduceMotion = LocalReduceMotion.current
    val morph by animateFloatAsState(
        targetValue = if (active || pressed) 1f else 0f,
        animationSpec = if (reduceMotion) androidx.compose.animation.core.tween(1) else spring(dampingRatio = 0.82f, stiffness = Spring.StiffnessLow),
        label = "morphProgress",
    )
    val cornerPercent = (pillCornerPercent + (morphedCornerPercent - pillCornerPercent) * morph).roundToInt()
    val restingShape = remember(pillCornerPercent) {
        androidx.compose.foundation.shape.RoundedCornerShape(percent = pillCornerPercent.roundToInt())
    }
    val shape: Shape = if (morph == 0f) restingShape else androidx.compose.foundation.shape.RoundedCornerShape(percent = cornerPercent)
    val fill by animateColorAsState(
        targetValue = when {
            !enabled && disabledContainerColor != null -> disabledContainerColor
            active -> activeContainerColor
            else -> containerColor
        },
        animationSpec = if (reduceMotion) androidx.compose.animation.core.tween(1) else spring(stiffness = Spring.StiffnessMediumLow),
        label = "morphBg",
    )
    Box(
        Modifier
            .matchParentSize()
            .clip(shape)
            .background(color = fill, shape = shape)
            .then(if (border != null) Modifier.border(border.width, border.brush, shape) else Modifier)
            .combinedClickable(
                interactionSource = interactionSource,
                indication = ripple(),
                enabled = enabled,
                role = Role.Button,
                onClick = onClick,
            )
            .clearAndSetSemantics {},
    )
}
