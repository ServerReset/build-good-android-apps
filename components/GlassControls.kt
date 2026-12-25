package com.lordreset.fnb58.ui.components

import com.lordreset.fnb58.ui.theme.StudioShape

import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.drawText
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.runtime.derivedStateOf
import androidx.compose.ui.layout.layout
import dev.chrisbanes.haze.hazeSource
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.lordreset.fnb58.core.R
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.roundToInt

// ---- Pure maths (all tested) --------------------------------------------------

/** How far the lens stretches along its travel at [velocity] (slots per second): 1 at rest, 1.28 at most. */
fun lensStretch(velocity: Float): Float = 1f + (abs(velocity) / 40f).coerceAtMost(0.28f)

/** Which of [count] equal slots a touch at [x] falls in. */
fun slotAt(x: Float, width: Float, count: Int, rtl: Boolean = false) : Int = slotAtBackend(x = x, width = width, count = count, rtl = rtl)

/** Value under a pointer at [fraction] of the track, snapped to [steps] inner stops (0 = continuous). */
fun trackValue(fraction: Float, range: ClosedFloatingPointRange<Float>, steps: Int = 0) : Float = trackValueBackend(fraction = fraction, range = range, steps = steps)

/** Where [value] sits in [range], 0..1; an empty range reads as 0. */
fun trackFraction(value: Float, range: ClosedFloatingPointRange<Float>) : Float = trackFractionBackend(value = value, range = range)

// ---- Buttons ------------------------------------------------------------------

/** A tone as a solid button: these sit ON glass, so they are never glass themselves. */
@Composable
private fun buttonColors(tone: GlassTone) : Pair<Color, Color> = buttonColorsBackend(tone = tone)

/**
 * The button. One look everywhere: tonal, a pill at rest, a rounded box under
 * the finger. Use PROMINENT once per screen, for the thing people came to do.
 */
@Composable
fun GlassButton(label: String, onClick: () -> Unit, modifier: Modifier = Modifier, @DrawableRes icon: Int? = null, tone: GlassTone = GlassTone.REGULAR, enabled: Boolean = true,) = GlassButtonBackend(label = label, onClick = onClick, modifier = modifier, icon = icon, tone = tone, enabled = enabled)

/** A round glass control with one icon. [label] is what TalkBack says; it is never optional. */
@Composable
fun GlassIconButton(@DrawableRes icon: Int, label: String, onClick: () -> Unit, modifier: Modifier = Modifier, size: Dp = GlassMetrics.Control, tone: GlassTone = GlassTone.REGULAR, enabled: Boolean = true, badge: Int? = null, shape: RoundedCornerShape = GlassPill,) = GlassIconButtonBackend(icon = icon, label = label, onClick = onClick, modifier = modifier, size = size, tone = tone, enabled = enabled, badge = badge, shape = shape)

/** The count bubble that rides on glass controls. */
@Composable
internal fun GlassBadge(count: Int?, modifier: Modifier = Modifier) = GlassBadgeBackend(count = count, modifier = modifier)

/** Several related actions sharing one piece of glass, split by hairlines of space rather than borders. */
@Composable
fun GlassButtonCluster(actions: List<GlassAction>, modifier: Modifier = Modifier, tone: GlassTone = GlassTone.REGULAR) = GlassButtonClusterBackend(actions = actions, modifier = modifier, tone = tone)

@Composable
internal fun GlassClusterItem(action: GlassAction, modifier: Modifier = Modifier) = GlassClusterItemBackend(action = action, modifier = modifier)

@Composable
private fun Modifier.selectableAction(action: GlassAction, interaction: MutableInteractionSource): Modifier =
    this.then(
        Modifier
            .clickableNoRipple(interaction, action.enabled, action.onClick)
            .semantics { contentDescription = action.label },
    )

@Composable
internal fun Modifier.clickableNoRipple(interaction: MutableInteractionSource, enabled: Boolean = true, onClick: () -> Unit,) : Modifier = clickableNoRippleBackend(interaction = interaction, enabled = enabled, onClick = onClick)

/** A filter or a suggestion: a tonal pill that fills with the accent and squares off when chosen, so shape says it as well as colour. */
@Composable
fun GlassChip(label: String, selected: Boolean, onSelectedChange: (Boolean) -> Unit, modifier: Modifier = Modifier, @DrawableRes icon: Int? = null,) = GlassChipBackend(label = label, selected = selected, onSelectedChange = onSelectedChange, modifier = modifier, icon = icon)

// ---- The lens: one moving highlight shared by segmented controls and tab bars ----

/** Draws the travelling lens: accent glass with a sheen, a foot shade and its own lit rim. */
internal fun DrawScope.drawLens(left: Float, top: Float, w: Float, h: Float, color: Color, lit: Float = 1f) = drawLensBackend(left = left, top = top, w = w, h = h, color = color, lit = lit)

/**
 * Equal slots under one liquid lens. Tap a slot, or drag the lens: it follows
 * the finger, stretches with speed and settles on the nearest slot.
 */
@Composable
internal fun LiquidSelector(count: Int, selected: Int, onSelect: (Int) -> Unit, lensColor: Color, modifier: Modifier = Modifier, inset: Dp = Space.Snug, indicator: DpSize? = null, slot: @Composable BoxScope.(index: Int, active: Boolean) -> Unit,) = LiquidSelectorBackend(count = count, selected = selected, onSelect = onSelect, lensColor = lensColor, modifier = modifier, inset = inset, indicator = indicator, slot = slot)

/** Each option's share of the track: the one under the highlight stretches to [ratio] and the rest squash. [pos] may sit between two. */
fun segmentWeights(count: Int, pos: Float, ratio: Float): FloatArray =
    FloatArray(count) { 1f + (ratio - 1f) * (1f - abs(pos - it)).coerceAtLeast(0f) }

/** How much wider the chosen option is than the others. */
fun segmentStretch(count: Int): Float = when { count <= 2 -> 1.6f; count == 3 -> 1.5f; count == 4 -> 1.35f; else -> 1.2f }

