package com.lordreset.fnb58.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import com.lordreset.fnb58.core.R
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cbrt
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin

/*
 * One place, five hours of the day. Every tab is the same lake at another time,
 * so changing tab moves the sun, turns the water and recolours the controls.
 * It is all drawn: no bitmaps, so it is sharp at any size and weighs nothing.
 */

/** Time of day at the lake. [hues] are OKLCH angles for primary, secondary and tertiary. */
enum class LakeHour(internal val hues: Triple<Float, Float, Float>) {
    DUSK(Triple(32f, 355f, 295f)),
    NIGHT(Triple(295f, 330f, 190f)),
    DAWN(Triple(358f, 40f, 280f)),
    NOON(Triple(158f, 192f, 238f)),
    BLUE(Triple(264f, 225f, 345f)),
}

/** What the lake looks like at one moment. Everything can be mixed, so hours can flow into each other. */
@Immutable
internal class LakeLook(
    val colors: List<Color>, // sky top, sky middle, horizon, far hills, middle hills, shore, sun
    val sunX: Float, val sunY: Float, val stars: Float, val aurora: Float, val clouds: Float,
) {
    fun mix(o: LakeLook, t: Float): LakeLook {
        fun m(a: Float, b: Float) = a + (b - a) * t
        // The sun travels over an arc, never in a straight line behind the hills.
        return LakeLook(colors.zip(o.colors) { a, b -> lerp(a, b, t) }, m(sunX, o.sunX), m(sunY, o.sunY) - 0.10f * sin(PI.toFloat() * t) * abs(sunX - o.sunX) * 2f, m(stars, o.stars), m(aurora, o.aurora), m(clouds, o.clouds))
    }
}

/**
 * White words cannot cross a white moon. As a page scrolls up over a dark sky the
 * moon goes behind haze: by [amount] 1 it is dim enough to read across.
 */
internal fun LakeLook.quieted(amount: Float): LakeLook =
    if (amount <= 0f) this else LakeLook(colors.dropLast(1) + lerp(colors[6], colors[1], 0.80f * amount), sunX, sunY, stars * (1f - 0.6f * amount), aurora * (1f - 0.5f * amount), clouds)

private fun look(vararg c: Long, x: Float, y: Float, stars: Float = 0f, aurora: Float = 0f, clouds: Float = 0f) = LakeLook(c.map { Color(it) }, x, y, stars, aurora, clouds)

internal fun lakeLook(hour: LakeHour, dark: Boolean) : LakeLook = lakeLookBackend(hour = hour, dark = dark)

// ---- Colour ------------------------------------------------------------------------

/** OKLCH to sRGB. Colours a screen cannot show lose strength, never hue or lightness. */
fun oklch(l: Float, chroma: Float, hue: Float) : Color = oklchBackend(l = l, chroma = chroma, hue = hue)

/** A whole Material scheme grown from an hour's three hues. */
fun lakeScheme(hour: LakeHour, dark: Boolean): ColorScheme = schemeFromHues(hour.hues, dark)

/** A whole scheme grown from one colour: the secondary and tertiary sit at fixed angles from it. */
fun seededScheme(hue: Float, dark: Boolean): ColorScheme = schemeFromHues(Triple(hue, (hue + 70f) % 360f, (hue + 200f) % 360f), dark)

/** A whole Material scheme grown from three OKLCH hues: primary, secondary, tertiary. */
fun schemeFromHues(hues: Triple<Float, Float, Float>, dark: Boolean) : ColorScheme = schemeFromHuesBackend(hues = hues, dark = dark)

// ---- Type --------------------------------------------------------------------------

@OptIn(ExperimentalTextApi::class)
private fun flex(weight: Int, width: Float) = Font(R.font.flex_rounded, FontWeight(weight), variationSettings = FontVariation.Settings(FontVariation.weight(weight), FontVariation.width(width)))

/** Google Sans Flex with its corners fully rounded (OFL). */
val FlexRounded = FontFamily(listOf(400, 500, 600, 700, 800, 900).map { flex(it, 100f) })

/** The same letters, stretched wide and heavy, for the few words that should shout. */
val FlexWide = FontFamily(listOf(700, 800, 900).map { flex(it, 124f) })

/** Rounded type throughout, wide and heavy where it is big. A reader who chose Atkinson keeps it. */
private fun Typography.rounded() : Typography = roundedBackend()

