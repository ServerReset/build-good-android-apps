package com.lordreset.fnb58.ui.components

import com.lordreset.fnb58.ui.theme.StudioShape

import androidx.compose.animation.core.*
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.*
import androidx.compose.ui.semantics.*
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

/*
 * Drawn things with a life of their own: a car, a lamp, a record. Each shows
 * real state (charge, locks, warmth, power), and each does something when poked.
 */

private val Ink = LakeArt.Ink
private val Cream = LakeArt.Cream

/** A number that keeps counting while [on], for small loops. Still when the reader asked for calm. */
@Composable
private fun loop(on: Boolean, ms: Int, label: String) : State<Float> = loopBackend(on = on, ms = ms, label = label)

/**
 * The car, packed for the lake, with a very good driver. The bar in its door is
 * the battery, the windows take the cabin's temperature, the lights blink twice
 * when [flashes] goes up. Tap it and it honks.
 */
@Composable
fun RoadTripCar(level: Float, charging: Boolean, modifier: Modifier = Modifier, flashes: Int = 0, honks: Int = 0, warmth: Float = 0.5f, driving: Boolean = false, onHonk: () -> Unit = {}) = RoadTripCarBackend(level = level, charging = charging, modifier = modifier, flashes = flashes, honks = honks, warmth = warmth, driving = driving, onHonk = onHonk)

private fun DrawScope.car(paint: Color, trim: Color, soft: Color, level: Float, plug: Float, flow: Float, idle: Float, roll: Float, hop: Float, lamps: Float, glass: Color, dark: Boolean, path: Path) = carBackend(paint = paint, trim = trim, soft = soft, level = level, plug = plug, flow = flow, idle = idle, roll = roll, hop = hop, lamps = lamps, glass = glass, dark = dark, path = path)

private fun DrawScope.wheel(at: Offset, roll: Float, soft: Color, trim: Color) = wheelBackend(at = at, roll = roll, soft = soft, trim = trim)

private fun DrawScope.bag(at: Offset) = bagBackend(at = at)

private fun DrawScope.dog(at: Offset, flap: Float, path: Path) = dogBackend(at = at, flap = flap, path = path)

/** A blown-glass lamp. Tap it on; the light takes the colour of the glass, and a moth finds it. */
@Composable
fun GlowLamp(on: Boolean, onChange: (Boolean) -> Unit, tint: Color, modifier: Modifier = Modifier, label: String = "Lamp") = GlowLampBackend(on = on, onChange = onChange, tint = tint, modifier = modifier, label = label)

/** Colours to choose from; the chosen one blooms from a dot into a flower. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun BloomSwatches(colors: List<Pair<String, Color>>, selected: Int, onSelect: (Int) -> Unit, modifier: Modifier = Modifier) = BloomSwatchesBackend(colors = colors, selected = selected, onSelect = onSelect, modifier = modifier)

/** A cover whose scalloped edge turns while it plays. The picture stays the right way up. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun TurningCover(playing: Boolean, modifier: Modifier = Modifier, size: Dp = 220.dp, art: @Composable BoxScope.() -> Unit) = TurningCoverBackend(playing = playing, modifier = modifier, size = size, art = art)

/** The lake's own art colours, by role. The car, the cabin and the bear are drawn with these. */
object LakeArt {
    val Tyre = Color(0xFF0E0915)
    val TyreRim = Color(0xFF3B3148)
    val MeterLow = Color(0xFF1FCB74)
    val MeterHigh = Color(0xFFB8FF6A)
    val CabinBlue = Color(0xFF2C7BE5)
    val FurDeep = Color(0xFFA9622B)
    val Fur = Color(0xFFE9A65A)
    val Red = Color(0xFFE8475F)
    val RedBright = Color(0xFFFF4B5C)
    val Pink = Color(0xFFFF7D96)
    val GlassCool = Color(0xFF9FDCFF)
    val GlassWarm = Color(0xFFFFB37A)
    val Amber = Color(0xFFFFC933)
    val LampLight = Color(0xFFFFF0A8)
    val LampLit = Color(0xFFFFF27A)
    val LampGlow = Color(0xFFFFF6B8)
    val Paper = Color(0xFFFFF7DF)
    val ChargeGlow = Color(0x5559F29A)
    val ChargeGreen = Color(0xFF59F29A)
    val Ink = Color(0xFF1C1226)
    val Cream = Color(0xFFFFF3DC)
}

