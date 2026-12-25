package com.lordreset.fnb58.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.rememberTransformableState
import androidx.compose.foundation.gestures.transformable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.foundation.clickable
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.lordreset.fnb58.core.R
import kotlin.math.roundToInt

/** A place on the map, in world units. */
data class MapMarker(val id: String, val label: String, val x: Float, val y: Float)

/**
 * Where a world point lands on screen for a pan/zoom viewport. Pure, so the
 * projection is unit-tested instead of eyeballed.
 */
fun mapScreenPosition(x: Float, y: Float, panX: Float, panY: Float, zoom: Float, viewportWidth: Float, viewportHeight: Float,) : Offset = mapScreenPositionBackend(x = x, y = y, panX = panX, panY = panY, zoom = zoom, viewportWidth = viewportWidth, viewportHeight = viewportHeight)

/**
 * A self-contained map surface (no map SDK, no network): a procedurally drawn
 * street grid, blocks and a river that pan and pinch-zoom under
 * [Modifier.transformable], tappable markers, a floating glass control cluster
 * and an optional popup that slides in over the map when a marker is picked.
 *
 * Performance: pan/zoom live in snapshot state read INSIDE the draw lambda, so
 * a gesture invalidates drawing only - never composition. Markers are laid out
 * with `Modifier.offset { }` (layout phase).
 */
@Composable
fun StudioMap(markers: List<MapMarker>, modifier: Modifier = Modifier, selectedId: String? = null, onMarkerClick: (MapMarker) -> Unit = {}, popup: @Composable ((MapMarker) -> Unit)? = null) = StudioMapBackend(markers = markers, modifier = modifier, selectedId = selectedId, onMarkerClick = onMarkerClick, popup = popup)

// Backends: the bodies behind the one-line presets above.

@Composable
fun StudioMapBackend(markers: List<MapMarker>, modifier: Modifier, selectedId: String?, onMarkerClick: (MapMarker) -> Unit, popup: @Composable ((MapMarker) -> Unit)?) {
    val colors = MaterialTheme.colorScheme
    var panX by remember { mutableFloatStateOf(0f) }
    var panY by remember { mutableFloatStateOf(0f) }
    var zoom by remember { mutableFloatStateOf(1f) }
    val transformable = rememberTransformableState { zoomChange, panChange, _ ->
        zoom = (zoom * zoomChange).coerceIn(0.6f, 3f)
        panX -= panChange.x / zoom
        panY -= panChange.y / zoom
    }
    val roadColor = colors.outlineVariant
    val blockColor = colors.surfaceContainerHigh
    val riverColor = colors.tertiaryContainer
    val selected = markers.firstOrNull { it.id == selectedId }
    var mapSize by remember { mutableStateOf(androidx.compose.ui.unit.IntSize.Zero) }

    Box(
        modifier
            .fillMaxWidth()
            .height(300.dp)
            .clip(MaterialTheme.shapes.largeIncreased)
            .background(colors.surfaceContainerLow)
            .onSizeChanged { mapSize = it }
            .transformable(transformable),
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val spacing = 90f * zoom
            if (spacing > 6f) {
                var x = (panX * zoom) % spacing
                while (x < size.width) {
                    drawLine(roadColor, Offset(x, 0f), Offset(x, size.height), strokeWidth = 1.5f)
                    x += spacing
                }
                var y = (panY * zoom) % spacing
                while (y < size.height) {
                    drawLine(roadColor, Offset(0f, y), Offset(size.width, y), strokeWidth = 1.5f)
                    y += spacing
                }
            }
            // a few blocks, deterministic from their world position
            for (i in 0 until 12) {
                val wx = (i % 4) * 220f - 330f
                val wy = (i / 4) * 200f - 200f
                val p = mapScreenPosition(wx, wy, panX, panY, zoom, size.width, size.height)
                drawRoundRect(
                    color = blockColor,
                    topLeft = p,
                    size = androidx.compose.ui.geometry.Size(120f * zoom, 90f * zoom),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(10f * zoom),
                )
            }
            // the river: a wide band across the world
            val river = Path().apply {
                val a = mapScreenPosition(-600f, 160f, panX, panY, zoom, size.width, size.height)
                val b = mapScreenPosition(600f, 260f, panX, panY, zoom, size.width, size.height)
                moveTo(a.x, a.y)
                quadraticBezierTo(size.width / 2f, (a.y + b.y) / 2f + 120f * zoom, b.x, b.y)
            }
            drawPath(river, riverColor, style = Stroke(width = 34f * zoom, cap = androidx.compose.ui.graphics.StrokeCap.Round))
        }

        markers.forEach { marker ->
            val isSelected = marker.id == selectedId
            Box(
                Modifier
                    .offset {
                        // read pan/zoom in the layout lambda: layout-phase invalidation only
                        val p = mapScreenPosition(
                            marker.x, marker.y, panX, panY, zoom,
                            mapSize.width.toFloat(), mapSize.height.toFloat(),
                        )
                        IntOffset((p.x - Space.Roomy.toPx()).roundToInt(), (p.y - Space.Gap.toPx()).roundToInt())
                    }
                    .size(Space.Airy)
                    .clip(CircleShape)
                    .background(if (isSelected) colors.primary else colors.secondaryContainer)
                    .semantics { contentDescription = marker.label }
                    .clickable(
                        onClickLabel = "Show ${marker.label}",
                        onClick = { onMarkerClick(marker) },
                    ),
            )
        }

        // floating glass controls, never a bar
        Column(
            Modifier.align(Alignment.TopEnd).padding(Space.Medium),
            verticalArrangement = Arrangement.spacedBy(Space.Small),
        ) {
            LiquidGlassSurface(shape = CircleShape) {
                MorphIconButton(onClick = { zoom = (zoom * 1.3f).coerceAtMost(3f) }, description = "Zoom in") {
                    Icon(painterResource(R.drawable.ic_add), null)
                }
            }
            LiquidGlassSurface(shape = CircleShape) {
                MorphIconButton(onClick = { zoom = (zoom / 1.3f).coerceAtLeast(0.6f) }, description = "Zoom out") {
                    Icon(painterResource(R.drawable.ic_expand_more), null)
                }
            }
            LiquidGlassSurface(shape = CircleShape) {
                MorphIconButton(onClick = { panX = 0f; panY = 0f; zoom = 1f }, description = "Recenter") {
                    Icon(painterResource(R.drawable.ic_flag), null)
                }
            }
        }

        // the popup: part of the map, sliding in over it
        AnimatedVisibility(
            visible = selected != null && popup != null,
            enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
            exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(),
            modifier = Modifier.align(Alignment.BottomCenter),
        ) {
            selected?.let { marker ->
                Box(Modifier.fillMaxWidth().padding(Space.Medium)) {
                    popup?.invoke(marker)
                }
            }
        }
    }
}

// Backends: the bodies behind the one-line presets above.

fun mapScreenPositionBackend(x: Float, y: Float, panX: Float, panY: Float, zoom: Float, viewportWidth: Float, viewportHeight: Float) : Offset = Offset(
    x = viewportWidth / 2f + (x - panX) * zoom,
    y = viewportHeight / 2f + (y - panY) * zoom,
)
