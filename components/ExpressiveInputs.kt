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
import androidx.compose.material3.MaterialShapes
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
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.ui.input.key.*

/** Fields share one shape and colour so a form reads as one thing. */
@Composable
internal fun FieldShell(label: String, focused: Boolean, modifier: Modifier = Modifier, error: String? = null, helper: String? = null, content: @Composable () -> Unit) = FieldShellBackend(label = label, focused = focused, modifier = modifier, error = error, helper = helper, content = content)

/** A labelled field with helper, error and counter in one place. Multi-line when [minLines] > 1. */
@Composable
fun ExpressiveField(value: String, onValueChange: (String) -> Unit, label: String, modifier: Modifier = Modifier, placeholder: String = "", helper: String? = null, error: String? = null, minLines: Int = 1, maxChars: Int? = null, keyboardOptions: KeyboardOptions = KeyboardOptions.Default) = ExpressiveFieldBackend(value = value, onValueChange = onValueChange, label = label, modifier = modifier, placeholder = placeholder, helper = helper, error = error, minLines = minLines, maxChars = maxChars, keyboardOptions = keyboardOptions)

/** Suggestions for [query]: starts-with first, then contains, never the exact text again. Pure, tested. */
fun rankSuggestions(query: String, options: List<String>, limit: Int = 5) : List<String> = rankSuggestionsBackend(query = query, options = options, limit = limit)

/** Free text with suggestions opening under it as part of the same surface. */
@Composable
fun AutocompleteField(value: String, onValueChange: (String) -> Unit, options: List<String>, label: String, modifier: Modifier = Modifier) = AutocompleteFieldBackend(value = value, onValueChange = onValueChange, options = options, label = label, modifier = modifier)

/** Pick several; what is picked shows as removable chips above the choices. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MultiSelectField(options: List<String>, selected: Set<String>, onSelectedChange: (Set<String>) -> Unit, label: String, modifier: Modifier = Modifier) = MultiSelectFieldBackend(options = options, selected = selected, onSelectedChange = onSelectedChange, label = label, modifier = modifier)

/** A spinning column of values with the current one in a lens. */
@Composable
fun WheelPicker(items: List<String>, selected: Int, onSelect: (Int) -> Unit, label: String, modifier: Modifier = Modifier, visible: Int = 5) = WheelPickerBackend(items = items, selected = selected, onSelect = onSelect, label = label, modifier = modifier, visible = visible)

/** Hours and minutes on two wheels. */
@Composable
fun WheelTimePicker(hour: Int, minute: Int, onChange: (Int, Int) -> Unit, modifier: Modifier = Modifier) = WheelTimePickerBackend(hour = hour, minute = minute, onChange = onChange, modifier = modifier)

/** Degrees clockwise from the dial's start (lower left, 270 of travel) for a touch relative to the centre. Pure, tested. */
fun dialFraction(dx: Float, dy: Float) : Float = dialFractionBackend(dx = dx, dy = dy)

/** A round dial for one value (thermostat, gain). Drag anywhere on it. */
@Composable
fun DialKnob(value: Float, onValueChange: (Float) -> Unit, range: ClosedFloatingPointRange<Float>, label: String, modifier: Modifier = Modifier, size: Dp = 200.dp, steps: Int = 0, caption: String? = null, format: (Float) -> String = { it.roundToInt().toString() }) = DialKnobBackend(value = value, onValueChange = onValueChange, range = range, label = label, modifier = modifier, size = size, steps = steps, caption = caption, format = format)

/** Arrow keys, Home and End for anything with a range. */
internal fun Modifier.keyNudge(range: ClosedFloatingPointRange<Float>, steps: Int, get: () -> Float, set: (Float) -> Unit): Modifier =
    onKeyEvent { e ->
        if (e.type != KeyEventType.KeyDown) return@onKeyEvent false
        val n = (range.endInclusive - range.start) / if (steps > 0) steps + 1 else 20
        when (e.key) {
            Key.DirectionUp, Key.DirectionRight -> { set((get() + n).coerceIn(range)); true }
            Key.DirectionDown, Key.DirectionLeft -> { set((get() - n).coerceIn(range)); true }
            Key.MoveHome -> { set(range.start); true }
            Key.MoveEnd -> { set(range.endInclusive); true }
            else -> false
        }
    }

/** Hue 0..360 and saturation 0..1 for a touch on a wheel of [radius]. Pure, tested. */
fun wheelColor(dx: Float, dy: Float, radius: Float) : Pair<Float, Float> = wheelColorBackend(dx = dx, dy = dy, radius = radius)

/** The full colour wheel: angle is hue, distance is saturation. Pair with a slider for brightness. */
@Composable
fun ColorWheel(hue: Float, saturation: Float, onChange: (Float, Float) -> Unit, modifier: Modifier = Modifier, value: Float = 1f, size: Dp = 220.dp) = ColorWheelBackend(hue = hue, saturation = saturation, onChange = onChange, modifier = modifier, value = value, size = size)