/** The theme around it stays in charge of light or dark and of text size; this brings the hour's colour and the type. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun LakeTheme(hour: LakeHour, content: @Composable () -> Unit) = LakeThemeBackend(hour = hour, content = content)

// ---- Scene -------------------------------------------------------------------------

/**
 * The lake. Give it a new [hour] and the sun rolls across the sky to it.
 * [scroll] is how far the page has moved, in pixels: near hills slide more than far ones,
 * and a bright moon dims so words can pass over it.
 */
@Composable
fun LakeScene(hour: LakeHour, modifier: Modifier = Modifier, dark: Boolean = isDarkSurface(), alive: Boolean = true, cabin: Boolean = true, scroll: () -> Float = { 0f }) = LakeSceneBackend(hour = hour, modifier = modifier, dark = dark, alive = alive, cabin = cabin, scroll = scroll)

private fun seeded(i: Int, salt: Int) : Float = seededBackend(i = i, salt = salt)

private fun DrawScope.drawLake(l: LakeLook, time: Float, scroll: Float, dark: Boolean, home: Boolean, path: Path) = drawLakeBackend(l = l, time = time, scroll = scroll, dark = dark, home = home, path = path)

private fun DrawScope.pine(foot: Offset, tall: Float, color: Color, path: Path) = pineBackend(foot = foot, tall = tall, color = color, path = path)

private fun DrawScope.cabin(foot: Offset, s: Float, wall: Color, time: Float, path: Path) = cabinBackend(foot = foot, s = s, wall = wall, time = time, path = path)

// ---- Covers ------------------------------------------------------------------------

private val Inks = listOf(
    longArrayOf(0xFFFF5D47, 0xFFFFC24A, 0xFFFFF0D2, 0xFF3B1551), longArrayOf(0xFF13245E, 0xFF6C7BFF, 0xFFFFB3DE, 0xFFFDF4FF),
    longArrayOf(0xFF0B8F7A, 0xFFB8F2CF, 0xFFFFD84D, 0xFF07343A), longArrayOf(0xFFFF9CC2, 0xFFFF4F7B, 0xFFFFE9A8, 0xFF5A1140),
    longArrayOf(0xFFFFC933, 0xFFFF7A2F, 0xFF2C7BE5, 0xFF1E2350), longArrayOf(0xFF7C4DFF, 0xFFFF8A5C, 0xFFC7F9FF, 0xFF1D0F4A),
).map { p -> p.map { Color(it) } }

/** Which poster a title gets, and in which inks. The same title always gets the same one. */
fun coverOf(title: String) : Pair<Int, Int> = coverOfBackend(title = title)

/** A small poster for anything that has a name and no picture: six motifs, six sets of ink. */
@Composable
fun CoverArt(title: String, modifier: Modifier = Modifier) = CoverArtBackend(title = title, modifier = modifier)

private fun DrawScope.drawCover(motif: Int, ink: List<Color>, path: Path) = drawCoverBackend(motif = motif, ink = ink, path = path)

// Backends: the bodies behind the one-line presets above.

@Composable
fun LakeThemeBackend(hour: LakeHour, content: @Composable () -> Unit) {
    val dark = isDarkSurface()
    val base = MaterialTheme.typography
    MaterialExpressiveTheme(
        colorScheme = remember(hour, dark) { lakeScheme(hour, dark) }, motionScheme = MotionScheme.expressive(), shapes = MaterialTheme.shapes,
        typography = remember(base) { base.rounded() }, content = content,
    )
}

@Composable
fun LakeSceneBackend(hour: LakeHour, modifier: Modifier, dark: Boolean, alive: Boolean, cabin: Boolean, scroll: () -> Float) {
    val calm = LocalReduceMotion.current
    val target = remember(hour, dark) { lakeLook(hour, dark) }
    var from by remember { mutableStateOf(target) }
    var to by remember { mutableStateOf(target) }
    val turn = remember { Animatable(1f) }
    LaunchedEffect(target) {
        if (target === to) return@LaunchedEffect
        from = from.mix(to, turn.value); to = target
        if (calm) turn.snapTo(1f) else { turn.snapTo(0f); turn.animateTo(1f, tween(Timing.BEAT, easing = FastOutSlowInEasing)) }
    }
    // Slow things (clouds, ripples, twinkles) need ten frames a second, not a hundred and twenty.
    var time by remember { mutableFloatStateOf(4f) }
    val live = alive && !calm && LocalPowerTier.current == PowerTier.LIQUID
    LaunchedEffect(live) { while (live) { delay(Timing.TICK_CLOCK); time += 0.1f } }
    val path = remember { Path() }
    Canvas(modifier.fillMaxSize()) { drawLake(from.mix(to, turn.value).quieted(if (dark) (scroll() / 160.dp.toPx()).coerceIn(0f, 1f) else 0f), time, scroll(), dark, cabin, path) }
}

