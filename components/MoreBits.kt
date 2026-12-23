package com.lordreset.fnb58.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.lordreset.fnb58.core.R

/** One row of a [ComparisonTable]: a feature and whether each plan has it. */
data class ComparisonRow(val feature: String, val included: List<Boolean>)

/**
 * A feature comparison: header row of plan names, one row per feature with a
 * check or a dash per plan. Booleans only, so it is trivially testable.
 */
@Composable
fun ComparisonTable(
    plans: List<String>,
    rows: List<ComparisonRow>,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    Surface(shape = MaterialTheme.shapes.largeIncreased, color = colors.surfaceContainerLow, modifier = modifier.fillMaxWidth()) {
        Column(Modifier.padding(vertical = 8.dp)) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 6.dp)) {
                Spacer(Modifier.weight(1.4f))
                plans.forEach { plan ->
                    Text(
                        plan,
                        Modifier.weight(1f),
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            HorizontalDivider(Modifier.padding(horizontal = 14.dp))
            rows.forEach { row ->
                Row(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(row.feature, Modifier.weight(1.4f), style = MaterialTheme.typography.bodyMedium)
                    row.included.forEach { has ->
                        Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                            Icon(
                                painterResource(if (has) R.drawable.ic_check else R.drawable.ic_close),
                                contentDescription = if (has) "Included" else "Not included",
                                Modifier.size(17.dp),
                                tint = if (has) colors.primary else colors.outlineVariant,
                            )
                        }
                    }
                }
            }
        }
    }
}

/** A section label with an "See all" style action on the right. */
@Composable
fun SectionHeaderWithAction(
    title: String,
    actionLabel: String,
    onAction: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(title, Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
        Text(
            actionLabel,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.clickable(onClick = onAction).padding(4.dp),
        )
    }
}

/** One emoji reaction and how many people chose it. */
data class Reaction(val emoji: String, val count: Int)

/** Total reactions - what a "12 reactions" label shows. Pure, tested. */
fun reactionTotal(reactions: List<Reaction>): Int = reactions.sumOf { it.count }

/** A row of tappable reaction chips; the caller's own reaction is tinted. */
@Composable
fun ReactionRow(
    reactions: List<Reaction>,
    myReaction: String?,
    onToggle: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    Row(modifier, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        reactions.forEach { reaction ->
            val mine = reaction.emoji == myReaction
            Surface(
                shape = CircleShape,
                color = if (mine) colors.primaryContainer else colors.surfaceContainerHigh,
                modifier = Modifier.clickable { onToggle(reaction.emoji) },
            ) {
                Row(Modifier.padding(horizontal = 10.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(reaction.emoji, style = MaterialTheme.typography.bodyMedium)
                    Spacer(Modifier.width(4.dp))
                    Text(
                        "${reaction.count}",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (mine) colors.onPrimaryContainer else colors.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

/** An avatar with an optional presence dot at its corner. */
@Composable
fun AvatarWithPresence(
    name: String,
    modifier: Modifier = Modifier,
    online: Boolean = true,
    size: androidx.compose.ui.unit.Dp = 44.dp,
) {
    val colors = MaterialTheme.colorScheme
    Box(modifier.size(size)) {
        Box(
            Modifier.size(size).background(colors.primaryContainer, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Text(avatarInitials(name), style = MaterialTheme.typography.titleSmall, color = colors.onPrimaryContainer)
        }
        Box(
            Modifier
                .align(Alignment.BottomEnd)
                .size(size / 3.5f)
                .background(if (online) colors.primary else colors.outline, CircleShape)
                .border(2.dp, colors.surface, CircleShape),
        )
    }
}
