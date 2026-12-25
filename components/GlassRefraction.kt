package com.lordreset.fnb58.ui.components

import android.graphics.BlurMaskFilter
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.addOutline
import androidx.compose.ui.graphics.asAndroidPath
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.chrisbanes.haze.ExperimentalHazeApi
import dev.chrisbanes.haze.HazeInput
import dev.chrisbanes.haze.HazePerformanceMode
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.glass.ChromaticAberrationMode
import dev.chrisbanes.haze.glass.GlassOptics
import dev.chrisbanes.haze.glass.GlassStyle
import dev.chrisbanes.haze.glass.OpticalSizeValue
import dev.chrisbanes.haze.glass.RefractionProfile
import dev.chrisbanes.haze.glass.hazeGlass

/*
 * The liquid glass itself, taken from BLOO (github.com/ServerReset/Bloo,
 * :uicommon GlassRefraction, GlassChrome, GlassSettings, DropShadow
 * and BlooValues). The numbers are BLOO's: change them there first. What the
 * kit adds is a clarity ceiling per surface, so the edge of a menu bends light
 * as hard as a button's while the words in the middle stay readable.
 */

/** BLOO's `BlooGlass`: the light along an edge, the sheen across a face, and the optics. */
object GlassValues {
    const val SheenGlowPeak = 0.40f
    const val SheenCorePeak = 0.85f
    const val SheenGlowHalfWidth = 0.40f
    const val SheenCoreHalfWidth = 0.13f
    const val SheenSlant = 0.45f
    const val SheenLightSoften = 0.8f

    /** The liquid rim's line width, and its light: top-left, two midpoints, bottom-right. */
    const val LiquidLineDp = 1.25f
    val LiquidRimDark = floatArrayOf(0.62f, 0.22f, 0.14f, 0.28f)
    val LiquidRimLight = floatArrayOf(0.9f, 0.20f, 0.16f, 0.55f)

    /** The glow along the top lip, and how far down it reaches (dp). */
    const val LipDark = 0.14f
    const val LipLight = 0.35f
    const val LipReachDp = 28f

    /** The sheen laid across glass: light at the top-left, almost none mid-way, a little at the far corner. */
    const val SheenStart = 0.09f
    const val SheenMiddle = 0.01f
    const val SheenEnd = 0.04f

    object Refraction {
        /** The milky backing at the frostiest clarity (none at the clearest), and the blur from frosty to clear (dp). */
        const val BackingMax = 0.9f
        const val BlurFrosty = 18f
        const val BlurClear = 1.5f

        const val Strength = 0.85f
        const val HeightFraction = 0.35f
        const val DisplacementDp = 18f
        const val UltraDisplacementDp = 36f
        const val DetailIntensity = 0.7f
        const val EdgeDp = 16f
        const val UltraEdgeDp = 30f
        const val ColourFringe = 0.4f
        const val Specular = 0.7f
        const val AmbientResponse = 0.45f
        const val WhitePoint = 0.05f
        const val ChromaMultiplier = 1.1f
        const val Contrast = 0.04f
    }
}

/** The app's glass, as BLOO ships it: soft clear. */
@Immutable
data class GlassSettings(
    /** How clear the backing is, 0 (frosted) to 1 (clear). */
    val clarity: Float = 0.8f,
    /** Every optic at its ceiling. */
    val ultraGlass: Boolean = false,
)

val LocalGlassSettings = compositionLocalOf { GlassSettings() }

/** Backing opacity at a clarity. Pure, tested. */
fun glassBacking(clarity: Float): Float = GlassValues.Refraction.BackingMax * (1f - clarity.coerceIn(0f, 1f))

/** Backdrop blur in dp at a clarity. Pure, tested. */
fun glassBlur(clarity: Float): Float =
    GlassValues.Refraction.BlurFrosty - (GlassValues.Refraction.BlurFrosty - GlassValues.Refraction.BlurClear) * clarity.coerceIn(0f, 1f)