@Composable
fun CoverArtBackend(title: String, modifier: Modifier) {
    val (motif, ink) = remember(title) { coverOf(title) }
    val path = remember { Path() }
    Canvas(modifier.fillMaxSize()) { clipRect { drawCover(motif, Inks[ink], path) } }
}

// Backends: the bodies behind the one-line presets above.

fun oklchBackend(l: Float, chroma: Float, hue: Float) : Color {
    val h = hue * PI.toFloat() / 180f
    var c = chroma
    while (true) {
        val a = c * cos(h); val b = c * sin(h)
        val x = (l + 0.3963377774f * a + 0.2158037573f * b).pow(3)
        val y = (l - 0.1055613458f * a - 0.0638541728f * b).pow(3)
        val z = (l - 0.0894841775f * a - 1.2914855480f * b).pow(3)
        val rgb = floatArrayOf(4.0767416621f * x - 3.3077115913f * y + 0.2309699292f * z, -1.2684380046f * x + 2.6097574011f * y - 0.3413193965f * z, -0.0041960863f * x - 0.7034186147f * y + 1.7076147010f * z)
        if (c <= 0.002f || rgb.all { it in -0.002f..1.002f }) {
            fun g(v: Float) = v.coerceIn(0f, 1f).let { if (it <= 0.0031308f) 12.92f * it else 1.055f * it.pow(1f / 2.4f) - 0.055f }
            return Color(g(rgb[0]), g(rgb[1]), g(rgb[2]))
        }
        c -= 0.004f
    }
}

fun schemeFromHuesBackend(hues: Triple<Float, Float, Float>, dark: Boolean) : ColorScheme {
    val (p, s, t) = hues
    fun n(l: Float, c: Float = 0.018f) = oklch(l, c, p)
    return if (dark) darkColorScheme(
        primary = oklch(0.81f, 0.15f, p), onPrimary = oklch(0.25f, 0.09f, p), primaryContainer = oklch(0.42f, 0.15f, p), onPrimaryContainer = oklch(0.94f, 0.05f, p),
        secondary = oklch(0.82f, 0.09f, s), onSecondary = oklch(0.26f, 0.06f, s), secondaryContainer = oklch(0.37f, 0.09f, s), onSecondaryContainer = oklch(0.93f, 0.045f, s),
        tertiary = oklch(0.83f, 0.13f, t), onTertiary = oklch(0.26f, 0.08f, t), tertiaryContainer = oklch(0.42f, 0.13f, t), onTertiaryContainer = oklch(0.94f, 0.05f, t),
        background = n(0.17f, 0.035f), onBackground = n(0.95f), surface = n(0.17f, 0.035f), onSurface = n(0.95f), surfaceVariant = n(0.36f, 0.05f), onSurfaceVariant = n(0.85f, 0.035f),
        outline = n(0.67f, 0.04f), outlineVariant = n(0.40f, 0.045f), inverseSurface = n(0.94f, 0.03f), inverseOnSurface = n(0.24f, 0.05f), inversePrimary = oklch(0.50f, 0.18f, p),
        surfaceDim = n(0.17f, 0.035f), surfaceBright = n(0.38f, 0.05f), surfaceContainerLowest = n(0.14f, 0.03f), surfaceContainerLow = n(0.21f, 0.04f), surfaceContainer = n(0.24f, 0.045f), surfaceContainerHigh = n(0.28f, 0.05f), surfaceContainerHighest = n(0.32f, 0.055f),
        surfaceTint = oklch(0.81f, 0.15f, p),
    ) else lightColorScheme(
        primary = oklch(0.51f, 0.19f, p), onPrimary = Color.White, primaryContainer = oklch(0.88f, 0.08f, p), onPrimaryContainer = oklch(0.28f, 0.10f, p),
        secondary = oklch(0.50f, 0.12f, s), onSecondary = Color.White, secondaryContainer = oklch(0.91f, 0.06f, s), onSecondaryContainer = oklch(0.28f, 0.08f, s),
        tertiary = oklch(0.51f, 0.17f, t), onTertiary = Color.White, tertiaryContainer = oklch(0.89f, 0.08f, t), onTertiaryContainer = oklch(0.28f, 0.09f, t),
        background = n(0.985f, 0.010f), onBackground = n(0.23f, 0.05f), surface = n(0.985f, 0.010f), onSurface = n(0.23f, 0.05f), surfaceVariant = n(0.91f, 0.035f), onSurfaceVariant = n(0.38f, 0.055f),
        outline = n(0.57f, 0.05f), outlineVariant = n(0.83f, 0.04f), inverseSurface = n(0.27f, 0.07f), inverseOnSurface = n(0.96f, 0.02f), inversePrimary = oklch(0.82f, 0.13f, p),
        surfaceDim = n(0.89f, 0.03f), surfaceBright = n(0.985f, 0.010f), surfaceContainerLowest = Color.White, surfaceContainerLow = n(0.970f, 0.018f), surfaceContainer = n(0.955f, 0.024f), surfaceContainerHigh = n(0.935f, 0.030f), surfaceContainerHighest = n(0.915f, 0.036f),
        surfaceTint = oklch(0.51f, 0.19f, p),
    )
}

