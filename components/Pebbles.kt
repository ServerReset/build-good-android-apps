package com.lordreset.fnb58.ui.components

import com.lordreset.fnb58.ui.theme.StudioShape

import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterExitState
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.lordreset.fnb58.core.R
import kotlin.math.roundToInt

/*
 * Pebbles: BLOO's own parts (github.com/ServerReset/Bloo, :uicommon and the
 * app's garage screen). A pebble is a glass card that rests as a pill and opens
 * into a panel; what sits in it is solid and tonal, so the glass is always the
 * thing underneath and the button is always the thing on top.
 */

// ---- Pure maths (all tested) --------------------------------------------------

/** Room a button keeps in hand so a squeezed neighbour never cuts its label. */
private const val PressReserve = 0.09f

/**
 * Button widths in a connected row. Spare [room] goes to the ones with a
 * [weight]; a pressed button takes a little from the ones beside it, so the
 * row itself never changes width.
 */
fun clusterWidths(natural: FloatArray, weight: FloatArray, press: FloatArray, room: Float) : FloatArray = clusterWidthsBackend(natural = natural, weight = weight, press = press, room = room)

/** One stretch of a [LevelBar], in px. */
data class BarPart(val start: Float, val width: Float)

/** Filled, up to the limit, and past it: three rounded parts with [gap] between them. Parts with no room are dropped. */
fun levelBarParts(width: Float, height: Float, fraction: Float, limit: Float?, gap: Float) : List<BarPart?> = levelBarPartsBackend(width = width, height = height, fraction = fraction, limit = limit, gap = gap)

/** How far through its entrance row [index] of [count] is, when the whole cascade is at [progress]. */
fun cascadeAt(progress: Float, index: Int, count: Int): Float =
    (progress * (count + 2) - index).div(3f).coerceIn(0f, 1f)

// ---- Buttons ------------------------------------------------------------------

/** One button of a [ButtonCluster]. Needs a [label], or an [icon] and a [description]. */
class ClusterButton(
    val label: String? = null,
    @DrawableRes val icon: Int? = null,
    val description: String? = null,
    /** Set at the far end of a wide button: "Limit ... 80%". */
    val value: String? = null,
    val active: Boolean = false,
    val enabled: Boolean = true,
    /** Its share of any spare width; 0 keeps it as wide as its words. */
    val weight: Float = 0f,
    val onClick: () -> Unit,
)

/**
 * Buttons joined into one pill: round outside, tight at the seams. Hold one and
 * it widens into its neighbours while its corners change.
 */
@Composable
fun ButtonCluster(buttons: List<ClusterButton>, modifier: Modifier = Modifier, onPressChange: (Int, Boolean) -> Unit = { _, _ -> }) = ButtonClusterBackend(buttons = buttons, modifier = modifier, onPressChange = onPressChange)

@Composable
private fun ClusterFace(b: ClusterButton, first: Boolean, last: Boolean, press: () -> Float, interaction: MutableInteractionSource) = ClusterFaceBackend(b = b, first = first, last = last, press = press, interaction = interaction)

// ---- The pebble ----------------------------------------------------------------

private val PebbleRadius = Space.Airy

/**
 * A card that rests as a glass pill and opens into a panel. The whole header
 * opens it; [actions] sit beside the chevron as one cluster. Its rows arrive one
 * after another once there is room for them.
 */
@Composable
fun Pebble(title: String, @DrawableRes icon: Int, modifier: Modifier = Modifier, summary: String? = null, expanded: Boolean = false, onToggle: (() -> Unit)? = null, actions: List<ClusterButton> = emptyList(), tone: ShapeTone = ShapeTone.TERTIARY, shape: androidx.graphics.shapes.RoundedPolygon = androidx.compose.material3.MaterialShapes.Cookie9Sided, content: @Composable () -> Unit = {},) = PebbleBackend(title = title, icon = icon, modifier = modifier, summary = summary, expanded = expanded, onToggle = onToggle, actions = actions, tone = tone, shape = shape, content = content)

@Composable
private fun PebbleHeader(expanded: Boolean, onToggle: (() -> Unit)?, actions: List<ClusterButton>, onChevron: (Boolean) -> Unit, modifier: Modifier, title: @Composable RowScope.(Modifier) -> Unit) = PebbleHeaderBackend(expanded = expanded, onToggle = onToggle, actions = actions, onChevron = onChevron, modifier = modifier, title = title)

@Composable
private fun ColumnScope.PebbleBody(expanded: Boolean, content: @Composable () -> Unit) = PebbleBodyBackend(expanded = expanded, content = content)

// ---- The hero --------------------------------------------------------------------