/** Widths filling [free]: by weight, but never narrower than the words need while there is room for them all. */
fun segmentWidths(free: Float, weights: FloatArray, naturals: FloatArray) : FloatArray = segmentWidthsBackend(free = free, weights = weights, naturals = naturals)

/** Pick one of a few. The chosen one stretches, the rest make room; tap, or drag the highlight along. */
@Composable
fun GlassSegmented(options: List<String>, selected: Int, onSelect: (Int) -> Unit, modifier: Modifier = Modifier, @DrawableRes icons: List<Int>? = null,) = GlassSegmentedBackend(options = options, selected = selected, onSelect = onSelect, modifier = modifier, icons = icons)

/** The lit pill behind a chosen option: tinted glass with a sheen from the top, a little shade at the foot and a bright rim. */
private fun DrawScope.drawLitPill(left: Float, width: Float, color: Color) = drawLitPillBackend(left = left, width = width, color = color)

// ---- Switch, stepper, sliders ----------------------------------------------------

/** On/off. The thumb grows as it crosses. */
@Composable
fun GlassSwitch(checked: Boolean, onCheckedChange: (Boolean) -> Unit, label: String, modifier: Modifier = Modifier, enabled: Boolean = true) = GlassSwitchBackend(checked = checked, onCheckedChange = onCheckedChange, label = label, modifier = modifier, enabled = enabled)

/** The switch as a picture, for a row that is itself the control. */
@Composable
internal fun SwitchFace(checked: Boolean, modifier: Modifier = Modifier, pressed: Boolean = false) = SwitchFaceBackend(checked = checked, modifier = modifier, pressed = pressed)

/** A small count with minus and plus on one pill. Ends disable themselves. */
@Composable
fun GlassStepper(value: Int, onValueChange: (Int) -> Unit, label: String, modifier: Modifier = Modifier, range: IntRange = 0..99) = GlassStepperBackend(value = value, onValueChange = onValueChange, label = label, modifier = modifier, range = range)

/** Shared slider behaviour: tap, drag, arrow keys and TalkBack all move the same value. */
@Composable
internal fun Modifier.trackInput(value: Float, onValueChange: (Float) -> Unit, range: ClosedFloatingPointRange<Float>, steps: Int, label: String, valueText: String, enabled: Boolean, vertical: Boolean, interaction: MutableInteractionSource, onOver: (Float) -> Unit = {}, onHeld: (Boolean) -> Unit,) : Modifier = trackInputBackend(value = value, onValueChange = onValueChange, range = range, steps = steps, label = label, valueText = valueText, enabled = enabled, vertical = vertical, interaction = interaction, onOver = onOver, onHeld = onHeld)

/** The slider. A bar for a handle that narrows and glows while held, a fill that fades away from it, stops that swell as it passes, ends that give. */
@Composable
fun GlassSlider(value: Float, onValueChange: (Float) -> Unit, label: String, modifier: Modifier = Modifier, range: ClosedFloatingPointRange<Float> = 0f..1f, steps: Int = 0, enabled: Boolean = true, valueText: String = "${(trackFraction(value, range) * 100).roundToInt()}%", wavy: Boolean = false, accent: Color = MaterialTheme.colorScheme.primary, fillFrom: Float? = null, laneBrush: Brush? = null,) = GlassSliderBackend(value = value, onValueChange = onValueChange, label = label, modifier = modifier, range = range, steps = steps, enabled = enabled, valueText = valueText, wavy = wavy, accent = accent, fillFrom = fillFrom, laneBrush = laneBrush)

/** The tall control-centre level (brightness, volume): the whole tile is the track. */
@Composable
fun GlassLevel(value: Float, onValueChange: (Float) -> Unit, @DrawableRes icon: Int, label: String, modifier: Modifier = Modifier, enabled: Boolean = true,) = GlassLevelBackend(value = value, onValueChange = onValueChange, icon = icon, label = label, modifier = modifier, enabled = enabled)

/** Glass or Material: the one choice to offer in an app's settings. */
@Composable
fun GlassLookPicker(glass: Boolean, onGlassChange: (Boolean) -> Unit, modifier: Modifier = Modifier) =
    GlassSegmented(listOf(if (isLargeType()) "Glass" else "Liquid glass", "Material"), if (glass) 0 else 1, { onGlassChange(it == 0) }, modifier,
        // At large type the words need the room the icons take.
        icons = if (isLargeType()) emptyList() else listOf(R.drawable.ic_liquid_glass, R.drawable.ic_auto_awesome))

// Backends: the bodies behind the one-line presets above.

@Composable
private fun buttonColorsBackend(tone: GlassTone) : Pair<Color, Color> {
    val c = MaterialTheme.colorScheme
    return when (tone) {
        GlassTone.PROMINENT -> c.primary to c.onPrimary
        GlassTone.DANGER -> c.errorContainer to c.onErrorContainer
        GlassTone.ACCENT -> c.tertiaryContainer to c.onTertiaryContainer
        else -> c.secondaryContainer to c.onSecondaryContainer
    }
}

@Composable
internal fun GlassBadgeBackend(count: Int?, modifier: Modifier) {
    if (count == null || count <= 0) return
    Box(
        modifier
            .defaultMinSize(18.dp, 18.dp)
            .background(MaterialTheme.colorScheme.error, GlassPill)
            .padding(horizontal = 5.dp),
        contentAlignment = Alignment.Center,
    ) {
        CappedType { Text("\u200E" + badgeText(count), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onError, maxLines = 1) }
    }
}

@Composable
fun GlassButtonClusterBackend(actions: List<GlassAction>, modifier: Modifier, tone: GlassTone) {
    GlassPanel(style = glass(GlassPill, tone), modifier = modifier) {
        Row(Modifier.padding(horizontal = Space.Snug)) {
            actions.forEach { GlassClusterItem(it) }
        }
    }
}

