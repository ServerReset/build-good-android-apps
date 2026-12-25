package com.lordreset.fnb58.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance

/**
 * Text that stays readable over glass (BLOO ReadableText, condensed to the
 * band math; their photo-hero morph consumers are not ported — Studio's
 * hero backdrop is a flat tint blend, no photo).
 *
 * A container publishes the brightness band behind its text through
 * [LocalBackdropBand]; text asks [legible] and its colour is nudged —
 * hue preserved, lightness only — until it clears WCAG AA (4.5:1) against
 * the worst part of the band. Already-readable colours pass through
 * unchanged, so token-designed surfaces are untouched.
 */
data class BandLuma(val mean: Float, val low: Float, val high: Float)

/** The backdrop behind text; null where nothing describes it (text keeps its own colour). */
val LocalBackdropBand = compositionLocalOf<BandLuma?> { null }

/** A flat colour as a band of zero spread. */
fun bandOf(color: Color) : BandLuma = bandOfBackend(color = color)

/** The band part-way from [a] to [b], for a backdrop that blends two layers. */
fun lerpBand(a: BandLuma, b: BandLuma, t: Float) : BandLuma = lerpBandBackend(a = a, b = b, t = t)

/** WCAG contrast ratio between two relative luminances. */
fun contrastRatio(l1: Float, l2: Float) : Float = contrastRatioBackend(l1 = l1, l2 = l2)

/** Worst contrast a text of luminance [textLuma] reaches anywhere in [bg]; 1 when inside the band. */
fun worstContrast(textLuma: Float, bg: BandLuma) : Float = worstContrastBackend(textLuma = textLuma, bg = bg)

/**
 * This colour, kept as close to itself as possible while reaching [target]
 * contrast against the worst part of [bg]: unchanged if it already does,
 * otherwise blended toward white or black (whichever the band allows more
 * contrast with) just far enough, or all the way if that is the best there is.
 */
fun Color.readableOn(bg: BandLuma, target: Float = 4.5f) : Color = readableOnBackend(bg = bg, target = target)

/** This colour made readable on whatever [LocalBackdropBand] describes; unchanged where nothing does. */
@Composable
fun Color.legible(): Color = LocalBackdropBand.current?.let { readableOn(it) } ?: this

// Backends: the bodies behind the one-line presets above.

fun bandOfBackend(color: Color) : BandLuma {
    val l = color.luminance()
    return BandLuma(l, l, l)
}

fun contrastRatioBackend(l1: Float, l2: Float) : Float {
    val lighter = maxOf(l1, l2)
    val darker = minOf(l1, l2)
    return (lighter + 0.05f) / (darker + 0.05f)
}

fun worstContrastBackend(textLuma: Float, bg: BandLuma) : Float {
    if (textLuma in bg.low..bg.high) return 1f
    return minOf(contrastRatio(textLuma, bg.low), contrastRatio(textLuma, bg.high))
}

// Backends: the bodies behind the one-line presets above.

fun Color.readableOnBackend(bg: BandLuma, target: Float) : Color {
    if (worstContrast(luminance(), bg) >= target) return this
    val towardWhite = contrastRatio(1f, bg.high) >= contrastRatio(0f, bg.low)
    val end = if (towardWhite) Color.White else Color.Black
    if (worstContrast(end.luminance(), bg) < target) return end
    var lo = 0f
    var hi = 1f
    repeat(10) {
        val mid = (lo + hi) / 2f
        if (worstContrast(lerp(this, end, mid).luminance(), bg) >= target) hi = mid else lo = mid
    }
    return lerp(this, end, hi)
}

// Backends: the bodies behind the one-line presets above.

fun lerpBandBackend(a: BandLuma, b: BandLuma, t: Float) : BandLuma = BandLuma(
    mean = a.mean + (b.mean - a.mean) * t,
    low = a.low + (b.low - a.low) * t,
    high = a.high + (b.high - a.high) * t,
)
