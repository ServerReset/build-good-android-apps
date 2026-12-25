package com.lordreset.fnb58.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.lordreset.fnb58.core.R

/** How an inline notice reads: its colours and its glyph. */
enum class NoticeTone { INFO, SUCCESS, WARNING, ERROR }

/**
 * A non-blocking message in the page flow (a warning under a form, a success
 * after a save): tone-coloured surface, icon, optional title, optional action.
 */
@Composable
fun InlineNotice(
    text: String,
    modifier: Modifier = Modifier,
    tone: NoticeTone = NoticeTone.INFO,
    title: String? = null,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
) = InlineNoticeBackend(text = text, modifier = modifier, tone = tone, title = title, actionLabel = actionLabel, onAction = onAction)

/**
 * A single number that matters, with an optional delta: the arrow and colour
 * say up/down (good/bad is the caller's choice of [deltaGood]), and a footnote
 * carries the context.
 */
@Composable
fun StatCard(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    unit: String = "",
    delta: Float? = null,
    deltaGood: Boolean = true,
    footnote: String? = null,
) = StatCardBackend(label = label, value = value, modifier = modifier, unit = unit, delta = delta, deltaGood = deltaGood, footnote = footnote)

// Backends: the bodies behind the one-line presets above.

@Composable
fun InlineNoticeBackend(text: String, modifier: Modifier, tone: NoticeTone, title: String?, actionLabel: String?, onAction: (() -> Unit)?) {
    val colors = MaterialTheme.colorScheme
    val container: Color
    val content: Color
    val icon: Int
    when (tone) {
        NoticeTone.INFO -> { container = colors.secondaryContainer; content = colors.onSecondaryContainer; icon = R.drawable.ic_auto_awesome }
        NoticeTone.SUCCESS -> { container = colors.primaryContainer; content = colors.onPrimaryContainer; icon = R.drawable.ic_check_circle }
        NoticeTone.WARNING -> { container = colors.tertiaryContainer; content = colors.onTertiaryContainer; icon = R.drawable.ic_warning }
        NoticeTone.ERROR -> { container = colors.errorContainer; content = colors.onErrorContainer; icon = R.drawable.ic_warning }
    }
    Surface(shape = MaterialTheme.shapes.medium, color = container, contentColor = content, modifier = modifier.fillMaxWidth()) {
        Row(Modifier.padding(horizontal = Space.Trim, vertical = Space.Medium), verticalAlignment = Alignment.CenterVertically) {
            Icon(painterResource(icon), null, Modifier.size(Space.Wide))
            Spacer(Modifier.width(Space.Compact))
            Column(Modifier.weight(1f)) {
                if (title != null) Text(title, style = MaterialTheme.typography.titleSmall)
                Text(text, style = MaterialTheme.typography.bodySmall)
            }
            if (actionLabel != null && onAction != null) {
                TextButton(onClick = onAction) { Text(actionLabel) }
            }
        }
    }
}

@Composable
fun StatCardBackend(label: String, value: String, modifier: Modifier, unit: String, delta: Float?, deltaGood: Boolean, footnote: String?) {
    val colors = MaterialTheme.colorScheme
    Surface(shape = MaterialTheme.shapes.largeIncreased, color = colors.surfaceContainerLow, modifier = modifier) {
        Column(Modifier.padding(Space.Roomy)) {
            Text(label, style = MaterialTheme.typography.labelMedium, color = colors.onSurfaceVariant)
            Spacer(Modifier.height(Space.Cozy))
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    value,
                    style = MaterialTheme.typography.headlineMedium.copy(fontFeatureSettings = "tnum"),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (unit.isNotEmpty()) {
                    Spacer(Modifier.width(Space.Snug))
                    Text(unit, style = MaterialTheme.typography.titleSmall, color = colors.onSurfaceVariant)
                }
            }
            if (delta != null) {
                Spacer(Modifier.height(Space.Cozy))
                val up = delta >= 0f
                val tone = if (up == deltaGood) colors.primary else colors.error
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        painterResource(R.drawable.ic_expand_more),
                        null,
                        Modifier.size(Space.Roomy).then(if (up) Modifier else Modifier.rotate(180f)),
                        tint = tone,
                    )
                    Text(
                        (if (up) "+" else "−") + "%.0f%%".format(kotlin.math.abs(delta) * 100),
                        style = MaterialTheme.typography.labelMedium,
                        color = tone,
                    )
                }
            }
            if (footnote != null) {
                Text(footnote, style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
            }
        }
    }
}
