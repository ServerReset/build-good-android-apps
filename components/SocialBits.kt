package com.lordreset.fnb58.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.lordreset.fnb58.core.R
import java.util.Locale

/** The net score of a vote row (never negative, Reddit-style). Pure, tested. */
fun voteScore(up: Int, down: Int): Int = (up - down).coerceAtLeast(0)

/** 999 stays, 1_234 -> "1.2K", 3_400_000 -> "3.4M". Pure, tested. */
fun formatCompactCount(count: Int) : String = formatCompactCountBackend(count = count)

/** Up / score / down, with the current vote tinted. */
@Composable
fun VoteRow(up: Int, down: Int, myVote: Int, onVote: (Int) -> Unit, modifier: Modifier = Modifier) = VoteRowBackend(up = up, down = down, myVote = myVote, onVote = onVote, modifier = modifier)

/** A row of share targets: round icon buttons with small captions. */
@Composable
fun ShareRow(targets: List<Pair<Int, String>>, onShare: (Int) -> Unit, modifier: Modifier = Modifier) = ShareRowBackend(targets = targets, onShare = onShare, modifier = modifier)

/** A label + value that copies itself when tapped - the "API key / address" row. */
@Composable
fun CopyableValue(label: String, value: String, modifier: Modifier = Modifier, onCopy: (String) -> Unit = {}) = CopyableValueBackend(label = label, value = value, modifier = modifier, onCopy = onCopy)

// Backends: the bodies behind the one-line presets above.

@Composable
fun VoteRowBackend(up: Int, down: Int, myVote: Int, onVote: (Int) -> Unit, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    Row(modifier, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Space.Snug)) {
        MorphIconButton(onClick = { onVote(if (myVote == 1) 0 else 1) }, description = "Upvote", filled = myVote == 1) {
            Icon(painterResource(R.drawable.ic_expand_more), null, Modifier.rotate(180f))
        }
        Text(formatCompactCount(voteScore(up, down)), style = MaterialTheme.typography.titleSmall)
        MorphIconButton(onClick = { onVote(if (myVote == -1) 0 else -1) }, description = "Downvote", filled = myVote == -1) {
            Icon(painterResource(R.drawable.ic_expand_more), null)
        }
    }
}

@Composable
fun ShareRowBackend(targets: List<Pair<Int, String>>, onShare: (Int) -> Unit, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    Row(modifier, horizontalArrangement = Arrangement.spacedBy(Space.Trim)) {
        targets.forEach { (icon, label) ->
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    Modifier.size(Space.Broad).clip(CircleShape).background(colors.surfaceContainerHigh).clickable { onShare(icon) },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(painterResource(icon), label, Modifier.size(22.dp), tint = colors.primary)
                }
                Text(label, style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
            }
        }
    }
}

@Composable
fun CopyableValueBackend(label: String, value: String, modifier: Modifier, onCopy: (String) -> Unit) {
    val colors = MaterialTheme.colorScheme
    Row(
        modifier.fillMaxWidth().clickable { onCopy(value) }.padding(vertical = Space.Small),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
            Text(value, style = MaterialTheme.typography.bodyMedium)
        }
        Icon(painterResource(R.drawable.ic_content_copy), "Copy $label", Modifier.size(18.dp), tint = colors.onSurfaceVariant)
    }
}

// Backends: the bodies behind the one-line presets above.

fun formatCompactCountBackend(count: Int) : String = when {
    count < 1_000 -> "$count"
    count < 1_000_000 -> String.format(Locale.US, "%.1fK", count / 1_000f).replace(".0K", "K")
    else -> String.format(Locale.US, "%.1fM", count / 1_000_000f).replace(".0M", "M")
}
