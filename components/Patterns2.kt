package com.lordreset.fnb58.ui.components

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.lordreset.fnb58.core.R
import kotlinx.coroutines.delay

/** One promo card of a [BannerCarousel]. */
data class BannerItem(val title: String, val body: String, val icon: Int = R.drawable.ic_auto_awesome)

/**
 * An auto-advancing promo carousel: it steps every few seconds (never under
 * reduced motion), wraps around, and the dots follow. A manual swipe resets
 * the dwell because the timer waits on the settled page.
 */
@Composable
fun BannerCarousel(items: List<BannerItem>, modifier: Modifier = Modifier, autoAdvanceMs: Long = 3500) = BannerCarouselBackend(items = items, modifier = modifier, autoAdvanceMs = autoAdvanceMs)

/** Adds a query to the front of a history: trimmed, deduped, capped. Pure, tested. */
fun searchHistoryAdd(history: List<String>, query: String, max: Int = 8) : List<String> = searchHistoryAddBackend(history = history, query = query, max = max)

/** Recent searches with a clear-all action. */
@Composable
fun SearchHistory(history: List<String>, onPick: (String) -> Unit, onClear: () -> Unit, modifier: Modifier = Modifier) = SearchHistoryBackend(history = history, onPick = onPick, onClear = onClear, modifier = modifier)

/** The end of a flow: the big check, a title, a message, and the way onward. */
@Composable
fun SuccessScreen(title: String, message: String, actionLabel: String, onAction: () -> Unit, modifier: Modifier = Modifier) = SuccessScreenBackend(title = title, message = message, actionLabel = actionLabel, onAction = onAction, modifier = modifier)

/**
 * A decorative separator: a soft wave drawn across the width, tinted, that
 * breaks a page into moods without a hard line. Drawn in the draw scope.
 */
@Composable
fun WaveDivider(modifier: Modifier = Modifier, color: androidx.compose.ui.graphics.Color = MaterialTheme.colorScheme.primaryContainer) = WaveDividerBackend(modifier = modifier, color = color)

// Backends: the bodies behind the one-line presets above.

@Composable
fun BannerCarouselBackend(items: List<BannerItem>, modifier: Modifier, autoAdvanceMs: Long) {
    if (items.isEmpty()) return
    val colors = MaterialTheme.colorScheme
    val reduce = LocalReduceMotion.current
    val pager = rememberPagerState { items.size }
    if (!reduce && items.size > 1) {
        LaunchedEffect(pager.settledPage) {
            delay(autoAdvanceMs)
            pager.animateScrollToPage((pager.settledPage + 1) % items.size)
        }
    }
    Column(modifier.fillMaxWidth()) {
        HorizontalPager(state = pager) { page ->
            val item = items[page]
            Surface(shape = MaterialTheme.shapes.largeIncreased, color = colors.primaryContainer, contentColor = colors.onPrimaryContainer) {
                Row(Modifier.fillMaxWidth().padding(Space.Roomy), verticalAlignment = Alignment.CenterVertically) {
                    Icon(painterResource(item.icon), null, Modifier.size(Space.Deep))
                    Spacer(Modifier.size(Space.Medium))
                    Column {
                        Text(item.title, style = MaterialTheme.typography.titleSmall)
                        Text(item.body, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
        Spacer(Modifier.height(Space.Small))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
            repeat(items.size) { index ->
                val current = pager.currentPage == index
                val width by animateDpAsState(if (current) 18.dp else Space.Cozy, label = "dot")
                Box(
                    Modifier
                        .padding(horizontal = 3.dp)
                        .size(width, Space.Cozy)
                        .background(if (current) colors.primary else colors.outlineVariant, CircleShape),
                )
            }
        }
    }
}

@Composable
fun SearchHistoryBackend(history: List<String>, onPick: (String) -> Unit, onClear: () -> Unit, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    if (history.isEmpty()) return
    Column(modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text("Recent", Modifier.weight(1f), style = MaterialTheme.typography.labelMedium, color = colors.onSurfaceVariant)
            Text(
                "Clear",
                style = MaterialTheme.typography.labelMedium,
                color = colors.primary,
                modifier = Modifier.padding(Space.Snug).let { m -> m },
            )
            androidx.compose.material3.TextButton(onClick = onClear) { Text("Clear") }
        }
        history.forEach { query ->
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(vertical = Space.Cozy)
                    .let { m -> m },
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(painterResource(R.drawable.ic_search), null, Modifier.size(18.dp), tint = colors.onSurfaceVariant)
                Spacer(Modifier.size(Space.Compact))
                Text(query, Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
                androidx.compose.material3.Text(
                    "↗",
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.primary,
                    modifier = Modifier.padding(end = Space.Cozy).let { m ->
                        m.then(Modifier)
                    },
                )
                androidx.compose.material3.TextButton(onClick = { onPick(query) }) { Text("Open") }
            }
        }
    }
}

@Composable
fun SuccessScreenBackend(title: String, message: String, actionLabel: String, onAction: () -> Unit, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    Column(
        modifier.fillMaxWidth().padding(vertical = Space.Wide),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        SuccessCheck(shown = true)
        Spacer(Modifier.height(Space.Medium))
        Text(title, style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.height(Space.Snug))
        Text(message, style = MaterialTheme.typography.bodyMedium, color = colors.onSurfaceVariant)
        Spacer(Modifier.height(Space.Roomy))
        MorphButton(onClick = onAction) { Text(actionLabel) }
    }
}

@Composable
fun WaveDividerBackend(modifier: Modifier, color: androidx.compose.ui.graphics.Color) {
    Canvas(modifier.fillMaxWidth().height(18.dp)) {
        val path = Path()
        val mid = size.height / 2f
        path.moveTo(0f, mid)
        val wave = size.width / 3f
        path.cubicTo(wave * 0.5f, mid - mid * 0.9f, wave * 1.5f, mid + mid * 0.9f, wave * 2f, mid)
        path.cubicTo(wave * 2.5f, mid - mid * 0.9f, wave * 3.5f, mid + mid * 0.9f, wave * 4f, mid)
        drawPath(path, color, style = Stroke(width = 3.dp.toPx(), cap = androidx.compose.ui.graphics.StrokeCap.Round))
    }
    Spacer(Modifier.height(Space.Snug))
}

// Backends: the bodies behind the one-line presets above.

fun searchHistoryAddBackend(history: List<String>, query: String, max: Int) : List<String> {
    val q = query.trim()
    if (q.isEmpty()) return history
    return (listOf(q) + history.filterNot { it.equals(q, ignoreCase = true) }).take(max)
}