private fun seededBackend(i: Int, salt: Int) : Float { val v = sin(i * 127.1f + salt * 311.7f) * 43758.547f; return v - kotlin.math.floor(v) }

fun coverOfBackend(title: String) : Pair<Int, Int> { val h = title.fold(7) { a, ch -> a * 31 + ch.code }; return Math.floorMod(h, 6) to Math.floorMod(h / 6 + title.length, Inks.size) }

// Backends: the bodies behind the one-line presets above.

private fun Typography.roundedBackend() : Typography {
    if (bodyLarge.fontFamily != null && bodyLarge.fontFamily != FontFamily.SansSerif && bodyLarge.fontFamily != FontFamily.Default) return this
    fun TextStyle.text() = copy(fontFamily = FlexRounded)
    fun TextStyle.loud(w: Int) = copy(fontFamily = FlexWide, fontWeight = FontWeight(w), letterSpacing = (-0.02).em)
    return copy(
        displayLarge = displayLarge.loud(900), displayMedium = displayMedium.loud(900), displaySmall = displaySmall.loud(900),
        headlineLarge = headlineLarge.loud(800), headlineMedium = headlineMedium.loud(800), headlineSmall = headlineSmall.loud(800),
        titleLarge = titleLarge.loud(700), titleMedium = titleMedium.text(), titleSmall = titleSmall.text(),
        bodyLarge = bodyLarge.text(), bodyMedium = bodyMedium.text(), bodySmall = bodySmall.text(),
        labelLarge = labelLarge.text(), labelMedium = labelMedium.text(), labelSmall = labelSmall.text(),
    )
}

