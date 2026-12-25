package com.lordreset.fnb58.ui.components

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
import androidx.compose.foundation.layout.size
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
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
fun MorphButton(onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true, active: Boolean = false, containerColor: Color = MaterialTheme.colorScheme.primary, activeContainerColor: Color = containerColor, disabledContainerColor: Color? = null, border: BorderStroke? = null, contentColor: Color = MaterialTheme.colorScheme.onPrimary, pillCornerPercent: Float = 50f, morphedCornerPercent: Float = 28f, contentPadding: PaddingValues = PaddingValues(horizontal = Space.Loose, vertical = Space.Compact), interactionSource: MutableInteractionSource? = null, content: @Composable RowScope.() -> Unit) = MorphButtonBackend(onClick = onClick, modifier = modifier, enabled = enabled, active = active, containerColor = containerColor, activeContainerColor = activeContainerColor, disabledContainerColor = disabledContainerColor, border = border, contentColor = contentColor, pillCornerPercent = pillCornerPercent, morphedCornerPercent = morphedCornerPercent, contentPadding = contentPadding, interactionSource = interactionSource, content = content)

/**
 * BLOO MorphIconButton: an icon-only [MorphButton] — press morph feedback
 * with no ripple dependency. [description] is required: an icon has no
 * words of its own.
 */
@Composable
fun MorphIconButton(onClick: () -> Unit, description: String, modifier: Modifier = Modifier, enabled: Boolean = true, interactionSource: MutableInteractionSource = remember { MutableInteractionSource() }, filled: Boolean = false, danger: Boolean = false, border: BorderStroke? = null, content: @Composable RowScope.() -> Unit,) = MorphIconButtonBackend(onClick = onClick, description = description, modifier = modifier, enabled = enabled, interactionSource = interactionSource, filled = filled, danger = danger, border = border, content = content)

/** What a tap on an armed-delete control does (pure, tested). */
enum class ConfirmGateAction { ARM, CONFIRM }

/** First tap arms, second tap (while armed) confirms (BLOO rememberConfirmArm gate). */
fun confirmGateAction(armed: Boolean): ConfirmGateAction =
    if (armed) ConfirmGateAction.CONFIRM else ConfirmGateAction.ARM

/**
 * Stable holder for the two-tap confirm gate (BLOO SharedUi ConfirmArm):
 * [arm] arms it; callers act on `if (armed) confirm() else arm()`.
 */
data class ConfirmArm(val armed: Boolean, val arm: () -> Unit)

/**
 * Two-tap confirm gate (BLOO): the first tap arms, a second within
 * [resetMillis] confirms, and the gate auto-disarms after [resetMillis].
 * Put the action behind it instead of a dialog for small removable things.
 */
@Composable
fun rememberConfirmArm(resetMillis: Long = 4000L) : ConfirmArm = rememberConfirmArmBackend(resetMillis = resetMillis)

/**
 * The delete button every removable thing uses (BLOO ArmedDeleteButton):
 * a bin, and a second tap to confirm — the first arms it and turns it the
 * deny red, so a mis-aimed tap removes nothing. [name] is what it deletes,
 * for the spoken label; the arm resets itself after a moment.
 */
@Composable
fun ArmedDeleteButton(name: String, onConfirm: () -> Unit, modifier: Modifier = Modifier, glyphSize: androidx.compose.ui.unit.Dp = Space.Wide) = ArmedDeleteButtonBackend(name = name, onConfirm = onConfirm, modifier = modifier, glyphSize = glyphSize)

@Composable
private fun BoxScope.MorphChrome(active: Boolean, interactionSource: MutableInteractionSource, pillCornerPercent: Float, morphedCornerPercent: Float, containerColor: Color, activeContainerColor: Color, disabledContainerColor: Color?, border: BorderStroke?, enabled: Boolean, onClick: () -> Unit,) = MorphChromeBackend(active = active, interactionSource = interactionSource, pillCornerPercent = pillCornerPercent, morphedCornerPercent = morphedCornerPercent, containerColor = containerColor, activeContainerColor = activeContainerColor, disabledContainerColor = disabledContainerColor, border = border, enabled = enabled, onClick = onClick)

// Backends: the bodies behind the one-line presets above.

@Composable
fun MorphButtonBackend(onClick: () -> Unit, modifier: Modifier, enabled: Boolean, active: Boolean, containerColor: Color, activeContainerColor: Color, disabledContainerColor: Color?, border: BorderStroke?, contentColor: Color, pillCornerPercent: Float, morphedCornerPercent: Float, contentPadding: PaddingValues, interactionSource: MutableInteractionSource?, content: @Composable RowScope.() -> Unit) {
    val interaction = interactionSource ?: remember { MutableInteractionSource() }
    val touch = rememberTouch()
    Box(
        modifier = modifier.semantics(mergeDescendants = true) {
            role = Role.Button
            if (!enabled) { touch(Touch.REJECT); disabled() } else onClick { touch(Touch.SELECT); onClick(); true }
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
            CompositionLocalProvider(LocalContentColor provides if (enabled) contentColor else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f)) {
                content()
            }
        }
    }
}

