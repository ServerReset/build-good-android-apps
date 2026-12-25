package com.lordreset.fnb58.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.chrisbanes.haze.ExperimentalHazeApi
import dev.chrisbanes.haze.HazeInput
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.blur.HazeBlurStyle
import dev.chrisbanes.haze.blur.hazeBlur

/** Which screen edge a [ProgressiveBlur] hugs. */
enum class BlurEdge { TOP, BOTTOM }

/**
 * Acrylic behind an edge: one blur pass over exactly the bar's own area, with
 * a short feather only where it meets the content.
 *
 * The lesson from many iterations: inside a bar-height strip a multi-band
 * "progressive" ramp is too compressed to read as a gradient - it looks like a
 * halo or a smear. A single moderate blur, held across the bar and released
 * over the last few dp, is what actually looks clean.
 */
@OptIn(ExperimentalHazeApi::class)
@Composable
fun ProgressiveBlur(
    hazeState: HazeState,
    edge: BlurEdge,
    modifier: Modifier = Modifier,
    shape: Shape = RectangleShape,
    blur: Dp = Space.Small,
    fuzzSides: Boolean = false,
) = ProgressiveBlurBackend(hazeState = hazeState, edge = edge, modifier = modifier, shape = shape, blur = blur, fuzzSides = fuzzSides)

// Backends: the bodies behind the one-line presets above.

@Composable
fun ProgressiveBlurBackend(hazeState: HazeState, edge: BlurEdge, modifier: Modifier, shape: Shape, blur: Dp, fuzzSides: Boolean) {
    BoxWithConstraints(
        modifier.clip(shape),
        contentAlignment = if (edge == BlurEdge.TOP) Alignment.TopCenter else Alignment.BottomCenter,
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .height(maxHeight)
                .hazeBlur(
                    input = HazeInput.Backdrop(hazeState),
                    style = HazeBlurStyle {
                        blurRadius(blur)
                        noiseFactor(0f)
                    },
                )
                .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
                .drawWithContent {
                    drawContent()
                    // Held across the bar; released only at the inner boundary.
                    val stops = if (edge == BlurEdge.TOP) {
                        arrayOf(0f to Color.Black, 0.75f to Color.Black, 1f to Color.Transparent)
                    } else {
                        arrayOf(0f to Color.Transparent, 0.25f to Color.Black, 1f to Color.Black)
                    }
                    drawRect(Brush.verticalGradient(*stops), blendMode = BlendMode.DstIn)
                    if (fuzzSides) {
                        drawRect(
                            Brush.horizontalGradient(
                                0f to Color.Transparent,
                                0.20f to Color.Black,
                                0.80f to Color.Black,
                                1f to Color.Transparent,
                            ),
                            blendMode = BlendMode.DstIn,
                        )
                    }
                },
        )
    }
}