private fun DrawScope.drawLakeBackend(l: LakeLook, time: Float, scroll: Float, dark: Boolean, home: Boolean, path: Path) {
    val (top, mid, low, far, near) = l.colors
    val shore = l.colors[5]; val sun = l.colors[6]
    val w = size.width; val h = size.height
    // One measure for everything round, so a tablet gets a bigger lake and not a stretched one.
    val u = minOf(w, h * 0.75f)
    val water = h * 0.50f - minOf(scroll * 0.10f, h * 0.10f)
    val slip = minOf(scroll * 0.05f, h * 0.06f)

    drawRect(Brush.verticalGradient(0f to top, 0.55f to mid, 1f to low, endY = water))
    if (l.stars > 0.01f) for (i in 0 until 70) {
        val tw = 0.55f + 0.45f * sin(time * (0.8f + seeded(i, 3)) + i)
        drawCircle(Color.White, u * (0.0018f + 0.0032f * seeded(i, 2)), Offset(w * seeded(i, 0), water * 0.86f * seeded(i, 1) - slip), alpha = (l.stars * tw * (1f - seeded(i, 1) * 0.6f)).coerceIn(0f, 1f))
    }
    if (l.aurora > 0.01f) for (r in 0..2) {
        val hue = listOf(Color(0xFF5BFFC8), Color(0xFF8A7BFF), Color(0xFFFF7BD5))[r]
        val n = 72; val step = w / n
        path.rewind()
        fun crest(x: Float) = water * (0.30f + 0.13f * r) + u * 0.055f * sin(x / w * 5.2f + r * 1.7f + time * 0.10f) + u * 0.028f * sin(x / w * 11f - time * 0.16f + r)
        path.moveTo(0f, crest(0f)); for (k in 1..n) path.lineTo(k * step, crest(k * step))
        for (k in n downTo 0) path.lineTo(k * step, crest(k * step) - u * (0.40f + 0.05f * sin(k * 7f / n + r + time * 0.2f)))
        path.close()
        drawPath(path, Brush.verticalGradient(listOf(hue.copy(alpha = 0f), hue.copy(alpha = 0.34f * l.aurora), hue.copy(alpha = 0f)), water * (0.02f + 0.13f * r), water * (0.46f + 0.13f * r)))
    }

    // The sun, or the moon: a flat disc inside its own halo, with rings like a stamp.
    val at = Offset(w * l.sunX, h * l.sunY - slip)
    drawCircle(Brush.radialGradient(listOf(sun.copy(alpha = if (dark) 0.55f else 0.85f), sun.copy(alpha = 0f)), at, u * 0.62f), u * 0.62f, at)
    for (k in 3 downTo 1) drawCircle(sun.copy(alpha = 0.13f), u * (0.13f + 0.055f * k), at)
    drawCircle(sun, u * 0.13f, at)

    if (l.clouds > 0.01f) for (i in 0..4) {
        val span = w + u * 0.9f
        val x = ((seeded(i, 7) * span + time * u * (0.006f + 0.004f * i)) % span) - u * 0.45f
        val y = water * (0.14f + 0.15f * i) - slip * 1.4f
        val s = u * (0.12f + 0.05f * seeded(i, 8)); val ink = lerp(low, Color.White, if (dark) 0.15f else 0.75f).copy(alpha = 0.72f * l.clouds)
        // Clouds are pills, stacked: the kit's own shape, in the sky.
        drawRoundRect(ink, Offset(x - s * 1.5f, y), Size(s * 3f, s * 0.46f), CornerRadius(s))
        drawRoundRect(ink, Offset(x - s * 0.75f, y - s * 0.36f), Size(s * 1.7f, s * 0.5f), CornerRadius(s))
    }

    fun hills(color: Color, rise: Float, freq: Float, phase: Float, base: Float) {
        path.rewind(); path.moveTo(0f, base)
        for (k in 0..40) { val f = k / 40f; path.lineTo(w * f, base - u * rise * (0.55f + 0.32f * sin(f * freq + phase) + 0.18f * sin(f * freq * 2.3f + phase * 2f))) }
        path.lineTo(w, base); path.close(); drawPath(path, color)
    }
    val wide = (w / u).coerceAtLeast(1f)
    hills(far, 0.30f, 6.5f * wide, 0.6f, water + 1f)
    hills(near, 0.16f, 9f * wide, 2.4f, water + 1f)

    // Water: the sky upside down, with the sun broken into dashes.
    drawRect(Brush.verticalGradient(0f to lerp(low, near, 0.25f), 0.5f to lerp(mid, near, 0.45f), 1f to lerp(top, shore, 0.55f), startY = water, endY = h), Offset(0f, water), Size(w, h - water))
    for (i in 0..13) {
        val f = i / 13f
        val len = u * (0.10f + 0.17f * seeded(i, 5)) * (1f - f * 0.35f)
        val x = at.x + u * 0.035f * sin(time * 0.9f + i * 1.7f)
        drawLine(sun.copy(alpha = (0.75f - 0.6f * f)), Offset(x - len / 2, water + u * (0.025f + 0.045f * i)), Offset(x + len / 2, water + u * (0.025f + 0.045f * i)), u * 0.012f, StrokeCap.Round)
    }
    for (i in 0..15) {
        val y = water + (h - water) * (0.06f + 0.6f * seeded(i, 11)); val len = u * (0.05f + 0.10f * seeded(i, 12))
        val x = (w + len) * seeded(i, 13) + u * 0.02f * sin(time * 0.5f + i)
        drawLine(Color.White.copy(alpha = if (dark) 0.10f else 0.34f), Offset(x - len, y), Offset(x, y), u * 0.006f, StrokeCap.Round)
    }

    // A cabin with somebody home, on a spit of land with pines.
    val side = if (l.sunX > 0.5f) 0.17f else 0.80f
    if (home) cabin(Offset(w * side, water + u * 0.012f), u * 0.085f, lerp(near, shore, 0.75f), time, path)

    // A little boat, bobbing.
    val bx = w * (1f - side) + u * 0.02f * sin(time * 0.3f); val by = water + u * 0.17f + u * 0.005f * sin(time * 1.6f); val b = u * 0.05f
    path.rewind(); path.moveTo(bx - b, by); path.lineTo(bx + b, by); path.lineTo(bx + b * 0.6f, by + b * 0.42f); path.lineTo(bx - b * 0.6f, by + b * 0.42f); path.close(); drawPath(path, lerp(shore, Color.Black, 0.25f))
    path.rewind(); path.moveTo(bx, by - b * 0.2f); path.lineTo(bx, by - b * 2f); path.lineTo(bx + b * 0.95f, by - b * 0.2f); path.close(); drawPath(path, Color.White.copy(alpha = 0.92f))
    path.rewind(); path.moveTo(bx - b * 0.14f, by - b * 0.2f); path.lineTo(bx - b * 0.14f, by - b * 1.6f); path.lineTo(bx - b * 0.75f, by - b * 0.2f); path.close(); drawPath(path, sun)

    // The near shore, with reeds of pine either side.
    val bank = h * 0.80f - minOf(scroll * 0.25f, h * 0.25f)
    path.rewind(); path.moveTo(0f, h); path.lineTo(0f, bank)
    for (k in 0..30) { val f = k / 30f; path.lineTo(w * f, bank + u * 0.05f * sin(f * 4.4f * wide + 0.8f) + u * 0.10f * sin(f * PI.toFloat())) }
    path.lineTo(w, h); path.close(); drawPath(path, Brush.verticalGradient(listOf(shore, lerp(shore, top, if (dark) 0.2f else 0.35f)), bank, h))
    for (i in 0..7) { val left = i % 2 == 0; val k = i / 2; pine(Offset(if (left) w * 0.02f + u * 0.085f * k else w * 0.98f - u * 0.085f * k, bank + u * (0.03f + 0.018f * k)), u * (0.26f - 0.045f * k), lerp(shore, near, 0.12f * k), path) }
}

