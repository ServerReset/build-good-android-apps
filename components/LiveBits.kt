package com.lordreset.fnb58.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.unit.dp
import java.time.LocalDate
import kotlin.math.sin

/**
 * The level of bar [index] of a waveform at [phase] (0..1), 0..1. A sum of
 * sines so neighbouring bars differ smoothly. Pure, tested.
 */
fun waveLevel(index: Int, bars: Int, phase: Float) : Float = waveLevelBackend(index = index, bars = bars, phase = phase)

/** [isoDate] shifted by [days], as ISO text. Pure, tested. */
fun shiftIsoDate(isoDate: String, days: Int): String =
    LocalDate.parse(isoDate).plusDays(days.toLong()).toString()

/** A presence dot: a live pulse ring around a solid dot, with a label. */
@Composable
fun LiveDot(label: String, modifier: Modifier = Modifier, live: Boolean = true) = LiveDotBackend(label = label, modifier = modifier, live = live)

/**
 * An audio-recording waveform: bars whose heights come from [waveLevel] while
 * a phase animates. The phase is read in the draw scope, so frames repaint
 * without recomposition. Static under reduced motion.
 */
@Composable
fun Waveform(modifier: Modifier = Modifier, bars: Int = 32, active: Boolean = true) = WaveformBackend(modifier = modifier, bars = bars, active = active)

/** ‹ date › navigator for day-stepping a view. */
@Composable
fun DateNavigator(isoDate: String, onDateChange: (String) -> Unit, modifier: Modifier = Modifier) = DateNavigatorBackend(isoDate = isoDate, onDateChange = onDateChange, modifier = modifier)

// Backends: the bodies behind the one-line presets above.

@Composable
fun LiveDotBackend(label: String, modifier: Modifier, live: Boolean) {
    val colors = MaterialTheme.colorScheme
    val reduce = LocalReduceMotion.current
    val pulse = if (live && !reduce) {
        rememberInfiniteTransition(label = "pulse").animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(Timing.BLINK, easing = LinearEasing), RepeatMode.Restart),
            label = "pulsePhase",
        ).value
    } else {
        0f
    }
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        Canvas(Modifier.size(Space.Trim)) {
            val r = size.minDimension / 2f
            if (live) {
                drawCircle(colors.primary.copy(alpha = 0.35f * (1f - pulse)), r * (0.6f + pulse), Offset(r, r))
            }
            drawCircle(if (live) colors.primary else colors.outline, r * 0.4f, Offset(r, r))
        }
        Spacer(Modifier.width(Space.Cozy))
        Text(label, style = MaterialTheme.typography.labelMedium)
    }
}

@Composable
fun WaveformBackend(modifier: Modifier, bars: Int, active: Boolean) {
    val colors = MaterialTheme.colorScheme
    val reduce = LocalReduceMotion.current
    val phase = if (active && !reduce) {
        rememberInfiniteTransition(label = "wave").animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(Timing.PULSE_SLOW, easing = LinearEasing), RepeatMode.Restart),
            label = "wavePhase",
        )
    } else {
        null
    }
    Canvas(modifier.fillMaxWidth().height(Space.Broad)) {
        val gap = size.width / bars
        for (i in 0 until bars) {
            val level = waveLevel(i, bars, phase?.value ?: 0.25f)
            val h = (size.height * (0.15f + 0.85f * level))
            drawLine(
                color = colors.primary.copy(alpha = 0.45f + 0.55f * level),
                start = Offset(gap * (i + 0.5f), (size.height - h) / 2f),
                end = Offset(gap * (i + 0.5f), (size.height + h) / 2f),
                strokeWidth = gap * 0.45f,
                cap = StrokeCap.Round,
            )
        }
    }
}

@Composable
fun DateNavigatorBackend(isoDate: String, onDateChange: (String) -> Unit, modifier: Modifier) {
    Row(modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        MorphIconButton(onClick = { onDateChange(shiftIsoDate(isoDate, -1)) }, description = "Previous day") {
            androidx.compose.material3.Icon(
                androidx.compose.ui.res.painterResource(com.lordreset.fnb58.core.R.drawable.ic_chevron_left),
                null,
            )
        }
        Text(
            isoDate,
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.weight(1f),
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
        )
        MorphIconButton(onClick = { onDateChange(shiftIsoDate(isoDate, 1)) }, description = "Next day") {
            androidx.compose.material3.Icon(
                androidx.compose.ui.res.painterResource(com.lordreset.fnb58.core.R.drawable.ic_chevron_right),
                null,
            )
        }
    }
}

// Backends: the bodies behind the one-line presets above.

fun waveLevelBackend(index: Int, bars: Int, phase: Float) : Float {
    if (bars <= 1) return 0.5f
    val t = index.toFloat() / bars
    val raw = 0.5f + 0.5f * sin((t * 9f + phase * 2f) * 3.14159f)
    val envelope = sin(t * 3.14159f)  // taper at both ends
    return (raw * envelope).coerceIn(0f, 1f)
}
