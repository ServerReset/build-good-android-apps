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
import dev.chrisbanes.haze.HazePerformanceMode
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.blur.HazeBlurStyle
import dev.chrisbanes.haze.blur.hazeBlur

/** Which screen edge a [ProgressiveBlur] hugs. */
enum class BlurEdge { TOP, BOTTOM }

/**
 * A true progressive blur hugging an edge, rebuilt from scratch.
 *
 * The area is cut into [bands] layers growing from the edge, each blurred at a
 * DIFFERENT radius: the layer hugging the edge gets the full [maxBlur], every
 * layer further in a weaker one. They are drawn weakest-and-tallest first,
 * strongest-and-shortest last, each fading out toward its inner boundary - so
 * at the edge the strongest blur wins and the strength steps down smoothly
 * with distance. That is a depth gradient, unlike fading one uniform blur with
 * alpha (which only lets sharp content show through).
 *
 * The backdrop is whatever [hazeState]'s source marked, so it only blurs what
 * is actually behind it.
 */
@OptIn(ExperimentalHazeApi::class)
@Composable
fun ProgressiveBlur(
    hazeState: HazeState,
    edge: BlurEdge,
    modifier: Modifier = Modifier,
    shape: Shape = RectangleShape,
    maxBlur: Dp = 24.dp,
    bands: Int = 6,
    fuzzSides: Boolean = false,
) {
    BoxWithConstraints(
        modifier.clip(shape),
        contentAlignment = if (edge == BlurEdge.TOP) Alignment.TopCenter else Alignment.BottomCenter,
    ) {
        val total = maxHeight
        // weakest + tallest first; strongest + shortest last (on top at the edge)
        for (index in bands - 1 downTo 0) {
            val reach = (index + 1f) / bands
            val blur = maxBlur * (1f - index.toFloat() / bands)
            Box(
                Modifier
                    .align(if (edge == BlurEdge.TOP) Alignment.TopCenter else Alignment.BottomCenter)
                    .fillMaxWidth()
                    .height(total * reach)
                    .hazeBlur(
                        input = HazeInput.Backdrop(hazeState),
                        style = HazeBlurStyle {
                            blurRadius(blur.coerceAtLeast(0.5.dp))
                            noiseFactor(0f)
                        },
                        performanceMode = HazePerformanceMode.Performance,
                    )
                    .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
                    .drawWithContent {
                        drawContent()
                        // Opaque at the edge, easing to nothing at this layer's reach:
                        // the next (weaker) layer takes over underneath.
                        val stops = if (edge == BlurEdge.TOP) {
                            arrayOf(
                                0f to Color.Black,
                                reach * 0.55f to Color.Black.copy(alpha = 0.85f),
                                reach * 0.82f to Color.Black.copy(alpha = 0.35f),
                                1f to Color.Transparent,
                            )
                        } else {
                            arrayOf(
                                0f to Color.Transparent,
                                1f - reach * 0.82f to Color.Black.copy(alpha = 0.35f),
                                1f - reach * 0.55f to Color.Black.copy(alpha = 0.85f),
                                1f to Color.Black,
                            )
                        }
                        drawRect(Brush.verticalGradient(*stops), blendMode = BlendMode.DstIn)
                        if (fuzzSides) {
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
