package com.lordreset.fnb58.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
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
 * Progressive acrylic behind an edge: the strip is cut into [bands] slices,
 * the slice at the screen edge blurred hardest, each further slice weaker -
 * hard blur outside, soft blur inside.
 *
 * Each slice is drawn FULLY blurred (opaque) at its own radius and is only
 * feathered where it meets its neighbour, so the strength ramps by slices
 * instead of one blur being faded out with alpha (which lets sharp content
 * through and turns muddy when layers overlap).
 */
@OptIn(ExperimentalHazeApi::class)
@Composable
fun ProgressiveBlur(
    hazeState: HazeState,
    edge: BlurEdge,
    modifier: Modifier = Modifier,
    shape: Shape = RectangleShape,
    maxBlur: Dp = 16.dp,
    bands: Int = 4,
    fuzzSides: Boolean = false,
) {
    BoxWithConstraints(
        modifier.clip(shape),
        contentAlignment = if (edge == BlurEdge.TOP) Alignment.TopCenter else Alignment.BottomCenter,
    ) {
        val total = maxHeight
        val slice = total / bands
        for (index in 0 until bands) {
            // hard at the edge, soft inside
            val blur = maxBlur * (1f - index.toFloat() / bands)
            // each slice overlaps its neighbour by half a slice so the seams can feather
            val bandHeight = slice * 1.5f
            val offsetFromEdge = slice * index - slice * 0.25f
            Box(
                Modifier
                    .align(if (edge == BlurEdge.TOP) Alignment.TopCenter else Alignment.BottomCenter)
                    .fillMaxWidth()
                    .height(bandHeight.coerceAtMost(total))
                    .offset(y = if (edge == BlurEdge.TOP) offsetFromEdge else -offsetFromEdge)
                    .hazeBlur(
                        input = HazeInput.Backdrop(hazeState),
                        style = HazeBlurStyle {
                            blurRadius(blur.coerceAtLeast(0.5.dp))
                            noiseFactor(0f)
                        },
                    )
                    .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
                    .drawWithContent {
                        drawContent()
                        // Opaque through the slice, feathered only at the seams:
                        // the outermost slice holds the screen edge, the innermost
                        // fades to nothing.
                        val first = index == 0
                        val last = index == bands - 1
                        val stops = if (edge == BlurEdge.TOP) {
                            arrayOf(
                                0f to if (first) Color.Black else Color.Transparent,
                                0.25f to Color.Black,
                                0.75f to Color.Black,
                                1f to if (last) Color.Transparent else Color.Transparent,
                            )
                        } else {
                            arrayOf(
                                0f to Color.Transparent,
                                0.25f to Color.Black,
                                0.75f to Color.Black,
                                1f to if (first) Color.Black else Color.Transparent,
                            )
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
}