/**
 * Real glass (BLOO `appGlassEffect`): the backdrop blurred and refracted,
 * displaced and colour-split along the curved edge, with a specular rim.
 * [ceiling] caps how clear it may get, for surfaces people read from.
 */
@OptIn(ExperimentalHazeApi::class)
@Composable
fun Modifier.appGlassEffect(state: HazeState, shape: RoundedCornerShape, ceiling: Float = 1f, backdrop: Boolean = true, ultra: Boolean = LocalGlassSettings.current.ultraGlass, clear: Boolean = false, clarity: Float = if (ultra || clear) 1f else LocalGlassSettings.current.clarity,) : Modifier = appGlassEffectBackend(state = state, shape = shape, ceiling = ceiling, backdrop = backdrop, ultra = ultra, clear = clear, clarity = clarity)

@OptIn(ExperimentalHazeApi::class)
private fun glassStyle(shape: RoundedCornerShape, backing: Color, blur: Dp, ultra: Boolean) : GlassStyle = glassStyleBackend(shape = shape, backing = backing, blur = blur, ultra = ultra)

/**
 * The liquid-glass edge (BLOO `liquidRim`): a thin line brightest at the
 * top-left, fainter at the bottom-right, plus a soft inner glow along the top
 * lip. Turning the phone glides a shimmer along it: the tilt is read in the
 * draw cache, so a sample redraws the rim and recomposes nothing.
 */
@Composable
fun Modifier.liquidRim(shape: Shape, lipLight: Float = 1f) : Modifier = liquidRimBackend(shape = shape, lipLight = lipLight)

/** A soft slanted band of light, [half] either side of [centre] along the sweep (BLOO sheenBrush). */
private fun sheenBand(size: androidx.compose.ui.geometry.Size, centre: Float, half: Float, peak: Float, light: Color) : Brush = sheenBandBackend(size = size, centre = centre, half = half, peak = peak, light = light)

/** The sheen laid over [veil] as one fill (BLOO `veilWithSheen`): white composited over the veil at each stop. */
fun veilSheen(veil: Color) : Brush = veilSheenBackend(veil = veil)

/**
 * An offset, blurred silhouette of [shape] (BLOO `dropShadow`), cut out where
 * the shape itself is: clear glass must not show its own shadow through.
 */
fun Modifier.glassShadow(shape: Shape, color: Color, blur: Dp, dropY: Dp) : Modifier = glassShadowBackend(shape = shape, color = color, blur = blur, dropY = dropY)

/**
 * A bare drop of the clearest glass, for the thing under your finger: the lens
 * of a tab bar, the thumb of a slider. It bends [over]'s sources, usually the
 * control it is part of.
 */
@Composable
internal fun LiquidDrop(over: HazeState, modifier: Modifier = Modifier) = LiquidDropBackend(over = over, modifier = modifier)

/** The kit's text styles with BLOO's halo: a blurred copy of the surface behind each glyph, so words lift off whatever is under clear glass. */
@Composable
internal fun rememberHaloType() : androidx.compose.material3.Typography = rememberHaloTypeBackend()

internal val LocalHaloType = compositionLocalOf<androidx.compose.material3.Typography?> { null }
/** Text on a solid button needs no halo. */
internal fun androidx.compose.ui.text.TextStyle.solid() = copy(shadow = null)

// Backends: the bodies behind the one-line presets above.

@Composable
internal fun LiquidDropBackend(over: HazeState, modifier: Modifier) {
    val shade = Color.Black.copy(alpha = if (isDarkSurface()) 0.38f else 0.20f)
    Box(
        modifier.glassShadow(GlassPill, shade, Space.Small, Space.Tiny).clip(GlassPill)
            .appGlassEffect(over, GlassPill, backdrop = false, clear = true).liquidRim(GlassPill),
    )
}

