package com.lordreset.fnb58.ui.components

import com.lordreset.fnb58.ui.theme.StudioShape
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp

/**
 * Skeleton placeholder: a soft pulsing block over the container color
 * while real content loads. Size comes from the caller's modifier
 * (height/fill); static under reduced motion.
 */
@Composable
fun SkeletonBox(modifier: Modifier = Modifier, shape: Shape = RoundedCornerShape(StudioShape.Standard)) = SkeletonBoxBackend(modifier = modifier, shape = shape)

// Backends: the bodies behind the one-line presets above.

@Composable
fun SkeletonBoxBackend(modifier: Modifier, shape: Shape) {
    val colors = MaterialTheme.colorScheme
    if (LocalReduceMotion.current) {
        Box(modifier.clip(shape).background(colors.surfaceContainerHighest.copy(alpha = 0.5f)))
        return
    }
    val transition = rememberInfiniteTransition(label = "skeletonPulse")
    val alpha by transition.animateFloat(
        initialValue = 0.35f,
        targetValue = 0.75f,
        animationSpec = infiniteRepeatable(tween(Timing.GLIDE), RepeatMode.Reverse),
        label = "skeletonAlpha",
    )
    Box(modifier.clip(shape).background(colors.surfaceContainerHighest.copy(alpha = alpha)))
}
