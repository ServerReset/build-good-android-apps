package com.lordreset.fnb58.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.border
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.progressSemantics
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.AwaitPointerEventScope
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.PointerInputChange
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChanged
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * A hand-drawn slider with elastic edges (BLOO `AnimatedSlider`/`EdgeBounce`,
 * condensed): the track stretches past either end with a rubber band while
 * the reported value stays clamped, the thumb springs (or snaps under
 * reduced motion) onto its step on release, step dots swell near the held
 * thumb, and keyboard/screen-reader control follows the same settle path.
 * [steps] is the number of intermediate positions (M3 semantics: 0 = free).
 * [onSettle] fires once per settle (after the final [onValueChange]) for
 * commit-on-release sites; [onStepTick] fires crossing each step mid-drag.
 */

/** Elastic travel budget at an edge, as a fraction of the value span (BLOO EdgeOverscrollFraction). */
const val EdgeOverscrollFraction = 0.07f

/** How far past a hard limit a dragged value may travel, given the overshoot (BLOO rubberBand). Pure, tested. */
fun rubberBand(extra: Float, limit: Float) : Float = rubberBandBackend(extra = extra, limit = limit)

/**
 * Quantizes [v] to the nearest of `steps + 1` equal increments across
 * [range] (0 steps = plain clamp). Pure, tested.
 */
fun snapToStep(v: Float, range: ClosedFloatingPointRange<Float>, steps: Int) : Float = snapToStepBackend(v = v, range = range, steps = steps)

private const val SliderFillTail = 0.82f
private const val SliderGlow = 0.38f

@Composable
fun AnimatedSlider(value: Float, onValueChange: (Float) -> Unit, valueRange: ClosedFloatingPointRange<Float>, steps: Int, modifier: Modifier = Modifier, accent: Color = androidx.compose.material3.MaterialTheme.colorScheme.primary, inactiveColor: Color = androidx.compose.material3.MaterialTheme.colorScheme.surfaceContainerHighest, reduceMotion: Boolean = LocalReduceMotion.current, onStepTick: () -> Unit = {}, onSettle: () -> Unit = {}, enabled: Boolean = true) = AnimatedSliderBackend(value = value, onValueChange = onValueChange, valueRange = valueRange, steps = steps, modifier = modifier, accent = accent, inactiveColor = inactiveColor, reduceMotion = reduceMotion, onStepTick = onStepTick, onSettle = onSettle, enabled = enabled)

/**
 * Tap-vs-horizontal-drag gesture (BLOO TapOrDrag): a press that lifts without
 * moving sideways is a tap (run with the press it began on); sideways past
 * [slop] and dominating vertical claims the drag; a mostly-vertical press is
 * left to scrolling and nothing runs.
 */
private suspend fun AwaitPointerEventScope.awaitTapOrHorizontalDrag(
    down: PointerInputChange,
    slop: Float,
    onTap: (PointerInputChange) -> Unit,
    onDragStart: (PointerInputChange) -> Unit,
    onDrag: (PointerInputChange) -> Unit,
    onDragEnd: () -> Unit,
) {
    var claimed = false
    var lift: PointerInputChange? = null
    while (true) {
        val change = awaitPointerEvent().changes.firstOrNull { it.id == down.id } ?: break
        if (!change.pressed) {
            lift = change
            break
        }
        if (!claimed) {
            val dx = abs(change.position.x - down.position.x)
            val dy = abs(change.position.y - down.position.y)
            when {
                dx > slop && dx >= dy -> {
                    claimed = true
                    change.consume()
                    onDragStart(change)
                }
                dy > slop -> return
            }
        } else if (change.positionChanged()) {
            change.consume()
            onDrag(change)
        }
    }
    when {
        claimed -> onDragEnd()
        lift != null -> {
            lift.consume()
            onTap(down)
        }
    }
}

/**
 * What each end of a slider means, under it (BLOO SliderEnds, condensed: plain
 * single-line Text instead of RevealText). A null end fades away and the other
 * keeps its place via the weighted spacer. Under reduced motion there is no
 * fade - labels simply are or are not there.
 */