@Composable
internal fun GlassClusterItemBackend(action: GlassAction, modifier: Modifier) {
    val interaction = remember { MutableInteractionSource() }
    val focused by interaction.collectIsFocusedAsState()
    val pressed by interaction.collectIsPressedAsState()
    // The held one takes a little room from the others, as in an M3 Expressive button group.
    val wide by animateDpAsState(if (pressed) 60.dp else GlassMetrics.Control, motion(Feel.QUICK), label = "clusterWide")
    Box(
        modifier
            .size(wide.coerceAtLeast(GlassMetrics.Control), GlassMetrics.Control)
            .liquidPress(interaction, GlassPill, grow = 0.10f)
            .selectableAction(action, interaction)
            .focusRing(focused, GlassPill),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painterResource(action.icon), null, Modifier.size(22.dp),
            tint = LocalContentColor.current.copy(alpha = if (action.enabled) 1f else 0.38f),
        )
        GlassBadge(action.badge, Modifier.align(Alignment.TopEnd).padding(Space.Snug))
    }
}

@Composable
fun GlassSwitchBackend(checked: Boolean, onCheckedChange: (Boolean) -> Unit, label: String, modifier: Modifier, enabled: Boolean) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val focused by interaction.collectIsFocusedAsState()
    val touch = rememberTouch()
    Box(
        modifier
            .graphicsLayer { alpha = if (enabled) 1f else 0.42f }
            .toggleable(checked, interaction, null, enabled, Role.Switch) { touch(if (it) Touch.ON else Touch.OFF); onCheckedChange(it) }
            .semantics { contentDescription = label }
            .defaultMinSize(GlassMetrics.Control, GlassMetrics.Control),
        contentAlignment = Alignment.Center,
    ) { SwitchFace(checked, Modifier.focusRing(focused, GlassPill), pressed) }
}

@Composable
internal fun SwitchFaceBackend(checked: Boolean, modifier: Modifier, pressed: Boolean) {
    val c = MaterialTheme.colorScheme
    val at by animateFloatAsState(if (checked) 1f else 0f, motion(Feel.EXPRESSIVE), label = "switchAt")
    val wide by animateFloatAsState(if (pressed) 1f else 0f, motion(Feel.QUICK), label = "switchWide")
    val track by animateColorAsState(if (checked) c.primary else c.secondaryContainer, motion(Feel.FADE), label = "switchTrack")
    val thumb by animateColorAsState(if (checked) c.onPrimary else c.onSurfaceVariant, motion(Feel.FADE), label = "switchThumb")
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val morph = rememberMorph(androidx.compose.material3.MaterialShapes.Circle, androidx.compose.material3.MaterialShapes.Cookie7Sided)
    val tick = remember { androidx.compose.ui.graphics.Path() }
    Box(
        modifier.size(52.dp, Space.Airy).clip(GlassPill).background(track).border(Space.Hairline, c.outline.copy(alpha = if (checked) 0.18f else 0.5f), GlassPill).drawBehind {
            val f = at.coerceIn(0f, 1.15f)
            // The dot rolls across and blooms on the way; pressing swells it.
            val d = 18.dp.toPx() + Space.Small.toPx() * f + 3.dp.toPx() * wide
            val from = Space.Roomy.toPx(); val to = size.width - Space.Roomy.toPx()
            val x = (from + (to - from) * at.coerceIn(-0.06f, 1.06f)).let { if (rtl) size.width - it else it }
            translate(x - d / 2, size.height / 2 - d / 2) {
                drawOutline(MorphShape(morph, f, 150f * at * if (rtl) -1f else 1f).createOutline(Size(d, d), layoutDirection, this), thumb)
                val t = ((f - 0.45f) / 0.55f).coerceIn(0f, 1f)
                if (t > 0f) {
                    tick.rewind(); tick.moveTo(d * 0.31f, d * 0.52f); tick.lineTo(d * 0.45f, d * 0.65f); tick.lineTo(d * 0.45f + d * 0.25f * t, d * 0.65f - d * 0.29f * t)
                    drawPath(tick, track.copy(alpha = t), style = Stroke(d * 0.10f, cap = androidx.compose.ui.graphics.StrokeCap.Round, join = androidx.compose.ui.graphics.StrokeJoin.Round))
                }
            }
        },
    )
}

@Composable
fun GlassStepperBackend(value: Int, onValueChange: (Int) -> Unit, label: String, modifier: Modifier, range: IntRange) {
    GlassPanel(style = GlassRole.PILL, modifier = modifier, elevation = 3.dp) {
        Row(
            Modifier.padding(horizontal = Space.Snug).semantics { stateDescription = "$label $value" },
            verticalAlignment = Alignment.CenterVertically,
        ) {
            GlassClusterItem(
                GlassAction(R.drawable.ic_remove, "Decrease $label", value > range.first) {
                    onValueChange((value - 1).coerceIn(range))
                },
            )
            RollingNumber(
                value = value.toString(),
                style = MaterialTheme.typography.titleMedium,
                color = LocalContentColor.current,
                modifier = Modifier.widthIn(min = Space.Airy),
            )
            GlassClusterItem(
                GlassAction(R.drawable.ic_add, "Increase $label", value < range.last) {
                    onValueChange((value + 1).coerceIn(range))
                },
            )
        }
    }
}

// Backends: the bodies behind the one-line presets above.

