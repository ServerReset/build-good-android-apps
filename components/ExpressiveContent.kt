package com.lordreset.fnb58.ui.components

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
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.toShape
import androidx.compose.material3.toPath
import androidx.graphics.shapes.Morph
import androidx.graphics.shapes.RoundedPolygon

/*
 * Material 3 Expressive content: the tonal, shape-led surfaces that sit UNDER
 * the glass. Nothing here floats, so nothing here is glass.
 */

/** Which container family a surface takes its colours from. */
enum class ShapeTone { PRIMARY, SECONDARY, TERTIARY, ERROR, NEUTRAL, /** The accent at full strength: once per screen. */ VIVID }

/** Container and ink of a [ShapeTone]. */
@Composable
fun toneColors(tone: ShapeTone): Pair<Color, Color> {
    val c = MaterialTheme.colorScheme
    return when (tone) {
        ShapeTone.VIVID -> c.primary to c.onPrimary
        ShapeTone.PRIMARY -> c.primaryContainer to c.onPrimaryContainer
        ShapeTone.SECONDARY -> c.secondaryContainer to c.onSecondaryContainer
        ShapeTone.TERTIARY -> c.tertiaryContainer to c.onTertiaryContainer
        ShapeTone.ERROR -> c.errorContainer to c.onErrorContainer
        ShapeTone.NEUTRAL -> c.surfaceContainerHigh to c.onSurface
    }
}

/** A shape part way between two others, turned by [degrees]. [progress] may overshoot: that is the fun part. */
class MorphShape(private val morph: Morph, private val progress: Float, private val degrees: Float = 0f) : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline {
        val path = morph.toPath(progress.coerceIn(-0.25f, 1.25f), startAngle = 0)
        val m = Matrix()
        m.translate(size.width / 2, size.height / 2)
        m.rotateZ(degrees)
        m.scale(size.width, size.height)
        m.translate(-0.5f, -0.5f)
        path.transform(m)
        return Outline.Generic(path)
    }
}

/** The in-between of two expressive shapes, built once. */
@Composable
fun rememberMorph(from: RoundedPolygon, to: RoundedPolygon): Morph = remember(from, to) { Morph(from, to) }

/** An icon in one of the expressive shapes. Raise [excite] towards 1 and it bursts into [into], turning as it goes. */
@Composable
fun ShapeBadge(
    @DrawableRes icon: Int,
    modifier: Modifier = Modifier,
    shape: RoundedPolygon = MaterialShapes.Cookie9Sided,
    tone: ShapeTone = ShapeTone.PRIMARY,
    size: Dp = 48.dp,
    contentDescription: String? = null,
    into: RoundedPolygon = MaterialShapes.SoftBurst,
    excite: Float = 0f,
) {
    val (fill, ink) = toneColors(tone)
    val outline = if (excite == 0f) shape.toShape() else MorphShape(rememberMorph(shape, into), excite, 60f * excite)
    Box(modifier.size(size).graphicsLayer { scaleX = 1f + 0.12f * excite; scaleY = 1f + 0.12f * excite }.clip(outline).background(fill), contentAlignment = Alignment.Center) {
        Icon(painterResource(icon), contentDescription, Modifier.size(size * 0.48f), tint = ink)
    }
}

/** A person as initials in a shape that is theirs: the same name always gets the same shape and tone. */
@Composable
fun ShapeAvatar(name: String, modifier: Modifier = Modifier, size: Dp = 48.dp) {
    val h = abs(name.hashCode())
    val shapes = listOf(MaterialShapes.Circle, MaterialShapes.Cookie7Sided, MaterialShapes.Clover4Leaf, MaterialShapes.Sunny, MaterialShapes.Pill, MaterialShapes.Cookie4Sided)
    val (fill, ink) = toneColors(ShapeTone.entries[h % 3])
    Box(
        modifier.size(size).clip(shapes[h % shapes.size].toShape()).background(fill).semantics { contentDescription = name },
        contentAlignment = Alignment.Center,
    ) {
        Text(
            avatarInitials(name).ifEmpty { "?" }, Modifier.clearAndSetSemantics { }, color = ink, fontWeight = FontWeight.Bold,
            fontSize = with(LocalDensity.current) { (size * 0.34f).toSp() }, lineHeight = with(LocalDensity.current) { (size * 0.5f).toSp() }, maxLines = 1, softWrap = false,
        )
    }
}

