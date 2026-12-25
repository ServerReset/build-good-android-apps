package com.lordreset.fnb58.ui.components

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

/** Formats elapsed milliseconds as m:ss (or h:mm:ss past an hour). Pure, tested. */
fun formatElapsed(ms: Long) : String = formatElapsedBackend(ms = ms)

/**
 * A stopwatch readout: tabular digits that do not jump as they change, and
 * start/stop plus reset. The ticking lives here; the caller only owns
 * [running].
 */
@Composable
fun TimerDisplay(running: Boolean, onToggle: () -> Unit, modifier: Modifier = Modifier) = TimerDisplayBackend(running = running, onToggle = onToggle, modifier = modifier)

/**
 * A peek carousel: pages sized to the width minus a peek, so the next card
 * shows at the edge, with dots that widen for the current page.
 */
@Composable
fun CardCarousel(count: Int, modifier: Modifier = Modifier, content: @Composable (Int) -> Unit) = CardCarouselBackend(count = count, modifier = modifier, content = content)

// Backends: the bodies behind the one-line presets above.

@Composable
fun TimerDisplayBackend(running: Boolean, onToggle: () -> Unit, modifier: Modifier) {
    var elapsedMs by remember { mutableLongStateOf(0L) }
    LaunchedEffect(running) {
        while (running) {
            delay(Timing.TICK_CLOCK)
            elapsedMs += 100
        }
    }
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            formatElapsed(elapsedMs),
            style = MaterialTheme.typography.displaySmall.copy(fontFeatureSettings = "tnum"),
        )
        Row(horizontalArrangement = Arrangement.spacedBy(Space.Small), verticalAlignment = Alignment.CenterVertically) {
            MorphButton(onClick = onToggle) { Text(if (running) "Stop" else "Start") }
            if (elapsedMs > 0) {
                TextButton(onClick = { elapsedMs = 0 }) { Text("Reset") }
            }
        }
    }
}

@Composable
fun CardCarouselBackend(count: Int, modifier: Modifier, content: @Composable (Int) -> Unit) {
    val colors = MaterialTheme.colorScheme
    val pager = rememberPagerState { count }
    Column(modifier) {
        HorizontalPager(
            state = pager,
            contentPadding = PaddingValues(horizontal = Space.Deep),
            pageSpacing = Space.Medium,
        ) { page ->
            Box(Modifier.fillMaxWidth().height(110.dp)) { content(page) }
        }
        Spacer(Modifier.height(Space.Compact))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
            repeat(count) { index ->
                val current = pager.currentPage == index
                val width by animateDpAsState(if (current) Space.Wide else 7.dp, label = "dot")
                Box(
                    Modifier
                        .padding(horizontal = 3.dp)
                        .size(width, 7.dp)
                        .background(if (current) colors.primary else colors.outlineVariant, CircleShape),
                )
            }
        }
    }
}

// Backends: the bodies behind the one-line presets above.

fun formatElapsedBackend(ms: Long) : String {
    val totalSeconds = (ms / 1000).coerceAtLeast(0)
    val hours = totalSeconds / 3600
    val minutes = (totalSeconds % 3600) / 60
    val seconds = totalSeconds % 60
    return if (hours > 0) {
        "%d:%02d:%02d".format(hours, minutes, seconds)
    } else {
        "%d:%02d".format(minutes, seconds)
    }
}