private fun DrawScope.pineBackend(foot: Offset, tall: Float, color: Color, path: Path) {
    for (k in 0..2) {
        val y = foot.y - tall * 0.24f * k; val half = tall * (0.23f - 0.055f * k)
        path.rewind(); path.moveTo(foot.x - half, y); path.quadraticTo(foot.x - half * 0.3f, y - tall * 0.12f, foot.x, y - tall * 0.52f); path.quadraticTo(foot.x + half * 0.3f, y - tall * 0.12f, foot.x + half, y); path.quadraticTo(foot.x, y + tall * 0.05f, foot.x - half, y); path.close()
        drawPath(path, color)
    }
}

private fun DrawScope.cabinBackend(foot: Offset, s: Float, wall: Color, time: Float, path: Path) {
    drawOval(wall, Offset(foot.x - s * 2.6f, foot.y - s * 0.22f), Size(s * 5.2f, s * 0.5f))
    pine(foot + Offset(-s * 1.5f, 0f), s * 2.5f, wall, path); pine(foot + Offset(s * 1.55f, 0f), s * 1.9f, wall, path)
    drawRect(lerp(wall, Color.Black, 0.18f), Offset(foot.x - s * 0.8f, foot.y - s * 0.85f), Size(s * 1.6f, s * 0.85f))
    drawRect(lerp(wall, Color.Black, 0.3f), Offset(foot.x + s * 0.34f, foot.y - s * 1.75f), Size(s * 0.24f, s * 0.7f))
    path.rewind(); path.moveTo(foot.x - s * 1.05f, foot.y - s * 0.8f); path.lineTo(foot.x, foot.y - s * 1.65f); path.lineTo(foot.x + s * 1.05f, foot.y - s * 0.8f); path.close(); drawPath(path, lerp(wall, Color.Black, 0.34f))
    val lamp = Color(0xFFFFD36B)
    drawCircle(Brush.radialGradient(listOf(lamp.copy(alpha = 0.5f), Color.Transparent), Offset(foot.x - s * 0.3f, foot.y - s * 0.45f), s * 1.1f), s * 1.1f, Offset(foot.x - s * 0.3f, foot.y - s * 0.45f))
    drawRoundRect(lamp, Offset(foot.x - s * 0.5f, foot.y - s * 0.62f), Size(s * 0.4f, s * 0.36f), CornerRadius(s * 0.06f))
    drawRoundRect(lamp, Offset(foot.x + s * 0.12f, foot.y - s * 0.62f), Size(s * 0.4f, s * 0.36f), CornerRadius(s * 0.06f))
    for (k in 0..3) { val f = ((time * 0.12f + k * 0.25f) % 1f); drawCircle(Color.White, s * (0.12f + 0.26f * f), Offset(foot.x + s * (0.46f + 0.5f * f + 0.12f * sin(f * 7f + k)), foot.y - s * (1.85f + 1.7f * f)), alpha = 0.42f * (1f - f)) }
}