/**
 * A level in three parts: what you have, what is still coming, and what lies
 * past the limit you set. While [live], it fizzes.
 */
@Composable
fun LevelBar(fraction: Float, modifier: Modifier = Modifier, limit: Float? = null, live: Boolean = false, height: Dp = 18.dp, fill: Pair<Color, Color> = Art.LevelGreen, track: Color = LocalContentColor.current.copy(alpha = 0.36f), label: String = "Level") = LevelBarBackend(fraction = fraction, modifier = modifier, limit = limit, live = live, height = height, fill = fill, track = track, label = label)

/**
 * The one card that is the opposite of the page: dark on light, light on dark,
 * so the eye lands there first. Shut, it keeps its number and its bar.
 */
@Composable
fun HeroPebble(title: String, @DrawableRes icon: Int, fraction: Float, expanded: Boolean, onToggle: () -> Unit, modifier: Modifier = Modifier, side: String? = null, status: String? = null, limit: Float? = null, live: Boolean = false, number: String = "${(fraction * 100).roundToInt()}%", art: (@Composable () -> Unit)? = null,) = HeroPebbleBackend(title = title, icon = icon, fraction = fraction, expanded = expanded, onToggle = onToggle, modifier = modifier, side = side, status = status, limit = limit, live = live, number = number, art = art)

// ---- Values ------------------------------------------------------------------------

/** A slider between a round minus and plus: slide to get close, tap to get it right. */
@Composable
fun StepSlider(value: Float, onValueChange: (Float) -> Unit, label: String, range: ClosedFloatingPointRange<Float>, steps: Int, modifier: Modifier = Modifier, valueText: String = value.roundToInt().toString(), accent: Color = MaterialTheme.colorScheme.primary, fillFrom: Float? = null, laneBrush: Brush? = null,) = StepSliderBackend(value = value, onValueChange = onValueChange, label = label, range = range, steps = steps, modifier = modifier, valueText = valueText, accent = accent, fillFrom = fillFrom, laneBrush = laneBrush)

/** A big rolling number over its slider. */
@Composable
fun BigValue(value: Float, onValueChange: (Float) -> Unit, label: String, range: ClosedFloatingPointRange<Float>, steps: Int, modifier: Modifier = Modifier, valueText: String = value.roundToInt().toString(), accent: Color = MaterialTheme.colorScheme.primary) = BigValueBackend(value = value, onValueChange = onValueChange, label = label, range = range, steps = steps, modifier = modifier, valueText = valueText, accent = accent)


/** Text in a tint must still read on the surface it sits on. */
@Composable
private fun readable(tint: Color): Color = lerp(tint, MaterialTheme.colorScheme.onSurface, 0.34f)

/** Two-sided: cooler to the left, warmer to the right, off in the middle. The fill grows out of the middle. */
@Composable
fun WarmCoolSlider(value: Int, onValueChange: (Int) -> Unit, label: String, modifier: Modifier = Modifier, most: Int = 3) = WarmCoolSliderBackend(value = value, onValueChange = onValueChange, label = label, modifier = modifier, most = most)

// ---- Small floating glass -------------------------------------------------------------

/** A quiet glass pill of fact, tappable when it can be acted on. */
@Composable
fun GlassFact(text: String, modifier: Modifier = Modifier, @DrawableRes icon: Int? = null, onClick: (() -> Unit)? = null) = GlassFactBackend(text = text, modifier = modifier, icon = icon, onClick = onClick)

/** Search that is a small pill until you want it, then springs out to the full width. */
@Composable
fun GlassSearchPill(query: String, onQueryChange: (String) -> Unit, open: Boolean, onOpenChange: (Boolean) -> Unit, modifier: Modifier = Modifier, placeholder: String = "Search", onSubmit: () -> Unit = {}) = GlassSearchPillBackend(query = query, onQueryChange = onQueryChange, open = open, onOpenChange = onOpenChange, modifier = modifier, placeholder = placeholder, onSubmit = onSubmit)

/** Pull down and a drop of glass comes with your finger, stretches, and spins until the work is done. */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun GlassPullRefresh(refreshing: Boolean, onRefresh: () -> Unit, modifier: Modifier = Modifier, topInset: Dp = Space.None, content: @Composable BoxScope.() -> Unit) = GlassPullRefreshBackend(refreshing = refreshing, onRefresh = onRefresh, modifier = modifier, topInset = topInset, content = content)

// Backends: the bodies behind the one-line presets above.