/** The screen's opening statement: one number or phrase, one action, a big soft shape turning slowly behind. */
@Composable
fun ExpressiveHero(
    eyebrow: String,
    headline: String,
    modifier: Modifier = Modifier,
    supporting: String? = null,
    tone: ShapeTone = ShapeTone.PRIMARY,
    motif: RoundedPolygon = MaterialShapes.Cookie12Sided,
    friend: RoundedPolygon = MaterialShapes.Clover4Leaf,
    action: (@Composable () -> Unit)? = null,
) {
    val (fill, ink) = toneColors(tone)
    val calm = LocalReduceMotion.current
    val turn = if (calm) null else rememberInfiniteTransition(label = "hero").animateFloat(
        0f, 360f, infiniteRepeatable(tween(60_000, easing = LinearEasing)), label = "heroTurn",
    )
    Box(modifier.fillMaxWidth().clip(RoundedCornerShape(52.dp)).background(fill)) {
        // matchParentSize: the shape bleeds off the card and never makes it taller.
        Box(Modifier.matchParentSize()) { Box(
            Modifier.align(Alignment.TopEnd).offset(x = 70.dp, y = (-64).dp).requiredSize(220.dp)
                .graphicsLayer { rotationZ = turn?.value ?: 0f }
                .clip(motif.toShape()).background(ink.copy(alpha = 0.12f)),
        )
        Box(
            Modifier.align(Alignment.BottomEnd).offset(x = 8.dp, y = 44.dp).requiredSize(120.dp)
                .graphicsLayer { rotationZ = -2f * (turn?.value ?: 0f) }
                .clip(friend.toShape()).background(ink.copy(alpha = 0.10f)),
        ) }
        Column(Modifier.padding(28.dp).fillMaxWidth(0.88f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(eyebrow, style = MaterialTheme.typography.labelLarge, color = ink.copy(alpha = 0.86f))
            Text(headline, Modifier.semantics { heading() }, style = MaterialTheme.typography.displayMedium, fontWeight = FontWeight.ExtraBold, color = ink)
            if (supporting != null) Text(supporting, style = MaterialTheme.typography.bodyLarge, color = ink.copy(alpha = 0.86f))
            if (action != null) Box(Modifier.padding(top = 12.dp)) { action() }
        }
    }
}

/**
 * Corners of row [index] in a connected group of [count]: big on the outside,
 * tight on the seams. Pure, tested. Returns top and bottom radius.
 */
fun groupCorners(index: Int, count: Int, outer: Float = 34f, inner: Float = 8f): Pair<Float, Float> =
    (if (index == 0) outer else inner) to (if (index == count - 1) outer else inner)

/** One row of an [ExpressiveGroup]. */
data class GroupRow(
    val title: String,
    val subtitle: String? = null,
    @DrawableRes val icon: Int? = null,
    val tone: ShapeTone = ShapeTone.PRIMARY,
    val value: String? = null,
    val checked: Boolean? = null,
    val onCheckedChange: ((Boolean) -> Unit)? = null,
    val onClick: (() -> Unit)? = null,
)

private val RowShapes = listOf(MaterialShapes.Cookie9Sided, MaterialShapes.Clover4Leaf, MaterialShapes.Cookie6Sided, MaterialShapes.Pentagon, MaterialShapes.Ghostish)

/** Connected rows, each its own surface: the pressed row rounds off and lifts out of the group. */
@Composable
fun ExpressiveGroup(rows: List<GroupRow>, modifier: Modifier = Modifier, title: String? = null) {
    val c = MaterialTheme.colorScheme
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        if (title != null) {
            Text(title, Modifier.padding(start = 16.dp, bottom = 8.dp).semantics { heading() }, style = MaterialTheme.typography.titleSmall, color = c.primary)
        }
        rows.forEachIndexed { i, row ->
            val interaction = remember { MutableInteractionSource() }
            val pressed by interaction.collectIsPressedAsState()
            val focused by interaction.collectIsFocusedAsState()
            val (t, b) = groupCorners(i, rows.size)
            val top by animateDpAsState(if (pressed) 38.dp else t.dp, liquidSpring(0.5f), label = "rowTop")
            val bottom by animateDpAsState(if (pressed) 38.dp else b.dp, liquidSpring(0.5f), label = "rowBottom")
            // A held row (or a switched-on one) wakes its badge up.
            val excite by animateFloatAsState(if (pressed) 1f else if (row.checked == true) 0.6f else 0f, liquidSpring(0.38f, 300f), label = "rowExcite")
            val shape = RoundedCornerShape(top.coerceAtLeast(0.dp), top.coerceAtLeast(0.dp), bottom.coerceAtLeast(0.dp), bottom.coerceAtLeast(0.dp))
            val tap = when {
                row.checked != null && row.onCheckedChange != null ->
                    Modifier.toggleable(row.checked, interaction, null, true, Role.Switch, row.onCheckedChange)
                row.onClick != null -> Modifier.clickable(interaction, null, role = Role.Button, onClick = row.onClick)
                else -> Modifier
            }
            Row(
                Modifier.fillMaxWidth().clip(shape).background(if (pressed) c.surfaceContainerHighest else c.surfaceContainer)
                    .then(tap).focusRing(focused, shape).heightIn(min = 76.dp).padding(horizontal = 18.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (row.icon != null) { ShapeBadge(row.icon, shape = RowShapes[i % RowShapes.size], tone = row.tone, size = 46.dp, excite = excite); Spacer(Modifier.width(if (isLargeType()) 12.dp else 16.dp)) }
                SpreadRow(Modifier.weight(1f)) {
                Column {
                    Text(row.title, style = MaterialTheme.typography.titleMedium.copy(hyphens = Hyphens.Auto))
                    if (row.subtitle != null) Text(row.subtitle, style = MaterialTheme.typography.bodyMedium, color = c.onSurfaceVariant)
                }
                if (row.value != null) Text(row.value, style = MaterialTheme.typography.labelLarge, color = c.primary)
                }
                when {
                    row.checked != null -> SwitchFace(row.checked, Modifier.padding(start = 12.dp))
                    row.onClick != null && row.value == null -> Icon(painterResource(R.drawable.ic_chevron_right), null, Modifier.padding(start = 8.dp), tint = c.onSurfaceVariant)
                }
            }
        }
    }
}

/** A number with a shape, a name and where it is heading. */
@Composable
fun ShapeStat(
    value: String,
    label: String,
    modifier: Modifier = Modifier,
    @DrawableRes icon: Int? = null,
    change: String? = null,
    good: Boolean = true,
    tone: ShapeTone = ShapeTone.NEUTRAL,
) {
    val (fill, ink) = toneColors(tone)
    // The badge's own shape again, huge, bleeding off the corner.
    val motif = (if (good) MaterialShapes.Clover4Leaf else MaterialShapes.Cookie6Sided).toShape()
    Column(
        modifier.clip(RoundedCornerShape(40.dp)).background(fill).drawWithCache {
            val big = 150.dp.toPx(); val outline = motif.createOutline(Size(big, big), layoutDirection, this)
            onDrawBehind { withTransform({ translate(size.width - big * 0.62f, -big * 0.34f); rotate(14f, Offset(big / 2, big / 2)) }) { drawOutline(outline, ink.copy(alpha = 0.10f)) } }
        }.padding(18.dp).semantics(mergeDescendants = true) { },
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        if (icon != null) ShapeBadge(icon, Modifier.padding(bottom = 6.dp), if (good) MaterialShapes.Clover4Leaf else MaterialShapes.Cookie6Sided, if (tone == ShapeTone.NEUTRAL) ShapeTone.PRIMARY else ShapeTone.NEUTRAL, 52.dp)
        Text(value, fontWeight = FontWeight.ExtraBold, style = MaterialTheme.typography.displaySmall.copy(fontFeatureSettings = "tnum"), color = ink, maxLines = 1,
            // A number is never cut: it shrinks to fit instead.
            autoSize = TextAutoSize.StepBased(16.sp, MaterialTheme.typography.displaySmall.fontSize, 1.sp))
        Text(label, style = MaterialTheme.typography.bodyMedium, color = ink.copy(alpha = 0.84f))
        if (change != null) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Icon(painterResource(if (good) R.drawable.ic_north_east else R.drawable.ic_south_east), if (good) "Better" else "Worse", Modifier.size(16.dp), tint = ink)
                Text(change, style = MaterialTheme.typography.labelLarge, color = ink)
            }
        }
    }
}

