package com.lordreset.fnb58.ui.components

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

/** State of a step in a timeline. */
enum class StepState { DONE, CURRENT, TODO }

/** Derive step states from a current index (0-based). Pure, tested. */
fun stepStates(count: Int, currentIndex: Int): List<StepState> = List(count) { i ->
    when {
        i < currentIndex -> StepState.DONE
        i == currentIndex -> StepState.CURRENT
        else -> StepState.TODO
    }
}

/** Vertical timeline/stepper. */
@Composable
fun VerticalTimeline(
    steps: List<String>,
    currentIndex: Int,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val states = stepStates(steps.size, currentIndex)
    Column(modifier.fillMaxWidth()) {
        steps.forEachIndexed { i, label ->
            val state = states[i]
            Row(Modifier.fillMaxWidth()) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.width(32.dp)) {
                    val dotColor = when (state) {
                        StepState.DONE -> colors.primary
                        StepState.CURRENT -> colors.primary
                        StepState.TODO -> colors.outlineVariant
                    }
                    Box(
                        Modifier.size(20.dp).clip(CircleShape).background(dotColor),
                        contentAlignment = Alignment.Center,
                    ) {
                        val mark = when (state) {
                            StepState.DONE -> "✓"
                            StepState.CURRENT -> "•"
                            StepState.TODO -> ""
                        }
                        Text(mark, color = if (state == StepState.TODO) colors.onSurfaceVariant else colors.onPrimary, style = MaterialTheme.typography.labelSmall)
                    }
                    if (i != steps.lastIndex) {
                        Box(
                            Modifier.width(2.dp).height(28.dp).background(
                                if (state == StepState.DONE) colors.primary else colors.outlineVariant,
                            ),
                        )
                    }
                }
                Spacer(Modifier.width(10.dp))
                Column(Modifier.padding(bottom = if (i == steps.lastIndex) 0.dp else 12.dp)) {
                    Text(
                        label,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = if (state == StepState.CURRENT) FontWeight.Bold else FontWeight.Normal,
                        color = if (state == StepState.TODO) colors.onSurfaceVariant else colors.onSurface,
                    )
                    Text(
                        when (state) {
                            StepState.DONE -> "Done"
                            StepState.CURRENT -> "In progress"
                            StepState.TODO -> "Pending"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

/** Pads/splits an OTP string into fixed-size slots. Pure, tested. */
fun otpSlots(code: String, length: Int = 6): List<Char?> {
    val digits = code.filter { it.isDigit() }.take(length)
    return List(length) { i -> digits.getOrNull(i) }
}

/** OTP slot row display. */
@Composable
fun OtpCodeDisplay(
    code: String,
    length: Int = 6,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val slots = otpSlots(code, length)
    Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)) {
        slots.forEach { ch ->
            Surface(
                shape = MaterialTheme.shapes.medium,
                color = if (ch != null) colors.primaryContainer else colors.surfaceContainerHigh,
                modifier = Modifier.size(44.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        ch?.toString() ?: "·",
                        style = MaterialTheme.typography.titleMedium,
                        color = if (ch != null) colors.onPrimaryContainer else colors.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

/** A notification/inbox row. */
@Composable
fun InboxItem(
    title: String,
    body: String,
    time: String,
    unread: Boolean,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    Row(
        modifier.fillMaxWidth().padding(vertical = 8.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Box(
            Modifier.padding(top = 6.dp).size(8.dp).clip(CircleShape)
                .background(if (unread) colors.primary else Color.Transparent),
        )
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    title,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = if (unread) FontWeight.Bold else FontWeight.Normal,
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(time, style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
            }
            Text(body, style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant, maxLines = 2, overflow = TextOverflow.Ellipsis)
        }
    }
}
