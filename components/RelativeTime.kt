package com.lordreset.fnb58.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.delay

/**
 * "just now" / "5 min ago" / "2 hr ago" / "3 days ago" for a wall-clock
 * timestamp (BLOO relativeLabel). [nowMs] is injected so the thresholds are
 * pure and unit-tested; null/non-positive [thenMs] -> "" (nothing recorded).
 * Future timestamps (clock skew) read as "just now".
 */
fun relativeLabel(nowMs: Long, thenMs: Long?) : String = relativeLabelBackend(nowMs = nowMs, thenMs = thenMs)

/**
 * [relativeLabel] kept current without a clock in the caller: ticks only as
 * often as the label can change (10s under a minute old, 1 min under an
 * hour, else 15 min), and only while the lifecycle is STARTED. Null when no
 * timestamp is recorded.
 */
@Composable
fun rememberRelativeTime(millis: Long?) : String? = rememberRelativeTimeBackend(millis = millis)

// Backends: the bodies behind the one-line presets above.

@Composable
fun rememberRelativeTimeBackend(millis: Long?) : String? {
    if (millis == null) return null
    var label by remember(millis) { mutableStateOf(relativeLabel(System.currentTimeMillis(), millis)) }
    val owner = androidx.lifecycle.compose.LocalLifecycleOwner.current
    LaunchedEffect(millis, owner) {
        owner.lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            label = relativeLabel(System.currentTimeMillis(), millis)
            while (true) {
                val age = System.currentTimeMillis() - millis
                delay(
                    when {
                        age < 60_000L -> 10_000L
                        age < 3_600_000L -> 60_000L
                        else -> 900_000L
                    },
                )
                label = relativeLabel(System.currentTimeMillis(), millis)
            }
        }
    }
    return label
}

// Backends: the bodies behind the one-line presets above.

fun relativeLabelBackend(nowMs: Long, thenMs: Long?) : String {
    if (thenMs == null || thenMs <= 0) return ""
    val d = nowMs - thenMs
    return when {
        d < 60_000L -> "just now"
        d < 3_600_000L -> "${d / 60_000L} min ago"
        d < 86_400_000L -> "${d / 3_600_000L} hr ago"
        else -> "${d / 86_400_000L} day${if (d / 86_400_000L != 1L) "s" else ""} ago"
    }
}
