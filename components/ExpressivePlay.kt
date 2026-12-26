package com.lordreset.fnb58.ui.components

import com.lordreset.fnb58.ui.theme.StudioShape

import androidx.annotation.DrawableRes
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.*
import androidx.compose.foundation.interaction.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.*
import androidx.compose.foundation.shape.*
import androidx.compose.foundation.text.*
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.*
import androidx.compose.ui.geometry.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.*
import androidx.compose.ui.input.key.*
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.*
import androidx.compose.ui.platform.*
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.*
import com.lordreset.fnb58.core.R
import androidx.compose.ui.text.style.Hyphens
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.*
import androidx.compose.foundation.lazy.*
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.toPath
import androidx.compose.material3.toShape
import androidx.compose.ui.zIndex
import androidx.graphics.shapes.RoundedPolygon

/*
 * Play: the parts that are there because they are fun. Each one still does a
 * job (rate, react, pick, reward), works by tap alone, says its state aloud
 * and stands still when motion is reduced.
 */

// ---- Burst -----------------------------------------------------------------------

/** Fires a [ShapeBurst]. Keep one per place that celebrates. */
@Stable
class BurstState {
    var shots by mutableIntStateOf(0)
        private set

    fun fire() { shots++ }
}

/** Where a burst piece is at [t] (0..1), in units of reach from the centre, and its turn. Pure, tested. */
fun burstPiece(index: Int, count: Int, t: Float) : Triple<Float, Float, Float> = burstPieceBackend(index = index, count = count, t = t)

/** Expressive shapes thrown outwards from the middle when [state] fires. Draws nothing at rest or with motion reduced. */
@Composable
fun ShapeBurst(state: BurstState, modifier: Modifier = Modifier, pieces: Int = 28, reach: Dp = 150.dp) = ShapeBurstBackend(state = state, modifier = modifier, pieces = pieces, reach = reach)

// ---- Big buttons -----------------------------------------------------------------

/** The extra-large button: one per screen, for the moment that deserves it. With [celebrate], pressing it throws shapes. */
@Composable
fun BigAction(label: String, onClick: () -> Unit, modifier: Modifier = Modifier, @DrawableRes icon: Int? = null, tone: GlassTone = GlassTone.PROMINENT, celebrate: Boolean = false,) = BigActionBackend(label = label, onClick = onClick, modifier = modifier, icon = icon, tone = tone, celebrate = celebrate)

/** One main action joined to a menu of its cousins. The arrow half rounds off into a circle while the menu is open. */
@Composable
fun SplitAction(label: String, onClick: () -> Unit, more: List<GlassMenuItem>, modifier: Modifier = Modifier, @DrawableRes icon: Int? = null, tone: GlassTone = GlassTone.PROMINENT, moreLabel: String = "More options",) = SplitActionBackend(label = label, onClick = onClick, more = more, modifier = modifier, icon = icon, tone = tone, moreLabel = moreLabel)

/** An on/off icon that changes shape, colour and angle at once: off is a circle, on is whatever [shape] you give it. */
@Composable
fun ShapeToggle(@DrawableRes icon: Int, label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit, modifier: Modifier = Modifier, shape: RoundedPolygon = MaterialShapes.Cookie9Sided, size: Dp = 72.dp,) = ShapeToggleBackend(icon = icon, label = label, checked = checked, onCheckedChange = onCheckedChange, modifier = modifier, shape = shape, size = size)

// ---- Reacting --------------------------------------------------------------------

/** One thing you can react with. */
data class EmojiChoice(val emoji: String, val name: String)

val DefaultReactions = listOf(EmojiChoice("❤️", "Love"), EmojiChoice("😂", "Haha"), EmojiChoice("🎉", "Party"), EmojiChoice("😮", "Wow"), EmojiChoice("😢", "Sad"), EmojiChoice("👍", "Like"))

/** How big a dock item is when the finger is [slots] away from it. Pure, tested. */
fun dockScale(slots: Float, peak: Float = 1.6f) : Float = dockScaleBackend(slots = slots, peak = peak)

/** A pill of reactions. Slide along it and they rise under the finger; let go to choose. Tapping works too. */
@Composable
fun ReactionBar(selected: Int?, onSelect: (Int?) -> Unit, modifier: Modifier = Modifier, reactions: List<EmojiChoice> = DefaultReactions) = ReactionBarBackend(selected = selected, onSelect = onSelect, modifier = modifier, reactions = reactions)

/** A score in shapes. Tap one or slide across; each chosen shape blooms a beat after the one before. */
@Composable
fun ShapeRating(value: Int, onValueChange: (Int) -> Unit, modifier: Modifier = Modifier, count: Int = 5, label: String = "Rating") = ShapeRatingBackend(value = value, onValueChange = onValueChange, modifier = modifier, count = count, label = label)

private val Moods = listOf("Awful", "Not great", "Okay", "Good", "Brilliant")

