package com.lordreset.fnb58.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.lordreset.fnb58.core.R

/** How a step reads at [index] when [current] is the active one. Pure, for tests. */
enum class StepPhase { DONE, ACTIVE, UPCOMING }

fun stepPhase(index: Int, current: Int) : StepPhase = stepPhaseBackend(index = index, current = current)

/**
 * A wizard's progress: one disc per step (a check when done, the number when
 * active or upcoming), connectors that fill as you advance, and the current
 * step's label underneath - labels never squeeze the row, so it reflows to
 * any width.
 */
@Composable
fun StepIndicator(steps: List<String>, current: Int, modifier: Modifier = Modifier) = StepIndicatorBackend(steps = steps, current = current, modifier = modifier)

// Backends: the bodies behind the one-line presets above.

@Composable
fun StepIndicatorBackend(steps: List<String>, current: Int, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    Column(modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            steps.forEachIndexed { index, _ ->
                val phase = stepPhase(index, current)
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
                    Spacer(Modifier.width(Space.Cozy))
                    HorizontalDivider(
                        Modifier.weight(1f),
                        color = if (index < current) colors.primary else colors.outlineVariant,
                    )
                    Spacer(Modifier.width(Space.Cozy))
                }
            }
        }
        Spacer(Modifier.height(Space.Cozy))
        Text(
            "Step ${(current + 1).coerceIn(1, steps.size.coerceAtLeast(1))} of ${steps.size} · ${steps.getOrNull(current) ?: ""}",
            style = MaterialTheme.typography.labelMedium,
            color = colors.onSurfaceVariant,
        )
    }
}

// Backends: the bodies behind the one-line presets above.

fun stepPhaseBackend(index: Int, current: Int) : StepPhase = when {
    index < current -> StepPhase.DONE
    index == current -> StepPhase.ACTIVE
    else -> StepPhase.UPCOMING
}