@Composable
fun ButtonClusterBackend(buttons: List<ClusterButton>, modifier: Modifier, onPressChange: (Int, Boolean) -> Unit) {
    if (buttons.isEmpty()) return
    val sources = remember(buttons.size) { List(buttons.size) { MutableInteractionSource() } }
    val presses = buttons.indices.map { i ->
        val down by sources[i].collectIsPressedAsState()
        LaunchedEffect(down) { onPressChange(i, down) }
        animateFloatAsState(if (down && buttons[i].enabled) 1f else 0f, motion(Feel.EXPRESSIVE), label = "clusterPress")
    }
    Layout(
        modifier = modifier,
        content = { buttons.forEachIndexed { i, b -> key(i) { ClusterFace(b, i == 0, i == buttons.lastIndex, { presses[i].value }, sources[i]) } } },
    ) { measurables, constraints ->
        val gap = 3.dp.roundToPx()
        val tall = maxOf(52.dp.roundToPx(), constraints.minHeight)
        val h = maxOf(tall, measurables.maxOf { it.maxIntrinsicHeight(Constraints.Infinity) })
        val natural = FloatArray(buttons.size) { i ->
            val own = measurables[i].maxIntrinsicWidth(h).toFloat()
            // Alone it has nobody to give to, so it needs no reserve.
            maxOf(own * if (buttons.size > 1) 1f + PressReserve else 1f, tall.toFloat())
        }
        val gaps = gap * (buttons.size - 1)
        val most = if (constraints.hasBoundedWidth) constraints.maxWidth - gaps.toFloat() else Float.MAX_VALUE
        val wants = if (buttons.any { it.weight > 0f } && constraints.hasBoundedWidth || constraints.minWidth > natural.sum() + gaps) maxOf(constraints.minWidth.toFloat() - gaps, if (buttons.any { it.weight > 0f }) most else 0f) else minOf(natural.sum(), most)
        val w = clusterWidths(natural, FloatArray(buttons.size) { buttons[it].weight }, FloatArray(buttons.size) { presses[it].value }, wants)
        val placed = measurables.mapIndexed { i, m -> m.measure(Constraints.fixed(w[i].roundToInt().coerceAtLeast(0), h)) }
        layout(placed.sumOf { it.width } + gaps, h) {
            var x = 0
            placed.forEach { it.placeRelative(x, 0); x += it.width + gap }
        }
    }
}

@Composable
private fun ClusterFaceBackend(b: ClusterButton, first: Boolean, last: Boolean, press: () -> Float, interaction: MutableInteractionSource) {
    val c = MaterialTheme.colorScheme
    val fill by animateColorAsState(if (!b.enabled) c.onSurface.copy(alpha = 0.05f) else if (b.active) c.primary else c.secondaryContainer, motion(Feel.FADE), label = "clusterFill")
    val ink by animateColorAsState(if (!b.enabled) c.onSurface.copy(alpha = 0.38f) else if (b.active) c.onPrimary else c.onSecondaryContainer, motion(Feel.FADE), label = "clusterInk")
    val p = press().coerceIn(-0.4f, 1.4f)
    val outer = CornerSize((50f - 22f * p).roundToInt().coerceIn(0, 50))
    val seam = CornerSize(Space.Compact + Space.Cozy * p)
    // One of a kind: the open state squares it off, the way a chip does when it is chosen.
    val alone by animateFloatAsState(if (first && last && b.active) 1f else 0f, motion(Feel.EXPRESSIVE), label = "clusterAlone")
    val shape = if (first && last) RoundedCornerShape((50f - 22f * maxOf(p, alone)).roundToInt().coerceIn(0, 50))
    else RoundedCornerShape(topStart = if (first) outer else seam, bottomStart = if (first) outer else seam, topEnd = if (last) outer else seam, bottomEnd = if (last) outer else seam)
    val focused by interaction.collectIsFocusedAsState()
    Row(
        Modifier
            .clip(shape)
            .background(fill)
            .then(if (b.active) Modifier else Modifier.border(Space.Hairline, c.outline.copy(alpha = 0.18f), shape))
            .clickable(interaction, androidx.compose.material3.ripple(), b.enabled, role = Role.Button, onClick = b.onClick)
            .then(if (b.description != null) Modifier.semantics { contentDescription = b.description } else Modifier)
            .focusRing(focused, shape)
            .padding(horizontal = if (b.label == null) 13.dp else 15.dp, vertical = Space.Small),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // The picture leans into the press and springs back.
        if (b.icon != null) Icon(painterResource(b.icon), null, Modifier.size(if (b.label == null) Space.Loose else Space.Wide).graphicsLayer { val q = press(); scaleX = 1f + 0.28f * q; scaleY = 1f + 0.28f * q; rotationZ = -16f * q }, tint = ink)
        if (b.label != null) {
            if (b.icon != null) Spacer(Modifier.width(Space.Small))
            Text(
                b.label, Modifier.weight(1f, fill = b.value != null), color = ink, maxLines = if (isLargeType()) 2 else 1, overflow = TextOverflow.Ellipsis,
                style = MaterialTheme.typography.titleSmall.solid(), fontWeight = FontWeight.SemiBold,
            )
        }
        if (b.value != null) {
            Spacer(Modifier.width(Space.Medium))
            RollingNumber(b.value, MaterialTheme.typography.titleSmall.solid().copy(fontWeight = FontWeight.Bold), ink)
        }
    }
}

