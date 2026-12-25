package com.lordreset.fnb58.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback

/**
 * What a touch means. Every haptic in the library is one of these, so a
 * control says what happened and the feel comes from here.
 */
enum class Touch(val feel: HapticFeedbackType) {
    /** A slider passes a step. */
    TICK(HapticFeedbackType.SegmentTick),
    /** A toggle or a segment turns on. */
    ON(HapticFeedbackType.ToggleOn),
    /** A toggle or a segment turns off. */
    OFF(HapticFeedbackType.ToggleOff),
    /** A choice is made. */
    SELECT(HapticFeedbackType.SegmentFrequentTick),
    /** A confirmed, committed action (swipe to pay, a sent message). */
    CONFIRM(HapticFeedbackType.Confirm),
    /** Something refused: a blocked action, an out-of-range value. */
    REJECT(HapticFeedbackType.Reject),
}

/** Whether the phone's haptics setting is on. Provided by the app's theme. */
val LocalHaptics = compositionLocalOf { true }

/** Plays [Touch]s through the platform's haptics, when the setting allows. */
@Composable
fun rememberTouch() : (Touch) -> Unit = rememberTouchBackend()

// Backends: the bodies behind the one-line presets above.

@Composable
fun rememberTouchBackend() : (Touch) -> Unit {
    val haptic = LocalHapticFeedback.current
    val on = LocalHaptics.current
    return remember(haptic, on) { { touch -> if (on) haptic.performHapticFeedback(touch.feel) } }
}