/** Drag the thumb across to confirm something that cannot be undone. TalkBack and keyboards get a plain action. */
@Composable
fun SwipeToConfirm(label: String, onConfirm: () -> Unit, modifier: Modifier = Modifier, @DrawableRes icon: Int = R.drawable.ic_arrow_forward, doneLabel: String = "Done") = SwipeToConfirmBackend(label = label, onConfirm = onConfirm, modifier = modifier, icon = icon, doneLabel = doneLabel)

/** A price range you can see: how many things fall in each bar, with the chosen span lit. */
@Composable
fun HistogramRange(counts: List<Int>, selected: ClosedFloatingPointRange<Float>, onSelectedChange: (ClosedFloatingPointRange<Float>) -> Unit, range: ClosedFloatingPointRange<Float>, label: String, modifier: Modifier = Modifier, format: (Float) -> String = { it.roundToInt().toString() }) = HistogramRangeBackend(counts = counts, selected = selected, onSelectedChange = onSelectedChange, range = range, label = label, modifier = modifier, format = format)

/** A two-axis pad (pan and tilt, tone and warmth). Both values run -1..1. */
@Composable
fun XYPad(x: Float, y: Float, onChange: (Float, Float) -> Unit, label: String, modifier: Modifier = Modifier, recentre: Boolean = false) = XYPadBackend(x = x, y = y, onChange = onChange, label = label, modifier = modifier, recentre = recentre)

/** Where files go: says what it takes, and shows what it got. */
@Composable
fun DropZone(title: String, hint: String, onBrowse: () -> Unit, modifier: Modifier = Modifier, files: List<String> = emptyList(), onRemove: (String) -> Unit = {}) = DropZoneBackend(title = title, hint = hint, onBrowse = onBrowse, modifier = modifier, files = files, onRemove = onRemove)

/** The bar that appears when a form has changes, and leaves when it does not. */
@Composable
fun SaveBar(visible: Boolean, onSave: () -> Unit, onDiscard: () -> Unit, modifier: Modifier = Modifier, message: String = "Unsaved changes") = SaveBarBackend(visible = visible, onSave = onSave, onDiscard = onDiscard, modifier = modifier, message = message)

// Backends: the bodies behind the one-line presets above.

@Composable
internal fun FieldShellBackend(label: String, focused: Boolean, modifier: Modifier, error: String?, helper: String?, content: @Composable () -> Unit) {
    val c = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(StudioShape.Field)
    val edge by animateColorAsState(if (error != null) c.error else if (focused) c.primary else Color.Transparent, label = "fieldEdge")
    Column(modifier.fillMaxWidth()) {
        Column(
            Modifier.fillMaxWidth().clip(shape).background(c.surfaceContainerHighest).border(Space.Tiny, edge, shape).padding(horizontal = 18.dp, vertical = Space.Compact),
        ) {
            Text(label, style = MaterialTheme.typography.labelMedium, color = if (error != null) c.error else if (focused) c.primary else c.onSurfaceVariant)
            content()
        }
        val note = error ?: helper
        if (note != null) {
            Text(
                note, Modifier.padding(horizontal = 18.dp, vertical = Space.Cozy).then(if (error != null) Modifier.semantics { liveRegion = LiveRegionMode.Polite } else Modifier),
                style = MaterialTheme.typography.bodySmall, color = if (error != null) c.error else c.onSurfaceVariant,
            )
        }
    }
}

@Composable
fun ExpressiveFieldBackend(value: String, onValueChange: (String) -> Unit, label: String, modifier: Modifier, placeholder: String, helper: String?, error: String?, minLines: Int, maxChars: Int?, keyboardOptions: KeyboardOptions) {
    val c = MaterialTheme.colorScheme
    val interaction = remember { MutableInteractionSource() }
    val focused by interaction.collectIsFocusedAsState()
    val count = maxChars?.let { "${value.length} of $it" }
    val message = error
    FieldShell(label, focused, modifier, message, listOfNotNull(helper, count).joinToString("  ·  ").ifEmpty { null }) {
        BasicTextField(
            value, { onValueChange(if (maxChars != null) it.take(maxChars) else it) },
            Modifier.fillMaxWidth().heightIn(min = 30.dp).semantics { contentDescription = label; if (message != null) error(message) },
            textStyle = MaterialTheme.typography.bodyLarge.copy(color = c.onSurface),
            singleLine = minLines == 1, minLines = minLines,
            interactionSource = interaction, cursorBrush = SolidColor(c.primary), keyboardOptions = keyboardOptions,
            decorationBox = { inner ->
                Box(contentAlignment = Alignment.TopStart) {
                    if (value.isEmpty() && placeholder.isNotEmpty()) Text(placeholder, style = MaterialTheme.typography.bodyLarge, color = c.onSurfaceVariant)
                    inner()
                }
            },
        )
    }
}

