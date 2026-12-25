package com.lordreset.fnb58.ui.components

import androidx.compose.animation.core.animateDpAsState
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch

/** One page of an [OnboardingPager]. */
data class OnboardingPage(val title: String, val body: String)

/**
 * First-run pages with animated dots and a Next/Done button: the pager itself
 * is foundation's, the dots widen for the current page, and the button label
 * flips on the last page.
 */
@Composable
fun OnboardingPager(
    pages: List<OnboardingPage>,
    modifier: Modifier = Modifier,
    onDone: () -> Unit = {},
) = OnboardingPagerBackend(pages = pages, modifier = modifier, onDone = onDone)

// Backends: the bodies behind the one-line presets above.

@Composable
fun OnboardingPagerBackend(pages: List<OnboardingPage>, modifier: Modifier, onDone: () -> Unit) {
    if (pages.isEmpty()) return
    val colors = MaterialTheme.colorScheme
    val pagerState = rememberPagerState { pages.size }
    val scope = androidx.compose.runtime.rememberCoroutineScope()
    Column(modifier.fillMaxWidth()) {
        Box(Modifier.height(170.dp)) {
            HorizontalPager(state = pagerState) { index ->
                Column(
                    Modifier.fillMaxWidth().padding(horizontal = Space.Roomy),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Text(pages[index].title, style = MaterialTheme.typography.headlineSmall, textAlign = TextAlign.Center)
                    Spacer(Modifier.height(Space.Small))
                    Text(
                        pages[index].body,
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }
        Spacer(Modifier.height(Space.Compact))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
            repeat(pages.size) { index ->
                val current = pagerState.currentPage == index
                val width by animateDpAsState(if (current) 22.dp else Space.Small, label = "dot")
                Box(
                    Modifier
                        .padding(horizontal = 3.dp)
                        .size(width = width, height = Space.Small)
                        .background(if (current) colors.primary else colors.outlineVariant, CircleShape),
                )
            }
        }
        Spacer(Modifier.height(Space.Trim))
        MorphButton(
            onClick = {
                if (pagerState.currentPage < pages.lastIndex) {
                    // advancing is a user action; the pager animates to it
                    scope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) }
                } else {
                    onDone()
                }
            },
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(if (pagerState.currentPage < pages.lastIndex) "Next" else "Done")
        }
    }
}
