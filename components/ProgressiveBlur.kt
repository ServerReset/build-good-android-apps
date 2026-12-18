package com.lordreset.fnb58.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.chrisbanes.haze.ExperimentalHazeApi
import dev.chrisbanes.haze.HazeInput
import dev.chrisbanes.haze.HazePerformanceMode
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.blur.HazeBlurStyle
import dev.chrisbanes.haze.blur.hazeBlur

/** Which screen edge a [ProgressiveBlur] hugs. */
enum class BlurEdge { TOP, BOTTOM }

/**
 * A progressive blur hugging an edge (or any bounded area): several stacked
 * haze layers, each with a LARGER radius but a SHORTER reach, drawn weakest
 * first and strongest last - so the blur is strongest at the edge and fades
 * to nothing inward. That is the depth-of-field look of real acrylic, not a
 * flat pane with a hard edge.
 *
 * The backdrop is whatever [hazeState]'s source marked (the scrolling
 * content), so this only blurs what is actually behind it.
 */
@OptIn(ExperimentalHazeApi::class)
@Composable
fun ProgressiveBlur(
    hazeState: HazeState,
    edge: BlurEdge,
    modifier: Modifier = Modifier,
    shape: Shape = RectangleShape,
    maxBlur: Dp = 24.dp,
    layers: Int = 4,
    fuzzSides: Boolean = false,
) {
    Box(modifier.clip(shape)) {
        repeat(layers) { index ->
            // weakest (smallest radius, longest reach) first ...
            val blur = maxBlur * (index + 1) / layers
            // ... strongest (largest radius, shortest reach) last
            val reach = (layers - index).toFloat() / layers
            Box(
                Modifier
                    .matchParentSize()
                    .hazeBlur(
                        input = HazeInput.Backdrop(hazeState),
                        style = HazeBlurStyle {
                            blurRadius(blur)
                            noiseFactor(0f)
                        },
                        performanceMode = HazePerformanceMode.Performance,
                    )
                    .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
                    .drawWithContent {
                        drawContent()
                        // smoothstep-ish ramp: each layer keeps its full strength for the
                        // first third of its reach, then eases out - so the stacked layers
                        // read as one continuous depth gradient, strongest at the edge.
                        val stops = if (edge == BlurEdge.TOP) {
                            arrayOf(
                                0f to Color.Black,
                                reach * 0.30f to Color.Black.copy(alpha = 0.92f),
                                reach * 0.55f to Color.Black.copy(alpha = 0.62f),
                                reach * 0.78f to Color.Black.copy(alpha = 0.26f),
                                reach to Color.Transparent,
                                1f to Color.Transparent,
                            )
                        } else {
                            arrayOf(
                                0f to Color.Transparent,
                                1f - reach to Color.Transparent,
                                1f - reach * 0.78f to Color.Black.copy(alpha = 0.26f),
                                1f - reach * 0.55f to Color.Black.copy(alpha = 0.62f),
                                1f - reach * 0.30f to Color.Black.copy(alpha = 0.92f),
                                1f to Color.Black,
                            )
                        }
                        drawRect(Brush.verticalGradient(*stops), blendMode = BlendMode.DstIn)
                        if (fuzzSides) {
                            // Feather the ends too: without it the blur stops on the
                            // pill's outline and reads as a clipped pane.
                            drawRect(
                                Brush.horizontalGradient(
                                    0f to Color.Transparent,
                                    0.18f to Color.Black,
                                    0.82f to Color.Black,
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