@Composable
internal fun LiquidSelectorBackend(count: Int, selected: Int, onSelect: (Int) -> Unit, lensColor: Color, modifier: Modifier, inset: Dp, indicator: DpSize?, slot: @Composable BoxScope.(index: Int, active: Boolean) -> Unit) {
    if (count <= 0) return
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val scope = rememberCoroutineScope()
    val calm = LocalReduceMotion.current
    val glass = glassOn()
    val pos = rememberDragSpring(selected.coerceIn(0, count - 1).toFloat(), count)
    val lift = remember { Animatable(0f) }
    var size by remember { mutableStateOf(IntSize.Zero) }
    var dragging by remember { mutableStateOf(false) }
    val touch = rememberTouch()
    val onPick by rememberUpdatedState(onSelect)
    val pick: (Int) -> Unit = { i -> touch(Touch.SELECT); onPick(i) }
    LaunchedEffect(selected, count, dragging) {
        if (dragging) return@LaunchedEffect
        val to = selected.coerceIn(0, count - 1).toFloat()
        pos.settle(to, if (calm) snap() else Feel.EXPRESSIVE.spring())
    }
    val active = pos.target.roundToInt().coerceIn(0, count - 1)
    // While it moves, the highlight is a real drop of glass: the labels it passes bend at its rim.
    val under = dev.chrisbanes.haze.rememberHazeState()
    val alive by remember { derivedStateOf { lift.value > 0.02f || abs(pos.velocity) > 0.4f } }
    val fluid = glass && !calm && LocalPowerTier.current == PowerTier.LIQUID
    Box(modifier) {
    Row(
        Modifier
            .fillMaxSize()
            .then(if (fluid) Modifier.hazeSource(under) else Modifier)
            .selectableGroup()
            .onSizeChanged { size = it }
            .draggable(
                rememberDraggableState { dx ->
                    if (size.width > 0) {
                        val step = dx / (size.width.toFloat() / count) * if (rtl) -1 else 1
                        pos.dragBy(step, -0.12f, count - 1 + 0.12f)
                    }
                },
                Orientation.Horizontal,
                onDragStarted = {
                    dragging = true
                    if (!calm) scope.launch { lift.animateTo(1f, Feel.QUICK.spring()) }
                },
                onDragStopped = {
                    val to = pos.value.roundToInt().coerceIn(0, count - 1)
                    dragging = false
                    if (to != selected) pick(to)
                    scope.launch { lift.animateTo(0f, Feel.STANDARD.spring()) }
                },
            )
            .drawBehind {
                val pad = inset.toPx()
                val lit = if (glass) 1f else 0f
                val slotW = (this.size.width - 2 * pad) / count
                val at = if (rtl) count - 1 - pos.value else pos.value
                val stretch = if (calm) 1f else lensStretch(pos.velocity)
                val grow = lift.value * 3.dp.toPx()
                val w = (indicator?.width?.toPx() ?: slotW) * stretch + grow * 2
                val tall = indicator?.height?.toPx() ?: (this.size.height - 2 * pad)
                val h = tall / (1f + (stretch - 1f) * 0.45f) + grow * 2
                val cx = pad + slotW * (at + 0.5f)
                val cy = if (indicator == null) this.size.height / 2 else pad + tall / 2 + Space.Snug.toPx()
                drawLens(cx - w / 2, cy - h / 2, w, h, lensColor, lit)
            }
            .padding(inset),
    ) {
        repeat(count) { i ->
            val interaction = remember { MutableInteractionSource() }
            val focused by interaction.collectIsFocusedAsState()
            Box(
                Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    // Not clipped: a badge may hang over its slot's round corner.
                    .selectable(i == selected, interaction, indication = null, role = Role.Tab) { pick(i) }
                    .focusRing(focused, GlassPill),
                contentAlignment = Alignment.Center,
            ) { slot(i, i == active) }
        }
    }
    if (fluid && alive) {
        LiquidDrop(
            under,
            Modifier.layout { m, con ->
                val pad = inset.toPx()
                val slotW = (con.maxWidth - 2 * pad) / count
                val stretch = lensStretch(pos.velocity)
                val w = (slotW * stretch + Space.Snug.toPx()).roundToInt().coerceIn(1, con.maxWidth)
                val h = (con.maxHeight - Space.Snug.toPx()).roundToInt().coerceAtLeast(1)
                val at = if (rtl) count - 1 - pos.value else pos.value
                val p = m.measure(androidx.compose.ui.unit.Constraints.fixed(w, h))
                layout(con.maxWidth, con.maxHeight) { p.place((pad + slotW * (at + 0.5f) - w / 2f).roundToInt(), ((con.maxHeight - h) / 2f).roundToInt()) }
            },
        )
    }
    }
}

