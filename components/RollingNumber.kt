package com.lordreset.fnb58.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle

/** Per-character rolling digits; cheap enough for a 4 Hz readout and gives the hero real motion. Under reduced motion digits simply change (BLOO AnimatedValue). */
@Composable
fun RollingNumber(
    value: String,
    style: TextStyle,
    color: Color,
    modifier: Modifier = Modifier,
) = RollingNumberBackend(value = value, style = style, color = color, modifier = modifier)

// Backends: the bodies behind the one-line presets above.

@Composable
fun RollingNumberBackend(value: String, style: TextStyle, color: Color, modifier: Modifier) {
    if (LocalReduceMotion.current) {
        Text(text = value, style = style, color = color, maxLines = 1, softWrap = false, modifier = modifier)
        return
    }
    // Digits read left to right in every language; a mirrored row would say 46 for 64.
    androidx.compose.runtime.CompositionLocalProvider(androidx.compose.ui.platform.LocalLayoutDirection provides androidx.compose.ui.unit.LayoutDirection.Ltr) {
    Row(modifier = modifier, verticalAlignment = Alignment.Bottom) {
        value.forEachIndexed { index, ch ->
            key(index) {
                AnimatedContent(
                    targetState = ch,
                    transitionSpec = {
                        if (initialState == targetState) {
                            fadeIn(tween(Timing.NONE)) togetherWith fadeOut(tween(Timing.NONE))
                        } else {
                            (slideInVertically(tween(Timing.TICK, easing = FastOutSlowInEasing)) { it / 2 } + fadeIn(tween(Timing.COLLAPSE))) togetherWith
                                (slideOutVertically(tween(Timing.PRESS, easing = FastOutSlowInEasing)) { -it / 2 } + fadeOut(tween(Timing.TAP))) using
                                SizeTransform(clip = false)
                        }
                    },
                    label = "rollingDigit",
                ) { c ->
                    Text(
                        text = c.toString(),
                        style = style,
                        color = color,
                        maxLines = 1,
                        softWrap = false,
                    )
                }
            }
        }
    }
    }
}