/** The word for a mood of 0..1. Pure, tested. */
fun moodName(value: Float): String = Moods[(value.coerceIn(0f, 1f) * Moods.lastIndex).roundToInt()]

/** How are you? A face that melts from a spiky frown to a sunny grin as you slide. Tap it and it giggles. */
@Composable
fun MoodPicker(value: Float, onValueChange: (Float) -> Unit, modifier: Modifier = Modifier, question: String = "How do you feel?") = MoodPickerBackend(value = value, onValueChange = onValueChange, modifier = modifier, question = question)

// ---- Rewards ---------------------------------------------------------------------

/** Which of [count] equal slices sits under the pointer at the top after turning clockwise by [degrees]. Pure, tested. */
fun wheelIndex(degrees: Float, count: Int) : Int = wheelIndexBackend(degrees = degrees, count = count)

/**
 * A prize wheel. [draw] decides the winner (keep that on the server if it is
 * worth anything); the wheel only acts it out. Reduced motion goes straight there.
 */
@Composable
fun SpinWheel(prizes: List<String>, onResult: (Int) -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true, draw: () -> Int = { prizes.indices.random() }) = SpinWheelBackend(prizes = prizes, onResult = onResult, modifier = modifier, enabled = enabled, draw = draw)

/** Which cells of a foil have been rubbed. Pure state, tested. */
class ScratchGrid(private val columns: Int = 14, private val rows: Int = 8) {
    private val rubbed = BooleanArray(columns * rows)
    val share: Float get() = rubbed.count { it } / rubbed.size.toFloat()

    /** Rubs a disc of [radius] around ([x], [y]), all as shares of the width; [aspect] is width over height. */
    fun rub(x: Float, y: Float, radius: Float, aspect: Float) {
        for (r in 0 until rows) for (k in 0 until columns) {
            val dx = (k + 0.5f) / columns - x
            val dy = ((r + 0.5f) / rows - y) / aspect
            if (dx * dx + dy * dy <= radius * radius) rubbed[r * columns + k] = true
        }
    }
}

/** Foil over a secret. Rub it off with a finger; half gone is enough and the rest melts. TalkBack and keyboards get "Reveal". */
@Composable
fun ScratchCard(revealed: Boolean, onReveal: () -> Unit, modifier: Modifier = Modifier, hint: String = "Scratch here", prize: @Composable BoxScope.() -> Unit) = ScratchCardBackend(revealed = revealed, onReveal = onReveal, modifier = modifier, hint = hint, prize = prize)

/** Where you are and how far to the next level. The level sits in a turning cookie; the bar is a wave. */
@Composable
fun LevelCard(level: Int, points: Int, goal: Int, modifier: Modifier = Modifier, title: String = "Level $level", unit: String = "points") = LevelCardBackend(level = level, points = points, goal = goal, modifier = modifier, title = title, unit = unit)

/** A progress bar whose done part ripples, calming down as it reaches either end. */
@Composable
fun WavyBar(progress: Float, modifier: Modifier = Modifier, label: String? = null) = WavyBarBackend(progress = progress, modifier = modifier, label = label)

// ---- Browsing --------------------------------------------------------------------

private val CarouselShapes = listOf(MaterialShapes.Cookie9Sided, MaterialShapes.Clover4Leaf, MaterialShapes.Sunny, MaterialShapes.Arch, MaterialShapes.Cookie4Sided, MaterialShapes.Pill)