@Composable
fun AutocompleteFieldBackend(value: String, onValueChange: (String) -> Unit, options: List<String>, label: String, modifier: Modifier) {
    val c = MaterialTheme.colorScheme
    var open by remember { mutableStateOf(false) }
    val hits = remember(value, options) { rankSuggestions(value, options) }
    Column(modifier) {
        ExpressiveField(value, { open = true; onValueChange(it) }, label)
        AnimatedVisibility(open && hits.isNotEmpty(), enter = expandVertically() + fadeIn(), exit = shrinkVertically() + fadeOut()) {
            Column(Modifier.padding(top = Space.Snug).fillMaxWidth().clip(RoundedCornerShape(StudioShape.Field)).background(c.surfaceContainerHigh)) {
                hits.forEach { hit ->
                    val at = hit.indexOf(value.trim(), ignoreCase = true)
                    val text = buildAnnotatedString {
                        append(hit)
                        if (at >= 0) addStyle(SpanStyle(fontWeight = FontWeight.Bold, color = c.primary), at, at + value.trim().length)
                    }
                    Box(Modifier.fillMaxWidth().heightIn(min = Space.Broad).clickable(role = Role.Button) { open = false; onValueChange(hit) }.padding(horizontal = 18.dp), contentAlignment = Alignment.CenterStart) {
                        Text(text, style = MaterialTheme.typography.bodyLarge)
                    }
                }
            }
        }
    }
}

