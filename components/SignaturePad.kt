package com.lordreset.fnb58.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import com.lordreset.fnb58.ui.theme.StudioShape

/**
 * A signature pad: draw with a finger, clear it when wrong. Strokes live in a
 * snapshot list so each finished line is one Path, not a per-frame allocation.
 */
@Composable
fun SignaturePad(
    modifier: Modifier = Modifier,
    onChanged: (Boolean) -> Unit = {},
) = SignaturePadBackend(modifier = modifier, onChanged = onChanged)

// Backends: the bodies behind the one-line presets above.

@Composable
fun SignaturePadBackend(modifier: Modifier, onChanged: (Boolean) -> Unit) {
    val colors = MaterialTheme.colorScheme
    val strokes = remember { mutableStateListOf<List<Offset>>() }
    var current by remember { mutableStateOf(listOf<Offset>()) }
    val ink = colors.onSurface
    Column(modifier.fillMaxWidth()) {
        Canvas(
            Modifier
                .fillMaxWidth()
                .height(140.dp)
                .background(colors.surfaceContainerLow, RoundedCornerShape(StudioShape.Standard))
                .border(Space.Hairline, colors.outlineVariant, RoundedCornerShape(StudioShape.Standard))
                .pointerInput(Unit) {
                    detectDragGestures(
                        onDragStart = { current = listOf(it) },
                        onDrag = { change, _ ->
                            change.consume()
                            current = current + change.position
                        },
                        onDragEnd = {
                            if (current.size > 1) {
                                strokes.add(current)
                                onChanged(true)
                            }
                            current = emptyList()
                        },
                    )
                },
        ) {
            val drawOne = { points: List<Offset> ->
                if (points.size > 1) {
                    val path = Path().apply {
                        moveTo(points.first().x, points.first().y)
                        points.drop(1).forEach { lineTo(it.x, it.y) }
                    }
                    drawPath(path, ink, style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round))
                }
            }
            strokes.forEach(drawOne)
            drawOne(current)
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End, verticalAlignment = Alignment.CenterVertically) {
            Text(
                if (strokes.isEmpty()) "Sign above" else "${strokes.size} stroke(s)",
                style = MaterialTheme.typography.labelSmall,
                color = colors.onSurfaceVariant,
                modifier = Modifier.weight(1f),
            )
            TextButton(onClick = {
                strokes.clear()
                current = emptyList()
                onChanged(false)
            }) { Text("Clear") }
        }
    }
}
