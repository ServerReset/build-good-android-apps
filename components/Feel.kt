package com.lordreset.fnb58.ui.components

import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.runtime.Composable

/**
 * Every spring in the library comes from these five feels. Pick by what the
 * motion means, not by numbers: a new screen should not need a new spring.
 */
enum class Feel(val damping: Float, val stiffness: Float) {
    /** Quick state changes: presses, selection, ink. Settles fast, almost no overshoot. */
    QUICK(0.9f, 700f),
    /** The default for most things: a small, confident settle. */
    STANDARD(0.8f, 380f),
    /** Things that should feel alive: pops, swells, morphs, bouncing toggles. */
    EXPRESSIVE(0.5f, 380f),
    /** Big surfaces travelling across the screen: sheets, pages, the sun, the car. */
    BROAD(0.8f, 180f),
    /** Scrims, veils and fades: no overshoot at all. */
    FADE(1f, 300f);

    /** The raw spring, for coroutines and other non-composable code. Ignores reduced motion. */
    fun <T> spring(): FiniteAnimationSpec<T> = spring(dampingRatio = damping, stiffness = stiffness)
}

/** The spring for [feel], or an instant snap when the phone asks for reduced motion. */
@Composable
fun <T> motion(feel: Feel): FiniteAnimationSpec<T> =
    if (LocalReduceMotion.current) snap() else feel.spring()
