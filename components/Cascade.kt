package com.lordreset.fnb58.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.GraphicsLayerScope
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import kotlin.math.max

/**
 * One pop-in cascade (BLOO `Cascade`): a surface opening or closing,
 * and its components popping in (or out, bottom first) one after
 * another. Each [cascadeItem] claims an index in composition order;
 * progress is read in the draw phase, so it never recomposes the
 * components. Outside a cascade (null local: reduced motion / flat
 * tier) every component simply shows.
 */
class Cascade internal constructor(
    private val progress: () -> Float,
) {
    /** True while this surface is closing (pop-out direction). Read in draw phase. */
    internal var closing by androidx.compose.runtime.mutableStateOf(false)
        private set

    fun updateClosing(value: Boolean) {
        closing = value
    }

    private var claimed = 0

    internal fun claim(): Int = claimed++

    /** Restarts claiming for the next surface open (page revisit). */
    fun reset() {
        claimed = 0
    }

    internal val count: Int get() = claimed

    internal fun progressNow(): Float = progress()
}

/** The cascade the nearest surface opened, or null where nothing is cascading. */
val LocalCascade = compositionLocalOf<Cascade?> { null }

/** Builds the cascade for a surface, from its open progress (0 closed, 1 open). */
fun newCascade(progress: () -> Float): Cascade = Cascade(progress)

/**
 * Makes this component pop in as its surface's cascade reaches it. Outside
 * a cascade it does nothing, so a component can call it unconditionally
 * and be used anywhere.
 */
@Composable
fun Modifier.cascadeItem() : Modifier = cascadeItemBackend()

/** How much of the opening a component's position maps onto (BLOO CascadeRevealCoverage). */
internal const val CascadeRevealCoverage = 0.6f

/** The beat, in progress, between the surface reaching a component and the component popping. */
internal const val CascadePopDelay = 0.08f

/** How much progress a component's pop takes. */
internal const val CascadePopWindow = 0.25f

/** How much of the closing a component's position maps onto (BLOO CascadeExitCoverage). */
internal const val CascadeExitCoverage = 0.5f

/** Smoothstep easing for the pop's visibility window. Pure, tested. */
internal fun cascadeSmoothStep(t: Float) : Float = cascadeSmoothStepBackend(t = t)

/** Where in its pop window a component at [reached] (0 top .. 1 bottom) is at [progress]. Pure, tested. */
internal fun cascadeWindowRaw(reached: Float, progress: Float) : Float = cascadeWindowRawBackend(reached = reached, progress = progress)

/**
 * Closing twin of [cascadeWindowRaw]: progress falls 1 -> 0, so
 * (1 - progress) is the closing clock and the BOTTOM components leave
 * first. Pure, tested.
 */
internal fun cascadeClosingRaw(reached: Float, progress: Float) : Float = cascadeClosingRawBackend(reached = reached, progress = progress)

/** A short overshoot-then-settle curve for the pop (BLOO cascadeOvershoot). Pure, tested. */
fun cascadeOvershoot(t: Float) : Float = cascadeOvershootBackend(t = t)

private fun GraphicsLayerScope.applyCascade(cascade: Cascade, index: Int) = applyCascadeBackend(cascade = cascade, index = index)

// Backends: the bodies behind the one-line presets above.

internal fun cascadeSmoothStepBackend(t: Float) : Float {
    val x = t.coerceIn(0f, 1f)
    return x * x * (3f - 2f * x)
}

internal fun cascadeWindowRawBackend(reached: Float, progress: Float) : Float {
    val start = (reached * CascadeRevealCoverage + CascadePopDelay).coerceAtMost(0.9f)
    return ((progress - start) / CascadePopWindow).coerceIn(0f, 1f)
}

internal fun cascadeClosingRawBackend(reached: Float, progress: Float) : Float {
    val start = ((1f - reached) * CascadeExitCoverage + CascadePopDelay).coerceAtMost(0.9f)
    return (((1f - progress) - start) / CascadePopWindow).coerceIn(0f, 1f)
}

fun cascadeOvershootBackend(t: Float) : Float {
    val overshoot = 1.15f
    val c3 = overshoot + 1f
    val x = t.coerceIn(0f, 1f) - 1f
    return 1f + c3 * x * x * x + overshoot * x * x
}

// Backends: the bodies behind the one-line presets above.

@Composable
fun Modifier.cascadeItemBackend() : Modifier {
    val cascade = LocalCascade.current ?: return this
    val index = remember(cascade) { cascade.claim() }
    return graphicsLayer { applyCascade(cascade, index) }
}

private fun GraphicsLayerScope.applyCascadeBackend(cascade: Cascade, index: Int) {
    val progress = cascade.progressNow()
    val total = max(1, cascade.count)
    // Where this component sits in the surface, 0 at the top to just under 1 at the bottom.
    val reached = index.toFloat() / total
    val closing = cascade.closing
    val vis: Float
    val scaleT: Float
    if (closing) {
        val gone = cascadeSmoothStep(cascadeClosingRaw(reached, progress))
        vis = 1f - gone
        scaleT = 1f - gone
    } else {
        val raw = cascadeWindowRaw(reached, progress)
        vis = cascadeSmoothStep(raw)
        // 0.82 to 1.0 rather than 0.9: a smaller change is lost next to the alpha fade.
        scaleT = cascadeOvershoot(raw)
    }
    // Opacity is modulated, not rendered into its own buffer, so glass rows
    // do not get an offscreen copy for the length of the open.
    compositingStrategy = CompositingStrategy.ModulateAlpha
    alpha = vis
    scaleX = 0.82f + 0.18f * scaleT
    scaleY = 0.82f + 0.18f * scaleT
    transformOrigin = TransformOrigin(0f, 0.5f)
}