@Composable
fun MultiSelectFieldBackend(options: List<String>, selected: Set<String>, onSelectedChange: (Set<String>) -> Unit, label: String, modifier: Modifier) {
    val c = MaterialTheme.colorScheme
    var open by remember { mutableStateOf(false) }
    val turn by animateFloatAsState(if (open) 180f else 0f, motion(Feel.STANDARD), label = "multiTurn")
    Column(modifier.fillMaxWidth().clip(RoundedCornerShape(StudioShape.Field)).background(c.surfaceContainerHighest)) {
        Row(
            Modifier.fillMaxWidth().heightIn(min = 60.dp).clickable(role = Role.DropdownList, onClickLabel = if (open) "Close" else "Open") { open = !open }.padding(horizontal = 18.dp, vertical = Space.Small),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text(label, style = MaterialTheme.typography.labelMedium, color = c.onSurfaceVariant)
                Text(if (selected.isEmpty()) "None" else options.filter { it in selected }.joinToString(), style = MaterialTheme.typography.bodyLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            Icon(painterResource(R.drawable.ic_expand_more), null, Modifier.graphicsLayer { rotationZ = turn })
        }
        AnimatedVisibility(open) {
            Column(Modifier.padding(bottom = Space.Small)) {
                options.forEach { o ->
                    val on = o in selected
                    Row(
                        Modifier.fillMaxWidth().heightIn(min = Space.Broad).toggleable(on, role = Role.Checkbox) { onSelectedChange(if (it) selected + o else selected - o) }.padding(horizontal = 18.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        androidx.compose.material3.Checkbox(on, null)
                        Text(o, Modifier.padding(start = Space.Trim), style = MaterialTheme.typography.bodyLarge)
                    }
                }
            }
        }
    }
}

@Composable
fun WheelPickerBackend(items: List<String>, selected: Int, onSelect: (Int) -> Unit, label: String, modifier: Modifier, visible: Int) {
    val c = MaterialTheme.colorScheme
    val row = 44.dp
    val list = rememberLazyListState(selected.coerceIn(0, maxOf(0, items.lastIndex)))
    val scope = rememberCoroutineScope()
    val px = with(LocalDensity.current) { row.toPx() }
    val pick by rememberUpdatedState(onSelect)
    val now by rememberUpdatedState(selected)
    val centre by remember { derivedStateOf { (list.firstVisibleItemIndex + (list.firstVisibleItemScrollOffset / px).roundToInt()).coerceIn(0, maxOf(0, items.lastIndex)) } }
    LaunchedEffect(list) { snapshotFlow { list.isScrollInProgress }.collect { if (!it && centre != now) pick(centre) } }
    LaunchedEffect(selected) { if (!list.isScrollInProgress && centre != selected) list.animateScrollToItem(selected.coerceIn(0, maxOf(0, items.lastIndex))) }
    Box(
        modifier.height(row * visible).semantics(mergeDescendants = true) {
            contentDescription = label
            stateDescription = items.getOrElse(centre) { "" }
            progressBarRangeInfo = ProgressBarRangeInfo(centre.toFloat(), 0f..maxOf(1, items.lastIndex).toFloat(), maxOf(0, items.size - 2))
            setProgress { v -> val i = v.roundToInt().coerceIn(0, items.lastIndex); scope.launch { list.scrollToItem(i) }; pick(i); true }
        },
        contentAlignment = Alignment.Center,
    ) {
        Box(Modifier.fillMaxWidth().height(row).drawBehind { drawLens(0f, 0f, size.width, size.height, c.secondaryContainer) })
        LazyColumn(
            Modifier.fillMaxSize().graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }.drawWithContent {
                drawContent()
                drawRect(Brush.verticalGradient(0f to Color.Transparent, 0.36f to Color.Black, 0.64f to Color.Black, 1f to Color.Transparent), blendMode = BlendMode.DstIn)
            }.clearAndSetSemantics { },
            state = list,
            flingBehavior = androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior(list),
            contentPadding = PaddingValues(vertical = row * ((visible - 1) / 2)),
        ) {
            items(items.size) { i ->
                Box(
                    Modifier.fillMaxWidth().height(row).graphicsLayer {
                        val off = i - (list.firstVisibleItemIndex + list.firstVisibleItemScrollOffset / px)
                        rotationX = (-off * 18f).coerceIn(-60f, 60f)
                        val s = 1f - 0.07f * abs(off).coerceAtMost(3f)
                        scaleX = s; scaleY = s
                    }.clickable(remember { MutableInteractionSource() }, null) { scope.launch { list.animateScrollToItem(i) } },
                    contentAlignment = Alignment.Center,
                ) {
                    Text(items[i], style = MaterialTheme.typography.titleLarge.copy(fontFeatureSettings = "tnum"), color = if (i == centre) c.onSecondaryContainer else c.onSurfaceVariant, maxLines = 1)
                }
            }
        }
    }
}

@Composable
fun WheelTimePickerBackend(hour: Int, minute: Int, onChange: (Int, Int) -> Unit, modifier: Modifier) {
    Row(modifier, horizontalArrangement = Arrangement.spacedBy(Space.Small), verticalAlignment = Alignment.CenterVertically) {
        WheelPicker((0..23).map { "%02d".format(java.util.Locale.ROOT, it) }, hour, { onChange(it, minute) }, "Hour", Modifier.weight(1f))
        Text(":", style = MaterialTheme.typography.headlineMedium)
        WheelPicker((0..59).map { "%02d".format(java.util.Locale.ROOT, it) }, minute, { onChange(hour, it) }, "Minute", Modifier.weight(1f))
    }
}

@Composable
fun DialKnobBackend(value: Float, onValueChange: (Float) -> Unit, range: ClosedFloatingPointRange<Float>, label: String, modifier: Modifier, size: Dp, steps: Int, caption: String?, format: (Float) -> String) {
    val c = MaterialTheme.colorScheme
    val interaction = remember { MutableInteractionSource() }
    val focused by interaction.collectIsFocusedAsState()
    val now by rememberUpdatedState(value)
    val touch = rememberTouch()
    val onChange by rememberUpdatedState(onValueChange)
    val set: (Float) -> Unit = { v -> if (steps > 0 && v != now) touch(Touch.TICK); onChange(v) }
    val f by animateFloatAsState(trackFraction(value, range), motion(Feel.QUICK), label = "dial")
    val knob = rememberMorph(MaterialShapes.Cookie7Sided, MaterialShapes.Cookie7Sided)
    Box(
        modifier.size(size)
            .semantics(mergeDescendants = true) {
                contentDescription = label; stateDescription = format(value)
                progressBarRangeInfo = ProgressBarRangeInfo(value.coerceIn(range), range, steps)
                setProgress { set(trackValue(trackFraction(it, range), range, steps)); true }
            }
            .keyNudge(range, steps, { now }, { set(it) })
            .focusable(true, interaction).focusRing(focused, CircleShape)
            .pointerInput(range, steps) {
                awaitEachGesture {
                    val down = awaitFirstDown()
                    fun at(p: Offset) = set(trackValue(dialFraction(p.x - this.size.width / 2f, p.y - this.size.height / 2f), range, steps))
                    down.consume(); at(down.position)
                    drag(down.id) { it.consume(); at(it.position) }
                }
            }
            .drawBehind {
                val w = 18.dp.toPx()
                val box = Size(this.size.width - w, this.size.height - w)
                val tl = Offset(w / 2, w / 2)
                drawArc(c.surfaceContainerHighest, 135f, 270f, false, tl, box, style = Stroke(w, cap = StrokeCap.Round))
                // The arc warms along its length, and small ticks light up as it passes them.
                val hot = Brush.sweepGradient(0f to lerp(c.tertiary, c.primary, 0.62f), 0.12f to c.primary, 0.25f to c.tertiary, 0.375f to c.tertiary, 1f to lerp(c.tertiary, c.primary, 0.62f))
                if (f > 0f) drawArc(hot, 135f, 270f * f.coerceIn(0f, 1f), false, tl, box, style = Stroke(w, cap = StrokeCap.Round))
                for (k in 0..18) { val g = Math.toRadians(135.0 + 15.0 * k); val on = k / 18f <= f + 0.001f; val at = box.width / 2 - 22.dp.toPx(); drawCircle(if (on) c.primary else c.outlineVariant, (if (on) 2.6f else 1.8f).dp.toPx(), center + Offset((cos(g) * at).toFloat(), (sin(g) * at).toFloat())) }
                val a = Math.toRadians(135.0 + 270.0 * f)
                val r = box.width / 2
                val p = center + Offset((cos(a) * r).toFloat(), (sin(a) * r).toFloat())
                drawCircle(Color.Black.copy(alpha = 0.18f), 18.dp.toPx(), p + Offset(0f, Space.Tiny.toPx()))
                val d = 36.dp.toPx()
                translate(p.x - d / 2, p.y - d / 2) { drawOutline(MorphShape(knob, 0f, 540f * f).createOutline(Size(d, d), layoutDirection, this), Color.White) }
                drawCircle(c.primary, Space.Cozy.toPx(), p)
            },
        contentAlignment = Alignment.Center,
    ) {
        Column(Modifier.clearAndSetSemantics { }, horizontalAlignment = Alignment.CenterHorizontally) {
            Text(format(value), style = MaterialTheme.typography.displayMedium, maxLines = 1)
            if (caption != null) Text(caption, style = MaterialTheme.typography.labelLarge, color = c.onSurfaceVariant)
        }
    }
}

@Composable
fun ColorWheelBackend(hue: Float, saturation: Float, onChange: (Float, Float) -> Unit, modifier: Modifier, value: Float, size: Dp) {
    val set by rememberUpdatedState(onChange)
    Canvas(
        modifier.size(size).semantics {
            contentDescription = "Colour wheel"
            stateDescription = "Hue ${hue.roundToInt()}, saturation ${(saturation * 100).roundToInt()}%"
            progressBarRangeInfo = ProgressBarRangeInfo(hue, 0f..360f)
            setProgress { set(it.coerceIn(0f, 360f), saturation); true }
        }.keyNudge(0f..360f, 0, { hue }, { set(it, saturation) }).focusable()
            .pointerInput(Unit) {
                awaitEachGesture {
                    val r = this.size.width / 2f
                    val down = awaitFirstDown()
                    fun at(p: Offset) { val (h, s) = wheelColor(p.x - r, p.y - r, r); set(h, s) }
                    down.consume(); at(down.position)
                    drag(down.id) { it.consume(); at(it.position) }
                }
            },
    ) {
        val r = this.size.minDimension / 2
        drawCircle(Brush.sweepGradient((0..12).map { Color.hsv(it * 30f % 360f, 1f, value) }), r)
        drawCircle(Brush.radialGradient(listOf(Color.hsv(0f, 0f, value), Color.hsv(0f, 0f, value).copy(alpha = 0f)), radius = r), r)
        val a = Math.toRadians(hue.toDouble())
        val p = center + Offset((cos(a) * r * saturation).toFloat(), (sin(a) * r * saturation).toFloat())
        drawCircle(Color.Black.copy(alpha = 0.25f), Space.Roomy.toPx(), p)
        drawCircle(Color.White, Space.Trim.toPx(), p)
        drawCircle(Color.hsv(hue.coerceIn(0f, 360f), saturation, value), Space.Compact.toPx(), p)
    }
}

@Composable
fun HistogramRangeBackend(counts: List<Int>, selected: ClosedFloatingPointRange<Float>, onSelectedChange: (ClosedFloatingPointRange<Float>) -> Unit, range: ClosedFloatingPointRange<Float>, label: String, modifier: Modifier, format: (Float) -> String) {
    val c = MaterialTheme.colorScheme
    Column(modifier.fillMaxWidth()) {
        SpreadRow {
            Text(label, style = MaterialTheme.typography.titleSmall)
            Text("${format(selected.start)} to ${format(selected.endInclusive)}", style = MaterialTheme.typography.labelLarge, color = c.primary)
        }
        val lit = counts.indices.map { i -> animateFloatAsState(if (range.start + (i + 0.5f) / counts.size * (range.endInclusive - range.start) in selected) 1f else 0f, motion(Feel.STANDARD), label = "histogramBar") }
        Canvas(Modifier.padding(top = Space.Medium, start = Space.Small, end = Space.Small).fillMaxWidth().height(88.dp)) {
            val top = (counts.maxOrNull() ?: 0).coerceAtLeast(1)
            val gap = Space.Snug.toPx()
            val w = size.width / counts.size.coerceAtLeast(1)
            // The slider below runs right to left when the page does; so must the bars.
            scale(if (layoutDirection == LayoutDirection.Rtl) -1f else 1f, 1f) { counts.forEachIndexed { i, n ->
                val h = size.height * n / top
                val on = lit[i].value
                val r = CornerRadius((w - gap) / 2)
                val bar = Path().apply { addRoundRect(RoundRect(Rect(i * w + gap / 2, size.height - h, (i + 1) * w - gap / 2, size.height), topLeft = r, topRight = r, bottomLeft = CornerRadius(5.dp.toPx()), bottomRight = CornerRadius(5.dp.toPx()))) }
                drawPath(bar, c.surfaceContainerHighest)
                // Colour rises through the bar as the span reaches it; the height never lies.
                clipPath(bar) { drawRect(Brush.verticalGradient(listOf(lerp(c.primary, c.tertiary, 0.55f), c.primary), 0f, size.height), Offset(i * w, size.height - h * on), Size(w, h * on)) }
            } }
        }
        val knob = rememberMorph(MaterialShapes.Cookie7Sided, MaterialShapes.Cookie7Sided)
        @Composable fun handle(v: Float) = Box(Modifier.size(34.dp).drawBehind {
            drawOutline(MorphShape(knob, 0f, 400f * trackFraction(v, range)).createOutline(size, layoutDirection, this), c.primary)
            drawCircle(c.onPrimary, 5.dp.toPx())
        })
        val state = remember(range) { androidx.compose.material3.RangeSliderState(selected.start, selected.endInclusive, 0, range) }
        state.startValue = selected.start; state.endValue = selected.endInclusive
        val touch = rememberTouch()
        androidx.compose.material3.RangeSlider(
            state, { r -> if (r != selected) touch(Touch.TICK); onSelectedChange(r) }, Modifier.semantics { contentDescription = label },
            startThumb = { handle(it.startValue) }, endThumb = { handle(it.endValue) },
        )
    }
}

@Composable
fun XYPadBackend(x: Float, y: Float, onChange: (Float, Float) -> Unit, label: String, modifier: Modifier, recentre: Boolean) {
    val c = MaterialTheme.colorScheme
    val touch = rememberTouch()
    val onMove by rememberUpdatedState(onChange)
    val set: (Float, Float) -> Unit = { nx, ny -> if (nx != x || ny != y) touch(Touch.TICK); onMove(nx, ny) }
    val px by animateFloatAsState(x.coerceIn(-1f, 1f), motion(Feel.QUICK), label = "padX")
    val py by animateFloatAsState(y.coerceIn(-1f, 1f), motion(Feel.QUICK), label = "padY")
    Canvas(
        modifier.fillMaxWidth().aspectRatio(1.6f).clip(RoundedCornerShape(StudioShape.Huge)).background(c.surfaceContainerHigh)
            .semantics {
                contentDescription = label
                stateDescription = "${(x * 100).roundToInt()} across, ${(y * 100).roundToInt()} up"
                customActions = listOf(
                    CustomAccessibilityAction("Right") { set((x + 0.1f).coerceAtMost(1f), y); true },
                    CustomAccessibilityAction("Left") { set((x - 0.1f).coerceAtLeast(-1f), y); true },
                    CustomAccessibilityAction("Up") { set(x, (y + 0.1f).coerceAtMost(1f)); true },
                    CustomAccessibilityAction("Down") { set(x, (y - 0.1f).coerceAtLeast(-1f)); true },
                    CustomAccessibilityAction("Centre") { set(0f, 0f); true },
                )
            }
            .pointerInput(recentre) {
                awaitEachGesture {
                    val down = awaitFirstDown()
                    fun at(p: Offset) = set((p.x / size.width * 2 - 1).coerceIn(-1f, 1f), (1 - p.y / size.height * 2).coerceIn(-1f, 1f))
                    down.consume(); at(down.position)
                    drag(down.id) { it.consume(); at(it.position) }
                    if (recentre) set(0f, 0f)
                }
            },
    ) {
        val r = Space.Loose.toPx()
        val p = Offset(r + (size.width - 2 * r) * (px + 1) / 2, r + (size.height - 2 * r) * (1 - py) / 2)
        val step = 22.dp.toPx()
        var gx = size.width / 2 % step
        while (gx < size.width) {
            var gy = size.height / 2 % step
            while (gy < size.height) {
                // The puck has weight: dots near it are pushed aside, grow and take its colour.
                val away = Offset(gx, gy) - p; val far = away.getDistance().coerceAtLeast(1f)
                val near = (1f - far / 96.dp.toPx()).coerceIn(0f, 1f)
                drawCircle(lerp(c.outline.copy(alpha = 0.55f), lerp(c.primary, c.tertiary, gx / size.width), near), (1.6f + 4.2f * near).dp.toPx(), Offset(gx, gy) + away / far * (near * 13.dp.toPx())); gy += step
            }
            gx += step
        }
        drawLine(c.primary.copy(alpha = 0.35f), Offset(p.x, 0f), Offset(p.x, size.height), 1.5.dp.toPx())
        drawLine(c.primary.copy(alpha = 0.35f), Offset(0f, p.y), Offset(size.width, p.y), 1.5.dp.toPx())
        drawCircle(Color.Black.copy(alpha = 0.16f), r, p + Offset(0f, 3.dp.toPx()))
        drawLens(p.x - r, p.y - r, 2 * r, 2 * r, c.primary)
    }
}

@Composable
fun DropZoneBackend(title: String, hint: String, onBrowse: () -> Unit, modifier: Modifier, files: List<String>, onRemove: (String) -> Unit) {
    val c = MaterialTheme.colorScheme
    Column(
        modifier.fillMaxWidth().clip(RoundedCornerShape(StudioShape.Huge)).background(c.surfaceContainerLow).drawBehind {
            drawRoundRect(c.outline, cornerRadius = CornerRadius(Space.Airy.toPx()), style = Stroke(Space.Tiny.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(Space.Small.toPx(), Space.Small.toPx()))))
        }.padding(Space.Wide),
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(Space.Small),
    ) {
        ShapeBadge(R.drawable.ic_upload, size = 60.dp)
        Text(title, style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center)
        Text(hint, style = MaterialTheme.typography.bodyMedium, color = c.onSurfaceVariant, textAlign = TextAlign.Center)
        androidx.compose.material3.FilledTonalButton(onBrowse) { Text("Choose files") }
        files.forEach { f ->
            Row(Modifier.fillMaxWidth().clip(GlassPill).background(c.surfaceContainerHighest).padding(start = Space.Roomy), verticalAlignment = Alignment.CenterVertically) {
                Icon(painterResource(R.drawable.ic_description), null, Modifier.size(Space.Wide), tint = c.primary)
                Text(f, Modifier.weight(1f).padding(horizontal = Space.Medium), maxLines = 1, overflow = TextOverflow.MiddleEllipsis, style = MaterialTheme.typography.bodyLarge)
                androidx.compose.material3.IconButton({ onRemove(f) }) { Icon(painterResource(R.drawable.ic_close), "Remove $f") }
            }
        }
    }
}