@Composable
private fun PebbleHeaderBackend(expanded: Boolean, onToggle: (() -> Unit)?, actions: List<ClusterButton>, onChevron: (Boolean) -> Unit, modifier: Modifier, title: @Composable RowScope.(Modifier) -> Unit) {
    val interaction = remember { MutableInteractionSource() }
    val focused by interaction.collectIsFocusedAsState()
    val buttons = actions + listOfNotNull(
        onToggle?.let { ClusterButton(icon = if (expanded) R.drawable.ic_keyboard_arrow_up else R.drawable.ic_keyboard_arrow_down, description = if (expanded) "Collapse" else "Expand", active = expanded, onClick = it) },
    )
    val row = modifier
        .fillMaxWidth()
        .then(
            if (onToggle == null) Modifier else Modifier
                .clickable(interaction, null, role = Role.Button, onClickLabel = if (expanded) "Collapse" else "Expand", onClick = onToggle)
                .semantics { stateDescription = if (expanded) "Expanded" else "Collapsed" }
                .focusRing(focused, RoundedCornerShape(PebbleRadius)),
        )
        .padding(Space.Medium)
        .defaultMinSize(minHeight = 52.dp)
    val cluster: @Composable (Modifier) -> Unit = { m -> ButtonCluster(buttons, m) { i, down -> if (onToggle != null && i == buttons.lastIndex) onChevron(down) } }
    Layout(
        content = {
            Row(verticalAlignment = Alignment.CenterVertically) { title(Modifier.weight(1f)) }
            if (buttons.isNotEmpty()) cluster(Modifier)
        },
        modifier = row,
    ) { parts, con ->
        val w = con.maxWidth
        val gap = Space.Compact.roundToPx()
        val side = parts.getOrNull(1)?.maxIntrinsicWidth(Constraints.Infinity) ?: 0
        // Beside each other while the title keeps its words; otherwise the buttons take a line of their own.
        val need = minOf(parts[0].maxIntrinsicWidth(Constraints.Infinity) + 2, w * 3 / 5)
        // A cluster keeps spare room for presses and can lend a little of it.
        val beside = parts.size < 2 || need + gap + side * 9 / 10 <= w
        val loose = con.copy(minWidth = 0, minHeight = 0)
        val buttonsAt = parts.getOrNull(1)?.measure(if (beside) loose.copy(maxWidth = (w - gap - need).coerceAtLeast(0)) else loose)
        val words = parts[0].measure(loose.copy(maxWidth = if (beside && buttonsAt != null) w - gap - buttonsAt.width else w))
        val h = maxOf(con.minHeight, if (beside) maxOf(words.height, buttonsAt?.height ?: 0) else words.height + gap + buttonsAt!!.height)
        layout(w, h) {
            words.placeRelative(0, if (beside) (h - words.height) / 2 else 0)
            buttonsAt?.placeRelative(w - buttonsAt.width, if (beside) (h - buttonsAt.height) / 2 else h - buttonsAt.height)
        }
    }
}