@Composable
fun GlassSliderBackend(value: Float, onValueChange: (Float) -> Unit, label: String, modifier: Modifier, range: ClosedFloatingPointRange<Float>, steps: Int, enabled: Boolean, valueText: String, wavy: Boolean, accent: Color, fillFrom: Float?, laneBrush: Brush?) {
    val c = MaterialTheme.colorScheme
    val calm = LocalReduceMotion.current
    val swell by animateFloatAsState(if (wavy) 1f else 0f, motion(Feel.BROAD), label = "sliderWave")
    val phase = if (wavy && !calm) rememberInfiniteTransition(label = "wave").animateFloat(0f, 1f, infiniteRepeatable(tween(Timing.BEAT, easing = LinearEasing)), label = "wavePhase") else null
    val interaction = remember { MutableInteractionSource() }
    val focused by interaction.collectIsFocusedAsState()
    var held by remember { mutableStateOf(false) }
    var over by remember { mutableFloatStateOf(0f) }
    val lift by animateFloatAsState(if (held) 1f else 0f, motion(Feel.QUICK), label = "sliderLift")
    val at by animateFloatAsState(trackFraction(value, range), if (held && steps == 0) snap() else motion(Feel.STANDARD), label = "sliderAt")
    val pull by animateFloatAsState(over, if (held) snap() else motion(Feel.EXPRESSIVE), label = "sliderPull")
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val lane = LocalContentColor.current.copy(alpha = 0.13f)
    val tail = accent.copy(alpha = 0.72f)
    val dotOn = if (accent == c.primary) c.onPrimary.copy(alpha = 0.7f) else Color.White.copy(alpha = 0.7f)
    val dotOff = c.onSurfaceVariant.copy(alpha = 0.55f)
    val bubble = rememberMorph(androidx.compose.material3.MaterialShapes.Cookie9Sided, androidx.compose.material3.MaterialShapes.Cookie9Sided)
    val measurer = androidx.compose.ui.text.rememberTextMeasurer()
    val bubbleStyle = MaterialTheme.typography.titleMedium.solid()
    val bubbleInk = if (accent == c.primary) c.onPrimary else if (accent.luminance() > 0.35f) Color.Black else Color.White
    Box(
        modifier
            .fillMaxWidth()
            .height(GlassMetrics.Control)
            .graphicsLayer { alpha = if (enabled) 1f else 0.42f }
            // Drawn left to right and mirrored whole; trackInput mirrors the touch itself.
            .drawBehind { scale(if (rtl) -1f else 1f, 1f) {
                val pad = Space.Trim.toPx()
                val travel = (size.width - 2 * pad).coerceAtLeast(1f)
                // Gives like rubber: the further you pull, the less it moves.
                val give = pull / (1f + 6f * abs(pull)) * 0.5f * 80.dp.toPx()
                val x = pad + travel * at + give
                val y = size.height / 2
                val left = minOf(0f, give)
                val right = maxOf(size.width, size.width + give)
                val wave = swell.coerceIn(0f, 1f)
                val th = Space.Trim.toPx() - Space.Small.toPx() * wave - minOf(Space.Snug.toPx(), abs(give) * 0.25f)
                val r = CornerRadius(th / 2)
                val base = laneBrush ?: androidx.compose.ui.graphics.SolidColor(lane)
                val from = if (fillFrom == null) left else pad + travel * trackFraction(fillFrom, range)
                val a = minOf(from, x)
                val b = maxOf(from, x)
                if (wave < 0.01f) {
                    drawRoundRect(base, Offset(left, y - th / 2), Size(right - left, th), r)
                    if (b - a > 1f) clipRect(a, 0f, b, size.height) {
                        drawRoundRect(Brush.horizontalGradient(if (x >= from) listOf(tail, accent) else listOf(accent, tail), a, b), Offset(left, y - th / 2), Size(right - left, th), r)
                    }
                } else {
                    drawRoundRect(base, Offset(x, y - th / 2), Size((right - x).coerceAtLeast(0f), th), r)
                    val len = 30.dp.toPx()
                    val amp = 5.dp.toPx() * swell * (1f - lift)
                    val turn = (phase?.value ?: 0f) * 2f * kotlin.math.PI.toFloat()
                    val path = androidx.compose.ui.graphics.Path()
                    var px = th / 2
                    while (px <= x) {
                        // Flat at both ends so the wave grows out of the track.
                        val py = y + amp * minOf(1f, px / len, (x - px) / len) * kotlin.math.sin(px / len * 2f * kotlin.math.PI.toFloat() - turn)
                        if (path.isEmpty) path.moveTo(px, py) else path.lineTo(px, py)
                        px += Space.Tiny.toPx()
                    }
                    drawPath(path, accent, style = Stroke(th, cap = androidx.compose.ui.graphics.StrokeCap.Round, join = androidx.compose.ui.graphics.StrokeJoin.Round))
                }
                if (steps > 0) for (i in 0..steps + 1) {
                    val sx = pad + travel * i / (steps + 1f)
                    if (abs(sx - x) < Space.Small.toPx()) continue
                    val near = (1f - abs(sx - x) / (pad * 4f)).coerceIn(0f, 1f)
                    drawCircle(if (sx in a..b) dotOn else dotOff, 2.5.dp.toPx() * (1f + 0.7f * near * lift), Offset(sx, y))
                }
                if (lift > 0.01f) drawCircle(Brush.radialGradient(listOf(accent.copy(alpha = 0.38f * lift.coerceIn(0f, 1f)), Color.Transparent), Offset(x, y), 30.dp.toPx()), 30.dp.toPx(), Offset(x, y))
                val tw = Space.Cozy.toPx() * (1f - 0.25f * lift)
                val tall = Space.Gap.toPx() + Space.Cozy.toPx() * lift
                drawRoundRect(accent, Offset(x - tw / 2, y - tall / 2), Size(tw, tall), CornerRadius(tw / 2))
            } }
            .drawBehind {
                // Held, the number rides up out of the handle in a turning cookie. Never mirrored: it is text.
                if (lift < 0.02f) return@drawBehind
                val pad = Space.Trim.toPx(); val f = if (rtl) 1f - at else at
                val words = measurer.measure(valueText, bubbleStyle, maxLines = 1)
                val d = maxOf(58.dp.toPx(), words.size.width + 26.dp.toPx()) * lift.coerceIn(0f, 1.2f)
                val mid = Offset(pad + (size.width - 2 * pad) * f, size.height / 2 - 26.dp.toPx() - d / 2)
                translate(mid.x - d / 2, mid.y - d / 2) { drawOutline(MorphShape(bubble, 0f, 200f * at).createOutline(Size(d, d), layoutDirection, this), accent) }
                if (lift > 0.6f) drawText(words, bubbleInk, Offset(mid.x - words.size.width / 2f, mid.y - words.size.height / 2f), alpha = ((lift - 0.6f) / 0.4f).coerceIn(0f, 1f))
            }
            .trackInput(value, onValueChange, range, steps, label, valueText, enabled, false, interaction, { over = it }) { held = it }
            .focusRing(focused, GlassPill),
    )
}

// Backends: the bodies behind the one-line presets above.