/** Nothing here yet, said with a shape and the one thing to do about it. */
@Composable
fun ExpressiveEmpty(
    @DrawableRes icon: Int,
    title: String,
    text: String,
    modifier: Modifier = Modifier,
    action: (@Composable () -> Unit)? = null,
) {
    Column(modifier.fillMaxWidth().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        val calm = LocalReduceMotion.current
        val breathe = if (calm) null else rememberInfiniteTransition(label = "empty").animateFloat(0f, 1f, infiniteRepeatable(tween(2400, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "emptyBreathe")
        val t = breathe?.value ?: 0f
        val moon = MaterialTheme.colorScheme
        // Little company while there is nothing else: three shapes going round.
        val round = if (calm) null else rememberInfiniteTransition(label = "orbit").animateFloat(0f, 360f, infiniteRepeatable(tween(16_000, easing = LinearEasing)), label = "orbitAt")
        val bits = listOf(MaterialShapes.Clover4Leaf, MaterialShapes.Sunny, MaterialShapes.Heart).map { it.toShape() }
        Box(Modifier.padding(bottom = 8.dp).drawBehind {
            bits.forEachIndexed { i, s ->
                val g = Math.toRadians(((round?.value ?: 0f) + 25f + 120f * i).toDouble()); val d = (34 - 6 * i).dp.toPx(); val far = 94.dp.toPx()
                val at = center + Offset((kotlin.math.cos(g) * far).toFloat(), (kotlin.math.sin(g) * far * 0.72f).toFloat())
                withTransform({ translate(at.x - d / 2, at.y - d / 2) }) { drawOutline(s.createOutline(Size(d, d), layoutDirection, this), listOf(moon.tertiary, moon.primary, moon.secondary)[i]) }
            }
        }.padding(vertical = 10.dp).size(136.dp).clip(MorphShape(rememberMorph(MaterialShapes.Sunny, MaterialShapes.Cookie9Sided), t, 40f * t)).background(MaterialTheme.colorScheme.primaryContainer), contentAlignment = Alignment.Center) {
            Icon(painterResource(icon), null, Modifier.size(60.dp), tint = MaterialTheme.colorScheme.onPrimaryContainer)
        }
        Text(title, Modifier.semantics { heading() }, style = MaterialTheme.typography.headlineSmall, textAlign = TextAlign.Center)
        Text(text, Modifier.widthIn(max = 360.dp), style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
        if (action != null) Box(Modifier.padding(top = 12.dp)) { action() }
    }
}

/** A goal as a filled shape: it fills from the foot like water and bursts into a badge at 100%. */
@Composable
fun ShapeGoal(
    progress: Float,
    label: String,
    modifier: Modifier = Modifier,
    size: Dp = 132.dp,
    shape: RoundedPolygon = MaterialShapes.Cookie7Sided,
) {
    val c = MaterialTheme.colorScheme
    val f = progress.coerceIn(0f, 1f)
    val level by animateFloatAsState(f, liquidSpring(0.7f, 120f), label = "goalLevel")
    val calm = LocalReduceMotion.current
    val wave = if (calm || f >= 1f) null else rememberInfiniteTransition(label = "goal").animateFloat(
        0f, 2f * PI.toFloat(), infiniteRepeatable(tween(2600, easing = LinearEasing)), label = "goalWave",
    )
    Box(
        modifier.size(size).clip(shape.toShape()).background(c.primaryContainer)
            .semantics(mergeDescendants = true) { contentDescription = label; progressBarRangeInfo = ProgressBarRangeInfo(f, 0f..1f) }
            .drawBehind {
                val phase = wave?.value ?: 0f
                val top = this.size.height * (1f - level)
                val amp = if (level <= 0.01f || level >= 0.99f) 0f else 4.dp.toPx()
                val p = Path().apply {
                    moveTo(0f, this@drawBehind.size.height)
                    var x = 0f
                    while (x <= this@drawBehind.size.width + 4f) {
                        lineTo(x, top + amp * sin(phase + x / this@drawBehind.size.width * 2f * PI.toFloat()))
                        x += 4f
                    }
                    lineTo(this@drawBehind.size.width, this@drawBehind.size.height)
                    close()
                }
                drawPath(p, c.primary)
            },
        contentAlignment = Alignment.Center,
    ) {
        // The label sits on its own disc: it must read over both the water and the air.
        Column(
            Modifier.clip(GlassPill).background(c.surface.copy(alpha = 0.92f)).padding(horizontal = 14.dp, vertical = 6.dp).clearAndSetSemantics { },
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text("${(f * 100).roundToInt()}%", style = MaterialTheme.typography.titleLarge, color = c.onSurface)
        }
    }
}

/** A question on one side, the answer on the other. Tap to turn. */
@Composable
fun FlipCard(
    flipped: Boolean,
    onFlip: () -> Unit,
    modifier: Modifier = Modifier,
    front: @Composable BoxScope.() -> Unit,
    back: @Composable BoxScope.() -> Unit,
) {
    val c = MaterialTheme.colorScheme
    val turn by animateFloatAsState(if (flipped) 180f else 0f, liquidSpring(0.75f, 180f), label = "flip")
    val showBack = turn > 90f
    Box(
        modifier.fillMaxWidth().heightIn(min = 180.dp)
            .graphicsLayer { rotationY = turn; cameraDistance = 14f * density }
            .clip(RoundedCornerShape(44.dp))
            .background(if (showBack) c.tertiaryContainer else c.primaryContainer)
            .clickable(onClickLabel = "Flip", role = Role.Button, onClick = onFlip),
        contentAlignment = Alignment.Center,
    ) {
        CompositionLocalProvider(LocalContentColor provides if (showBack) c.onTertiaryContainer else c.onPrimaryContainer) {
            Box(Modifier.graphicsLayer { if (showBack) rotationY = 180f }.padding(24.dp), contentAlignment = Alignment.Center) {
                if (showBack) back() else front()
            }
        }
    }
}

/** Something earned. Locked badges keep their shape but lose their colour, and say so. */
@Composable
fun AchievementBadge(
    title: String,
    modifier: Modifier = Modifier,
    unlocked: Boolean = true,
    @DrawableRes icon: Int = R.drawable.ic_trophy,
    shape: RoundedPolygon = MaterialShapes.SoftBurst,
) {
    val c = MaterialTheme.colorScheme
    Column(
        modifier.width(104.dp).semantics(mergeDescendants = true) { stateDescription = if (unlocked) "Earned" else "Locked" },
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        ShapeBadge(if (unlocked) icon else R.drawable.ic_lock, Modifier.popIn(unlocked), shape = shape, tone = if (unlocked) ShapeTone.TERTIARY else ShapeTone.NEUTRAL, size = 84.dp)
        Text(title, Modifier.padding(top = 8.dp), style = MaterialTheme.typography.labelLarge, color = if (unlocked) c.onSurface else c.onSurfaceVariant, textAlign = TextAlign.Center, maxLines = 2, overflow = TextOverflow.Ellipsis)
    }
}

/** Arrives with a bounce, once, whenever [key] changes. */
@Composable
internal fun Modifier.popIn(key: Any? = Unit, delayMillis: Long = 0): Modifier {
    if (LocalReduceMotion.current) return this
    val s = remember { Animatable(0.6f) }
    LaunchedEffect(key) { s.snapTo(0.6f); delay(delayMillis); s.animateTo(1f, spring(0.36f, 260f)) }
    return graphicsLayer { scaleX = s.value; scaleY = s.value }
}

/** Rocks from side to side now and then, like something alive. */
@Composable
internal fun Modifier.wiggle(): Modifier {
    if (LocalReduceMotion.current) return this
    val t = rememberInfiniteTransition(label = "wiggle").animateFloat(
        0f, 0f, infiniteRepeatable(keyframes { durationMillis = 3200; 0f at 0; 0f at 2300; -12f at 2450; 11f at 2650; -7f at 2850; 0f at 3050 }), label = "wiggleTurn",
    )
    return graphicsLayer { rotationZ = t.value }
}

/** Days in a row: a flame, the number, and the week as filled dots. */
@Composable
fun StreakCard(days: Int, week: List<Boolean>, modifier: Modifier = Modifier) {
    val c = MaterialTheme.colorScheme
    Row(
        modifier.fillMaxWidth().clip(RoundedCornerShape(40.dp)).background(c.tertiaryContainer).padding(18.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        ShapeBadge(R.drawable.ic_local_fire_department, Modifier.wiggle(), shape = MaterialShapes.VerySunny, tone = ShapeTone.VIVID, size = 72.dp)
        Column(Modifier.weight(1f)) {
            Text(if (days == 1) "1 day streak" else "$days day streak", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold, color = c.onTertiaryContainer)
            Row(
                Modifier.padding(top = 8.dp).semantics(mergeDescendants = true) { contentDescription = "${week.count { it }} of ${week.size} days this week" },
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                week.forEach { done ->
                    Box(Modifier.size(26.dp).clip(if (done) MaterialShapes.Cookie7Sided.toShape() else CircleShape).background(if (done) c.tertiary else c.onTertiaryContainer.copy(alpha = 0.14f)), contentAlignment = Alignment.Center) {
                        if (done) Icon(painterResource(R.drawable.ic_check), null, Modifier.size(16.dp), tint = c.onTertiary)
                    }
                }
            }
        }
    }
}

/** First, second and third as steps, winner in the middle. */
@Composable
fun Podium(names: List<String>, scores: List<String>, modifier: Modifier = Modifier) {
    val c = MaterialTheme.colorScheme
    Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.Bottom) {
        listOf(1, 0, 2).forEach { i ->
            val name = names.getOrNull(i)
            Column(Modifier.weight(1f).semantics(mergeDescendants = true) { }, horizontalAlignment = Alignment.CenterHorizontally) {
                if (name != null) {
                    ShapeAvatar(name, Modifier.popIn(delayMillis = 120L * (2 - i)), size = if (i == 0) 84.dp else 60.dp)
                    Text(name, Modifier.padding(top = 6.dp).clearAndSetSemantics { }, style = MaterialTheme.typography.labelLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(scores.getOrElse(i) { "" }, style = MaterialTheme.typography.bodySmall, color = c.onSurfaceVariant, maxLines = 1)
                    Box(
                        Modifier.padding(top = 8.dp).fillMaxWidth().height(listOf(112, 78, 54)[i].dp)
                            .clip(RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp, bottomStart = 12.dp, bottomEnd = 12.dp))
                            .background(if (i == 0) c.primary else c.secondaryContainer),
                        contentAlignment = Alignment.Center,
                    ) { Text("${i + 1}", style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.ExtraBold, color = if (i == 0) c.onPrimary else c.onSecondaryContainer) }
                }
            }
        }
    }
}

/** One question, tappable answers; after answering, right and wrong carry an icon as well as a colour. */
@Composable
fun QuizCard(question: String, answers: List<String>, correct: Int, picked: Int?, onPick: (Int) -> Unit, modifier: Modifier = Modifier) {
    val c = MaterialTheme.colorScheme
    Column(modifier.fillMaxWidth().clip(RoundedCornerShape(44.dp)).background(c.surfaceContainer).padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(question, style = MaterialTheme.typography.titleLarge)
        answers.forEachIndexed { i, a ->
            val right = picked != null && i == correct
            val wrong = picked == i && i != correct
            val fill by animateColorAsState(if (right) c.primary else if (wrong) c.errorContainer else c.surfaceContainerHighest, label = "quizFill")
            val ink = if (right) c.onPrimary else if (wrong) c.onErrorContainer else c.onSurface
            val interaction = remember { MutableInteractionSource() }
            val shake = remember { Animatable(0f) }
            val calm = LocalReduceMotion.current
            var settled by remember { mutableStateOf(picked != null) }
            // Wrong shakes its head, right jumps.
            LaunchedEffect(picked) { if (picked == i && !settled && !calm) { shake.animateTo(0f, spring(0.25f, 700f), initialVelocity = 260f) }; settled = picked != null }
            Row(
                Modifier.graphicsLayer { if (right) translationY = -abs(shake.value) * density else translationX = shake.value * density }
                    .fillMaxWidth().heightIn(min = 60.dp).liquidPress(interaction, GlassPill).background(fill)
                    .selectable(picked == i, interaction, null, enabled = picked == null, role = Role.RadioButton) { onPick(i) }
                    .semantics { if (right) stateDescription = "Correct answer" else if (wrong) stateDescription = "Your answer, wrong" }
                    .padding(horizontal = 20.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(a, Modifier.weight(1f), color = ink, style = MaterialTheme.typography.bodyLarge)
                if (right || wrong) Icon(painterResource(if (right) R.drawable.ic_check_circle else R.drawable.ic_close), null, Modifier.padding(start = 10.dp), tint = ink)
            }
        }
    }
}