// Backends: the bodies behind the one-line presets above.

@Composable
private fun loopBackend(on: Boolean, ms: Int, label: String) : State<Float> {
    val run = on && !LocalReduceMotion.current && LocalPowerTier.current == PowerTier.LIQUID
    return if (run) rememberInfiniteTransition(label).animateFloat(0f, 1f, infiniteRepeatable(tween(ms, easing = LinearEasing)), label) else remember { mutableFloatStateOf(0.3f) }
}

@Composable
fun RoadTripCarBackend(level: Float, charging: Boolean, modifier: Modifier, flashes: Int, honks: Int, warmth: Float, driving: Boolean, onHonk: () -> Unit) {
    val c = MaterialTheme.colorScheme
    val dark = isDarkSurface()
    val calm = LocalReduceMotion.current
    val fill by animateFloatAsState(level.coerceIn(0f, 1f), motion(Feel.BROAD), label = "carLevel")
    val plug by animateFloatAsState(if (charging) 1f else 0f, motion(Feel.BROAD), label = "carPlug")
    val flow = loop(charging, 1500, "carFlow")
    val idle = loop(true, 2600, "carIdle")
    val roll = loop(driving, 700, "carRoll")
    val hop = remember { Animatable(0f) }
    val beep = remember { Animatable(0f) }
    val lamps = remember { Animatable(0f) }
    LaunchedEffect(honks) {
        if (honks == 0) return@LaunchedEffect
        launch { beep.snapTo(0f); beep.animateTo(1f, Feel.EXPRESSIVE.spring()); beep.animateTo(0f, tween(Timing.STANDARD, Timing.BEEP_TAIL)) }
        if (!calm) { hop.snapTo(0f); hop.animateTo(0f, Feel.EXPRESSIVE.spring(), initialVelocity = 9f) }
    }
    LaunchedEffect(flashes) { if (flashes > 0) repeat(2) { lamps.animateTo(1f, tween(Timing.TAP)); lamps.animateTo(0f, tween(Timing.FAST)) } }
    val glassTint = lerp(LakeArt.GlassCool, LakeArt.GlassWarm, warmth.coerceIn(0f, 1f))
    val path = remember { Path() }
    Box(modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        Canvas(
            Modifier.widthIn(max = 460.dp).fillMaxWidth().aspectRatio(360f / 176f)
                .clickable(remember { MutableInteractionSource() }, null, onClickLabel = "Honk", role = Role.Button, onClick = onHonk)
                .semantics { contentDescription = "Your car, ${(level * 100).toInt()}% ${if (charging) "and charging" else "charged"}" },
        ) {
            val k = size.width / 360f
            scale(k, k, Offset.Zero) { car(c.primary, c.tertiary, c.secondaryContainer, fill, plug, flow.value, idle.value, roll.value, hop.value, maxOf(lamps.value, beep.value.coerceIn(0f, 1f), if (dark) 0.45f else 0f), glassTint, dark, path) }
        }
        if (beep.value > 0.02f) Text(
            "Beep beep!",
            Modifier.align(Alignment.TopEnd).padding(end = Space.Cozy).graphicsLayer { val b = beep.value; scaleX = b; scaleY = b; rotationZ = 8f * b; transformOrigin = TransformOrigin(0.2f, 1f); alpha = b.coerceIn(0f, 1f) }
                .clip(RoundedCornerShape(StudioShape.Nested, StudioShape.Nested, StudioShape.Nested, StudioShape.Hairline)).background(c.tertiary).padding(horizontal = Space.Roomy, vertical = 9.dp).clearAndSetSemantics { },
            color = c.onTertiary, style = MaterialTheme.typography.titleMedium,
        )
    }
}