@Composable
fun SliderEnds(start: String?, end: String?, modifier: Modifier = Modifier) = SliderEndsBackend(start = start, end = end, modifier = modifier)

// Backends: the bodies behind the one-line presets above.

@Composable
fun AnimatedSliderBackend(value: Float, onValueChange: (Float) -> Unit, valueRange: ClosedFloatingPointRange<Float>, steps: Int, modifier: Modifier, accent: Color, inactiveColor: Color, reduceMotion: Boolean, onStepTick: () -> Unit, onSettle: () -> Unit, enabled: Boolean) {
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    // The long-lived gesture block must call the CURRENT callbacks: a stale
    // callback once silently undid a change made since.
    val currentOnValueChange by rememberUpdatedState(onValueChange)
    val currentOnStepTick by rememberUpdatedState(onStepTick)
    val touch = rememberTouch()
    val currentOnSettle by rememberUpdatedState(onSettle)
    val currentReduceMotion by rememberUpdatedState(reduceMotion)
    val dotOnActive = androidx.compose.material3.MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.7f)
    val dotOnInactive = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
    // Measured via onSizeChanged; needed to turn a touch x into a fraction of the track.
    var widthPx by remember { mutableFloatStateOf(0f) }

    // The thumb's rendered position: snapTo during a drag, a settle spring after release.
    // Read only in the Canvas so frames don't recompose.
    val anim = remember { Animatable(value) }
    var dragging by remember { mutableStateOf(false) }
    var prevStep by remember { mutableFloatStateOf(snapToStep(value, valueRange, steps)) }
    // Set synchronously inside settleTo, before any suspension, so the value
    // effect cannot snapTo the target before the bounce starts.
    var settling by remember { mutableStateOf(false) }
    var settleJob by remember { mutableStateOf<kotlinx.coroutines.Job?>(null) }

    // An outside value change (a preset, fine buttons) bounces the thumb there.
    LaunchedEffect(value) {
        if (!dragging && !settling && anim.value != value) {
            if (currentReduceMotion) anim.snapTo(value)
            else anim.animateTo(value, animationSpec = Feel.STANDARD.spring())
        }
    }

    // 0 at rest, 1 while held: the thumb narrows, glows, and nearby dots swell.
    val press by animateFloatAsState(
        targetValue = if (dragging) 1f else 0f,
        animationSpec = motion(Feel.EXPRESSIVE),
        label = "sliderPress",
    )
    val thumbH = 44.dp
    val edgePadPx = with(density) { Space.Trim.toPx() }

    fun rawForX(x: Float): Float {
        val travel = (widthPx - 2 * edgePadPx).coerceAtLeast(1f)
        val frac = (x - edgePadPx) / travel
        return valueRange.start + frac * (valueRange.endInclusive - valueRange.start)
    }

    fun trackTo(x: Float) {
        val raw = rawForX(x)
        val span = (valueRange.endInclusive - valueRange.start)
        // Past either end the handle rubber-bands and the track stretches with
        // it; the reported value stays clamped inside the range.
        val over = span * EdgeOverscrollFraction
        val visual = when {
            raw < valueRange.start -> valueRange.start - rubberBand(valueRange.start - raw, over)
            raw > valueRange.endInclusive -> valueRange.endInclusive + rubberBand(raw - valueRange.endInclusive, over)
            else -> raw
        }
        scope.launch { anim.snapTo(visual) }
        val clamped = raw.coerceIn(valueRange.start, valueRange.endInclusive)
        val s = snapToStep(clamped, valueRange, steps)
        if (steps > 0 && s != prevStep) {
            touch(Touch.TICK)
            currentOnStepTick()
            prevStep = s
        }
        // Free-flow during drag; the snapped step is applied on settle.
        currentOnValueChange(clamped)
    }

    // Commits the step-snapped [target], then springs (or snaps) the thumb there.
    fun settleTo(target: Float) {
        prevStep = target
        settling = true
        // onValueChange before onSettle: callers read the last value inside onSettle.
        currentOnValueChange(target)
        currentOnSettle()
        settleJob?.cancel()
        settleJob = scope.launch {
            try {
                if (currentReduceMotion) {
                    anim.snapTo(target)
                } else {
                    anim.animateTo(target, animationSpec = Feel.STANDARD.spring())
                }
            } finally {
                settling = false
            }
        }
    }

    // Keyboard: focusable with a ring; arrows move a step, Home/End go to the
    // ends, PageUp/Down a tenth of the steps.
    val focusSource = remember { MutableInteractionSource() }
    val focused by focusSource.collectIsFocusedAsState()
    fun nudge(by: Int) {
        val oneStep = (valueRange.endInclusive - valueRange.start) / (steps + 1)
        val moved = (value + oneStep * by).coerceIn(valueRange.start, valueRange.endInclusive)
        settleTo(snapToStep(moved, valueRange, steps))
    }

    Box(
        modifier
            .fillMaxWidth()
            .height(thumbH)
            .then(if (focused) Modifier.border(Space.Tiny, accent, RoundedCornerShape(thumbH / 2)) else Modifier)
            .then(if (enabled) Modifier.pointerHoverIcon(PointerIcon.Hand) else Modifier)
            .focusable(enabled, focusSource)
            .onKeyEvent { event ->
                if (!enabled || event.type != KeyEventType.KeyDown) return@onKeyEvent false
                when (event.key) {
                    Key.DirectionRight, Key.DirectionUp -> nudge(1)
                    Key.DirectionLeft, Key.DirectionDown -> nudge(-1)
                    Key.PageUp -> nudge(((steps + 1) / 10).coerceAtLeast(1))
                    Key.PageDown -> nudge(-((steps + 1) / 10).coerceAtLeast(1))
                    Key.MoveHome -> settleTo(snapToStep(valueRange.start, valueRange, steps))
                    Key.MoveEnd -> settleTo(snapToStep(valueRange.endInclusive, valueRange, steps))
                    else -> return@onKeyEvent false
                }
                true
            }
            .onSizeChanged { widthPx = it.width.toFloat() }
            // Tap-vs-drag: a press becomes a drag only once horizontal movement
            // passes touch slop and dominates vertical movement; a mostly
            // vertical press is left to scrolling.
            .pointerInput(valueRange, steps, enabled) {
                if (!enabled) return@pointerInput
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    awaitTapOrHorizontalDrag(
                        down = down,
                        slop = viewConfiguration.touchSlop,
                        onTap = { settleTo(snapToStep(rawForX(it.position.x), valueRange, steps)) },
                        onDragStart = { dragging = true; trackTo(it.position.x) },
                        onDrag = { trackTo(it.position.x) },
                        onDragEnd = { dragging = false; settleTo(snapToStep(anim.value, valueRange, steps)) },
                    )
                }
            }
            // The logical value, not anim.value: assistive tech announces the stepped value.
            .progressSemantics(value, valueRange, steps)
            .semantics {
                if (enabled) setProgress { target ->
                    settleTo(snapToStep(target, valueRange, steps))
                    true
                }
            },
    ) {
        // Hand-drawn each frame from anim.value read in draw scope, so dragging
        // repaints without recomposing.
        Canvas(Modifier.fillMaxWidth().height(thumbH)) {
            val span = (valueRange.endInclusive - valueRange.start).coerceAtLeast(0.001f)
            val frac = (anim.value - valueRange.start) / span
            val thumbW = Space.Cozy
            val halfThumb = thumbW.toPx() / 2f
            val padPx = edgePadPx
            val travel = (size.width - 2 * padPx).coerceAtLeast(0f)
            val thumbX = padPx + travel * frac
            val cy = size.height / 2f
            val th = Space.Trim.toPx()
            val top = cy - th / 2f
            val radius = CornerRadius(th / 2f)
            // Inactive track the full width (the fill stretches over it).
            drawRoundRect(inactiveColor, topLeft = Offset(0f, top), size = Size(size.width, th), cornerRadius = radius)
            // The filled stretch from the track's start to the thumb, with a
            // fading tail away from the thumb.
            val fillLeft = 0f
            val fillRight = thumbX
            if (fillRight - fillLeft > 0.5f) {
                clipRect(left = fillLeft, top = 0f, right = fillRight, bottom = size.height) {
                    drawRoundRect(
                        Brush.horizontalGradient(
                            listOf(accent.copy(alpha = SliderFillTail), accent),
                            startX = fillLeft,
                            endX = fillRight.coerceAtLeast(fillLeft + 1f),
                        ),
                        topLeft = Offset(0f, top),
                        size = Size(size.width, th),
                        cornerRadius = radius,
                    )
                }
            }
            if (steps > 0) {
                val n = steps + 2
                val rPx = 2.5.dp.toPx()
                // A crowded slider draws every k-th dot so the track never
                // turns into a dotted line.
                val every = ((n * (rPx * 5f)) / size.width.coerceAtLeast(1f)).toInt().coerceAtLeast(1)
                for (i in 0 until n) {
                    if (i % every != 0 && i != n - 1) continue
                    val tf = i.toFloat() / (n - 1)
                    val x = padPx + travel * tf
                    if (abs(x - thumbX) < halfThumb + Space.Snug.toPx()) continue
                    // Near the held thumb the dots swell.
                    val near = (1f - abs(x - thumbX) / (padPx * 4f)).coerceIn(0f, 1f)
                    val onFill = x >= fillLeft && x <= fillRight
                    drawCircle(if (onFill) dotOnActive else dotOnInactive, rPx * (1f + 0.7f * near * press), Offset(x, cy))
                }
            }
            // A glow under the thumb while held, then the thumb narrowing as pressed.
            if (press > 0.01f) {
                drawCircle(
                    Brush.radialGradient(
                        listOf(accent.copy(alpha = SliderGlow * press), Color.Transparent),
                        center = Offset(thumbX, cy),
                        radius = 30.dp.toPx(),
                    ),
                    radius = 30.dp.toPx(),
                    center = Offset(thumbX, cy),
                )
            }
            val twPx = thumbW.toPx() * (1f - 0.25f * press)
            drawRoundRect(
                accent,
                topLeft = Offset(thumbX - twPx / 2f, -Space.Tiny.toPx() * press),
                size = Size(twPx, size.height + Space.Snug.toPx() * press),
                cornerRadius = CornerRadius(twPx / 2f),
            )
        }
    }
}

