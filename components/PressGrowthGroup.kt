package com.example.app.ui.components

/**
 * Shared component from the build-android-material3 skill (ServerReset/build-good-android-apps).
 * Vendor-copy into your app: change the package line. Ported from BLOO
 * (ServerReset/Bloo ExpressiveButtonGroup + ExpressiveButtonGroupMath +
 * expressivePressFraction) in simplified single-line form: the pressed
 * member grows (up to ExpressivePressGrowth of basis per seam, capped by
 * neighbours' slack above the RestingPressReserve), neighbours yield
 * exactly that width, and the group's footprint never changes.
 */

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.ui.layout.Layout
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Text
import androidx.compose.material3.ToggleButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.Measurable
import androidx.compose.ui.layout.ParentDataModifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

/**
 * BLOO's expressive press-growth row (ServerReset/Bloo `ExpressiveButtonGroup` +
 * `ExpressiveButtonGroupMath` + `expressivePressFraction`), ported in simplified
 * single-line form: the pressed member takes extra width, its neighbours give
 * up exactly that much across their shared seams, and the group's footprint
 * never changes. Resting members carry a press reserve (see
 * [RestingPressReserve]) as the budget a press squashes into; content never
 * shrinks below its basis width. Fill mode (any item weight > 0) shares the
 * handed width by weight (water-filled so no member drops below its content);
 * wrap mode rests at content + reserve.
 */

/** How far a pressed member's width is driven, as a fraction of its basis. */
const val ExpressivePressGrowth = 0.42f

/** Resting slack per member, as a fraction of its content width, split across its seams. */
const val RestingPressReserve = 0.18f

private const val PressDamping = 0.88f

/**
 * 0 at rest, 1 fully pushed. Driven by the interaction stream (not a held
 * boolean) so a quick tap still runs the push to completion before release.
 */
@Composable
fun expressivePressFraction(interactionSource: InteractionSource, enabled: Boolean): State<Float> {
    val anim = remember { Animatable(0f) }
    val isPressed = remember { mutableStateOf(false) }
    val isSettling = remember { mutableStateOf(false) }
    LaunchedEffect(interactionSource) {
        val spec = spring<Float>(dampingRatio = PressDamping, stiffness = Spring.StiffnessMedium)
        val held = mutableSetOf<PressInteraction.Press>()
        var leg: Job? = null
        fun runTo(target: Float, finishPushFirst: Boolean) {
            leg?.cancel()
            leg = launch {
                if (target == 0f) isSettling.value = true
                try {
                    if (finishPushFirst && anim.value < 1f) {
                        anim.animateTo(1f, spring(dampingRatio = PressDamping, stiffness = Spring.StiffnessHigh))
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
    ) {
        val interaction = remember { MutableInteractionSource() }
        val press by expressivePressFraction(interaction, enabled)
        ToggleButton(
            checked = checked,
            onCheckedChange = { if (it) onSelect() },
            enabled = enabled,
            interactionSource = interaction,
            modifier = Modifier.then(PressGrowthData(pressFraction = { press }, weight = weight)),
        ) {
            Text(label, maxLines = 1)
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun PressGrowthGroup(
    modifier: Modifier = Modifier,
    spacing: Dp = 4.dp,
    verticalAlignment: Alignment.Vertical = Alignment.CenterVertically,
    content: @Composable PressGrowthGroupScope.() -> Unit,
) {
    val gapPx = with(LocalDensity.current) { spacing.roundToPx() }
    Layout(
        content = { PressGrowthGroupScope().content() },
        modifier = modifier,
        measurePolicy = { measurables: List<Measurable>, constraints: androidx.compose.ui.unit.Constraints ->
        val n = measurables.size
        if (n == 0) return@Layout layout(0, 0) {}
        val memberIdx = measurables.indices.toList()
        val h = if (constraints.hasBoundedHeight) constraints.maxHeight else 0
        val basis = IntArray(n) { measurables[it].maxIntrinsicWidth(h).coerceAtLeast(0) }
        val press = FloatArray(n) { i ->
            (measurables[i].parentData as? PressGrowthData)?.pressFraction?.invoke() ?: 0f
        }
        val weights = FloatArray(n) { i ->
            (measurables[i].parentData as? PressGrowthData)?.weight ?: 0f
        }
        val gaps = gapPx * (n - 1).coerceAtLeast(0)
        val fillMode = weights.any { it > 0f } && constraints.hasBoundedWidth
        val base = DoubleArray(n)
        val total: Int
        if (fillMode) {
            total = (constraints.maxWidth - gaps).coerceAtLeast(0)
            waterFillShares(weights, basis, total, base)
        } else {
            val reserve = seamPressReserve(memberIdx, basis)
            for (i in memberIdx) base[i] = (basis[i] + reserve[i]).toDouble()
            total = memberIdx.sumOf { base[it].roundToInt() }
        }
        val exact = redistributeForPress(memberIdx, base, basis, press)
        clampLineToBudget(memberIdx, exact, basis, total)
        val widths = largestRemainderWidths(memberIdx, exact, total)
        val out = arrayOfNulls<androidx.compose.ui.layout.Placeable>(n)
        var lineHeight = 0
        for (i in memberIdx) {
            val p = measurables[i].measure(
                constraints.copy(minWidth = widths[i], maxWidth = widths[i], minHeight = 0),
            )
            out[i] = p
            lineHeight = maxOf(lineHeight, p.height)
        }
        val groupHeight = lineHeight.coerceIn(constraints.minHeight, constraints.maxHeight)
        val groupWidth = (widths.sumOf { it } + gaps).coerceIn(constraints.minWidth, constraints.maxWidth)
        layout(groupWidth, groupHeight) {
            var x = 0
            for (i in memberIdx) {
                val p = out[i]!!
                p.placeRelative(x, verticalAlignment.align(p.height, groupHeight))
                x += p.width + gapPx
            }
        }
        },
    )
}

/** Shares [total] by weight; members whose content exceeds their share keep their basis. */
private fun waterFillShares(weights: FloatArray, basis: IntArray, total: Int, base: DoubleArray) {
    val n = weights.size
    val w = DoubleArray(n) { if (weights[it] > 0f) weights[it].toDouble() else 1.0 }
    var remaining = total.toDouble()
    val free = (0 until n).toMutableList()
    var guard = 0
    while (free.isNotEmpty() && guard++ <= n) {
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
            // Content alone exceeds the handed width: scale proportionally.
            val sum = base.sum()
            if (sum > 0.0) for (i in 0 until n) base[i] *= total / sum
            return
        }
    }
}

// --- Pure width math, ported from BLOO ExpressiveButtonGroupMath ---

internal fun seamPressReserve(memberIdx: List<Int>, basis: IntArray): IntArray {
    val out = IntArray(basis.size)
    for (k in 0 until memberIdx.size - 1) {
        val a = memberIdx[k]; val b = memberIdx[k + 1]
        out[a] += ((RestingPressReserve * basis[a]) / 2f).roundToInt()
        out[b] += ((RestingPressReserve * basis[b]) / 2f).roundToInt()
    }
    return out
}

internal fun redistributeForPress(
    memberIdx: List<Int>,
    base: DoubleArray,
    basis: IntArray,
    press: FloatArray,
): DoubleArray {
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

internal fun clampLineToBudget(memberIdx: List<Int>, exact: DoubleArray, basis: IntArray, total: Int) {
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

internal fun largestRemainderWidths(memberIdx: List<Int>, exact: DoubleArray, total: Int): IntArray {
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
