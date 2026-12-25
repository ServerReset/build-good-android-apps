package com.lordreset.fnb58.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import com.lordreset.fnb58.core.R

/**
 * The contextual action bar of a multi-select list: selection count, a clear
 * action and the actions for the selection.
 */
@Composable
fun SelectionActionBar(
    count: Int,
    actions: List<Pair<Int, String>>,
    modifier: Modifier = Modifier,
    onClose: () -> Unit = {},
    onAction: (Int) -> Unit = {},
) = SelectionActionBarBackend(count = count, actions = actions, modifier = modifier, onClose = onClose, onAction = onAction)

/**
 * A media grid: square rounded tiles in rows of [columns], each tappable, with
 * an index badge. Placeholder tones stand in for photos.
 */
@Composable
fun PhotoGrid(
    count: Int,
    modifier: Modifier = Modifier,
    columns: Int = 3,
    onOpen: (Int) -> Unit = {},
) = PhotoGridBackend(count = count, modifier = modifier, columns = columns, onOpen = onOpen)

/** The call controls: mute, camera and the red end button, as round actions. */
@Composable
fun CallControls(
    muted: Boolean,
    cameraOn: Boolean,
    onToggleMute: () -> Unit,
    onToggleCamera: () -> Unit,
    onEnd: () -> Unit,
    modifier: Modifier = Modifier,
) = CallControlsBackend(muted = muted, cameraOn = cameraOn, onToggleMute = onToggleMute, onToggleCamera = onToggleCamera, onEnd = onEnd, modifier = modifier)

/** A ticket / receipt card: header, dashed tear line, and a monospace code row. */
@Composable
fun TicketCard(
    title: String,
    subtitle: String,
    code: String,
    modifier: Modifier = Modifier,
) = TicketCardBackend(title = title, subtitle = subtitle, code = code, modifier = modifier)

// Backends: the bodies behind the one-line presets above.

@Composable
fun SelectionActionBarBackend(count: Int, actions: List<Pair<Int, String>>, modifier: Modifier, onClose: () -> Unit, onAction: (Int) -> Unit) {
    val colors = MaterialTheme.colorScheme
    Surface(shape = CircleShape, color = colors.primaryContainer, contentColor = colors.onPrimaryContainer, modifier = modifier.fillMaxWidth()) {
        Row(Modifier.padding(horizontal = Space.Cozy, vertical = Space.Tiny), verticalAlignment = Alignment.CenterVertically) {
            MorphIconButton(onClick = onClose, description = "Clear selection") {
                Icon(painterResource(R.drawable.ic_close), null)
            }
            Text("$count selected", style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
            actions.forEach { (icon, label) ->
                MorphIconButton(onClick = { onAction(icon) }, description = label) {
                    Icon(painterResource(icon), null)
                }
            }
        }
    }
}

@Composable
fun PhotoGridBackend(count: Int, modifier: Modifier, columns: Int, onOpen: (Int) -> Unit) {
    val colors = MaterialTheme.colorScheme
    val tones = listOf(colors.primaryContainer, colors.secondaryContainer, colors.tertiaryContainer, colors.surfaceContainerHighest)
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(Space.Snug)) {
        (0 until count).chunked(columns).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(Space.Snug)) {
                row.forEach { index ->
                    Box(
                        Modifier
                            .weight(1f)
                            .aspectRatio(1f)
                            .clip(MaterialTheme.shapes.small)
                            .background(tones[index % tones.size])
                            .clickable { onOpen(index) },
                        contentAlignment = Alignment.BottomEnd,
                    ) {
                        Text(
                            "${index + 1}",
                            Modifier.padding(Space.Cozy),
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.onSurfaceVariant,
                        )
                    }
                }
                repeat(columns - row.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}

@Composable
fun CallControlsBackend(muted: Boolean, cameraOn: Boolean, onToggleMute: () -> Unit, onToggleCamera: () -> Unit, onEnd: () -> Unit, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    @Composable
    fun round(description: String, active: Boolean, container: androidx.compose.ui.graphics.Color, onClick: () -> Unit, icon: Int) {
        Box(
            Modifier
                .size(Space.Ledge)
                .background(container, CircleShape)
                .clip(CircleShape)
                .clickable(onClickLabel = description, onClick = onClick),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painterResource(icon),
                description,
                Modifier.size(Space.Loose),
                tint = if (active) colors.onPrimary else colors.onSurfaceVariant,
            )
        }
    }
    Row(modifier, horizontalArrangement = Arrangement.spacedBy(Space.Roomy), verticalAlignment = Alignment.CenterVertically) {
        round("Mute", muted, if (muted) colors.primary else colors.surfaceContainerHigh, onToggleMute, R.drawable.ic_mic)
        round("Camera", cameraOn, if (cameraOn) colors.primary else colors.surfaceContainerHigh, onToggleCamera, R.drawable.ic_videocam)
        round("End call", true, colors.error, onEnd, R.drawable.ic_stop)
    }
}

@Composable
fun TicketCardBackend(title: String, subtitle: String, code: String, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    Surface(shape = MaterialTheme.shapes.largeIncreased, color = colors.surfaceContainerLow, modifier = modifier.fillMaxWidth()) {
        Column(Modifier.padding(Space.Roomy)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
            Spacer(Modifier.height(Space.Compact))
            Canvas(Modifier.fillMaxWidth().height(Space.Hairline)) {
                drawLine(
                    color = colors.outlineVariant,
                    start = Offset(0f, center.y),
                    end = Offset(size.width, center.y),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f)),
                )
            }
            Spacer(Modifier.height(Space.Compact))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Code", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
                Spacer(Modifier.weight(1f))
                Text(code, style = MaterialTheme.typography.titleMedium.copy(fontFamily = FontFamily.Monospace))
            }
        }
    }
}
