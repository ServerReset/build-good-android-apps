package com.lordreset.fnb58.ui.components

import com.lordreset.fnb58.ui.theme.StudioShape

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.ui.layout.Layout
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Text
import androidx.compose.material3.ToggleButton
import androidx.compose.runtime.Composable
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.IntrinsicMeasurable
import androidx.compose.ui.layout.IntrinsicMeasureScope
import androidx.compose.ui.layout.Measurable
import androidx.compose.ui.layout.MeasurePolicy
import androidx.compose.ui.layout.MeasureResult
import androidx.compose.ui.layout.MeasureScope
import androidx.compose.ui.layout.ParentDataModifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

/**
 * BLOO's expressive button group (ServerReset/Bloo `ExpressiveButtonGroup` +
 * `ExpressiveButtonGroupMath` + `expressivePressFraction` + `MorphButtonLabel`),
 * ported in single-line-per-break form: the pressed member takes extra width,
 * neighbours give up exactly that much across shared seams, and the group's
 * footprint never changes. Resting members carry a press reserve as the budget
 * a press squashes into. Lines wrap with balanced breaks when they do not fit,
 * and members drop to symbol-only (icon) when their line has no room for the
 * label — decided on a resting pass and held through presses, with hysteresis.
 */

/** How far a pressed member's width is driven, as a fraction of its basis. */
const val ExpressivePressGrowth = 0.42f

/** Resting slack per member, as a fraction of its content width, split across its seams. */
const val RestingPressReserve = 0.18f

private const val PressDamping = 0.88f
private val SymbolReturnMargin = Space.Loose
private val GlyphLabelGap = Space.Small

/**
 * 0 at rest, 1 fully pushed. Driven by the interaction stream (not a held
 * boolean) so a quick tap still runs the push to completion before release.
 */
@Composable
fun expressivePressFraction(interactionSource: InteractionSource, enabled: Boolean) : State<Float> = expressivePressFractionBackend(interactionSource = interactionSource, enabled = enabled)

/** Carries a child's live press fraction + fill weight to the group's measure policy. */
data class PressGrowthData(
    val pressFraction: () -> Float,
    val weight: Float,
) : ParentDataModifier {
    override fun Density.modifyParentData(parentData: Any?): Any = this@PressGrowthData
}

class PressGrowthGroupScope {
    @OptIn(ExperimentalMaterial3ExpressiveApi::class)
    @Composable
    fun toggleItem(
        checked: Boolean,
        label: String,
        onSelect: () -> Unit,
        weight: Float = 0f,
        enabled: Boolean = true,
        icon: (@Composable () -> Unit)? = null,
    ) {
        val interaction = remember { MutableInteractionSource() }
        val press by expressivePressFraction(interaction, enabled)
        val focused by interaction.collectIsFocusedAsState()
        ToggleButton(
            checked = checked,
            onCheckedChange = { if (it) onSelect() },
            enabled = enabled,
            interactionSource = interaction,
            modifier = Modifier.then(PressGrowthData(pressFraction = { press }, weight = weight))
                .focusRing(focused, androidx.compose.foundation.shape.RoundedCornerShape(StudioShape.Pill), enabled),
        ) {
            if (icon != null) {
                MorphLabel(icon = icon, label = label)
            } else {
                Text(label, maxLines = 1)
            }
        }
    }
}

/**
 * Glyph + label as one layout that drops the label when it lacks room
 * (BLOO `MorphButtonLabel`): maxIntrinsicWidth is glyph + gap + label,
 * minIntrinsicWidth is the glyph alone, so the group's symbol-only pass
 * (which reads min intrinsics) and this layout agree on compact widths.
 */
@Composable
private fun MorphLabel(icon: @Composable () -> Unit, label: String) = MorphLabelBackend(icon = icon, label = label)