private fun DrawScope.drawCoverBackend(motif: Int, ink: List<Color>, path: Path) {
    val (bg, a, b, deep) = ink
    val w = size.width; val h = size.height; val m = maxOf(w, h); val c = Offset(w / 2, h / 2); val s = minOf(w, h)
    drawRect(bg)
    when (motif) {
        0 -> { // Sun through blinds
            drawCircle(a, s * 0.40f, Offset(c.x, h * 0.46f))
            for (k in 0..5) { val y = h * 0.46f + s * (0.02f + 0.075f * k); drawRect(bg, Offset(0f, y), Size(w, s * (0.012f + 0.008f * k))) }
            drawRect(deep, Offset(0f, h * 0.80f), Size(w, h * 0.2f)); for (k in 0..3) drawLine(b, Offset(c.x - s * (0.3f - 0.06f * k), h * (0.84f + 0.04f * k)), Offset(c.x + s * (0.3f - 0.06f * k), h * (0.84f + 0.04f * k)), s * 0.014f, StrokeCap.Round)
        }
        1 -> { // Scales of water
            val r = s * 0.24f; val rows = (h / (r * 0.5f)).toInt() + 3
            for (j in 0..rows) for (i in -1..(w / (2 * r)).toInt() + 1) {
                val o = Offset(i * 2 * r + if (j % 2 == 0) 0f else r, j * r * 0.5f)
                listOf(deep, a, b, if ((i + j) % 3 == 0) bg else a, deep).forEachIndexed { k, col -> drawCircle(col, r * (1f - 0.21f * k), o) }
            }
        }
        2 -> { // A flower too big for its frame
            drawLine(deep, c, Offset(c.x + s * 0.05f, h), s * 0.05f, StrokeCap.Round)
            for (k in 0 until 8) { val g = k * PI.toFloat() / 4f; drawCircle(if (k % 2 == 0) a else b, s * 0.19f, Offset(c.x + cos(g) * s * 0.25f, h * 0.45f + sin(g) * s * 0.25f)) }
            drawCircle(deep, s * 0.16f, Offset(c.x, h * 0.45f)); for (k in 0 until 7) { val g = k * 0.9f; drawCircle(b, s * 0.018f, Offset(c.x + cos(g) * s * 0.085f, h * 0.45f + sin(g) * s * 0.085f)) }
        }
        3 -> { // Moon and its road
            drawCircle(b, s * 0.25f, Offset(w * 0.62f, h * 0.34f)); drawCircle(bg, s * 0.22f, Offset(w * 0.52f, h * 0.29f))
            for (k in 0..11) drawCircle(ink[3], s * (0.008f + 0.01f * seeded(k, 4)), Offset(w * seeded(k, 1), h * 0.55f * seeded(k, 2)))
            drawRect(a, Offset(0f, h * 0.64f), Size(w, h * 0.36f)); for (k in 0..5) { val l = s * (0.10f + 0.05f * k); drawLine(b, Offset(w * 0.62f - l, h * (0.68f + 0.055f * k)), Offset(w * 0.62f + l, h * (0.68f + 0.055f * k)), s * 0.022f, StrokeCap.Round) }
        }
        4 -> { // Peaks
            drawCircle(a, s * 0.17f, Offset(w * 0.70f, h * 0.27f))
            fun peak(x: Float, y: Float, half: Float, col: Color, cap: Color) {
                path.rewind(); path.moveTo(x - half, h); path.lineTo(x, y); path.lineTo(x + half, h); path.close(); drawPath(path, col)
                val f = 0.26f; path.rewind(); path.moveTo(x, y); path.lineTo(x + half * f, y + (h - y) * f); path.lineTo(x + half * f * 0.3f, y + (h - y) * f * 0.72f); path.lineTo(x - half * f * 0.35f, y + (h - y) * f * 1.05f); path.lineTo(x - half * f, y + (h - y) * f); path.close(); drawPath(path, cap)
            }
            peak(w * 0.78f, h * 0.42f, m * 0.42f, b, Color.White); peak(w * 0.32f, h * 0.28f, m * 0.46f, deep, a)
        }
        else -> { // Rainbow corners
            listOf(deep, a, b, bg, deep).forEachIndexed { k, col -> drawCircle(col, m * (0.78f - 0.14f * k), Offset(0f, h)) }
            drawCircle(a, s * 0.13f, Offset(w * 0.80f, h * 0.20f)); drawCircle(b, s * 0.055f, Offset(w * 0.80f, h * 0.20f))
        }
    }
}