@Composable
fun GlowLampBackend(on: Boolean, onChange: (Boolean) -> Unit, tint: Color, modifier: Modifier, label: String) {
    val glow by animateFloatAsState(if (on) 1f else 0f, motion(Feel.EXPRESSIVE), label = "lampGlow")
    val color by animateColorAsState(tint, motion(Feel.BROAD), label = "lampTint")
    val fly = loop(on, 5200, "moth")
    val source = remember { MutableInteractionSource() }
    val focused by source.collectIsFocusedAsState()
    val path = remember { Path() }
    Canvas(modifier.toggleable(on, source, null, true, Role.Switch, onChange).focusRing(focused, RoundedCornerShape(StudioShape.Huge)).semantics { contentDescription = label }) {
        val s = size.minDimension; val g = glow.coerceIn(0f, 1.2f); val m = Offset(size.width / 2, size.height * 0.40f)
        val warm = lerp(color, Color.White, 0.62f)
        drawCircle(Brush.radialGradient(listOf(warm.copy(alpha = 0.95f * g.coerceAtMost(1f)), color.copy(alpha = 0.40f * g.coerceAtMost(1f)), Color.Transparent), m, s * 0.68f), s * 0.68f, m)
        drawOval(Ink.copy(alpha = 0.22f), Offset(m.x - s * 0.2f, size.height * 0.915f), Size(s * 0.4f, s * 0.05f))
        val foot = size.height * 0.93f
        drawRoundRect(Brush.horizontalGradient(listOf(lerp(color, Ink, 0.55f), lerp(color, Color.White, 0.35f), lerp(color, Ink, 0.45f)), m.x - s * 0.05f, m.x + s * 0.05f), Offset(m.x - s * 0.042f, m.y), Size(s * 0.084f, foot - m.y - s * 0.03f), CornerRadius(s * 0.04f))
        drawRoundRect(Brush.horizontalGradient(listOf(lerp(color, Ink, 0.55f), lerp(color, Color.White, 0.25f), lerp(color, Ink, 0.45f)), m.x - s * 0.17f, m.x + s * 0.17f), Offset(m.x - s * 0.17f, foot - s * 0.065f), Size(s * 0.34f, s * 0.065f), CornerRadius(s * 0.032f))
        // The shade: a glass mushroom, lit from below.
        path.rewind(); path.moveTo(m.x - s * 0.33f, m.y + s * 0.07f); path.cubicTo(m.x - s * 0.36f, m.y - s * 0.30f, m.x + s * 0.36f, m.y - s * 0.30f, m.x + s * 0.33f, m.y + s * 0.07f); path.quadraticTo(m.x + s * 0.32f, m.y + s * 0.12f, m.x + s * 0.26f, m.y + s * 0.115f); path.quadraticTo(m.x, m.y + s * 0.065f, m.x - s * 0.26f, m.y + s * 0.115f); path.quadraticTo(m.x - s * 0.32f, m.y + s * 0.12f, m.x - s * 0.33f, m.y + s * 0.07f); path.close()
        val off = lerp(color, Ink, 0.22f); val f = g.coerceAtMost(1f)
        drawPath(path, Brush.verticalGradient(listOf(lerp(lerp(color, Color.White, 0.25f), color, f), lerp(off, lerp(color, Color.White, 0.30f), f), lerp(lerp(color, Ink, 0.4f), LakeArt.Paper, f)), m.y - s * 0.21f, m.y + s * 0.12f))
        clipPath(path) { for (i in -2..2) drawArc(Color.White.copy(alpha = 0.20f), 180f, 180f, false, Offset(m.x - s * 0.33f * abs(i) / 2f - 1f, m.y - s * 0.22f), Size(s * 0.33f * abs(i) + 2f, s * 0.7f), style = Stroke(s * 0.007f)) }
        drawLine(Color.White.copy(alpha = 0.85f), m + Offset(-s * 0.21f, -s * 0.045f), m + Offset(-s * 0.13f, -s * 0.125f), s * 0.022f, StrokeCap.Round); drawCircle(Color.White.copy(alpha = 0.85f), s * 0.011f, m + Offset(-s * 0.232f, -s * 0.005f))
        if (f > 0.3f) {
            val t = fly.value * 2f * PI.toFloat(); val p = m + Offset(cos(t) * s * 0.42f, -s * 0.05f + sin(t * 2f) * s * 0.15f); val beat = abs(sin(t * 22f))
            rotate(cos(t) * 24f, p) { drawOval(Cream.copy(alpha = f), p + Offset(-s * 0.030f, -s * 0.018f * (0.4f + beat)), Size(s * 0.028f, s * 0.036f * (0.4f + beat))); drawOval(Cream.copy(alpha = f), p + Offset(s * 0.002f, -s * 0.018f * (0.4f + beat)), Size(s * 0.028f, s * 0.036f * (0.4f + beat))); drawLine(Ink, p + Offset(0f, -s * 0.014f), p + Offset(0f, s * 0.016f), s * 0.008f, StrokeCap.Round) }
        }
    }
}