@Composable
fun SaveBarBackend(visible: Boolean, onSave: () -> Unit, onDiscard: () -> Unit, modifier: Modifier, message: String) {
    AnimatedVisibility(visible, modifier, enter = slideInVertically(motion(Feel.STANDARD)) { it } + fadeIn(), exit = slideOutVertically { it } + fadeOut()) {
        val large = isLargeType()
        GlassPanel(style = glass(if (large) RoundedCornerShape(StudioShape.Showcase) else GlassPill, GlassTone.THICK), modifier = Modifier.fillMaxWidth()) {
            if (large) Column(Modifier.padding(Space.Trim), verticalArrangement = Arrangement.spacedBy(Space.Small)) {
                Text(message, Modifier.padding(horizontal = Space.Small), style = MaterialTheme.typography.titleSmall)
                GlassButton("Save", onSave, Modifier.fillMaxWidth(), tone = GlassTone.PROMINENT)
                GlassButton("Discard", onDiscard, Modifier.fillMaxWidth())
            } else Row(Modifier.padding(start = Space.Wide, end = Space.Small, top = Space.Small, bottom = Space.Small), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Space.Small)) {
                Text(message, Modifier.weight(1f), style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                GlassButton("Discard", onDiscard)
                GlassButton("Save", onSave, tone = GlassTone.PROMINENT)
            }
        }
    }
}