@Composable
internal fun rememberHaloTypeBackend() : androidx.compose.material3.Typography {
    val t = MaterialTheme.typography
    val halo = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f)
    return remember(t, halo) {
        fun androidx.compose.ui.text.TextStyle.lit() = copy(shadow = androidx.compose.ui.graphics.Shadow(halo, blurRadius = 9f))
        t.copy(
            t.displayLarge.lit(), t.displayMedium.lit(), t.displaySmall.lit(), t.headlineLarge.lit(), t.headlineMedium.lit(), t.headlineSmall.lit(),
            t.titleLarge.lit(), t.titleMedium.lit(), t.titleSmall.lit(), t.bodyLarge.lit(), t.bodyMedium.lit(), t.bodySmall.lit(),
            t.labelLarge.lit(), t.labelMedium.lit(), t.labelSmall.lit(),
        )
    }
}

// Backends: the bodies behind the one-line presets above.

private fun sheenBandBackend(size: androidx.compose.ui.geometry.Size, centre: Float, half: Float, peak: Float, light: Color) : Brush {
    val clear = light.copy(alpha = 0f)
    val norm = kotlin.math.sqrt(1f + GlassValues.SheenSlant * GlassValues.SheenSlant)
    val ux = 1f / norm
    val uy = GlassValues.SheenSlant / norm
    val extent = size.width * ux + size.height * uy
    return Brush.linearGradient(
        0f to clear,
        (centre - half).coerceIn(0f, 1f) to clear,
        centre.coerceIn(0f, 1f) to light.copy(alpha = peak),
        (centre + half).coerceIn(0f, 1f) to clear,
        1f to clear,
        start = Offset.Zero,
        end = Offset(ux * extent, uy * extent),
    )
}

fun veilSheenBackend(veil: Color) : Brush {
    fun over(sheen: Float): Color {
        val a = sheen + veil.alpha * (1f - sheen)
        if (a <= 0f) return Color.Transparent
        fun ch(v: Float) = ((sheen + v * veil.alpha * (1f - sheen)) / a).coerceIn(0f, 1f)
        return Color(ch(veil.red), ch(veil.green), ch(veil.blue), a.coerceIn(0f, 1f))
    }
    return Brush.linearGradient(0f to over(GlassValues.SheenStart), 0.45f to over(GlassValues.SheenMiddle), 1f to over(GlassValues.SheenEnd))
}

// Backends: the bodies behind the one-line presets above.

@Composable
fun Modifier.appGlassEffectBackend(state: HazeState, shape: RoundedCornerShape, ceiling: Float, backdrop: Boolean, ultra: Boolean, clear: Boolean, clarity: Float) : Modifier {
    val seen = minOf(clarity, ceiling)
    // `surface` matches the base tone, so the backing only lifts or matches, never darkens.
    val backing = MaterialTheme.colorScheme.surface.copy(alpha = glassBacking(seen))
    val blur = glassBlur(seen).dp
    val style = remember(shape, backing, blur, ultra) { glassStyle(shape, backing, blur, ultra) }
    // A fixed middle quality rather than Adaptive, so the resolution cannot change mid-gesture.
    return hazeGlass(
        input = if (backdrop) HazeInput.Backdrop(state) else HazeInput.Sources(state),
        style = style,
        performanceMode = HazePerformanceMode.Performance,
    )
}