private class PressGroupCache {
    var lines: List<IntArray>? = null
    var linesFor: Int = Int.MIN_VALUE
    val decided = HashMap<Int, BooleanArray>()
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun PressGrowthGroup(modifier: Modifier = Modifier, spacing: Dp = Space.Snug, lineSpacing: Dp = spacing, wrap: Boolean = true, collapseTogether: Boolean = false, verticalAlignment: Alignment.Vertical = Alignment.CenterVertically, content: @Composable PressGrowthGroupScope.() -> Unit,) = PressGrowthGroupBackend(modifier = modifier, spacing = spacing, lineSpacing = lineSpacing, wrap = wrap, collapseTogether = collapseTogether, verticalAlignment = verticalAlignment, content = content)

/** Shares [total] by weight; members whose content exceeds their share keep their basis. */
private fun waterFillShares(memberIdx: List<Int>, weights: FloatArray, basis: IntArray, total: Int, base: DoubleArray) = waterFillSharesBackend(memberIdx = memberIdx, weights = weights, basis = basis, total = total, base = base)

// --- Pure width math, ported from BLOO ExpressiveButtonGroupMath ---

internal fun seamPressReserve(memberIdx: List<Int>, basis: IntArray) : IntArray = seamPressReserveBackend(memberIdx = memberIdx, basis = basis)

internal fun redistributeForPress(memberIdx: List<Int>, base: DoubleArray, basis: IntArray, press: FloatArray,) : DoubleArray = redistributeForPressBackend(memberIdx = memberIdx, base = base, basis = basis, press = press)

internal fun clampLineToBudget(memberIdx: List<Int>, exact: DoubleArray, basis: IntArray, total: Int) = clampLineToBudgetBackend(memberIdx = memberIdx, exact = exact, basis = basis, total = total)

internal fun largestRemainderWidths(memberIdx: List<Int>, exact: DoubleArray, total: Int) : IntArray = largestRemainderWidthsBackend(memberIdx = memberIdx, exact = exact, total = total)

/** Which members show only their symbol on a line [room] wide: biggest savers drop first (BLOO). */
internal fun chooseSymbolOnly(memberIdx: List<Int>, full: IntArray, compact: IntArray, room: Int, margin: Int = 0,) : BooleanArray = chooseSymbolOnlyBackend(memberIdx = memberIdx, full = full, compact = compact, room = room, margin = margin)

/** Greedy line breaks, then balanced: same line count, break points moved so lines are as even as possible (BLOO). */
internal fun balancedLineBreaks(widths: IntArray, gap: Int, maxWidth: Int) : List<IntArray> = balancedLineBreaksBackend(widths = widths, gap = gap, maxWidth = maxWidth)

// Backends: the bodies behind the one-line presets above.

@Composable
fun expressivePressFractionBackend(interactionSource: InteractionSource, enabled: Boolean) : State<Float> {
    val anim = remember { Animatable(0f) }
    val isPressed = remember { mutableStateOf(false) }
    val isSettling = remember { mutableStateOf(false) }
    val tierNow = androidx.compose.runtime.rememberUpdatedState(LocalPowerTier.current)
    val reduceNow = androidx.compose.runtime.rememberUpdatedState(LocalReduceMotion.current)
    // Motion scheme specs are @Composable: hoist them out of the effect.
    val pressSpec = MaterialTheme.motionScheme.fastSpatialSpec<Float>()
    val finishMotionSpec = MaterialTheme.motionScheme.fastSpatialSpec<Float>()
    LaunchedEffect(interactionSource) {
        // Under the flat tier or reduced motion springs become plain tweens (BLOO gates).
        val calm = tierNow.value == PowerTier.FLAT || reduceNow.value
        val spec: androidx.compose.animation.core.AnimationSpec<Float> =
            if (calm) androidx.compose.animation.core.tween(Timing.PRESS) else pressSpec
        val finishSpec: androidx.compose.animation.core.AnimationSpec<Float> =
            if (calm) androidx.compose.animation.core.tween(Timing.PRESS) else finishMotionSpec
        val held = mutableSetOf<PressInteraction.Press>()
        var leg: Job? = null
        fun runTo(target: Float, finishPushFirst: Boolean) {
            leg?.cancel()
            leg = launch {
                if (target == 0f) isSettling.value = true
                try {
                    if (finishPushFirst && anim.value < 1f) {
                        anim.animateTo(1f, finishSpec)
                    }
                    anim.animateTo(target, spec)
                } finally {
                    if (target == 0f) isSettling.value = false
                }
            }
        }
        interactionSource.interactions.collect { interaction ->
            when (interaction) {
                is PressInteraction.Press -> {
                    held += interaction
                    isPressed.value = true
                    runTo(1f, finishPushFirst = false)
                }
                is PressInteraction.Release -> {
                    held -= interaction.press
                    if (held.isEmpty()) {
                        isPressed.value = false
                        runTo(0f, finishPushFirst = true)
                    }
                }
                is PressInteraction.Cancel -> {
                    held -= interaction.press
                    if (held.isEmpty()) {
                        isPressed.value = false
                        runTo(0f, finishPushFirst = true)
                    }
                }
                else -> {}
            }
        }
    }
    LaunchedEffect(enabled) {
        if (!enabled && !isPressed.value && !isSettling.value) anim.snapTo(0f)
    }
    return anim.asState()
}

@Composable
private fun MorphLabelBackend(icon: @Composable () -> Unit, label: String) {
    val gap = GlyphLabelGap
    Layout(
        content = {
            icon()
            val glyphColor = LocalContentColor.current
            Text(
                label,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Clip,
                color = glyphColor,
            )
        },
        measurePolicy = remember(gap) {
            object : MeasurePolicy {
                override fun MeasureScope.measure(measurables: List<Measurable>, constraints: Constraints): MeasureResult {
                    val gapPx = gap.roundToPx()
                    val free = constraints.copy(minWidth = 0, maxWidth = Constraints.Infinity, minHeight = 0)
                    val glyph = measurables[0].measure(free)
                    val text = measurables[1].measure(free)
                    if (constraints.maxWidth < glyph.width + gapPx + text.width) {
                        val w = glyph.width.coerceAtMost(constraints.maxWidth)
                        val h = maxOf(glyph.height, text.height)
                        return layout(w, h) {
                            glyph.place((w - glyph.width) / 2, (h - glyph.height) / 2)
                        }
                    }
                    val w = glyph.width + gapPx + text.width
                    val h = maxOf(glyph.height, text.height)
                    return layout(w, h) {
                        glyph.place(0, (h - glyph.height) / 2)
                        text.place(glyph.width + gapPx, (h - text.height) / 2)
                    }
                }

                override fun IntrinsicMeasureScope.minIntrinsicWidth(
                    measurables: List<IntrinsicMeasurable>,
                    height: Int,
                ): Int = measurables[0].maxIntrinsicWidth(height)

                override fun IntrinsicMeasureScope.maxIntrinsicWidth(
                    measurables: List<IntrinsicMeasurable>,
                    height: Int,
                ): Int = measurables[0].maxIntrinsicWidth(height) +
                    gap.roundToPx() +
                    measurables[1].maxIntrinsicWidth(height)

                override fun IntrinsicMeasureScope.minIntrinsicHeight(
                    measurables: List<IntrinsicMeasurable>,
                    width: Int,
                ): Int = measurables.maxOf { it.minIntrinsicHeight(width) }

                override fun IntrinsicMeasureScope.maxIntrinsicHeight(
                    measurables: List<IntrinsicMeasurable>,
                    width: Int,
                ): Int = measurables.maxOf { it.maxIntrinsicHeight(width) }
            }
        },
    )
}

// Backends: the bodies behind the one-line presets above.

@Composable
fun PressGrowthGroupBackend(modifier: Modifier, spacing: Dp, lineSpacing: Dp, wrap: Boolean, collapseTogether: Boolean, verticalAlignment: Alignment.Vertical, content: @Composable PressGrowthGroupScope.() -> Unit) {
    val density = LocalDensity.current
    val gapPx = with(density) { spacing.roundToPx() }
    val lineGapPx = with(density) { lineSpacing.roundToPx() }
    val returnMarginPx = with(density) { SymbolReturnMargin.roundToPx() }
    val cache = remember { PressGroupCache() }
    Layout(
        content = { PressGrowthGroupScope().content() },
        modifier = modifier,
        measurePolicy = { measurables: List<Measurable>, constraints: Constraints ->
            val n = measurables.size
            if (n == 0) return@Layout layout(0, 0) {}
            val memberIdx = measurables.indices.toList()
            val h = if (constraints.hasBoundedHeight) constraints.maxHeight else 0
            val basisFull = IntArray(n) { measurables[it].maxIntrinsicWidth(h).coerceAtLeast(0) }
            val compact = IntArray(n) { measurables[it].minIntrinsicWidth(h).coerceAtLeast(0) }
            val press = FloatArray(n) { i ->
                (measurables[i].parentData as? PressGrowthData)?.pressFraction?.invoke() ?: 0f
            }
            val weights = FloatArray(n) { i ->
                (measurables[i].parentData as? PressGrowthData)?.weight ?: 0f
            }
            val fillMode = weights.any { it > 0f }
            val resting = press.all { it == 0f }

            // Line breaks from resting (content + reserve) widths, balanced like BLOO.
            val maxW = if (constraints.hasBoundedWidth) constraints.maxWidth else Int.MAX_VALUE
            val natFull = IntArray(n) { i ->
                val reserve = seamPressReserve(memberIdx, basisFull)
                basisFull[i] + reserve[i]
            }
            val lines: List<IntArray> = if (!wrap || maxW == Int.MAX_VALUE) {
                listOf(IntArray(n) { it })
            } else if (cache.linesFor == maxW && cache.lines != null && cache.lines!!.sumOf { it.size } == n) {
                cache.lines!!
            } else {
                balancedLineBreaks(natFull, gapPx, maxW).also {
                    cache.lines = it
                    cache.linesFor = maxW
                    cache.decided.clear()
                }
            }

            val handedWidth = constraints.hasBoundedWidth && constraints.minWidth == constraints.maxWidth
            var totalHeight = 0
            var widestLine = 0
            // Final (placeable, x, y) per child, filled line by line.
            val finals = arrayOfNulls<Triple<androidx.compose.ui.layout.Placeable, Int, Int>>(n)
            lines.forEachIndexed { li, line ->
                val lineList = line.toList()
                val gapsLine = gapPx * (lineList.size - 1).coerceAtLeast(0)
                val room = if (constraints.hasBoundedWidth) (maxW - gapsLine).coerceAtLeast(0) else Int.MAX_VALUE

                // Symbol-only decision: made at rest, held through presses.
                val decidedLine: BooleanArray = if (resting) {
                    val prior = cache.decided[li]
                    val margin = if (prior != null && prior.any { it }) returnMarginPx else 0
                    chooseSymbolOnly(lineList, basisFull, compact, room, margin).also { d ->
                        if (collapseTogether && d.any { it }) d.fill(true)
                        cache.decided[li] = d
                    }
                } else {
                    cache.decided[li] ?: BooleanArray(n)
                }
                val basisLine = IntArray(n) { i -> if (decidedLine[i]) compact[i] else basisFull[i] }

                val base = DoubleArray(n)
                val totalLine: Int
                if (fillMode && constraints.hasBoundedWidth) {
                    totalLine = room
                    waterFillShares(lineList, weights, basisLine, totalLine, base)
                } else {
                    val reserve = seamPressReserve(lineList, basisLine)
                    for (i in lineList) base[i] = (basisLine[i] + reserve[i]).toDouble()
                    totalLine = lineList.sumOf { base[it].roundToInt() }
                }
                val exact = redistributeForPress(lineList, base, basisLine, press)
                clampLineToBudget(lineList, exact, basisLine, totalLine)
                val widths = largestRemainderWidths(lineList, exact, totalLine)

                var lineHeight = 0
                val lineMeasured = ArrayList<Pair<Int, androidx.compose.ui.layout.Placeable>>(lineList.size)
                var x = 0
                for (i in lineList) {
                    val p = measurables[i].measure(
                        constraints.copy(minWidth = widths[i], maxWidth = widths[i], minHeight = 0),
                    )
                    lineHeight = maxOf(lineHeight, p.height)
                    lineMeasured += i to p
                    finals[i] = Triple(p, x, totalHeight)
                    x += p.width + gapPx
                }
                widestLine = maxOf(widestLine, x - if (lineList.isEmpty()) 0 else gapPx)
                for ((idx, p) in lineMeasured) {
                    finals[idx] = Triple(p, finals[idx]!!.second, totalHeight + verticalAlignment.align(p.height, lineHeight))
                }
                totalHeight += lineHeight
                if (li < lines.size - 1) totalHeight += lineGapPx
            }

            val groupHeight = totalHeight.coerceIn(constraints.minHeight, constraints.maxHeight)
            val groupWidth = if (handedWidth) constraints.maxWidth else widestLine.coerceIn(constraints.minWidth, constraints.maxWidth)
            layout(groupWidth, groupHeight) {
                for (i in memberIdx) {
                    val (p, px, py) = finals[i]!!
                    p.placeRelative(px, py)
                }
            }
        },
    )
}

// Backends: the bodies behind the one-line presets above.

private fun waterFillSharesBackend(memberIdx: List<Int>, weights: FloatArray, basis: IntArray, total: Int, base: DoubleArray) {
    val w = DoubleArray(basis.size) { if (weights[it] > 0f) weights[it].toDouble() else 1.0 }
    var remaining = total.toDouble()
    val free = memberIdx.toMutableList()
    var guard = 0
    while (free.isNotEmpty() && guard++ <= memberIdx.size) {
        val shareSum = free.sumOf { w[it] }
        val over = free.filter { remaining * w[it] / shareSum < basis[it] }
        if (over.isEmpty()) {
            for (i in free) base[i] = remaining * w[i] / shareSum
            return
        }
        for (i in over) {
            base[i] = basis[i].toDouble()
            remaining -= basis[i]
            free.remove(i)
        }
        if (remaining < 0.0) {
            val sum = memberIdx.sumOf { base[it] }
            if (sum > 0.0) for (i in memberIdx) base[i] *= total / sum
            return
        }
    }
}

internal fun seamPressReserveBackend(memberIdx: List<Int>, basis: IntArray) : IntArray {
    val out = IntArray(basis.size)
    for (k in 0 until memberIdx.size - 1) {
        val a = memberIdx[k]; val b = memberIdx[k + 1]
        out[a] += ((RestingPressReserve * basis[a]) / 2f).roundToInt()
        out[b] += ((RestingPressReserve * basis[b]) / 2f).roundToInt()
    }
    return out
}

internal fun redistributeForPressBackend(memberIdx: List<Int>, base: DoubleArray, basis: IntArray, press: FloatArray) : DoubleArray {
    val exact = DoubleArray(basis.size)
    for (i in memberIdx) exact[i] = base[i]
    for (k in 0 until memberIdx.size - 1) {
        val a = memberIdx[k]; val b = memberIdx[k + 1]
        val bHalf = (ExpressivePressGrowth * basis[b]) / 2.0
        val aHalf = (ExpressivePressGrowth * basis[a]) / 2.0
        val seamCapacity = minOf(aHalf, bHalf)
        val bSlack = (base[b] - basis[b]).coerceAtLeast(0.0)
        val aSlack = (base[a] - basis[a]).coerceAtLeast(0.0)
        val delta = press[a] * minOf(seamCapacity, bSlack) - press[b] * minOf(seamCapacity, aSlack)
        exact[a] += delta
        exact[b] -= delta
    }
    for (i in memberIdx) exact[i] = exact[i].coerceAtLeast(basis[i].toDouble())
    return exact
}

internal fun clampLineToBudgetBackend(memberIdx: List<Int>, exact: DoubleArray, basis: IntArray, total: Int) {
    val exactSum = memberIdx.sumOf { exact[it] }
    if (exactSum > total && total > 0) {
        var excess = exactSum - total
        val slack = memberIdx.map { (exact[it] - basis[it]).coerceAtLeast(0.0) }
        val slackTotal = slack.sum()
        if (slackTotal > 0.0) {
            val take = minOf(excess, slackTotal)
            memberIdx.forEachIndexed { k, i -> exact[i] -= take * slack[k] / slackTotal }
            excess -= take
        }
        if (excess > 0.0) {
            val sum = memberIdx.sumOf { exact[it] }
            if (sum > 0.0) {
                val scale = (sum - excess) / sum
                for (i in memberIdx) exact[i] *= scale
            }
        }
    }
}

internal fun largestRemainderWidthsBackend(memberIdx: List<Int>, exact: DoubleArray, total: Int) : IntArray {
    val target = IntArray(exact.size)
    for (i in memberIdx) target[i] = (exact[i] + 1e-6).toInt()
    var remainder = total - memberIdx.sumOf { target[it] }
    if (remainder > 0) {
        val order = memberIdx.sortedByDescending { exact[it] - exact[it].toInt() }
        var k = 0
        while (remainder > 0 && k < order.size) {
            target[order[k]]++; remainder--; k++
        }
    }
    return target
}

internal fun chooseSymbolOnlyBackend(memberIdx: List<Int>, full: IntArray, compact: IntArray, room: Int, margin: Int) : BooleanArray {
    val drop = BooleanArray(full.size)
    var need = memberIdx.sumOf { full[it] } + margin
    if (need <= room) return drop
    for (i in memberIdx.sortedByDescending { full[it] - compact[it] }) {
        if (need <= room) break
        if (compact[i] < full[i]) {
            drop[i] = true
            need -= full[i] - compact[i]
        }
    }
    return drop
}

internal fun balancedLineBreaksBackend(widths: IntArray, gap: Int, maxWidth: Int) : List<IntArray> {
    fun breakInto(cap: Int): List<IntArray> {
        val result = ArrayList<IntArray>()
        var cur = ArrayList<Int>()
        var used = 0
        for (i in widths.indices) {
            val add = widths[i] + if (cur.isEmpty()) 0 else gap
            if (cur.isNotEmpty() && used + add > cap) {
                result.add(cur.toIntArray()); cur = ArrayList(); used = 0
            }
            cur.add(i)
            used += if (cur.size == 1) widths[i] else add
        }
        if (cur.isNotEmpty()) result.add(cur.toIntArray())
        return result
    }
    val greedy = breakInto(maxWidth)
    if (greedy.size <= 1 || maxWidth == Int.MAX_VALUE) return greedy
    var lo = minOf(widths.max(), maxWidth)
    var hi = maxWidth
    while (lo < hi) {
        val mid = (lo + hi) ushr 1
        if (breakInto(mid).size <= greedy.size) hi = mid else lo = mid + 1
    }
    return breakInto(lo)
}