@Composable
fun rememberConfirmArmBackend(resetMillis: Long) : ConfirmArm {
    var armed by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(false) }
    androidx.compose.runtime.LaunchedEffect(armed) {
        if (armed) {
            kotlinx.coroutines.delay(resetMillis)
            armed = false
        }
    }
    return ConfirmArm(armed = armed, arm = { armed = true })
}

@Composable
fun ArmedDeleteButtonBackend(name: String, onConfirm: () -> Unit, modifier: Modifier, glyphSize: androidx.compose.ui.unit.Dp) {
    val touch = rememberTouch()
    val confirm = rememberConfirmArm()
    MorphIconButton(
        onClick = { if (confirmGateAction(confirm.armed) == ConfirmGateAction.CONFIRM) { touch(Touch.CONFIRM); onConfirm() } else { touch(Touch.TICK); confirm.arm() } },
        description = if (confirm.armed) "Confirm delete $name" else "Delete $name",
        modifier = modifier,
        filled = confirm.armed,
        danger = confirm.armed,
    ) {
        androidx.compose.material3.Icon(
            painterResource(com.lordreset.fnb58.core.R.drawable.ic_delete),
            contentDescription = null,
            modifier = Modifier.size(glyphSize),
            tint = if (confirm.armed) MaterialTheme.colorScheme.error else LocalContentColor.current,
        )
    }
}

// Backends: the bodies behind the one-line presets above.

@Composable
fun MorphIconButtonBackend(onClick: () -> Unit, description: String, modifier: Modifier, enabled: Boolean, interactionSource: MutableInteractionSource, filled: Boolean, danger: Boolean, border: BorderStroke?, content: @Composable RowScope.() -> Unit) {
    val scheme = MaterialTheme.colorScheme
    MorphButton(
        onClick = onClick,
        modifier = modifier
            .defaultMinSize(minWidth = Space.Broad, minHeight = Space.Broad)
            .semantics(mergeDescendants = true) { contentDescription = description },
        enabled = enabled,
        interactionSource = interactionSource,
        containerColor = if (filled) (if (danger) scheme.errorContainer else scheme.secondaryContainer) else Color.Transparent,
        activeContainerColor = if (filled) (if (danger) scheme.errorContainer else scheme.secondaryContainer) else Color.Transparent,
        border = border ?: if (filled) BorderStroke(Space.Hairline, scheme.outline.copy(alpha = 0.18f)) else null,
        contentColor = if (filled) (if (danger) scheme.onErrorContainer else scheme.onSecondaryContainer) else LocalContentColor.current,
        contentPadding = PaddingValues(Space.None),
    ) { content() }
}

// Backends: the bodies behind the one-line presets above.

@Composable
private fun BoxScope.MorphChromeBackend(active: Boolean, interactionSource: MutableInteractionSource, pillCornerPercent: Float, morphedCornerPercent: Float, containerColor: Color, activeContainerColor: Color, disabledContainerColor: Color?, border: BorderStroke?, enabled: Boolean, onClick: () -> Unit) {
    val pressed by interactionSource.collectIsPressedAsState()
    // Reduced motion: the morph snaps instead of springing (BLOO RollingGlyph pattern).
    val reduceMotion = LocalReduceMotion.current
    val morph by animateFloatAsState(
        targetValue = if (active || pressed) 1f else 0f,
        animationSpec = if (reduceMotion) androidx.compose.animation.core.tween(Timing.INSTANT) else MaterialTheme.motionScheme.fastSpatialSpec<Float>(),
        label = "morphProgress",
    )
    val cornerPercent = (pillCornerPercent + (morphedCornerPercent - pillCornerPercent) * morph).roundToInt()
    val restingShape = remember(pillCornerPercent) {
        androidx.compose.foundation.shape.RoundedCornerShape(percent = pillCornerPercent.roundToInt())
    }
    val shape: Shape = if (morph == 0f) restingShape else androidx.compose.foundation.shape.RoundedCornerShape(percent = cornerPercent)
    val fill by animateColorAsState(
        targetValue = when {
            // M3 disabled container token when no explicit disabled color:
            // without this a disabled button renders identical to enabled.
            !enabled -> disabledContainerColor ?: MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f)
            active -> activeContainerColor
            else -> containerColor
        },
        animationSpec = if (reduceMotion) androidx.compose.animation.core.tween(Timing.INSTANT) else MaterialTheme.motionScheme.fastEffectsSpec<androidx.compose.ui.graphics.Color>(),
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