@Composable
fun SliderEndsBackend(start: String?, end: String?, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    val style = MaterialTheme.typography.bodySmall
    Row(modifier.fillMaxWidth()) {
        if (LocalReduceMotion.current) {
            if (start != null) Text(start, style = style, color = colors.onSurfaceVariant, maxLines = 1)
            Spacer(Modifier.weight(1f))
            if (end != null) Text(end, style = style, color = colors.onSurfaceVariant, maxLines = 1)
        } else {
            AnimatedVisibility(start != null, enter = fadeIn(), exit = fadeOut()) {
                Text(start.orEmpty(), style = style, color = colors.onSurfaceVariant, maxLines = 1)
            }
            Spacer(Modifier.weight(1f))
            AnimatedVisibility(end != null, enter = fadeIn(), exit = fadeOut()) {
                Text(end.orEmpty(), style = style, color = colors.onSurfaceVariant, maxLines = 1)
            }
        }
    }
}

// Backends: the bodies behind the one-line presets above.

fun rubberBandBackend(extra: Float, limit: Float) : Float {
    if (extra <= 0f || limit <= 0f) return 0f
    return limit * (1f - 1f / (1f + extra / limit))
}

fun snapToStepBackend(v: Float, range: ClosedFloatingPointRange<Float>, steps: Int) : Float {
    if (steps <= 0) return v.coerceIn(range.start, range.endInclusive)
    val inc = (range.endInclusive - range.start) / (steps + 1)
    // A zero-span range has one position (dividing by a zero increment gives NaN, and NaN.roundToInt() throws).
    if (inc <= 0f) return range.start
    val snapped = range.start + (v - range.start).div(inc).roundToInt() * inc
    return snapped.coerceIn(range.start, range.endInclusive)
}
