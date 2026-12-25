package com.lordreset.fnb58.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import kotlinx.coroutines.delay

/** How long a just-deleted item stays drawn so its row can fade/scale out (BLOO DisplayedItems). */
const val DisplayedLeaveMs = 500L

/**
 * [next] with the items of [current] that left reinserted at their old
 * relative slots, so a deleted row fades where it was instead of the gap
 * closing in one frame. Survivors keep [next]'s order; leaving items keep
 * [current]'s relative order (stable variant of BLOO's merge, which counts
 * only survivors when slotting and scrambles rapid successive removals).
 * Pure; unit-tested.
 */
fun <T> mergeLeavingItems(current: List<T>, next: List<T>): List<T> {
    if (current.none { it !in next }) return next
    val merged = next.toMutableList()
    current.forEachIndexed { i, s ->
        if (s !in next) {
            val slot = current.take(i + 1).count { it in merged }
            merged.add(slot.coerceAtMost(merged.size), s)
        }
    }
    return merged
}

/**
 * The items to draw for a list whose [items] may drop some: an item that has
 * just left stays in place for [DisplayedLeaveMs] (consumer animates it via
 * [Modifier.leavingFade]), then drops. Under reduced motion there is no
 * hold — the item goes immediately. [resetKey] starts the list afresh.
 */
@Composable
fun <T> rememberDisplayedItems(items: List<T>, resetKey: Any = Unit): List<T> {
    var displayed by remember(resetKey) { mutableStateOf(items) }
    val reduceMotion = LocalReduceMotion.current
    LaunchedEffect(items, reduceMotion) {
        if (reduceMotion || displayed.none { it !in items }) {
            displayed = items
        } else {
            displayed = mergeLeavingItems(displayed, items)
            delay(DisplayedLeaveMs)
            displayed = items
        }
    }
    return displayed
}

/**
 * Fade + slight shrink for a row that is leaving the list (see
 * [rememberDisplayedItems]). Identity while the item is live; once leaving
 * is true the latch never resets, so the row plays out even if the parent
 * recomposes. No-op under reduced motion (nothing is held then).
 */
@Composable
fun Modifier.leavingFade(leaving: Boolean) : Modifier = leavingFadeBackend(leaving = leaving)

// Backends: the bodies behind the one-line presets above.

@Composable
fun Modifier.leavingFadeBackend(leaving: Boolean) : Modifier {
    var gone by remember { mutableStateOf(false) }
    LaunchedEffect(leaving) {
        if (leaving) gone = true
    }
    val progress by animateFloatAsState(
        targetValue = if (gone) 0f else 1f,
        animationSpec = MaterialTheme.motionScheme.defaultEffectsSpec<Float>(),
        label = "leavingFade",
    )
    if (progress >= 1f) return this
    return graphicsLayer {
        alpha = progress
        val s = 0.96f + 0.04f * progress
        scaleX = s
        scaleY = s
    }
}