@Composable
fun LevelBarBackend(fraction: Float, modifier: Modifier, limit: Float?, live: Boolean, height: Dp, fill: Pair<Color, Color>, track: Color, label: String) {
    val at by animateFloatAsState(fraction.coerceIn(0f, 1f), motion(Feel.BROAD), label = "level")
    val stop by animateFloatAsState(limit ?: 1f, motion(Feel.FADE), label = "levelLimit")
    val flow = if (live && !LocalReduceMotion.current && LocalPowerTier.current == PowerTier.LIQUID) {
        rememberInfiniteTransition(label = "fizz").animateFloat(0f, 1f, infiniteRepeatable(tween(Timing.SHIMMER, easing = LinearEasing)), label = "fizzAt")
    } else null
    val clip = remember { androidx.compose.ui.graphics.Path() }
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    Box(
        modifier.fillMaxWidth().height(height).semantics { contentDescription = label; progressBarRangeInfo = ProgressBarRangeInfo(fraction.coerceIn(0f, 1f), 0f..1f) }
            .graphicsLayer { if (rtl) scaleX = -1f }
            .drawBehind {
                val r = CornerRadius(size.height / 2)
                val (done, left, past) = levelBarParts(size.width, size.height, at, if (limit == null) null else stop, 5.dp.toPx())
                fun part(p: BarPart?, brush: Brush) { if (p != null) drawRoundRect(brush, Offset(p.start, 0f), Size(p.width, size.height), r) }
                part(left, SolidColor(track))
                part(past, SolidColor(track.copy(alpha = track.alpha * 0.45f)))
                if (done == null) return@drawBehind
                part(done, Brush.horizontalGradient(listOf(fill.first, fill.second), 0f, done.width))
                val h = size.height
                clip.rewind(); clip.addRoundRect(androidx.compose.ui.geometry.RoundRect(0f, 0f, done.width, h, r))
                clipPath(clip) {
                    // A bright skin along the top, as on anything wet.
                    drawRoundRect(Color.White.copy(alpha = 0.28f), Offset(h * 0.35f, h * 0.14f), Size((done.width - h * 0.7f).coerceAtLeast(0f), h * 0.20f), CornerRadius(h))
                    if (live) {
                        // It fizzes while it fills: bubbles run to the end, and the end glows.
                        val t = flow?.value ?: 0.35f
                        drawRect(Brush.horizontalGradient(listOf(Color.Transparent, Art.PebbleGlow.copy(alpha = 0.75f)), done.width - h * 4f, done.width))
                        for (i in 0 until 14) {
                            val f = (t * (1 + i % 2) + i * 0.381f) % 1f
                            val y = h * (0.5f + 0.30f * kotlin.math.sin(i * 2.4f + f * 9f))
                            drawCircle(Color.White.copy(alpha = 0.75f * minOf(1f, f * 5f, (1f - f) * 6f)), h * (0.06f + 0.035f * (i % 4)), Offset(done.width * f, y))
                        }
                    }
                }
            },
    )
}

@Composable
fun BigValueBackend(value: Float, onValueChange: (Float) -> Unit, label: String, range: ClosedFloatingPointRange<Float>, steps: Int, modifier: Modifier, valueText: String, accent: Color) {
    Column(modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        CappedType { RollingNumber(valueText, MaterialTheme.typography.displayMedium.copy(fontWeight = FontWeight.Black), accent) }
        Text(label, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(Space.Compact))
        StepSlider(value, onValueChange, label, range, steps, valueText = valueText, accent = accent)
    }
}

@Composable
fun WarmCoolSliderBackend(value: Int, onValueChange: (Int) -> Unit, label: String, modifier: Modifier, most: Int) {
    val words = listOf("Low", "Medium", "High")
    val text = if (value == 0) "Off" else (words.getOrNull(kotlin.math.abs(value) - 1) ?: "${kotlin.math.abs(value)}") + if (value < 0) " cool" else " heat"
    val tint by animateColorAsState(if (value == 0) MaterialTheme.colorScheme.onSurfaceVariant else if (value < 0) Art.Cool else Art.Warm, motion(Feel.FADE), label = "warmCool")
    val surface = MaterialTheme.colorScheme.onSurface
    Column(modifier.fillMaxWidth().clip(RoundedCornerShape(StudioShape.Large)).background(surface.copy(alpha = 0.05f)).padding(Space.Medium)) {
        FlowRow(Modifier.fillMaxWidth().padding(horizontal = Space.Cozy), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            Text(text, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = if (value == 0) tint else readable(tint))
        }
        Spacer(Modifier.height(Space.Snug))
        StepSlider(
            value.toFloat(), { onValueChange(it.roundToInt()) }, label, -most.toFloat()..most.toFloat(), 2 * most - 1, valueText = text, accent = tint, fillFrom = 0f,
            laneBrush = Brush.horizontalGradient(listOf(Art.Cool.copy(alpha = 0.34f), surface.copy(alpha = 0.10f), Art.Warm.copy(alpha = 0.34f))),
        )
    }
}

