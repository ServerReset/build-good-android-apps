package com.lordreset.fnb58.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.lordreset.fnb58.core.R

/**
 * A VERTICAL wizard: steps stacked with a connector line between them, the
 * done ones checked, the current one highlighted, the rest muted - the
 * companion to the horizontal [StepIndicator].
 */
@Composable
fun VerticalStepper(
    steps: List<String>,
    current: Int,
    modifier: Modifier = Modifier,
    details: List<String?> = emptyList(),
) = VerticalStepperBackend(steps = steps, current = current, modifier = modifier, details = details)

/** A table of contents: numbered entries, the active one marked. */
@Composable
fun TableOfContents(
    entries: List<String>,
    active: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) = TableOfContentsBackend(entries = entries, active = active, onSelect = onSelect, modifier = modifier)

// Backends: the bodies behind the one-line presets above.

@Composable
fun VerticalStepperBackend(steps: List<String>, current: Int, modifier: Modifier, details: List<String?>) {
    val colors = MaterialTheme.colorScheme
    Column(modifier.fillMaxWidth()) {
        steps.forEachIndexed { index, label ->
            val phase = stepPhase(index, current)
            Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    val container = when (phase) {
                        StepPhase.DONE -> colors.primary
                        StepPhase.ACTIVE -> colors.primaryContainer
                        StepPhase.UPCOMING -> colors.surfaceContainerHighest
                    }
                    val content = when (phase) {
                        StepPhase.DONE -> colors.onPrimary
                        StepPhase.ACTIVE -> colors.onPrimaryContainer
                        StepPhase.UPCOMING -> colors.onSurfaceVariant
                    }
                    Box(Modifier.size(26.dp).background(container, CircleShape), contentAlignment = Alignment.Center) {
                        if (phase == StepPhase.DONE) {
                            Icon(painterResource(R.drawable.ic_check), null, Modifier.size(15.dp), tint = content)
                        } else {
                            Text("${index + 1}", style = MaterialTheme.typography.labelMedium, color = content)
                        }
                    }
                    if (index < steps.lastIndex) {
                        Box(
                            Modifier
                                .width(Space.Tiny)
                                .weight(1f)
                                .background(if (index < current) colors.primary else colors.outlineVariant),
                        )
                    }
                }
                Spacer(Modifier.width(Space.Medium))
                Column(Modifier.weight(1f).padding(bottom = if (index < steps.lastIndex) 18.dp else Space.None)) {
                    Text(
                        label,
                        style = MaterialTheme.typography.titleSmall,
                        color = if (phase == StepPhase.UPCOMING) colors.onSurfaceVariant else colors.onSurface,
                    )
                    details.getOrNull(index)?.let {
                        Text(it, style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
                    }
                }
            }
        }
    }
}

@Composable
fun TableOfContentsBackend(entries: List<String>, active: Int, onSelect: (Int) -> Unit, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    Column(modifier.fillMaxWidth()) {
        entries.forEachIndexed { index, entry ->
            val current = index == active
            Row(
                Modifier
                    .fillMaxWidth()
                    .clickable { onSelect(index) }
                    .padding(vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    Modifier
                        .width(3.dp)
                        .height(18.dp)
                        .background(if (current) colors.primary else androidx.compose.ui.graphics.Color.Transparent),
                )
                Spacer(Modifier.width(Space.Small))
                Text(
                    "${index + 1}. $entry",
                    Modifier.weight(1f),
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (current) colors.primary else colors.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}