// Backends: the bodies behind the one-line presets above.

internal fun lakeLookBackend(hour: LakeHour, dark: Boolean) : LakeLook = if (dark) when (hour) {
    LakeHour.DUSK -> look(0xFF25103F, 0xFF6B2459, 0xFFB5434D, 0xFF5A2057, 0xFF3A1546, 0xFF1E0B2B, 0xFFFF9A5C, x = 0.72f, y = 0.35f, stars = 0.5f, clouds = 0.25f)
    LakeHour.NIGHT -> look(0xFF070B2A, 0xFF17174F, 0xFF3A3385, 0xFF1D1F5C, 0xFF12143F, 0xFF070820, 0xFFF3EEFF, x = 0.24f, y = 0.17f, stars = 1f, aurora = 1f)
    LakeHour.DAWN -> look(0xFF241540, 0xFF632C66, 0xFFA5466B, 0xFF5B2A62, 0xFF3C1C4C, 0xFF1F0E2D, 0xFFFFC2B0, x = 0.30f, y = 0.38f, stars = 0.35f, clouds = 0.25f)
    LakeHour.NOON -> look(0xFF03212C, 0xFF0A4652, 0xFF1D7472, 0xFF0E4A4C, 0xFF083436, 0xFF041C1F, 0xFFE9FFE2, x = 0.62f, y = 0.16f, stars = 0.7f, aurora = 0.35f)
    LakeHour.BLUE -> look(0xFF06102E, 0xFF14316E, 0xFF3159A8, 0xFF1B3673, 0xFF102353, 0xFF07112E, 0xFFFFE3F1, x = 0.80f, y = 0.20f, stars = 0.8f, clouds = 0.12f)
} else when (hour) {
    LakeHour.DUSK -> look(0xFFFF8A72, 0xFFFFB877, 0xFFFFE3A6, 0xFFF79B8D, 0xFFE8838F, 0xFFD3789C, 0xFFFFF3C4, x = 0.72f, y = 0.33f, clouds = 0.7f)
    LakeHour.NIGHT -> look(0xFFA996FF, 0xFFCFB6FF, 0xFFFFDDF0, 0xFFB9A8F2, 0xFFA392EA, 0xFF9585E2, 0xFFFFFFFF, x = 0.24f, y = 0.17f, stars = 0.9f, aurora = 0.55f)
    LakeHour.DAWN -> look(0xFFFF9FC4, 0xFFFFC6CB, 0xFFFFF0C9, 0xFFF8AFC0, 0xFFEB93B4, 0xFFDA85B2, 0xFFFFFFFF, x = 0.30f, y = 0.36f, clouds = 0.8f)
    LakeHour.NOON -> look(0xFF4FC3FF, 0xFFA2E3FF, 0xFFF1FBDF, 0xFF93DAC4, 0xFF66C79F, 0xFF52B788, 0xFFFFF6B0, x = 0.62f, y = 0.16f, clouds = 1f)
    LakeHour.BLUE -> look(0xFF7BA4FF, 0xFFB2CBFF, 0xFFEAF0FF, 0xFF9DB8F5, 0xFF86A2EF, 0xFF7C97EA, 0xFFFFF0F8, x = 0.80f, y = 0.20f, clouds = 0.6f)
}
