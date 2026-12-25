package com.lordreset.fnb58.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp

/**
 * Overlays a 12dp attention dot on the top-end corner of [content] (BLOO
 * UpdateBadgedCard, condensed), scaling/fading in as [visible] flips. The
 * dot sits 6dp in from the corner so it lands on the card's curve; a
 * hairline ring in the surface tone keeps its edge apart from whatever is
 * behind the corner. No animation under reduced motion.
 */
@Composable
fun UpdateBadged(
    visible: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) = UpdateBadgedBackend(visible = visible, modifier = modifier, content = content)

// Backends: the bodies behind the one-line presets above.

@Composable
fun UpdateBadgedBackend(visible: Boolean, modifier: Modifier, content: @Composable () -> Unit) {
    val dot: @Composable () -> Unit = {
        Box(
            Modifier
                .size(Space.Medium)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primary)
                .border(Space.Tiny, MaterialTheme.colorScheme.surfaceContainerHigh, CircleShape),
        )
    }
    Box(modifier) {
        content()
        if (LocalReduceMotion.current) {
            if (visible) {
                Box(Modifier.align(Alignment.TopEnd).offset(x = (-6).dp, y = Space.Cozy)) { dot() }
            }
        } else {
            AnimatedVisibility(
                visible = visible,
                enter = scaleIn(motion(Feel.STANDARD)) + fadeIn(),
                exit = scaleOut() + fadeOut(),
                modifier = Modifier.align(Alignment.TopEnd).offset(x = (-6).dp, y = Space.Cozy),
            ) {
                dot()
            }
        }
    }
}