@Composable
fun GlassSearchPillBackend(query: String, onQueryChange: (String) -> Unit, open: Boolean, onOpenChange: (Boolean) -> Unit, modifier: Modifier, placeholder: String, onSubmit: () -> Unit) {
    val c = MaterialTheme.colorScheme
    val focus = remember { FocusRequester() }
    val manager = LocalFocusManager.current
    val wide = open || query.isNotEmpty()
    BoxWithConstraints(modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        val width by animateDpAsState(if (wide) maxWidth else minOf(168.dp, maxWidth), motion(Feel.STANDARD), label = "searchWidth")
        val glow by animateFloatAsState(if (wide) 1f else 0f, motion(Feel.FADE), label = "searchGlow")
        LaunchedEffect(open) { if (open) runCatching { focus.requestFocus() } else manager.clearFocus() }
        GlassPanel(style = GlassRole.PILL, modifier = Modifier.width(width.coerceIn(Space.None, maxWidth)).heightIn(min = Space.Ledge)
                .border(Space.Hairline + 0.75.dp * glow, Brush.verticalGradient(listOf(c.primary.copy(alpha = 0.30f + 0.40f * glow), c.primary.copy(alpha = 0.05f))), GlassPill), elevation = Space.Small, onClick = if (wide) null else ({ onOpenChange(true) }), contentDescription = if (wide) null else placeholder) {
            Row(Modifier.padding(start = 18.dp, end = if (wide) Space.Snug else 18.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                Icon(painterResource(R.drawable.ic_search), null, Modifier.size(22.dp))
                Spacer(Modifier.width(Space.Medium))
                if (!wide) Text(placeholder, style = MaterialTheme.typography.titleSmall, maxLines = 1)
                else {
                    BasicTextField(
                        query, onQueryChange, Modifier.weight(1f).focusRequester(focus).semantics { contentDescription = placeholder }, singleLine = true,
                        textStyle = MaterialTheme.typography.bodyLarge.copy(color = LocalContentColor.current), cursorBrush = SolidColor(c.primary),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search), keyboardActions = KeyboardActions(onSearch = { onSubmit(); manager.clearFocus() }),
                        decorationBox = { inner -> Box(contentAlignment = Alignment.CenterStart) { if (query.isEmpty()) Text(placeholder, style = MaterialTheme.typography.bodyLarge, color = c.onSurfaceVariant, maxLines = 1); inner() } },
                    )
                    GlassClusterItem(GlassAction(R.drawable.ic_close, "Close search") { onQueryChange(""); onOpenChange(false) })
                }
            }
        }
    }
}

@Composable
fun GlassPullRefreshBackend(refreshing: Boolean, onRefresh: () -> Unit, modifier: Modifier, topInset: Dp, content: @Composable BoxScope.() -> Unit) {
    val state = rememberPullToRefreshState()
    PullToRefreshBox(
        refreshing, onRefresh, modifier, state,
        indicator = {
            val pull = state.distanceFraction
            if (pull > 0.01f || refreshing) GlassPanel(style = GlassRole.PILL, modifier = Modifier.align(Alignment.TopCenter).padding(top = topInset).size(Space.Ledge).graphicsLayer {
                    val over = (state.distanceFraction - 1f).coerceAtLeast(0f)
                    translationY = (state.distanceFraction.coerceIn(0f, 1f) * 88.dp.toPx()) - 72.dp.toPx()
                    alpha = (state.distanceFraction * 2f).coerceIn(0f, 1f)
                    transformOrigin = TransformOrigin(0.5f, 0f)
                    scaleY = 1f + 0.45f * over / (1f + over)
                }, elevation = Space.Small) {
                if (refreshing) LoadingIndicator(Modifier.size(44.dp).semantics { contentDescription = "Refreshing" })
                else LoadingIndicator(progress = { state.distanceFraction.coerceIn(0f, 1f) }, modifier = Modifier.size(44.dp))
            }
        },
        content = content,
    )
}

// Backends: the bodies behind the one-line presets above.

@Composable
fun StepSliderBackend(value: Float, onValueChange: (Float) -> Unit, label: String, range: ClosedFloatingPointRange<Float>, steps: Int, modifier: Modifier, valueText: String, accent: Color, fillFrom: Float?, laneBrush: Brush?) {
    val one = (range.endInclusive - range.start) / (steps + 1)
    fun move(by: Int) = onValueChange(trackValue(trackFraction(value + by * one, range), range, steps))
    Row(modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        ButtonCluster(listOf(ClusterButton(icon = R.drawable.ic_remove, description = "Lower $label", enabled = value > range.start) { move(-1) }))
        GlassSlider(value, onValueChange, label, Modifier.weight(1f).padding(horizontal = Space.Compact), range, steps, valueText = valueText, accent = accent, fillFrom = fillFrom, laneBrush = laneBrush)
        ButtonCluster(listOf(ClusterButton(icon = R.drawable.ic_add, description = "Raise $label", enabled = value < range.endInclusive) { move(1) }))
    }
}

// Backends: the bodies behind the one-line presets above.