/** Things to browse, each cut to its own shape. The one in the middle swells and straightens up; its neighbours lean away. */
@Composable
fun <T> ShapeCarousel(
    items: List<T>,
    label: (T) -> String,
    onClick: (T) -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 168.dp,
    picture: @Composable BoxScope.(T) -> Unit,
) {
    val calm = LocalReduceMotion.current
    val list = rememberLazyListState()
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    BoxWithConstraints(modifier.fillMaxWidth()) {
        val side = ((maxWidth - size) / 2).coerceAtLeast(Space.None)
        LazyRow(
            state = list, contentPadding = PaddingValues(horizontal = minOf(side, Space.Loose)), horizontalArrangement = Arrangement.spacedBy(Space.Cozy),
            flingBehavior = androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior(list),
        ) {
            items(items.size) { i ->
                val item = items[i]
                val interaction = remember { MutableInteractionSource() }
                val focused by interaction.collectIsFocusedAsState()
                Column(
                    Modifier.width(size).graphicsLayer {
                        val info = list.layoutInfo
                        val me = info.visibleItemsInfo.firstOrNull { it.index == i } ?: return@graphicsLayer
                        val mid = (info.viewportStartOffset + info.viewportEndOffset) / 2f
                        val off = ((me.offset + me.size / 2f - mid) / me.size).coerceIn(-1.5f, 1.5f)
                        val s = 1f - 0.10f * abs(off)
                        scaleX = s; scaleY = s
                        if (!calm) rotationZ = off * if (rtl) -5f else 5f
                    }.liquidPress(interaction, RoundedCornerShape(StudioShape.Huge)).clickable(interaction, null, role = Role.Button) { onClick(item) }.focusRing(focused, RoundedCornerShape(StudioShape.Huge)).padding(bottom = Space.Small),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Box(Modifier.size(size).padding(Space.Snug).clip(CarouselShapes[i % CarouselShapes.size].toShape())) { picture(item) }
                    Text(label(item), Modifier.padding(horizontal = Space.Medium, vertical = Space.Cozy), style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }
    }
}

// Backends: the bodies behind the one-line presets above.

@Composable
fun ShapeBurstBackend(state: BurstState, modifier: Modifier, pieces: Int, reach: Dp) {
    val c = MaterialTheme.colorScheme
    val calm = LocalReduceMotion.current
    val t = remember { Animatable(1f) }
    LaunchedEffect(state.shots) { if (state.shots > 0 && !calm) { t.snapTo(0f); t.animateTo(1f, tween(Timing.BEAT, easing = LinearEasing)) } }
    val shapes = listOf(MaterialShapes.Cookie7Sided, MaterialShapes.Sunny, MaterialShapes.Clover4Leaf, MaterialShapes.Heart, MaterialShapes.Pill).map { it.toPath() }
    val inks = listOf(c.primary, c.tertiary, c.primaryContainer, c.tertiaryContainer, c.error)
    Canvas(modifier) {
        val p = t.value
        if (p >= 1f) return@Canvas
        val r = reach.toPx()
        repeat(pieces) { i ->
            val (x, y, turn) = burstPiece(i, pieces, p)
            val d = r * (0.09f + 0.07f * (i % 3)) * (1f - p * 0.5f)
            withTransform({
                translate(center.x + x * r - d / 2, center.y + y * r - d / 2)
                rotate(turn, Offset(d / 2, d / 2))
                scale(d, d, Offset.Zero)
            }) { drawPath(shapes[i % shapes.size], inks[i % inks.size], alpha = ((1f - p) * 2.5f).coerceAtMost(1f)) }
        }
    }
}

@Composable
fun ReactionBarBackend(selected: Int?, onSelect: (Int?) -> Unit, modifier: Modifier, reactions: List<EmojiChoice>) {
    val c = MaterialTheme.colorScheme
    val calm = LocalReduceMotion.current
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    var finger by remember { mutableStateOf<Float?>(null) }
    val pick by rememberUpdatedState(onSelect)
    // The tray clips; the emoji stand on top of it so they can rise out.
    Box(modifier.padding(top = Space.Wide).width(IntrinsicSize.Min), contentAlignment = Alignment.Center) {
        GlassPanel(style = GlassRole.PILL, modifier = Modifier.matchParentSize()) { }
        Row(
            Modifier.padding(horizontal = Space.Small, vertical = Space.Cozy).selectableGroup().pointerInput(reactions.size, rtl) {
                fun slot(x: Float) = (if (rtl) size.width - x else x) / size.width * reactions.size - 0.5f
                detectHorizontalDragGestures(
                    onDragStart = { finger = slot(it.x) },
                    onDragEnd = { finger?.let { pick(it.roundToInt().coerceIn(0, reactions.lastIndex)) }; finger = null },
                    onDragCancel = { finger = null },
                ) { change, _ -> change.consume(); finger = slot(change.position.x) }
            },
        ) {
            reactions.forEachIndexed { i, r ->
                val on = selected == i
                val interaction = remember { MutableInteractionSource() }
                val focused by interaction.collectIsFocusedAsState()
                val pressed by interaction.collectIsPressedAsState()
                val size by animateFloatAsState(finger?.let { dockScale(it - i) } ?: if (pressed) 1.5f else if (on) 1.2f else 1f, motion(Feel.EXPRESSIVE), label = "reaction")
                val bloom by animateFloatAsState(if (on) 1f else 0f, motion(Feel.EXPRESSIVE), label = "reactionOn")
                Box(
                    Modifier.size(GlassMetrics.Control).selectable(on, interaction, null, role = Role.RadioButton) { pick(if (on) null else i) }
                        .semantics { contentDescription = r.name }.focusRing(focused, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    if (bloom > 0.01f) Box(Modifier.size(44.dp).graphicsLayer { scaleX = bloom; scaleY = bloom; rotationZ = 90f * bloom }.clip(MaterialShapes.Cookie9Sided.toShape()).background(c.primaryContainer))
                    CappedType(1f) {
                        Text(r.emoji, Modifier.clearAndSetSemantics { }.graphicsLayer {
                            val s = if (calm && !on) 1f else size
                            scaleX = s; scaleY = s; translationY = -(s - 1f) * 26.dp.toPx(); transformOrigin = TransformOrigin(0.5f, 0.8f)
                        }, fontSize = 26.sp, lineHeight = 34.sp)
                    }
                }
            }
        }
    }
}

@Composable
fun ShapeRatingBackend(value: Int, onValueChange: (Int) -> Unit, modifier: Modifier, count: Int, label: String) {
    val c = MaterialTheme.colorScheme
    val calm = LocalReduceMotion.current
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val set by rememberUpdatedState(onValueChange)
    val morph = rememberMorph(MaterialShapes.Circle, MaterialShapes.Cookie7Sided)
    val burst = remember { BurstState() }
    Box(modifier, contentAlignment = Alignment.Center) {
        Row(
            Modifier.widthIn(max = 420.dp).fillMaxWidth().selectableGroup().semantics { contentDescription = label; stateDescription = "$value of $count" }
                .pointerInput(count, rtl) {
                    detectHorizontalDragGestures { change, _ ->
                        change.consume()
                        val x = if (rtl) size.width - change.position.x else change.position.x
                        set((x / size.width * count).toInt().plus(1).coerceIn(1, count))
                    }
                },
        ) {
            repeat(count) { i ->
                val on = i < value
                val f = remember { Animatable(if (on) 1f else 0f) }
                LaunchedEffect(on) {
                    if (calm) return@LaunchedEffect f.snapTo(if (on) 1f else 0f)
                    if (on) delay(Timing.STAGGER * i)
                    f.animateTo(if (on) 1f else 0f, Feel.EXPRESSIVE.spring())
                }
                val interaction = remember { MutableInteractionSource() }
                val focused by interaction.collectIsFocusedAsState()
                Box(
                    Modifier.weight(1f).heightIn(min = 60.dp)
                        .selectable(i + 1 == value, interaction, null, role = Role.RadioButton) { set(i + 1); if (i + 1 == count) burst.fire() }
                        .semantics { contentDescription = if (i == 0) "1 star" else "${i + 1} stars" }.focusRing(focused, GlassPill),
                    contentAlignment = Alignment.Center,
                ) {
                    val s = f.value
                    Box(
                        Modifier.size(Space.Ledge).graphicsLayer { val z = 0.80f + 0.20f * s; scaleX = z; scaleY = z }
                            .clip(MorphShape(morph, s, 72f * s)).background(lerp(c.surfaceContainerHighest, c.primary, s.coerceIn(0f, 1f))),
                        contentAlignment = Alignment.Center,
                    ) { Icon(painterResource(R.drawable.ic_star), null, Modifier.size(Space.Deep), tint = lerp(c.onSurfaceVariant, c.onPrimary, s.coerceIn(0f, 1f))) }
                }
            }
        }
        ShapeBurst(burst, Modifier.matchParentSize())
    }
}

@Composable
fun MoodPickerBackend(value: Float, onValueChange: (Float) -> Unit, modifier: Modifier, question: String) {
    val c = MaterialTheme.colorScheme
    val calm = LocalReduceMotion.current
    val m by animateFloatAsState(value.coerceIn(0f, 1f), motion(Feel.EXPRESSIVE), label = "mood")
    val fill = if (m < 0.5f) lerp(c.errorContainer, c.surfaceContainerHighest, (m * 2f).coerceIn(0f, 1f)) else lerp(c.surfaceContainerHighest, c.primary, (m * 2f - 1f).coerceIn(0f, 1f))
    // Swaps where the fill is still light enough for the dark ink, or already strong enough for the light one.
    val ink by animateColorAsState(if (value >= 0.7f) c.onPrimary else c.onSurface, label = "moodInk")
    val low = rememberMorph(MaterialShapes.Puffy, MaterialShapes.Circle)
    val high = rememberMorph(MaterialShapes.Circle, MaterialShapes.Sunny)
    val shape = if (m < 0.5f) MorphShape(low, m * 2f) else MorphShape(high, m * 2f - 1f, 45f * (m * 2f - 1f))
    val giggle = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()
    val blink = if (calm) null else rememberInfiniteTransition(label = "blink").animateFloat(
        1f, 1f, infiniteRepeatable(keyframes { durationMillis = Timing.BLINK_LOOP; 1f at 0; 1f at Timing.BLINK_CLOSE; 0.08f at Timing.BLINK_LID_DOWN; 1f at Timing.BLINK_OPEN }), label = "blinkLid",
    )
    Column(modifier.fillMaxWidth().clip(RoundedCornerShape(StudioShape.Huge)).background(c.surfaceContainerLow).padding(Space.Loose), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(Space.Medium)) {
        Text(question, style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center)
        Box(
            Modifier.size(168.dp).graphicsLayer { rotationZ = giggle.value; val s = 1f + abs(giggle.value) / 160f; scaleX = s; scaleY = s }
                .clip(shape).background(fill)
                .clickable(remember { MutableInteractionSource() }, null, onClickLabel = "Tickle", role = Role.Button) { if (!calm) scope.launch { giggle.animateTo(0f, Feel.EXPRESSIVE.spring(), initialVelocity = 420f) } }
                .semantics { contentDescription = "Face, ${moodName(value)}" }
                .drawBehind {
                    val w = size.width
                    val lid = blink?.value ?: 1f
                    val eyeW = w * 0.085f
                    val eyeH = w * (0.13f + 0.03f * m) * lid
                    val top = w * 0.42f
                    listOf(0.36f, 0.64f).forEach { x -> drawRoundRect(ink, Offset(w * x - eyeW / 2, top - eyeH / 2), Size(eyeW, eyeH.coerceAtLeast(w * 0.014f)), CornerRadius(eyeW / 2)) }
                    val bend = (m - 0.42f) * 0.36f * w
                    val y = w * 0.64f - bend * 0.35f
                    val half = w * (0.13f + 0.05f * m)
                    val mouth = Path().apply { moveTo(w / 2 - half, y); quadraticTo(w / 2, y + bend, w / 2 + half, y) }
                    if (m > 0.8f) drawPath(Path().apply { addPath(mouth); close() }, ink)
                    drawPath(mouth, ink, style = Stroke(w * 0.045f, cap = StrokeCap.Round, join = StrokeJoin.Round))
                },
        )
        AnimatedContent(moodName(value), transitionSpec = { (slideInVertically { it / 2 } + fadeIn()) togetherWith (slideOutVertically { -it / 2 } + fadeOut()) }, label = "moodWord") {
            Text(it, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.ExtraBold)
        }
        GlassSlider(value, onValueChange, "Mood", valueText = moodName(value))
    }
}

@Composable
fun SpinWheelBackend(prizes: List<String>, onResult: (Int) -> Unit, modifier: Modifier, enabled: Boolean, draw: () -> Int) {
    if (prizes.isEmpty()) return
    val c = MaterialTheme.colorScheme
    val calm = LocalReduceMotion.current
    val scope = rememberCoroutineScope()
    val turn = remember { Animatable(0f) }
    var won by remember { mutableStateOf<Int?>(null) }
    val burst = remember { BurstState() }
    val tell by rememberUpdatedState(onResult)
    val measurer = rememberTextMeasurer()
    val style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold)
    val fills = listOf(c.primary to c.onPrimary, c.tertiaryContainer to c.onTertiaryContainer, c.primaryContainer to c.onPrimaryContainer, c.tertiary to c.onTertiary)
    val edge = MaterialShapes.Cookie12Sided.toPath()
    fun spin() {
        if (turn.isRunning || !enabled) return
        val target = draw().coerceIn(prizes.indices)
        val slice = 360f / prizes.size
        won = null
        scope.launch {
            // Lands somewhere inside the slice, not always dead centre.
            val stop = 360f - (target + 0.25f + 0.5f * kotlin.random.Random.nextFloat()) * slice
            val end = (floor(turn.value / 360f) + 6f) * 360f + stop
            if (calm) turn.snapTo(end) else turn.animateTo(end, tween(Timing.TURN, easing = CubicBezierEasing(0.12f, 0.75f, 0.12f, 1f)))
            won = target; burst.fire(); tell(target)
        }
    }
    Column(modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(Space.Trim)) {
        Box(Modifier.zIndex(1f).widthIn(max = 320.dp).fillMaxWidth().aspectRatio(1f), contentAlignment = Alignment.Center) {
            Canvas(Modifier.fillMaxSize().semantics { contentDescription = "Prize wheel: " + prizes.joinToString() }) {
                val d = size.width
                val r = d * 0.44f
                val slice = 360f / prizes.size
                rotate(turn.value) {
                    withTransform({ scale(d, d, Offset.Zero) }) { drawPath(edge, c.secondaryContainer) }
                    prizes.forEachIndexed { i, text ->
                        // An odd number of slices would put the first colour beside itself.
                        val k = if (prizes.size % 2 == 1 && i == prizes.lastIndex) 3 else i % if (prizes.size % 4 == 0) 4 else 2
                        val (fill, ink) = fills[k]
                        drawArc(fill, -90f + i * slice, slice, true, Offset(center.x - r, center.y - r), Size(2 * r, 2 * r))
                        drawArc(c.secondaryContainer, -90f + i * slice, slice, true, Offset(center.x - r, center.y - r), Size(2 * r, 2 * r), style = Stroke(3.dp.toPx()))
                        val room = (r * 0.62f).toInt()
                        val t = measurer.measure(text, style.copy(color = ink, textAlign = TextAlign.Center), overflow = TextOverflow.Ellipsis, maxLines = 1, constraints = Constraints(maxWidth = room), density = Density(density, fontScale.coerceAtMost(1.3f)))
                        rotate(-90f + (i + 0.5f) * slice) { drawText(t, topLeft = Offset(center.x + r * 0.92f - t.size.width, center.y - t.size.height / 2f)) }
                    }
                }
                // The pointer: a drop hanging in from the rim.
                val w = d * 0.075f
                val drop = Path().apply { moveTo(center.x, d * 0.15f); cubicTo(center.x - w * 0.5f, d * 0.09f, center.x - w, d * 0.07f, center.x - w, d * 0.035f); arcTo(Rect(center.x - w, -d * 0.03f, center.x + w, d * 0.10f), 180f, 180f, false); cubicTo(center.x + w, d * 0.07f, center.x + w * 0.5f, d * 0.09f, center.x, d * 0.15f); close() }
                drawPath(drop, c.surface, style = Stroke(Space.Cozy.toPx(), join = StrokeJoin.Round))
                drawPath(drop, c.error)
            }
            val interaction = remember { MutableInteractionSource() }
            val focused by interaction.collectIsFocusedAsState()
            Box(
                Modifier.size(84.dp).liquidPress(interaction, CircleShape, 0.12f).background(c.surface).padding(Space.Cozy).clip(MaterialShapes.Cookie9Sided.toShape()).background(c.inverseSurface)
                    .clickable(interaction, null, enabled = enabled, role = Role.Button) { spin() }.focusRing(focused, CircleShape),
                contentAlignment = Alignment.Center,
            ) { CappedType(1.1f) { Text("Spin", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold, color = c.inverseOnSurface) } }
            ShapeBurst(burst, Modifier.matchParentSize(), pieces = 36, reach = 190.dp)
        }
        Text(won?.let { "You won ${prizes[it]}" } ?: "Give it a spin", Modifier.semantics { liveRegion = LiveRegionMode.Polite }, style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center)
    }
}

@Composable
fun ScratchCardBackend(revealed: Boolean, onReveal: () -> Unit, modifier: Modifier, hint: String, prize: @Composable BoxScope.() -> Unit) {
    val c = MaterialTheme.colorScheme
    val grid = remember { ScratchGrid() }
    val trail = remember { Path() }
    var strokes by remember { mutableIntStateOf(0) }
    val foil by animateFloatAsState(if (revealed) 0f else 1f, motion(Feel.BROAD), label = "foil")
    val burst = remember { BurstState() }
    val done by rememberUpdatedState(onReveal)
    var was by remember { mutableStateOf(revealed) }
    LaunchedEffect(revealed) { if (revealed && !was) burst.fire(); was = revealed }
    val shapes = listOf(MaterialShapes.Cookie7Sided, MaterialShapes.Clover4Leaf, MaterialShapes.Sunny).map { it.toPath() }
    val shape = RoundedCornerShape(StudioShape.Huge)
    Box(modifier.zIndex(1f).fillMaxWidth().heightIn(min = 180.dp), contentAlignment = Alignment.Center) {
        Box(Modifier.fillMaxWidth().heightIn(min = 180.dp).clip(shape).background(c.tertiaryContainer).then(if (revealed) Modifier else Modifier.clearAndSetSemantics { }), contentAlignment = Alignment.Center) {
            CompositionLocalProvider(LocalContentColor provides c.onTertiaryContainer) { prize() }
        }
        if (foil > 0.01f) Box(
            Modifier.matchParentSize().clip(shape)
                .semantics { contentDescription = "Scratch card, covered"; role = Role.Button; onClick("Reveal") { done(); true } }
                .onKeyEvent { if (!revealed && it.type == KeyEventType.KeyUp && (it.key == Key.Enter || it.key == Key.Spacebar)) { done(); true } else false }.focusable()
                .pointerInput(Unit) {
                    val r = 26.dp.toPx()
                    fun rub(at: Offset, from: Offset = at) {
                        // A fast flick arrives as a few far-apart points: rub everything between them too.
                        val hops = ((at - from).getDistance() / r).toInt() + 1
                        for (i in 1..hops) { val p = from + (at - from) * (i / hops.toFloat()); grid.rub(p.x / size.width, p.y / size.height, r / size.width, size.width / size.height.toFloat()) }
                        strokes++
                    }
                    detectDragGestures(
                        onDragStart = { trail.moveTo(it.x, it.y); rub(it) },
                        onDragEnd = { if (grid.share > 0.5f) done() },
                    ) { change, _ -> change.consume(); trail.lineTo(change.position.x, change.position.y); rub(change.position, change.previousPosition) }
                }
                .graphicsLayer { alpha = foil.coerceIn(0f, 1f); compositingStrategy = CompositingStrategy.Offscreen },
            contentAlignment = Alignment.Center,
        ) {
            Canvas(Modifier.matchParentSize()) {
                drawRect(Brush.linearGradient(listOf(c.primary, lerp(c.primary, c.tertiary, 0.55f), c.primary)))
                val step = 58.dp.toPx()
                var i = 0
                var y = step * 0.2f
                while (y < size.height) {
                    var x = if ((y / step).toInt() % 2 == 0) step * 0.2f else step * 0.7f
                    while (x < size.width) {
                        withTransform({ translate(x, y); scale(step * 0.44f, step * 0.44f, Offset.Zero) }) { drawPath(shapes[i % 3], c.onPrimary.copy(alpha = 0.16f)) }
                        x += step; i++
                    }
                    y += step
                }
            }
            Row(Modifier.clip(GlassPill).background(c.primary).padding(horizontal = Space.Wide, vertical = Space.Compact).clearAndSetSemantics { }) { Text(hint, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = c.onPrimary) }
            Canvas(Modifier.matchParentSize()) { if (strokes > 0) drawPath(trail, Color.Black, style = Stroke(52.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round), blendMode = BlendMode.Clear) }
        }
        ShapeBurst(burst, Modifier.matchParentSize(), pieces = 32, reach = 180.dp)
    }
}

@Composable
fun LevelCardBackend(level: Int, points: Int, goal: Int, modifier: Modifier, title: String, unit: String) {
    val c = MaterialTheme.colorScheme
    val calm = LocalReduceMotion.current
    val turn = if (calm) null else rememberInfiniteTransition(label = "level").animateFloat(0f, 360f, infiniteRepeatable(tween(Timing.SPIN_SLOWER, easing = LinearEasing)), label = "levelTurn")
    val f = if (goal > 0) (points.toFloat() / goal).coerceIn(0f, 1f) else 1f
    val left = (goal - points).coerceAtLeast(0)
    Row(
        modifier.fillMaxWidth().clip(RoundedCornerShape(StudioShape.Huge)).background(c.primaryContainer).padding(Space.Wide).semantics(mergeDescendants = true) { },
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        Box(Modifier.size(88.dp).popIn(level), contentAlignment = Alignment.Center) {
            Box(Modifier.matchParentSize().graphicsLayer { rotationZ = turn?.value ?: 0f }.clip(MaterialShapes.Cookie12Sided.toShape()).background(c.primary))
            CappedType(1.1f) { Text("$level", Modifier.clearAndSetSemantics { }, style = MaterialTheme.typography.displaySmall, fontWeight = FontWeight.ExtraBold, color = c.onPrimary) }
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(Space.Small)) {
            Text(title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold, color = c.onPrimaryContainer)
            WavyBar(f)
            Text(if (left == 0) "Level up!" else "%,d %s to go".format(java.util.Locale.ROOT, left, unit), style = MaterialTheme.typography.bodyLarge, color = c.onPrimaryContainer)
        }
    }
}

@Composable
fun WavyBarBackend(progress: Float, modifier: Modifier, label: String?) {
    val c = MaterialTheme.colorScheme
    val calm = LocalReduceMotion.current
    val at by animateFloatAsState(progress.coerceIn(0f, 1f), motion(Feel.BROAD), label = "wavyAt")
    val phase = if (calm) null else rememberInfiniteTransition(label = "wavy").animateFloat(0f, 2f * PI.toFloat(), infiniteRepeatable(tween(Timing.PULSE, easing = LinearEasing)), label = "wavyPhase")
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    Canvas(modifier.fillMaxWidth().height(Space.Loose).semantics { if (label != null) contentDescription = label; progressBarRangeInfo = ProgressBarRangeInfo(progress.coerceIn(0f, 1f), 0f..1f) }) {
        val th = 9.dp.toPx()
        val y = size.height / 2
        val end = th / 2 + (size.width - th) * at.coerceIn(0f, 1f)
        fun fx(x: Float) = if (rtl) size.width - x else x
        val from = end + th * 1.4f
        if (from < size.width - th / 2) drawLine(c.primary.copy(alpha = 0.24f), Offset(fx(from), y), Offset(fx(size.width - th / 2), y), th, StrokeCap.Round)
        val len = 30.dp.toPx()
        val path = Path()
        var x = th / 2
        while (x <= end) {
            val ease = minOf(1f, x / len, (size.width - end) / len + 0.25f)
            val py = y + 5.dp.toPx() * ease * sin(x / len * 2f * PI.toFloat() - (phase?.value ?: 0f))
            if (path.isEmpty) path.moveTo(fx(x), py) else path.lineTo(fx(x), py)
            x += Space.Tiny.toPx()
        }
        drawPath(path, c.primary, style = Stroke(th, cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}

// Backends: the bodies behind the one-line presets above.

@Composable
fun BigActionBackend(label: String, onClick: () -> Unit, modifier: Modifier, icon: Int?, tone: GlassTone, celebrate: Boolean) {
    val burst = remember { BurstState() }
    Box(modifier.zIndex(1f), contentAlignment = Alignment.Center) {
        GlassPanel(style = glass(RoundedCornerShape(StudioShape.Ledger), tone), modifier = Modifier.fillMaxWidth().heightIn(min = 96.dp), onClick = { if (celebrate) burst.fire(); onClick() }) {
            Row(Modifier.padding(horizontal = Space.Airy, vertical = Space.Wide), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Space.Roomy)) {
                if (icon != null) Icon(painterResource(icon), null, Modifier.size(36.dp))
                Text(label, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold, textAlign = TextAlign.Center)
            }
        }
        ShapeBurst(burst, Modifier.matchParentSize(), reach = 170.dp)
    }
}

@Composable
fun SplitActionBackend(label: String, onClick: () -> Unit, more: List<GlassMenuItem>, modifier: Modifier, icon: Int?, tone: GlassTone, moreLabel: String) {
    var open by remember { mutableStateOf(false) }
    val f by animateFloatAsState(if (open) 1f else 0f, motion(Feel.EXPRESSIVE), label = "split")
    Row(modifier, horizontalArrangement = Arrangement.spacedBy(3.dp), verticalAlignment = Alignment.CenterVertically) {
        GlassPanel(style = glass(RoundedCornerShape(StudioShape.Field, StudioShape.Tiny, StudioShape.Tiny, StudioShape.Field), tone), modifier = Modifier.weight(1f, fill = false).heightIn(min = 60.dp), elevation = Space.Snug, onClick = onClick) {
            Row(Modifier.padding(start = Space.Loose, end = 18.dp, top = Space.Medium, bottom = Space.Medium), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Space.Compact)) {
                if (icon != null) Icon(painterResource(icon), null, Modifier.size(Space.Loose))
                Text(label, style = MaterialTheme.typography.titleMedium, maxLines = 2, overflow = TextOverflow.Ellipsis)
            }
        }
        GlassMenu(open, { open = false }, more) {
            val seam = (8f + 22f * f).coerceAtLeast(0f).dp
            GlassPanel(style = glass(RoundedCornerShape(seam, StudioShape.Field, StudioShape.Field, seam), tone), modifier = Modifier.size(60.dp), elevation = Space.Snug, onClick = { open = !open }, contentDescription = moreLabel) {
                Icon(painterResource(R.drawable.ic_keyboard_arrow_down), null, Modifier.size(Space.Deep).graphicsLayer { rotationZ = 180f * f })
            }
        }
    }
}

@Composable
fun ShapeToggleBackend(icon: Int, label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit, modifier: Modifier, shape: RoundedPolygon, size: Dp) {
    val c = MaterialTheme.colorScheme
    val interaction = remember { MutableInteractionSource() }
    val focused by interaction.collectIsFocusedAsState()
    val pressed by interaction.collectIsPressedAsState()
    val on by animateFloatAsState(if (checked) 1f else 0f, motion(Feel.EXPRESSIVE), label = "toggleOn")
    val held by animateFloatAsState(if (pressed) 1f else 0f, motion(Feel.QUICK), label = "toggleHeld")
    val fill by animateColorAsState(if (checked) c.primary else c.secondaryContainer, motion(Feel.FADE), label = "toggleFill")
    val ink by animateColorAsState(if (checked) c.onPrimary else c.onSecondaryContainer, motion(Feel.FADE), label = "toggleInk")
    Box(
        modifier.size(size)
            .toggleable(checked, interaction, null, role = Role.Switch, onValueChange = onCheckedChange)
            .semantics { contentDescription = label }
            .focusRing(focused, CircleShape)
            .graphicsLayer { val s = 1f - 0.12f * held; scaleX = s; scaleY = s }
            .clip(MorphShape(rememberMorph(MaterialShapes.Circle, shape), on, 90f * (on - 1f))).background(fill),
        contentAlignment = Alignment.Center,
    ) { Icon(painterResource(icon), null, Modifier.size(size * 0.42f), tint = ink) }
}

// Backends: the bodies behind the one-line presets above.

fun burstPieceBackend(index: Int, count: Int, t: Float) : Triple<Float, Float, Float> {
    val jitter = ((index * 7919) % 100) / 100f
    val angle = (index + jitter * 0.6f) / count * 2f * PI.toFloat() - PI.toFloat() / 2f
    val out = 1f - (1f - t).pow(3)
    val far = (0.55f + 0.45f * ((index * 31) % 10) / 10f) * out
    return Triple(cos(angle) * far, sin(angle) * far + 0.45f * t * t, 300f * t * if (index % 2 == 0) 1f else -1f)
}

fun dockScaleBackend(slots: Float, peak: Float) : Float {
    val near = (1f - abs(slots) / 2f).coerceIn(0f, 1f)
    return 1f + (peak - 1f) * near * near * (3f - 2f * near)
}

fun wheelIndexBackend(degrees: Float, count: Int) : Int {
    if (count <= 0) return -1
    val back = ((360f - degrees % 360f) % 360f + 360f) % 360f
    return (back / (360f / count)).toInt().coerceIn(0, count - 1)
}
