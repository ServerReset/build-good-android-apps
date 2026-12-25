package com.lordreset.fnb58.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.lordreset.fnb58.core.R
import com.lordreset.fnb58.ui.theme.StudioShape

/** A horizontal strip of media thumbnails; the picked one gets a ring. */
@Composable
fun MediaThumbnailStrip(
    count: Int,
    selected: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) = MediaThumbnailStripBackend(count = count, selected = selected, onSelect = onSelect, modifier = modifier)

/** Wrapping tag cloud: each tag a pill, sizes stepping down so a big set still reads. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TagCloud(
    tags: List<String>,
    modifier: Modifier = Modifier,
    onTagClick: (String) -> Unit = {},
) = TagCloudBackend(tags = tags, modifier = modifier, onTagClick = onTagClick)

/** An avatar with a camera badge: tap to pick a new photo. */
@Composable
fun AvatarUpload(
    name: String,
    onPick: () -> Unit,
    modifier: Modifier = Modifier,
    size: androidx.compose.ui.unit.Dp = 72.dp,
) = AvatarUploadBackend(name = name, onPick = onPick, modifier = modifier, size = size)

// Backends: the bodies behind the one-line presets above.

@Composable
fun MediaThumbnailStripBackend(count: Int, selected: Int, onSelect: (Int) -> Unit, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    val tones = listOf(colors.primaryContainer, colors.secondaryContainer, colors.tertiaryContainer)
    LazyRow(modifier, horizontalArrangement = Arrangement.spacedBy(Space.Small)) {
        itemsIndexed(List(count) { it }) { index, _ ->
            val active = index == selected
            Box(
                Modifier
                    .size(72.dp)
                    .clip(RoundedCornerShape(StudioShape.Small))
                    .background(tones[index % tones.size])
                    .then(if (active) Modifier.border(3.dp, colors.primary, RoundedCornerShape(StudioShape.Small)) else Modifier)
                    .clickable { onSelect(index) },
                contentAlignment = Alignment.BottomEnd,
            ) {
                Text(
                    "${index + 1}",
                    Modifier.padding(5.dp),
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
fun TagCloudBackend(tags: List<String>, modifier: Modifier, onTagClick: (String) -> Unit) {
    val colors = MaterialTheme.colorScheme
    FlowRow(
        modifier,
        horizontalArrangement = Arrangement.spacedBy(Space.Cozy),
        verticalArrangement = Arrangement.spacedBy(Space.Cozy),
    ) {
        tags.forEachIndexed { index, tag ->
            val emphasis = index % 3 == 0
            Surface(
                shape = CircleShape,
                color = if (emphasis) colors.primaryContainer else colors.surfaceContainerHigh,
                contentColor = if (emphasis) colors.onPrimaryContainer else colors.onSurfaceVariant,
                modifier = Modifier.clickable { onTagClick(tag) },
            ) {
                Text(
                    tag,
                    Modifier.padding(horizontal = Space.Compact, vertical = Space.Snug),
                    style = if (emphasis) MaterialTheme.typography.labelLarge else MaterialTheme.typography.labelMedium,
                )
            }
        }
    }
}

@Composable
fun AvatarUploadBackend(name: String, onPick: () -> Unit, modifier: Modifier, size: androidx.compose.ui.unit.Dp) {
    val colors = MaterialTheme.colorScheme
    Box(modifier.size(size)) {
        Box(
            Modifier.size(size).background(colors.primaryContainer, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Text(avatarInitials(name), style = MaterialTheme.typography.headlineSmall, color = colors.onPrimaryContainer)
        }
        Box(
            Modifier
                .align(Alignment.BottomEnd)
                .size(size / 3f)
                .background(colors.primary, CircleShape)
                .border(Space.Tiny, colors.surface, CircleShape)
                .clickable(onClickLabel = "Change photo", onClick = onPick),
            contentAlignment = Alignment.Center,
        ) {
            Icon(painterResource(R.drawable.ic_photo_camera), null, Modifier.size(size / 7f), tint = colors.onPrimary)
        }
    }
}