@Composable
fun Modifier.liquidRimBackend(shape: Shape, lipLight: Float) : Modifier {
    val scheme = MaterialTheme.colorScheme
    val dark = isDarkSurface()
    val edge = scheme.outline
    val motion = LocalPowerTier.current == PowerTier.LIQUID && !LocalReduceMotion.current
    val tilt = if (motion) LocalTilt.current else null
    return drawWithCache {
        val outline = shape.createOutline(size, layoutDirection, this)
        val line = GlassValues.LiquidLineDp.dp.toPx()
        val stops = if (dark) GlassValues.LiquidRimDark else GlassValues.LiquidRimLight
        val rim = Brush.linearGradient(
            0f to Color.White.copy(alpha = stops[0]),
            0.38f to edge.copy(alpha = stops[1]),
            0.62f to edge.copy(alpha = stops[2]),
            1f to Color.White.copy(alpha = stops[3]),
            start = Offset.Zero,
            end = Offset(size.width, size.height),
        )
        val lipEnd = minOf(size.height, GlassValues.LipReachDp.dp.toPx())
        val lip = Brush.verticalGradient(
            0f to Color.White.copy(alpha = (if (dark) GlassValues.LipDark else GlassValues.LipLight) * lipLight),
            1f to Color.Transparent,
            endY = lipEnd,
        )
        var glow: Brush? = null
        var core: Brush? = null
        if (tilt != null) {
            val centre = sheenCentre(tilt.holdX, tilt.holdY)
            val strength = sheenStrength(glintStrength(tilt.x, tilt.y))
            // White on dark glass; on pale glass one white would vanish, so the light is the theme's own colour there.
            val light = if (dark) Color.White else scheme.primary
            val soften = if (dark) 1f else GlassValues.SheenLightSoften
            glow = sheenBand(size, centre, GlassValues.SheenGlowHalfWidth, GlassValues.SheenGlowPeak * soften * strength, light)
            core = sheenBand(size, centre, GlassValues.SheenCoreHalfWidth, GlassValues.SheenCorePeak * soften * strength, light)
        }
        onDrawWithContent {
            clipRect(0f, 0f, size.width, lipEnd) { drawOutline(outline, lip) }
            drawContent()
            drawOutline(outline, rim, style = Stroke(line))
            glow?.let { drawOutline(outline, it, style = Stroke(line * 3f)) }
            core?.let { drawOutline(outline, it, style = Stroke(line * 1.5f)) }
        }
    }
}

// Backends: the bodies behind the one-line presets above.

private fun glassStyleBackend(shape: RoundedCornerShape, backing: Color, blur: Dp, ultra: Boolean) : GlassStyle = GlassStyle.clear.then {
    val r = GlassValues.Refraction
    // Nearly clear in the middle (no milky lift), bending at the edge and a specular glint on top.
    shape(shape)
    backgroundColor(backing)
    optics(
        GlassOptics(
            // The bending rides a bezel at the shape's own boundary; Ultra pushes every part of it to its ceiling.
            refractionStrength = if (ultra) 1f else r.Strength,
            refractionHeightFraction = r.HeightFraction,
            refractionDisplacement = (if (ultra) r.UltraDisplacementDp else r.DisplacementDp).dp,
            depth = OpticalSizeValue.Fixed(1f),
            blurRadius = OpticalSizeValue.Fixed(blur),
            refractionFoldStrength = 0f,
            refractionDetailIntensity = r.DetailIntensity,
            refractionProfile = RefractionProfile.Edge((if (ultra) r.UltraEdgeDp else r.EdgeDp).dp),
        ),
    )
    // A visible colour fringe along the edge, where the glass bends the light.
    chromaticAberrationStrength(if (ultra) 1f else r.ColourFringe)
    chromaticAberrationMode(ChromaticAberrationMode.Simple)
    specularIntensity(if (ultra) 1f else r.Specular)
    ambientResponse(r.AmbientResponse)
    whitePoint(r.WhitePoint)
    chromaMultiplier(r.ChromaMultiplier)
    contrast(r.Contrast)
}

fun Modifier.glassShadowBackend(shape: Shape, color: Color, blur: Dp, dropY: Dp) : Modifier = drawWithCache {
    val path = Path().apply { addOutline(shape.createOutline(size, layoutDirection, this@drawWithCache)) }
    val paint = android.graphics.Paint().apply {
        this.color = color.toArgb()
        isAntiAlias = true
        if (blur > Space.None) maskFilter = BlurMaskFilter(blur.toPx(), BlurMaskFilter.Blur.NORMAL)
    }
    onDrawBehind {
        clipPath(path, ClipOp.Difference) {
            drawIntoCanvas {
                it.save()
                it.translate(0f, dropY.toPx())
                it.nativeCanvas.drawPath(path.asAndroidPath(), paint)
                it.restore()
            }
        }
    }
}