@Composable
fun BloomSwatchesBackend(colors: List<Pair<String, Color>>, selected: Int, onSelect: (Int) -> Unit, modifier: Modifier) {
    val ring = MaterialTheme.colorScheme.onSurface
    Row(modifier.selectableGroup(), horizontalArrangement = Arrangement.spacedBy(Space.Cozy)) {
        colors.forEachIndexed { i, (name, color) ->
            val at by animateFloatAsState(if (i == selected) 1f else 0f, motion(Feel.EXPRESSIVE), label = "bloom")
            val morph = rememberMorph(MaterialShapes.Circle, MaterialShapes.Cookie7Sided)
            val source = remember { MutableInteractionSource() }
            val focused by source.collectIsFocusedAsState()
            Box(Modifier.size(Space.Ledge).selectable(i == selected, source, null, true, Role.RadioButton) { onSelect(i) }.focusRing(focused, GlassPill).semantics { contentDescription = name }, contentAlignment = Alignment.Center) {
                val shape = MorphShape(morph, at, 100f * at)
                Box(Modifier.size(34.dp + 18.dp * at.coerceIn(-0.2f, 1.3f)).clip(shape).background(Brush.linearGradient(listOf(lerp(color, Color.White, 0.35f), color))).border(1.5.dp, ring.copy(alpha = 0.12f + 0.5f * at.coerceIn(0f, 1f)), shape), contentAlignment = Alignment.Center) {
                    Box(Modifier.size(Space.Trim * at.coerceIn(0f, 1.2f)).clip(GlassPill).background(Cream))
                }
            }
        }
    }
}

@Composable
fun TurningCoverBackend(playing: Boolean, modifier: Modifier, size: Dp, art: @Composable BoxScope.() -> Unit) {
    val calm = LocalReduceMotion.current
    val c = MaterialTheme.colorScheme
    val angle = remember { Animatable(0f) }
    LaunchedEffect(playing, calm) { if (playing && !calm) while (true) angle.animateTo(angle.value + 360f, tween(Timing.SPIN_SLOWER, easing = LinearEasing)) }
    val big by animateFloatAsState(if (playing) 1f else 0.88f, motion(Feel.BROAD), label = "coverBig")
    val morph = rememberMorph(MaterialShapes.Cookie12Sided, MaterialShapes.Cookie12Sided)
    Box(modifier.size(size).graphicsLayer { scaleX = big; scaleY = big }, contentAlignment = Alignment.Center) {
        Box(Modifier.fillMaxSize().graphicsLayer { rotationZ = -angle.value * 0.6f; clip = true; shape = MorphShape(morph, 0f) }.background(Brush.sweepGradient(listOf(c.primary, c.tertiary, c.secondary, c.primary))))
        Box(Modifier.fillMaxSize().padding(size * 0.05f).graphicsLayer { clip = true; shape = MorphShape(morph, 0f, angle.value % 360f) }, content = art)
    }
}