@Composable
fun GlassButtonBackend(label: String, onClick: () -> Unit, modifier: Modifier, icon: Int?, tone: GlassTone, enabled: Boolean) {
    val c = MaterialTheme.colorScheme
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val focused by interaction.collectIsFocusedAsState()
    val morph by animateFloatAsState(if (pressed && enabled) 1f else 0f, motion(Feel.EXPRESSIVE), label = "buttonMorph")
    val (fill, ink) = buttonColors(tone)
    val shape = RoundedCornerShape((50f - 22f * morph).roundToInt().coerceIn(0, 50))
    val face by animateColorAsState(if (enabled) fill else c.onSurface.copy(alpha = 0.06f), motion(Feel.FADE), label = "buttonFill")
    Box(
        modifier
            .defaultMinSize(minHeight = 52.dp)
            .graphicsLayer { scaleX = 1f + minOf(0.05f, Space.Compact.toPx() / size.width.coerceAtLeast(1f)) * morph }
            .clip(shape)
            .background(face)
            .then(if (tone == GlassTone.PROMINENT && enabled) Modifier else Modifier.border(Space.Hairline, c.outline.copy(alpha = 0.18f), shape))
            .clickable(interaction, androidx.compose.material3.ripple(), enabled, role = Role.Button, onClick = onClick)
            .focusRing(focused, shape),
        contentAlignment = Alignment.Center,
    ) {
        CompositionLocalProvider(LocalContentColor provides if (enabled) ink else c.onSurface.copy(alpha = 0.38f)) {
            Row(
                Modifier.padding(horizontal = 22.dp, vertical = Space.Medium),
                horizontalArrangement = Arrangement.spacedBy(Space.Compact),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (icon != null) Icon(painterResource(icon), null, Modifier.size(Space.Wide))
                Text(label, style = MaterialTheme.typography.titleSmall.solid(), fontWeight = FontWeight.SemiBold, maxLines = if (isLargeType()) 2 else 1, overflow = TextOverflow.Ellipsis, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
            }
        }
    }
}

@Composable
fun GlassIconButtonBackend(icon: Int, label: String, onClick: () -> Unit, modifier: Modifier, size: Dp, tone: GlassTone, enabled: Boolean, badge: Int?, shape: RoundedCornerShape) {
    Box(modifier) {
        GlassPanel(style = glass(shape, tone), modifier = Modifier.requiredSize(maxOf(size, GlassMetrics.Control)), onClick = onClick, enabled = enabled, contentDescription = if (badge != null && badge > 0) "$label, $badge new" else label) { Icon(painterResource(icon), null, Modifier.size(size * 0.46f)) }
        GlassBadge(badge, Modifier.align(Alignment.TopEnd))
    }
}

@Composable
fun GlassChipBackend(label: String, selected: Boolean, onSelectedChange: (Boolean) -> Unit, modifier: Modifier, icon: Int?) {
    val c = MaterialTheme.colorScheme
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val focused by interaction.collectIsFocusedAsState()
    val morph by animateFloatAsState(if (selected || pressed) 1f else 0f, motion(Feel.EXPRESSIVE), label = "chipMorph")
    val fill by animateColorAsState(if (selected) c.primary else c.secondaryContainer, motion(Feel.FADE), label = "chipFill")
    val ink by animateColorAsState(if (selected) c.onPrimary else c.onSecondaryContainer, motion(Feel.FADE), label = "chipInk")
    val shape = RoundedCornerShape((50f - 22f * morph).roundToInt().coerceIn(0, 50))
    Row(
        modifier
            .defaultMinSize(minHeight = GlassMetrics.Control)
            .clip(shape)
            .background(fill)
            .then(if (selected) Modifier else Modifier.border(Space.Hairline, c.outline.copy(alpha = 0.18f), shape))
            .toggleable(selected, interaction, androidx.compose.material3.ripple(), role = Role.Checkbox, onValueChange = onSelectedChange)
            .focusRing(focused, shape)
            .padding(horizontal = 18.dp, vertical = Space.Small),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) Icon(painterResource(icon), null, Modifier.padding(end = Space.Small).size(18.dp), tint = ink)
        Text(label, style = MaterialTheme.typography.titleSmall.solid(), fontWeight = FontWeight.SemiBold, color = ink, maxLines = 1, softWrap = false)
    }
}

@Composable
fun GlassSegmentedBackend(options: List<String>, selected: Int, onSelect: (Int) -> Unit, modifier: Modifier, icons: List<Int>?) {
    if (options.isEmpty()) return
    val c = MaterialTheme.colorScheme
    val n = options.size
    val calm = LocalReduceMotion.current
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val touch = rememberTouch()
    val onPick by rememberUpdatedState(onSelect)
    val pick: (Int) -> Unit = { i -> touch(Touch.SELECT); onPick(i) }
    val now by rememberUpdatedState(selected)
    val pos = rememberDragSpring(selected.coerceIn(0, n - 1).toFloat(), n)
    var dragging by remember { mutableStateOf(false) }
    LaunchedEffect(selected, n, dragging) { if (!dragging) pos.settle(selected.coerceIn(0, n - 1).toFloat(), if (calm) snap() else Feel.EXPRESSIVE.spring()) }
    val widths = remember(n) { FloatArray(n) }
    val lit = pos.target.roundToInt().coerceIn(0, n - 1)
    GlassPanel(style = GlassRole.PILL, modifier = modifier.fillMaxWidth(), elevation = 3.dp) {
        androidx.compose.ui.layout.Layout(
            content = {
                options.forEachIndexed { i, text ->
                    val interaction = remember { MutableInteractionSource() }
                    val focused by interaction.collectIsFocusedAsState()
                    val ink by animateColorAsState(if (i == lit) c.onPrimary else c.onSurfaceVariant, motion(Feel.FADE), label = "segInk")
                    Row(
                        Modifier.selectable(i == selected, interaction, indication = null, role = Role.Tab) { pick(i) }.focusRing(focused, GlassPill).padding(horizontal = Space.Trim),
                        horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically,
                    ) {
                        icons?.getOrNull(i)?.let { Icon(painterResource(it), null, Modifier.padding(end = Space.Small).size(18.dp), tint = ink) }
                        CappedType(if (n > 3) 1.15f else 1.4f) { Text(text, style = MaterialTheme.typography.titleSmall.solid(), fontWeight = if (i == lit) FontWeight.SemiBold else FontWeight.Medium, color = ink, maxLines = 1, overflow = TextOverflow.Ellipsis) }
                    }
                }
            },
            modifier = Modifier
                .padding(Space.Snug)
                .selectableGroup()
                .draggable(
                    rememberDraggableState { dx ->
                        // One option's travel is the average width, so the highlight keeps up with the finger.
                        val step = (widths.sum() / n).coerceAtLeast(1f)
                        pos.dragBy(dx / step * if (rtl) -1 else 1, -0.14f, n - 1 + 0.14f)
                    },
                    Orientation.Horizontal,
                    onDragStarted = { dragging = true },
                    onDragStopped = {
                        val to = pos.value.roundToInt().coerceIn(0, n - 1)
                        dragging = false
                        if (to != now) pick(to)
                    },
                )
                .drawBehind {
                    val g = Space.Snug.toPx()
                    val p = pos.value
                    fun left(i: Int): Float { var x = 0f; for (k in 0 until i) x += widths[k] + g; return x }
                    val i = p.toInt().coerceIn(0, n - 1)
                    val j = (i + 1).coerceAtMost(n - 1)
                    val f = (p - i).coerceIn(0f, 1f)
                    // Past an end it leans out a little and springs back.
                    val lean = (if (p < 0f) p else (p - (n - 1)).coerceAtLeast(0f)) * 26.dp.toPx()
                    val l = left(i) + (left(j) - left(i)) * f + lean
                    val w = widths[i] + (widths[j] - widths[i]) * f
                    drawLitPill(if (rtl) size.width - l - w else l, w, c.primary)
                },
        ) { slots, con ->
            val g = Space.Snug.roundToPx()
            val h = maxOf(Space.Broad.roundToPx(), slots.maxOf { it.maxIntrinsicHeight(Constraints.Infinity) })
            val free = (con.maxWidth - g * (n - 1)).toFloat()
            segmentWidths(free, segmentWeights(n, pos.value, segmentStretch(n)), FloatArray(n) { slots[it].maxIntrinsicWidth(h).toFloat() }).copyInto(widths)
            val placed = slots.mapIndexed { i, m -> m.measure(Constraints.fixed(widths[i].toInt().coerceAtLeast(0), h)) }
            layout(con.maxWidth, h) {
                var x = 0f
                placed.forEachIndexed { i, p -> p.placeRelative(x.roundToInt(), 0); x += widths[i] + g }
            }
        }
    }
}

