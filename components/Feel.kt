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

/**
 * Named durations, in milliseconds. Each name says what the motion is for, so a
 * screen picks a meaning rather than a number. The values are the ones the
 * library already uses, so the timing is unchanged.
 */
object Timing {
    /** Short stagger before a content swap, and the medium one. */
    const val DELAY_SHORT = 60
    const val DELAY_MEDIUM = 90
    /** The tail of the beep after it snaps back. */
    const val BEEP_TAIL = 700
    /** Loop lengths for the two keyframed idle loops. */
    const val WIGGLE_LOOP = 3200
    const val BLINK_LOOP = 3600
    /** Keyframe times, in milliseconds, for the wiggle and blink idle loops. */
    const val WIGGLE_IN = 2300
    const val WIGGLE_SWING_A = 2450
    const val WIGGLE_SWING_B = 2650
    const val WIGGLE_SWING_C = 2850
    const val WIGGLE_SETTLE = 3050
    const val BLINK_CLOSE = 3200
    const val BLINK_LID_DOWN = 3300
    const val BLINK_OPEN = 3420
    /** Instant: a reduced-motion step or a reset. */
    const val INSTANT = 1
    const val NONE = 0
    /** Taps and presses: the quickest feedback. */
    const val TAP = 90
    const val COLLAPSE = 110
    const val PRESS = 120
    const val SNAP = 150
    const val TICK = 160
    const val SHIFT = 180
    /** Standard transitions. */
    const val FAST = 220
    const val STANDARD = 260
    const val SETTLE = 420
    const val GLIDE = 900
    /** Ambient loops: breathing, waves and idle pulses. */
    const val BEAT = 1100
    const val SWAY = 1200
    const val PULSE = 1300
    const val LIFT = 1500
    const val BLINK = 1600
    const val PULSE_SLOW = 1800
    const val WAVE = 2400
    const val WAVE_SLOW = 2600
    const val SHIMMER = 3200
    const val TURN = 3600
    /** Slow turns: orbits, spins and the hero's rotation. */
    const val ORBIT = 9000
    const val SPIN = 14000
    const val SPIN_SLOW = 16000
    const val SPIN_SLOWER = 24000
    const val TURN_SLOW = 60000
    /** Pauses and ticks: the wait before a refresh ends, a clock step, a stagger between items. */
    const val TICK_CLOCK = 100L
    const val STAGGER = 45L
    const val SECOND = 1000L
    const val REFRESH = 1400L
}

/**
 * The Material 3 expressive motion scheme, by name. Call sites ask for a
 * meaning (fast, default, spatial or effects) and never reach the scheme
 * directly, so the scheme can be swapped in one place.
 */
object Motion {
    @Composable fun <T> fastSpatial(): FiniteAnimationSpec<T> = androidx.compose.material3.MaterialTheme.motionScheme.fastSpatialSpec()
    @Composable fun <T> defaultSpatial(): FiniteAnimationSpec<T> = androidx.compose.material3.MaterialTheme.motionScheme.defaultSpatialSpec()
    @Composable fun <T> fastEffects(): FiniteAnimationSpec<T> = androidx.compose.material3.MaterialTheme.motionScheme.fastEffectsSpec()
    @Composable fun <T> defaultEffects(): FiniteAnimationSpec<T> = androidx.compose.material3.MaterialTheme.motionScheme.defaultEffectsSpec()
}