@Composable
fun PebbleBackend(title: String, icon: Int, modifier: Modifier, summary: String?, expanded: Boolean, onToggle: (() -> Unit)?, actions: List<ClusterButton>, tone: ShapeTone, shape: androidx.graphics.shapes.RoundedPolygon, content: @Composable () -> Unit) {
    val excite by animateFloatAsState(if (expanded) 1f else 0f, motion(Feel.BROAD), label = "pebbleBadge")
    var header by remember { mutableIntStateOf(0) }
    var chevron by remember { mutableStateOf(false) }
    val density = LocalDensity.current
    val pill = if (header > 0) with(density) { (header / 2f).toDp() } else Space.Gap
    // Rounds off to its own header, so shut it is exactly a pill whatever the type size.
    val corner by animateDpAsState(if (expanded || chevron) PebbleRadius else maxOf(pill, PebbleRadius), if (expanded) motion(Feel.EXPRESSIVE) else motion(Feel.BROAD), label = "pebbleCorner")
    GlassPanel(style = glass(RoundedCornerShape(corner.coerceAtLeast(Space.None)), GlassTone.REGULAR), modifier = modifier.fillMaxWidth(), contentAlignment = Alignment.TopStart) {
        Column {
            PebbleHeader(
                expanded, onToggle, actions, { chevron = it }, Modifier.onSizeChanged { header = it.height },
            ) { m ->
                ShapeBadge(icon, shape = shape, tone = tone, size = 44.dp, excite = excite)
                Spacer(Modifier.width(Space.Medium))
                Column(m) {
                    Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    if (summary != null) Text(summary, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2, overflow = TextOverflow.Ellipsis)
                }
            }
            if (onToggle != null) PebbleBody(expanded, content)
        }
    }
}