// Backends: the bodies behind the one-line presets above.

private fun DrawScope.carBackend(paint: Color, trim: Color, soft: Color, level: Float, plug: Float, flow: Float, idle: Float, roll: Float, hop: Float, lamps: Float, glass: Color, dark: Boolean, path: Path) {
    val turn = idle * 2f * PI.toFloat()
    // The road, a pill like everything else here.
    drawRoundRect(lerp(paint, Ink, 0.72f), Offset(0f, 150f), Size(360f, 20f), CornerRadius(10f))
    for (i in 0..6) { val x = 14f + ((i * 52f - roll * 52f + 364f) % 364f) - 10f; drawRoundRect(Cream.copy(alpha = 0.85f), Offset(x.coerceIn(8f, 326f), 158.5f), Size(26f, 3.4f), CornerRadius(2f)) }
    // The charger, waving its cable.
    drawRoundRect(lerp(trim, Ink, 0.35f), Offset(6f, 66f), Size(24f, 86f), CornerRadius(9f)); drawRoundRect(lerp(trim, Color.White, 0.35f), Offset(6f, 66f), Size(18f, 86f), CornerRadius(9f))
    drawRoundRect(Ink, Offset(9.5f, 74f), Size(11f, 16f), CornerRadius(4f)); drawCircle(if (plug > 0.5f) LakeArt.ChargeGreen else Cream, 2.8f, Offset(15f, 82f))
    val up = -abs(hop) * 60f
    val port = Offset(26f + 28f * plug, 100f + 4f * (1f - plug) + up * plug)
    val sag = 128f - 10f * plug + 2f * sin(turn)
    path.rewind(); path.moveTo(24f, 98f); path.cubicTo(38f, sag + 14f, 46f, sag + 10f, port.x, port.y); drawPath(path, Ink, style = Stroke(4.4f, cap = StrokeCap.Round))
    if (plug > 0.6f) for (i in 0..2) { val t = (flow + i / 3f) % 1f; val q = 1f - t; val p = Offset(q * q * q * 24f + 3 * q * q * t * 38f + 3 * q * t * t * 46f + t * t * t * port.x, q * q * q * 98f + 3 * q * q * t * (sag + 14f) + 3 * q * t * t * (sag + 10f) + t * t * t * port.y); drawCircle(LakeArt.ChargeGreen, 3.4f, p); drawCircle(LakeArt.ChargeGlow, 7f, p) }

    drawOval(Color.Black.copy(alpha = 0.28f), Offset(62f - up * 0.2f, 145f), Size(276f + up * 0.4f, 11f))
    translate(42f, 26f + up + 0.7f * sin(turn)) {
        rotate(hop * -26f, Offset(74f, 112f)) {
            // Headlights first, so the car sits in front of its own light.
            if (lamps > 0.01f) {
                path.rewind(); path.moveTo(300f, 66f); path.lineTo(420f, 34f); path.lineTo(420f, 124f); path.lineTo(300f, 80f); path.close()
                drawPath(path, Brush.horizontalGradient(listOf(LakeArt.LampLight.copy(alpha = 0.8f * lamps), Color.Transparent), 300f, 390f))
            }
            // On the roof: a kayak, and a bag that is mostly snacks.
            drawLine(Ink, Offset(90f, 15f), Offset(90f, 6f), 4f, StrokeCap.Round); drawLine(Ink, Offset(172f, 15f), Offset(172f, 6f), 4f, StrokeCap.Round)
            path.rewind(); path.moveTo(38f, 0f); path.quadraticTo(130f, 22f, 226f, -2f); path.quadraticTo(130f, -14f, 38f, 0f); path.close(); drawPath(path, LakeArt.Amber); drawOval(Ink, Offset(116f, -7f), Size(34f, 7f))
            drawLine(Cream, Offset(60f, 1f), Offset(104f, 1f), 2.4f, StrokeCap.Round); drawLine(Cream, Offset(162f, 0f), Offset(206f, -2f), 2.4f, StrokeCap.Round)

            fun body() { path.rewind(); path.moveTo(18f, 102f); path.lineTo(16f, 72f); path.quadraticTo(16f, 59f, 27f, 56f); path.lineTo(42f, 52f); path.lineTo(62f, 22f); path.quadraticTo(68f, 13f, 80f, 13f); path.lineTo(176f, 13f); path.quadraticTo(188f, 13f, 196f, 21f); path.lineTo(228f, 51f); path.lineTo(288f, 58f); path.quadraticTo(304f, 60f, 304f, 76f); path.lineTo(304f, 100f); path.quadraticTo(304f, 113f, 292f, 113f); path.lineTo(30f, 113f); path.quadraticTo(18f, 113f, 18f, 102f); path.close() }
            body(); drawPath(path, Brush.verticalGradient(0f to lerp(paint, Color.White, 0.34f), 0.42f to paint, 1f to lerp(paint, Ink, 0.30f), startY = 12f, endY = 113f))
            clipPath(path) {
                drawRect(Cream, Offset(0f, 62f), Size(320f, 5f)); drawRect(LakeArt.Amber, Offset(0f, 69f), Size(320f, 4f)); drawRect(trim, Offset(0f, 75f), Size(320f, 4f))
                drawRect(lerp(paint, Ink, 0.62f), Offset(0f, 105f), Size(320f, 10f))
                drawCircle(Ink, 30f, Offset(74f, 113f)); drawCircle(Ink, 30f, Offset(246f, 113f))
            }
            // Windows, the colour of the air inside.
            val pane = Brush.linearGradient(listOf(lerp(glass, Color.White, 0.55f), glass, lerp(glass, Ink, if (dark) 0.35f else 0.12f)), Offset(60f, 20f), Offset(200f, 56f))
            path.rewind(); path.moveTo(52f, 53f); path.lineTo(72f, 26f); path.quadraticTo(75f, 22f, 82f, 22f); path.lineTo(120f, 22f); path.lineTo(120f, 53f); path.close(); drawPath(path, pane)
            clipPath(path) { bag(Offset(82f, 54f)) }
            path.rewind(); path.moveTo(129f, 22f); path.lineTo(172f, 22f); path.quadraticTo(181f, 22f, 187f, 28f); path.lineTo(211f, 53f); path.lineTo(129f, 53f); path.close(); drawPath(path, pane)
            val seat = Path().apply { addPath(path) }
            clipPath(seat) { dog(Offset(160f, 41f + 1.2f * sin(turn)), sin(turn * 2f) * 0.5f + hop * 6f, path) }
            drawLine(Color.White.copy(alpha = 0.55f), Offset(66f, 46f), Offset(80f, 27f), 3f, StrokeCap.Round); drawLine(Color.White.copy(alpha = 0.4f), Offset(196f, 48f), Offset(178f, 28f), 2.4f, StrokeCap.Round)
            drawLine(Ink.copy(alpha = 0.35f), Offset(124.5f, 24f), Offset(124.5f, 103f), 1.6f); drawRoundRect(Ink.copy(alpha = 0.55f), Offset(131f, 58f), Size(15f, 3.4f), CornerRadius(2f))
            // The battery, in the door, where you can see it.
            drawRoundRect(Ink.copy(alpha = 0.75f), Offset(112f, 83f), Size(98f, 17f), CornerRadius(8.5f))
            val full = 92f * level; if (full > 1f) { drawRoundRect(Brush.horizontalGradient(listOf(LakeArt.MeterLow, LakeArt.MeterHigh), 115f, 207f), Offset(115f, 86f), Size(maxOf(full, 11f), 11f), CornerRadius(5.5f)); if (plug > 0.6f) drawRoundRect(Color.White.copy(alpha = 0.5f), Offset(115f + (full - 12f).coerceAtLeast(0f) * flow, 86f), Size(12f, 11f), CornerRadius(5.5f)) }
            // Lights, square as pixels.
            val lit = lerp(Cream, LakeArt.LampLit, lamps); for (j in 0..1) for (i in 0..1) drawRoundRect(lit, Offset(289f + i * 7f, 82f + j * 7f), Size(5.6f, 5.6f), CornerRadius(1.4f)); for (j in 0..2) drawRoundRect(LakeArt.RedBright, Offset(17.5f, 82f + j * 6f), Size(6f, 4.6f), CornerRadius(1.4f))
            if (lamps > 0.01f) drawCircle(Brush.radialGradient(listOf(LakeArt.LampGlow.copy(alpha = 0.8f * lamps), Color.Transparent), Offset(296f, 88f), 26f), 26f, Offset(296f, 88f))
            wheel(Offset(74f, 114f), roll, soft, trim); wheel(Offset(246f, 114f), roll, soft, trim)
        }
    }
}