// Backends: the bodies behind the one-line presets above.

@Composable
fun SwipeToConfirmBackend(label: String, onConfirm: () -> Unit, modifier: Modifier, icon: Int, doneLabel: String) {
    val c = MaterialTheme.colorScheme
    val x = rememberDragSpring(0f)
    var done by remember { mutableStateOf(false) }
    val spring = motion<Float>(Feel.EXPRESSIVE)
    val fire by rememberUpdatedState(onConfirm)
    val touch = rememberTouch()
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val burst = remember { BurstState() }
    LaunchedEffect(done) { if (done) burst.fire() }
    val calm = LocalReduceMotion.current
    val beckon = if (calm) null else rememberInfiniteTransition(label = "beckon").animateFloat(0f, 1f, infiniteRepeatable(tween(Timing.LIFT, easing = LinearEasing)), label = "beckonAt")
    val pop by animateFloatAsState(if (done) 1f else 0f, motion(Feel.EXPRESSIVE), label = "swipeDone")
    val wheel = rememberMorph(MaterialShapes.Cookie7Sided, MaterialShapes.SoftBurst)
    Box(
        modifier.fillMaxWidth().height(68.dp)
            .semantics(mergeDescendants = true) { contentDescription = if (done) doneLabel else label; role = Role.Button; onClick(label) { if (!done) { done = true; fire() }; true } },
    ) {
    BoxWithConstraints(Modifier.matchParentSize().clip(GlassPill).background(c.primaryContainer), contentAlignment = Alignment.CenterStart) {
        val travel = (constraints.maxWidth - with(LocalDensity.current) { 68.dp.toPx() }).coerceAtLeast(1f)
        val at = if (done) travel else x.value
        val grab = with(LocalDensity.current) { 84.dp.toPx() }
        var held by remember { mutableStateOf(false) }
        // The whole still track feels the drag (a moving thumb would eat its own
        // steps), but only a drag that begins on the thumb counts.
        Box(
            Modifier.matchParentSize().draggable(
                rememberDraggableState { d -> if (held) x.dragBy(if (rtl) -d else d, 0f, travel) },
                Orientation.Horizontal, enabled = !done,
                onDragStarted = { p -> held = (if (rtl) constraints.maxWidth - p.x else p.x) <= x.value + grab },
                onDragStopped = { if (held && x.value > travel * 0.82f) { done = true; touch(Touch.CONFIRM); fire() } else { touch(Touch.REJECT); x.settle(0f, spring) }; held = false },
            ),
        )
        Box(Modifier.fillMaxHeight().width(with(LocalDensity.current) { (at + 68.dp.toPx()).toDp() }).background(Brush.horizontalGradient(listOf(lerp(c.primary, c.primaryContainer, 0.35f), c.primary)), GlassPill))
        // Arrows run ahead of the thumb to show the way, and thin out as it nears the end.
        if (!done) Canvas(Modifier.matchParentSize()) {
            scale(if (layoutDirection == LayoutDirection.Rtl) -1f else 1f, 1f) {
                val left = 1f - at / travel
                repeat(3) { k ->
                    val x = size.width - 58.dp.toPx() + k * 13.dp.toPx(); val a = 5.dp.toPx()
                    val lit = beckon?.let { 1f - abs(it.value * 1.6f - 0.3f - k * 0.25f).coerceIn(0f, 1f) } ?: 0.5f
                    drawPath(Path().apply { moveTo(x, center.y - a); lineTo(x + a, center.y); lineTo(x, center.y + a) }, c.onPrimaryContainer, alpha = (0.18f + 0.62f * lit) * left, style = Stroke(2.6.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
                }
            }
        }
        CappedType(1.4f) { Text(
            if (done) doneLabel else label, Modifier.fillMaxWidth().padding(start = 72.dp, end = if (done) 72.dp else 62.dp)
                // The words step aside as the thumb reaches them.
                .graphicsLayer { alpha = if (done) 1f else (1f - x.value / travel * 3f).coerceIn(0f, 1f) }.clearAndSetSemantics { },
            color = if (at > travel / 2) c.onPrimary else c.onPrimaryContainer, textAlign = TextAlign.Center, style = MaterialTheme.typography.titleMedium, maxLines = 2, overflow = TextOverflow.Ellipsis,
        ) }
        Box(
            Modifier.offset { IntOffset(at.roundToInt(), 0) }.padding(Space.Cozy).size(Space.Ledge)
                
                // It rolls as it is dragged, and bursts open on arrival.
                .drawBehind { drawOutline(MorphShape(wheel, pop.coerceIn(0f, 1f), at / (size.width / 2f) * 57.3f).createOutline(size, layoutDirection, this), c.surfaceContainerLowest) },
            contentAlignment = Alignment.Center,
        ) { Icon(painterResource(if (done) R.drawable.ic_check else icon), null, tint = c.primary) }
    }
    ShapeBurst(burst, Modifier.matchParentSize(), reach = 170.dp)
    }
}

// Backends: the bodies behind the one-line presets above.

fun rankSuggestionsBackend(query: String, options: List<String>, limit: Int) : List<String> {
    val q = query.trim()
    if (q.isEmpty()) return emptyList()
    val hits = options.filter { it.contains(q, ignoreCase = true) && !it.equals(q, ignoreCase = true) }
    val (starts, rest) = hits.partition { it.startsWith(q, ignoreCase = true) }
    return (starts + rest).take(limit)
}

fun dialFractionBackend(dx: Float, dy: Float) : Float {
    val deg = Math.toDegrees(atan2(dy.toDouble(), dx.toDouble())).toFloat()
    val fromStart = ((deg - 135f) % 360f + 360f) % 360f
    // The dead zone at the foot belongs to whichever end is nearer.
    return if (fromStart > 270f) (if (fromStart < 315f) 1f else 0f) else fromStart / 270f
}

fun wheelColorBackend(dx: Float, dy: Float, radius: Float) : Pair<Float, Float> {
    val hue = ((Math.toDegrees(atan2(dy.toDouble(), dx.toDouble())) + 360) % 360).toFloat()
    return hue to if (radius <= 0f) 0f else (hypot(dx, dy) / radius).coerceIn(0f, 1f)
}
