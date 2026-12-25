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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

/** How an NPS answer is classified. Pure, tested. */
enum class NpsBucket { DETRACTOR, PASSIVE, PROMOTER }

/** The standard NPS bands: 0-6 detractor, 7-8 passive, 9-10 promoter. Pure, tested. */
fun npsBucket(score: Int) : NpsBucket = npsBucketBackend(score = score)

/**
 * A coach mark: the little card that points at a new control once, explains
 * it, and goes away ("Got it").
 */
@Composable
fun CoachMark(title: String, message: String, onDismiss: () -> Unit, modifier: Modifier = Modifier, onSkip: (() -> Unit)? = null) = CoachMarkBackend(title = title, message = message, onDismiss = onDismiss, modifier = modifier, onSkip = onSkip)

/** The 0-10 recommendation scale with its bands and an optional note field spot. */
@Composable
fun NpsScale(selected: Int?, onSelect: (Int) -> Unit, modifier: Modifier = Modifier) = NpsScaleBackend(selected = selected, onSelect = onSelect, modifier = modifier)

/** A survey question with single-choice answers as radio rows. */
@Composable
fun SurveyOptions(question: String, options: List<String>, selected: Int?, onSelect: (Int) -> Unit, modifier: Modifier = Modifier) = SurveyOptionsBackend(question = question, options = options, selected = selected, onSelect = onSelect, modifier = modifier)

// Backends: the bodies behind the one-line presets above.

@Composable
fun CoachMarkBackend(title: String, message: String, onDismiss: () -> Unit, modifier: Modifier, onSkip: (() -> Unit)?) {
    val colors = MaterialTheme.colorScheme
    Surface(
        shape = MaterialTheme.shapes.largeIncreased,
        color = colors.inverseSurface,
        contentColor = colors.inverseOnSurface,
        tonalElevation = Space.Cozy,
        modifier = modifier,
    ) {
        Column(Modifier.padding(Space.Roomy)) {
            Text(title, style = MaterialTheme.typography.titleSmall)
            Spacer(Modifier.height(Space.Snug))
            Text(message, style = MaterialTheme.typography.bodySmall)
            Spacer(Modifier.height(Space.Cozy))
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (onSkip != null) {
                    TextButton(onClick = onSkip) { Text("Skip", color = colors.inverseOnSurface.copy(alpha = 0.7f)) }
                }
                Spacer(Modifier.weight(1f))
                TextButton(onClick = onDismiss) { Text("Got it", color = colors.inversePrimary) }
            }
        }
    }
}

@Composable
fun NpsScaleBackend(selected: Int?, onSelect: (Int) -> Unit, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    Column(modifier.fillMaxWidth()) {
        Text("How likely are you to recommend this app?", style = MaterialTheme.typography.titleSmall)
        Spacer(Modifier.height(Space.Small))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
            (0..10).forEach { score ->
                val active = selected == score
                Box(
                    Modifier
                        .weight(1f)
                        .height(36.dp)
                        .clip(MaterialTheme.shapes.small)
                        .background(if (active) colors.primary else colors.surfaceContainerHigh)
                        .clickable { onSelect(score) },
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        "$score",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (active) colors.onPrimary else colors.onSurfaceVariant,
                    )
                }
            }
        }
        Spacer(Modifier.height(Space.Snug))
        Row(Modifier.fillMaxWidth()) {
            Text("Not at all", Modifier.weight(1f), style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
            Text("Very likely", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
        }
        if (selected != null) {
            val bucket = npsBucket(selected)
            Spacer(Modifier.height(Space.Snug))
            Text(
                when (bucket) {
                    NpsBucket.DETRACTOR -> "Thanks - what would make it better?"
                    NpsBucket.PASSIVE -> "Thanks for the honest answer."
                    NpsBucket.PROMOTER -> "Great - tell a friend!"
                },
                style = MaterialTheme.typography.bodySmall,
                color = colors.primary,
            )
        }
    }
}

@Composable
fun SurveyOptionsBackend(question: String, options: List<String>, selected: Int?, onSelect: (Int) -> Unit, modifier: Modifier) {
    Column(modifier.fillMaxWidth()) {
        Text(question, style = MaterialTheme.typography.titleSmall)
        Spacer(Modifier.height(Space.Snug))
        options.forEachIndexed { index, option ->
            Row(
                Modifier.fillMaxWidth().clickable { onSelect(index) }.padding(vertical = Space.Tiny),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                RadioButton(selected = selected == index, onClick = { onSelect(index) })
                Text(option, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
            }
        }
    }
}

// Backends: the bodies behind the one-line presets above.

fun npsBucketBackend(score: Int) : NpsBucket = when {
    score <= 6 -> NpsBucket.DETRACTOR
    score <= 8 -> NpsBucket.PASSIVE
    else -> NpsBucket.PROMOTER
}
