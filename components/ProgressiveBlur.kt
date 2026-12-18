package com.lordreset.fnb58.ui.components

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
 * Acrylic behind an edge: ONE full-quality blur pass, masked with a long
 * smooth gradient so the blur is strongest at the edge and eases to nothing
 * inward.
 *
 * Keep the area TALLER than the system bar ([depth]): a short strip has no room
 * to show a ramp and reads as a hard smear. Stacking several masked blurs on
 * top of each other was tried and looks muddy - each layer's alpha lets sharp
 * content through, and the layers wash each other out - so this is a single
 * pass by design.
 */
@OptIn(ExperimentalHazeApi::class)
@Composable
fun ProgressiveBlur(
    hazeState: HazeState,
    edge: BlurEdge,
    modifier: Modifier = Modifier,
    shape: Shape = RectangleShape,
    blur: Dp = 12.dp,
    fuzzSides: Boolean = false,
) {
    BoxWithConstraints(
        modifier.clip(shape),
        contentAlignment = if (edge == BlurEdge.TOP) Alignment.TopCenter else Alignment.BottomCenter,
    ) {
        androidx.compose.foundation.layout.Box(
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
                    // A long, eased ramp: full strength across the bar, then
                    // a gentle falloff over the rest of the depth.
                    val stops = if (edge == BlurEdge.TOP) {
                        arrayOf(
                            0f to Color.Black,
                            0.35f to Color.Black.copy(alpha = 0.85f),
                            0.60f to Color.Black.copy(alpha = 0.45f),
                            0.82f to Color.Black.copy(alpha = 0.15f),
                            1f to Color.Transparent,
                        )
                    } else {
                        arrayOf(
                            0f to Color.Transparent,
                            0.18f to Color.Black.copy(alpha = 0.15f),
                            0.40f to Color.Black.copy(alpha = 0.45f),
                            0.65f to Color.Black.copy(alpha = 0.85f),
                            1f to Color.Black,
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
