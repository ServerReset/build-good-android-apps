package com.lordreset.fnb58.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lordreset.fnb58.core.R
import kotlinx.coroutines.delay

/** Title size of a collapsing hero at [collapse] (0 = open, 1 = collapsed). Pure, tested. */
fun heroTitleSp(collapse: Float) : Float = heroTitleSpBackend(collapse = collapse)

/** "time left" text for a countdown. Pure, tested. */
fun countdownText(remainingSec: Int): String = formatElapsed(remainingSec.coerceAtLeast(0) * 1000L)

/**
 * A hero header that collapses its title as the page scrolls: pass the list's
 * scroll fraction (0 at rest, 1 fully collapsed) and the title shrinks while a
 * subtitle fades.
 */
@Composable
fun CollapsingHeroHeader(title: String, subtitle: String, collapse: Float, modifier: Modifier = Modifier) = CollapsingHeroHeaderBackend(title = title, subtitle = subtitle, collapse = collapse, modifier = modifier)

/** Horizontally scrolling story rings: an accent ring marks something unseen. */
@Composable
fun StoryRow(names: List<String>, modifier: Modifier = Modifier, unseen: Set<String> = emptySet(), onOpen: (String) -> Unit = {}) = StoryRowBackend(names = names, modifier = modifier, unseen = unseen, onOpen = onOpen)

/** A scrollable row of pill tabs - the chip-style navigation some screens prefer. */
@Composable
fun PillTabs(labels: List<String>, selected: Int, onSelect: (Int) -> Unit, modifier: Modifier = Modifier) = PillTabsBackend(labels = labels, selected = selected, onSelect = onSelect, modifier = modifier)

/** A small chip counting down (or up) live, one tick a second. */
@Composable
fun CountdownChip(startSec: Int, modifier: Modifier = Modifier) = CountdownChipBackend(startSec = startSec, modifier = modifier)

// Backends: the bodies behind the one-line presets above.

@Composable
fun CollapsingHeroHeaderBackend(title: String, subtitle: String, collapse: Float, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    Column(modifier.fillMaxWidth().padding(horizontal = Space.Snug, vertical = Space.Cozy)) {
        Text(
            title,
            style = MaterialTheme.typography.headlineMedium.copy(fontSize = heroTitleSp(collapse).sp),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = colors.onSurfaceVariant.copy(alpha = (1f - collapse).coerceIn(0f, 1f)),
        )
    }
}

@Composable
fun StoryRowBackend(names: List<String>, modifier: Modifier, unseen: Set<String>, onOpen: (String) -> Unit) {
    val colors = MaterialTheme.colorScheme
    LazyRow(modifier, horizontalArrangement = Arrangement.spacedBy(Space.Medium), contentPadding = PaddingValues(horizontal = Space.Snug)) {
        items(names, key = { it }) { name ->
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                val ringColor = if (name in unseen) colors.primary else colors.outlineVariant
                Box(
                    Modifier
                        .size(60.dp)
                        .border(3.dp, ringColor, CircleShape)
                        .padding(Space.Snug)
                        .background(colors.secondaryContainer, CircleShape)
                        .clickable { onOpen(name) },
                    contentAlignment = Alignment.Center,
                ) {
                    Text(avatarInitials(name), style = MaterialTheme.typography.labelLarge, color = colors.onSecondaryContainer)
                }
                Spacer(Modifier.width(Space.Tiny))
                Text(
                    name.substringBefore(' '),
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.onSurfaceVariant,
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
fun PillTabsBackend(labels: List<String>, selected: Int, onSelect: (Int) -> Unit, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    LazyRow(modifier, horizontalArrangement = Arrangement.spacedBy(Space.Small)) {
        items(labels.size) { index ->
            val active = index == selected
            Surface(
                shape = CircleShape,
                color = if (active) colors.primary else colors.surfaceContainerHigh,
                contentColor = if (active) colors.onPrimary else colors.onSurfaceVariant,
                modifier = Modifier.clickable { onSelect(index) },
            ) {
                Text(
                    labels[index],
                    Modifier.padding(horizontal = Space.Trim, vertical = 7.dp),
                    style = MaterialTheme.typography.labelLarge,
                )
            }
        }
    }
}

@Composable
fun CountdownChipBackend(startSec: Int, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    var remaining by remember(startSec) { mutableIntStateOf(startSec) }
    LaunchedEffect(startSec) {
        while (remaining > 0) {
            delay(Timing.SECOND)
            remaining -= 1
        }
    }
    Surface(shape = CircleShape, color = colors.tertiaryContainer, contentColor = colors.onTertiaryContainer, modifier = modifier) {
        Row(Modifier.padding(horizontal = Space.Compact, vertical = 5.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(painterResource(R.drawable.ic_timer), null, Modifier.size(Space.Trim))
            Spacer(Modifier.width(Space.Snug))
            Text(countdownText(remaining), style = MaterialTheme.typography.labelMedium)
        }
    }
}

// Backends: the bodies behind the one-line presets above.

fun heroTitleSpBackend(collapse: Float) : Float {
    val t = collapse.coerceIn(0f, 1f)
    return 28f + (20f - 28f) * t
}