@Composable
fun GlassLevelBackend(value: Float, onValueChange: (Float) -> Unit, icon: Int, label: String, modifier: Modifier, enabled: Boolean) {
    val c = MaterialTheme.colorScheme
    val interaction = remember { MutableInteractionSource() }
    val focused by interaction.collectIsFocusedAsState()
    var held by remember { mutableStateOf(false) }
    val swell by animateFloatAsState(if (held) 1f else 0f, motion(Feel.EXPRESSIVE), label = "levelSwell")
    val at by animateFloatAsState(value.coerceIn(0f, 1f), if (held) androidx.compose.animation.core.snap() else motion(Feel.STANDARD), label = "levelAt")
    val lag by animateFloatAsState(value.coerceIn(0f, 1f), motion(Feel.BROAD), label = "levelLag")
    val pool = remember { androidx.compose.ui.graphics.Path() }
    val shape = RoundedCornerShape(StudioShape.Hero)
    GlassPanel(style = glass(shape, GlassTone.REGULAR), modifier = modifier
            .defaultMinSize(72.dp, 160.dp)
            .graphicsLayer { scaleX = 1f + 0.03f * swell; scaleY = 1f + 0.03f * swell }
            .trackInput(value, onValueChange, 0f..1f, 0, label, "${(value * 100).roundToInt()}%", enabled, true, interaction) { held = it }
            .focusRing(focused, shape), enabled = enabled, contentAlignment = Alignment.BottomCenter) {
        Box(Modifier.matchParentSize().drawBehind {
            // It is a tank: the surface tips and rocks when the level moves, then settles.
            val top = size.height * (1f - at)
            val rock = ((lag - at) * size.height * 0.9f).coerceIn(-26.dp.toPx(), 26.dp.toPx())
            val still = 3.dp.toPx() * (1f - ((at - 0.94f) / 0.06f).coerceIn(0f, 1f))
            fun surface(lift: Float, flip: Float) {
                pool.rewind(); pool.moveTo(0f, size.height); pool.lineTo(0f, top - lift)
                for (k in 0..24) { val f = k / 24f; pool.lineTo(size.width * f, top - lift + (rock + still * flip) * kotlin.math.sin((f - 0.5f) * 2f * kotlin.math.PI.toFloat() * 0.8f)) }
                pool.lineTo(size.width, size.height); pool.close()
            }
            if (at <= 0f) return@drawBehind
            surface(5.dp.toPx(), -1f); drawPath(pool, c.primary.copy(alpha = 0.38f))
            surface(0f, 1f); drawPath(pool, Brush.verticalGradient(listOf(androidx.compose.ui.graphics.lerp(c.primary, c.primaryContainer, 0.42f), c.primary), top, size.height))
        })
        Icon(
            painterResource(icon), null,
            Modifier.padding(bottom = 18.dp).size(26.dp),
            tint = if (at > 0.2f) c.onPrimary else LocalContentColor.current,
        )
    }
}

// Backends: the bodies behind the one-line presets above.

fun slotAtBackend(x: Float, width: Float, count: Int, rtl: Boolean) : Int {
    if (count <= 0 || width <= 0f) return 0
    val i = (x / (width / count)).toInt().coerceIn(0, count - 1)
    return if (rtl) count - 1 - i else i
}

fun trackValueBackend(fraction: Float, range: ClosedFloatingPointRange<Float>, steps: Int) : Float {
    val f = fraction.coerceIn(0f, 1f)
    val snapped = if (steps > 0) (f * (steps + 1)).roundToInt() / (steps + 1f) else f
    return range.start + snapped * (range.endInclusive - range.start)
}

fun trackFractionBackend(value: Float, range: ClosedFloatingPointRange<Float>) : Float {
    val span = range.endInclusive - range.start
    return if (span <= 0f) 0f else ((value - range.start) / span).coerceIn(0f, 1f)
}

