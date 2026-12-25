package com.lordreset.fnb58.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

/** Keys that already played their entrance this process session (BLOO MotionExtras). */
private val enteredThisSession = mutableSetOf<String>()

/** Claim the one entrance for [key] this session: true the first time only. Unit-tested. */
fun claimEntranceOnce(key: String, entered: MutableSet<String>): Boolean = entered.add(key)

/**
 * Shared motion component (build-android-material3 skill): staggered entrance —
 * fade + rise with an expressive spring, delayed per index so cards cascade in
 * on first composition. Purely visual; never blocks input.
 *
 * With [entranceKey] (BLOO `entrance` guard) the animation plays once per key
 * per session: leaving and returning to the tab shows the card settled
 * instead of replaying the stagger. Without a key it plays on every entry.
 */
@Composable
fun Modifier.fadeSlideEntrance(delayMillis: Long = 0, entranceKey: String? = null) : Modifier = fadeSlideEntranceBackend(delayMillis = delayMillis, entranceKey = entranceKey)

// Backends: the bodies behind the one-line presets above.

@Composable
fun Modifier.fadeSlideEntranceBackend(delayMillis: Long, entranceKey: String?) : Modifier {
    // Reduced motion: content is simply there, no cascade (BLOO RevealText gate).
    if (LocalReduceMotion.current) return this
    val play = if (entranceKey != null) {
        remember(entranceKey) { claimEntranceOnce(entranceKey, enteredThisSession) }
    } else {
        true
    }
    var shown by remember(entranceKey) { mutableStateOf(!play) }
    LaunchedEffect(entranceKey) {
        if (play) {
            delay(delayMillis)
            shown = true
        }
    }
    val progress by animateFloatAsState(
        targetValue = if (shown) 1f else 0f,
        // M3 Expressive motion scheme: the framework's own entering spring
        animationSpec = MaterialTheme.motionScheme.defaultSpatialSpec<Float>(),
        label = "entrance",
    )
    val risePx = with(androidx.compose.ui.platform.LocalDensity.current) { Space.Loose.toPx() }
    return this.graphicsLayer {
        alpha = progress
        translationY = (1f - progress) * risePx
    }
}
