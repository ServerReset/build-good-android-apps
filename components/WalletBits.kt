package com.lordreset.fnb58.ui.components

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.lordreset.fnb58.core.R

/** A payment-card visual: gradient, holder, masked number and expiry. */
@Composable
fun WalletCard(
    holder: String,
    last4: String,
    expiry: String,
    modifier: Modifier = Modifier,
) = WalletCardBackend(holder = holder, last4 = last4, expiry = expiry, modifier = modifier)

/**
 * A full-bleed image pager: one page at a time, a counter pill on top and
 * dots below. Stands in for a photo viewer (tonal pages here).
 */
@Composable
fun ImagePager(
    count: Int,
    modifier: Modifier = Modifier,
) = ImagePagerBackend(count = count, modifier = modifier)

// Backends: the bodies behind the one-line presets above.

@Composable
fun WalletCardBackend(holder: String, last4: String, expiry: String, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    Box(
        modifier
            .fillMaxWidth()
            .aspectRatio(1.6f)
            .clip(MaterialTheme.shapes.largeIncreased)
            .background(Brush.linearGradient(listOf(colors.primary, colors.tertiary))),
    ) {
        Column(Modifier.fillMaxSize().padding(18.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("FNB", style = MaterialTheme.typography.titleMedium, color = colors.onPrimary)
                Spacer(Modifier.weight(1f))
                Icon(painterResource(R.drawable.ic_bolt), null, Modifier.size(22.dp), tint = colors.onPrimary)
            }
            Spacer(Modifier.weight(1f))
            Text(
                "••••  ••••  ••••  " + last4,
                style = MaterialTheme.typography.titleLarge,
                color = colors.onPrimary,
            )
            Spacer(Modifier.height(Space.Small))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(holder, style = MaterialTheme.typography.labelMedium, color = colors.onPrimary)
                Spacer(Modifier.weight(1f))
                Text(expiry, style = MaterialTheme.typography.labelMedium, color = colors.onPrimary)
            }
        }
    }
}

@Composable
fun ImagePagerBackend(count: Int, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    val tones = listOf(colors.primaryContainer, colors.secondaryContainer, colors.tertiaryContainer)
    val pager = rememberPagerState { count }
    Box(modifier.fillMaxWidth()) {
        HorizontalPager(state = pager, modifier = Modifier.fillMaxWidth().height(200.dp)) { page ->
            Box(
                Modifier
                    .fillMaxSize()
                    .background(tones[page % tones.size]),
                contentAlignment = Alignment.Center,
            ) {
                Text("Photo ${page + 1}", style = MaterialTheme.typography.titleMedium)
            }
        }
        Surface(
            shape = CircleShape,
            color = colors.scrim.copy(alpha = 0.6f),
            contentColor = colors.onSurface,
            modifier = Modifier.align(Alignment.TopEnd).padding(Space.Compact),
        ) {
            Text(
                "${pager.currentPage + 1} / $count",
                Modifier.padding(horizontal = Space.Compact, vertical = Space.Snug),
                style = MaterialTheme.typography.labelSmall,
            )
        }
        Row(
            Modifier.align(Alignment.BottomCenter).padding(Space.Compact),
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            repeat(count) { index ->
                val current = pager.currentPage == index
                val width by animateDpAsState(if (current) 18.dp else Space.Cozy, label = "dot")
                Box(Modifier.size(width, Space.Cozy).background(if (current) colors.primary else colors.outlineVariant, CircleShape))
            }
        }
    }
}