@Composable
fun HeroPebbleBackend(title: String, icon: Int, fraction: Float, expanded: Boolean, onToggle: () -> Unit, modifier: Modifier, side: String?, status: String?, limit: Float?, live: Boolean, number: String, art: (@Composable () -> Unit)?) {
    val c = MaterialTheme.colorScheme
    val open by animateFloatAsState(if (expanded) 1f else 0f, motion(Feel.BROAD), label = "heroOpen")
    val shape = RoundedCornerShape(StudioShape.Hero)
    val type = MaterialTheme.typography
    val dark = isDarkSurface()
    CompositionLocalProvider(LocalContentColor provides c.inverseOnSurface, LocalInsideGlass provides false) {
        Column(
            modifier.fillMaxWidth()
                .glassShadow(shape, Color.Black.copy(alpha = if (dark) 0.38f else 0.18f), Space.Medium, Space.Snug)
                .clip(shape)
                .background(c.inverseSurface)
                .drawBehind {
                    // Two pools of the theme's colour, the way a photo would light it.
                    val deep = if (dark) 0.42f else 0.55f
                    drawRect(Brush.radialGradient(listOf(lerp(c.primary, c.inverseSurface, 0.25f).copy(alpha = deep), Color.Transparent), Offset(size.width * 0.08f, 0f), size.width * 0.8f))
                    drawRect(Brush.radialGradient(listOf(lerp(c.tertiary, c.inverseSurface, 0.25f).copy(alpha = deep), Color.Transparent), Offset(size.width, size.height), size.width * 0.75f))
                }
                .then(if (glassOn()) Modifier.liquidRim(shape, 0.5f) else Modifier),
        ) {
            PebbleHeader(expanded, onToggle, emptyList(), {}, Modifier) { m ->
                Spacer(Modifier.width(Space.Cozy))
                Icon(painterResource(icon), null, Modifier.size(26.dp))
                Spacer(Modifier.width(Space.Medium))
                Text(title, m, style = type.headlineSmall, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                if (!expanded) RollingNumber(number, type.titleLarge.copy(fontWeight = FontWeight.Bold), LocalContentColor.current)
            }
            Column(
                Modifier.padding(start = Space.Wide, end = Space.Wide, bottom = Space.Wide).semantics(mergeDescendants = true) {},
                verticalArrangement = Arrangement.spacedBy(Space.Medium),
            ) {
                AnimatedVisibility(expanded, enter = expandVertically(motion(Feel.BROAD), Alignment.Bottom), exit = shrinkVertically(motion(Feel.FADE), Alignment.Bottom)) {
                    Column {
                    art?.invoke()
                    FlowRow(
                        Modifier.fillMaxWidth().padding(top = if (art == null) Space.Deep else Space.Small).graphicsLayer { alpha = open.coerceIn(0f, 1f); val s = 0.7f + 0.3f * open; scaleX = s; scaleY = s; transformOrigin = TransformOrigin(0f, 1f) },
                        horizontalArrangement = Arrangement.SpaceBetween, itemVerticalAlignment = Alignment.Bottom,
                    ) {
                        CappedType { RollingNumber(number, type.displayLarge.copy(fontWeight = FontWeight.ExtraBold), LocalContentColor.current) }
                        Column(horizontalAlignment = Alignment.End) {
                            if (side != null) Text(side, style = type.headlineMedium, fontWeight = FontWeight.Bold)
                            if (status != null) Text(status, style = type.titleSmall)
                        }
                    }
                    }
                }
                LevelBar(fraction, limit = limit, live = live, height = Space.Medium + Space.Small * open.coerceIn(0f, 1.2f), label = title)
            }
        }
    }
}

@Composable
fun GlassFactBackend(text: String, modifier: Modifier, icon: Int?, onClick: (() -> Unit)?) {
    // The glass stays slim; the finger still gets 48dp.
    Box(modifier.then(if (onClick != null) Modifier.defaultMinSize(minHeight = GlassMetrics.Control) else Modifier), contentAlignment = Alignment.Center) {
        GlassPanel(style = GlassRole.PILL, elevation = Space.Snug, onClick = onClick) {
            Row(Modifier.padding(horizontal = Space.Medium, vertical = 7.dp), verticalAlignment = Alignment.CenterVertically) {
                if (icon != null) { Icon(painterResource(icon), null, Modifier.size(Space.Roomy)); Spacer(Modifier.width(Space.Cozy)) }
                Text(text, style = MaterialTheme.typography.labelLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

// Backends: the bodies behind the one-line presets above.

fun clusterWidthsBackend(natural: FloatArray, weight: FloatArray, press: FloatArray, room: Float) : FloatArray {
    val total = natural.sum()
    val w = natural.copyOf()
    val shares = weight.sum()
    when {
        total > room && total > 0f -> {
            // The flexible ones give way first: they can shorten their text, an icon cannot.
            val flexible = natural.indices.filter { weight[it] > 0f }.sumOf { natural[it].toDouble() }.toFloat()
            val over = total - room
            if (flexible > over) for (i in w.indices) { if (weight[i] > 0f) w[i] -= over * natural[i] / flexible }
            else for (i in w.indices) w[i] = natural[i] * room / total
        }
        shares > 0f -> for (i in w.indices) w[i] += (room - total) * weight[i] / shares
    }
    val rest = w.copyOf()
    for (i in 0 until w.size - 1) {
        val give = minOf(rest[i], rest[i + 1]) * PressReserve * (press[i] - press[i + 1])
        w[i] += give
        w[i + 1] -= give
    }
    return w
}

fun levelBarPartsBackend(width: Float, height: Float, fraction: Float, limit: Float?, gap: Float) : List<BarPart?> {
    val f = fraction.coerceIn(0f, 1f)
    // Never shorter than it is tall, or a low level would be a sliver.
    val filled = if (f <= 0f) 0f else (width * f).coerceIn(minOf(height, width), width)
    fun part(a: Float, b: Float) = if (b - a > 1f) BarPart(a, b - a) else null
    val half = gap / 2
    val from = if (filled == 0f) 0f else filled + half
    val stop = limit?.coerceIn(0f, 1f)?.let { width * it }
    val fill = part(0f, if (filled >= width) width else filled - half)
    if (stop == null || stop <= filled || stop >= width) return listOf(fill, part(from, width), null)
    return listOf(fill, part(from, stop - half), part(stop + half, width))
}

// Backends: the bodies behind the one-line presets above.

@Composable
private fun ColumnScope.PebbleBodyBackend(expanded: Boolean, content: @Composable () -> Unit) {
    val calm = LocalReduceMotion.current
    AnimatedVisibility(expanded, enter = expandVertically(motion(Feel.BROAD), Alignment.Top, clip = false), exit = shrinkVertically(motion(Feel.FADE), Alignment.Top, clip = false)) {
        val at = transition.animateFloat(
            { if (calm) androidx.compose.animation.core.snap() else if (targetState == EnterExitState.Visible) tween(Timing.SETTLE, Timing.DELAY_SHORT, LinearEasing) else tween(Timing.COLLAPSE, easing = LinearEasing) },
            label = "pebbleRows",
        ) { if (it == EnterExitState.Visible) 1f else 0f }
        Layout(content, Modifier.fillMaxWidth().padding(start = Space.Roomy, end = Space.Roomy, top = Space.Snug, bottom = 18.dp)) { rows, con ->
            val gap = Space.Medium.roundToPx()
            val placed = rows.map { it.measure(con.copy(minHeight = 0, maxHeight = Constraints.Infinity)) }
            layout(con.maxWidth, placed.sumOf { it.height } + gap * (placed.size - 1).coerceAtLeast(0)) {
                var y = 0
                placed.forEachIndexed { i, p ->
                    p.placeRelativeWithLayer(0, y) {
                        val t = cascadeAt(at.value, i, placed.size)
                        alpha = t
                        translationY = (1f - t) * 18.dp.toPx()
                    }
                    y += p.height + gap
                }
            }
        }
    }
}