private fun DrawScope.wheelBackend(at: Offset, roll: Float, soft: Color, trim: Color) {
    drawCircle(LakeArt.Tyre, 24f, at); drawCircle(LakeArt.TyreRim, 24f, at, style = Stroke(1.6f)); drawCircle(soft, 15.5f, at)
    for (i in 0 until 6) { val g = (i / 6f + roll) * 2f * PI.toFloat(); drawCircle(trim, 4.1f, at + Offset(cos(g) * 9.2f, sin(g) * 9.2f)) }
    drawCircle(Cream, 3.6f, at)
}

private fun DrawScope.bagBackend(at: Offset) {
    drawRoundRect(LakeArt.Red, at + Offset(-14f, -20f), Size(30f, 24f), CornerRadius(6f)); drawRect(Cream, at + Offset(-14f, -11f), Size(30f, 3f))
    drawRoundRect(LakeArt.CabinBlue, at + Offset(14f, -14f), Size(18f, 20f), CornerRadius(5f))
}

private fun DrawScope.dogBackend(at: Offset, flap: Float, path: Path) {
    val fur = LakeArt.Fur; val deep = LakeArt.FurDeep
    drawRoundRect(fur, at + Offset(-10f, 4f), Size(20f, 24f), CornerRadius(8f)); drawRoundRect(LakeArt.Red, at + Offset(-10f, 8.5f), Size(20f, 4f), CornerRadius(2f))
    drawCircle(fur, 11.5f, at); drawOval(lerp(fur, Color.White, 0.55f), at + Offset(3f, -1f), Size(17f, 10f)); drawOval(Ink, at + Offset(15.5f, -2f), Size(5.6f, 4.6f))
    drawRoundRect(LakeArt.Pink, at + Offset(8.5f, 7f), Size(5f, 6.5f), CornerRadius(2.5f))
    // Sunglasses. Obviously.
    drawRoundRect(Ink, at + Offset(1f, -7f), Size(12f, 6.6f), CornerRadius(3f)); drawLine(Ink, at + Offset(-9f, -5f), at + Offset(3f, -5f), 1.8f); drawLine(Color.White.copy(alpha = 0.8f), at + Offset(4f, -5.4f), at + Offset(7f, -5.4f), 1.4f, StrokeCap.Round)
    rotate(flap * 14f, at + Offset(-5f, -8f)) { path.rewind(); path.addOval(Rect(at + Offset(-15f, -9f), Size(10f, 18f))); drawPath(path, deep) }
}