fun segmentWidthsBackend(free: Float, weights: FloatArray, naturals: FloatArray) : FloatArray {
    val need = naturals.sum()
    if (need >= free) return FloatArray(weights.size) { free * naturals[it] / need.coerceAtLeast(0.01f) }
    val out = FloatArray(weights.size)
    val pinned = BooleanArray(weights.size)
    repeat(weights.size) {
        val taken = weights.indices.filter { pinned[it] }.sumOf { naturals[it].toDouble() }.toFloat()
        val total = weights.indices.filter { !pinned[it] }.sumOf { weights[it].toDouble() }.toFloat().coerceAtLeast(0.01f)
        var again = false
        for (i in weights.indices) {
            out[i] = if (pinned[i]) naturals[i] else (free - taken) * weights[i] / total
            if (!pinned[i] && out[i] < naturals[i]) { pinned[i] = true; again = true }
        }
        if (!again) return out
    }
    return out
}

// Backends: the bodies behind the one-line presets above.

internal fun DrawScope.drawLensBackend(left: Float, top: Float, w: Float, h: Float, color: Color, lit: Float) {
    val r = CornerRadius(h / 2f)
    drawRoundRect(color, Offset(left, top), Size(w, h), r)
    drawRoundRect(
        Brush.verticalGradient(
            0f to Color.White.copy(alpha = 0.26f * lit),
            0.5f to Color.White.copy(alpha = 0f),
            1f to Color.Black.copy(alpha = 0.06f * lit),
            startY = top, endY = top + h,
        ),
        Offset(left, top), Size(w, h), r,
    )
    drawRoundRect(
        Brush.verticalGradient(
            listOf(Color.White.copy(alpha = 0.55f * lit), Color.White.copy(alpha = 0.10f * lit)),
            startY = top, endY = top + h,
        ),
        Offset(left, top), Size(w, h), r, style = Stroke(Space.Hairline.toPx()),
    )
}

private fun DrawScope.drawLitPillBackend(left: Float, width: Float, color: Color) {
    val r = CornerRadius(size.height / 2)
    val at = Offset(left, 0f)
    val s = Size(width.coerceAtLeast(0f), size.height)
    drawRoundRect(Brush.horizontalGradient(listOf(color.copy(alpha = 0.82f), color), left, left + width.coerceAtLeast(1f)), at, s, r)
    drawRoundRect(Brush.verticalGradient(0f to Color.White.copy(alpha = 0.22f), 0.55f to Color.Transparent, 1f to Color.Black.copy(alpha = 0.10f)), at, s, r)
    drawRoundRect(Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.55f), Color.White.copy(alpha = 0.12f))), at, s, r, style = Stroke(Space.Hairline.toPx()))
}

@Composable
internal fun Modifier.trackInputBackend(value: Float, onValueChange: (Float) -> Unit, range: ClosedFloatingPointRange<Float>, steps: Int, label: String, valueText: String, enabled: Boolean, vertical: Boolean, interaction: MutableInteractionSource, onOver: (Float) -> Unit, onHeld: (Boolean) -> Unit) : Modifier {
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val set by rememberUpdatedState(onValueChange)
    val now by rememberUpdatedState(value)
    var size by remember { mutableStateOf(IntSize.Zero) }
    var raw by remember { mutableFloatStateOf(0f) }
    // A press that turns into a drag is cancelled after the drag has begun, so the two are kept apart.
    val hold = remember { BooleanArray(2) }
    fun held(which: Int, on: Boolean) { hold[which] = on; onHeld(hold[0] || hold[1]) }
    fun fractionAt(p: Offset): Float = when {
        vertical -> 1f - p.y / size.height.coerceAtLeast(1)
        rtl -> 1f - p.x / size.width.coerceAtLeast(1)
        else -> p.x / size.width.coerceAtLeast(1)
    }
    val nudge = if (steps > 0) (range.endInclusive - range.start) / (steps + 1) else (range.endInclusive - range.start) / 20f
    return this
        .onSizeChanged { size = it }
        .semantics(mergeDescendants = true) {
            contentDescription = label
            stateDescription = valueText
            progressBarRangeInfo = ProgressBarRangeInfo(value.coerceIn(range), range, steps)
            if (!enabled) disabled()
            else setProgress { target ->
                val v = trackValue(trackFraction(target, range), range, steps)
                if (v == now) false else { set(v); true }
            }
        }
        .onKeyEvent { e ->
            if (!enabled || e.type != KeyEventType.KeyDown) return@onKeyEvent false
            val d = when (e.key) {
                Key.DirectionUp -> 1
                Key.DirectionDown -> -1
                Key.DirectionRight -> if (rtl) -1 else 1
                Key.DirectionLeft -> if (rtl) 1 else -1
                Key.MoveHome -> { set(range.start); return@onKeyEvent true }
                Key.MoveEnd -> { set(range.endInclusive); return@onKeyEvent true }
                else -> return@onKeyEvent false
            }
            set((now + d * nudge).coerceIn(range))
            true
        }
        .focusable(enabled, interaction)
        .then(
            if (!enabled) Modifier else Modifier
                .pointerInput(range, steps, vertical, rtl) {
                    detectTapGestures(
                        onPress = { held(0, true); tryAwaitRelease(); held(0, false) },
                        onTap = { set(trackValue(fractionAt(it), range, steps)) },
                    )
                }
                .draggable(
                    rememberDraggableState { d ->
                        val px = if (vertical) -d / size.height.coerceAtLeast(1) else d / size.width.coerceAtLeast(1) * if (rtl) -1 else 1
                        raw = (raw + px).coerceIn(-0.3f, 1.3f)
                        onOver(raw - raw.coerceIn(0f, 1f))
                        val v = trackValue(raw, range, steps)
                        if (v != now) set(v)
                    },
                    if (vertical) Orientation.Vertical else Orientation.Horizontal,
                    onDragStarted = { raw = trackFraction(now, range); held(1, true) },
                    onDragStopped = { onOver(0f); held(1, false) },
                ),
        )
}

// Backends: the bodies behind the one-line presets above.

@Composable
internal fun Modifier.clickableNoRippleBackend(interaction: MutableInteractionSource, enabled: Boolean, onClick: () -> Unit) : Modifier = clickable(
    interactionSource = interaction, indication = null, enabled = enabled, role = Role.Button, onClick = onClick,
)
