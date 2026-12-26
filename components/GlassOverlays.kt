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
import androidx.compose.material3.MaterialShapes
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

// ---- Menu ------------------------------------------------------------------------

/** One row of a [GlassMenu]. [checked] non-null makes it a toggle; [dividerAfter] ends a group. */
data class GlassMenuItem(
    val label: String,
    @DrawableRes val icon: Int? = null,
    val shortcut: String? = null,
    val destructive: Boolean = false,
    val checked: Boolean? = null,
    val enabled: Boolean = true,
    val dividerAfter: Boolean = false,
    val onClick: () -> Unit,
)

/**
 * Where a menu of [menu] size goes for an [anchor] in a [window]: under the
 * anchor if it fits, else above, always inside [margin]. Pure, tested.
 */
fun menuPosition(anchor: IntRect, menu: IntSize, window: IntSize, margin: Int, rtl: Boolean = false) : IntOffset = menuPositionBackend(anchor = anchor, menu = menu, window = window, margin = margin, rtl = rtl)

/** Wraps an anchor and grows [popup] out of it as glass in the app's own window. */
@Composable
private fun GlassAnchored(expanded: Boolean, onDismiss: () -> Unit, modifier: Modifier, paneName: String, popup: @Composable () -> Unit, anchor: @Composable () -> Unit) = GlassAnchoredBackend(expanded = expanded, onDismiss = onDismiss, modifier = modifier, paneName = paneName, popup = popup, anchor = anchor)

/** A menu that pours out of whatever opened it. */
@Composable
fun GlassMenu(expanded: Boolean, onDismiss: () -> Unit, items: List<GlassMenuItem>, modifier: Modifier = Modifier, title: String? = null, anchor: @Composable () -> Unit) = GlassMenuBackend(expanded, onDismiss, items, modifier, title, anchor)

@Composable
private fun GlassMenuBackend(expanded: Boolean, onDismiss: () -> Unit, items: List<GlassMenuItem>, modifier: Modifier, title: String?, anchor: @Composable () -> Unit) = GlassAnchored(expanded, onDismiss, modifier, title ?: "Menu", popup = {
    val c = MaterialTheme.colorScheme
    GlassPanel(style = GlassRole.POPOVER, modifier = Modifier.width(IntrinsicSize.Max).widthIn(min = 200.dp, max = 320.dp), elevation = Space.Roomy) {
        Column(Modifier.verticalScroll(rememberScrollState()).padding(Space.Small)) {
            if (title != null) {
                Text(title, Modifier.padding(horizontal = Space.Trim, vertical = Space.Small), style = MaterialTheme.typography.labelMedium, color = c.onSurfaceVariant)
            }
            items.forEach { item ->
                val interaction = remember(item.label) { MutableInteractionSource() }
                val pressed by interaction.collectIsPressedAsState()
                val hovered by interaction.collectIsHoveredAsState()
                val focused by interaction.collectIsFocusedAsState()
                val ink = (if (item.destructive) c.error else c.onSurface).copy(alpha = if (item.enabled) 1f else 0.38f)
                val wash by animateFloatAsState(if (pressed) 0.14f else if (hovered) 0.08f else 0f, label = "menuWash")
                Row(
                    Modifier
                        .fillMaxWidth()
                        .heightIn(min = Space.Broad)
                        .clip(RoundedCornerShape(StudioShape.Large))
                        .background(ink.copy(alpha = wash))
                        .clickable(interaction, null, item.enabled, role = if (item.checked != null) Role.Checkbox else Role.Button) {
                            onDismiss(); item.onClick()
                        }
                        .then(if (item.checked != null) Modifier.semantics { stateDescription = if (item.checked) "On" else "Off" } else Modifier)
                        .focusRing(focused, RoundedCornerShape(StudioShape.Large))
                        .padding(horizontal = Space.Trim, vertical = Space.Compact),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (item.icon != null) {
                        // The badge bursts under the finger.
                        val stir by animateFloatAsState(if (pressed) 1f else 0f, motion(Feel.EXPRESSIVE), label = "menuStir")
                        ShapeBadge(item.icon, Modifier.graphicsLayer { alpha = if (item.enabled) 1f else 0.38f }, tone = if (item.destructive) ShapeTone.ERROR else ShapeTone.PRIMARY, size = 36.dp, excite = stir)
                        Spacer(Modifier.width(Space.Medium))
                    }
                    Text(item.label, Modifier.weight(1f), color = ink, style = MaterialTheme.typography.bodyLarge)
                    if (item.shortcut != null) {
                        Text(item.shortcut, Modifier.padding(start = Space.Roomy), color = c.onSurfaceVariant, style = MaterialTheme.typography.labelMedium)
                    }
                    if (item.checked == true) Icon(painterResource(R.drawable.ic_check), null, Modifier.padding(start = Space.Medium).size(Space.Wide), tint = c.primary)
                }
                if (item.dividerAfter) GlassDivider(Modifier.padding(horizontal = Space.Trim, vertical = Space.Snug).fillMaxWidth().height(Space.Hairline))
            }
        }
    }
}, anchor = anchor)

/** Any content in a glass bubble grown from its anchor. */
@Composable
fun GlassPopover(expanded: Boolean, onDismiss: () -> Unit, title: String, modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit, anchor: @Composable () -> Unit) = GlassPopoverBackend(expanded, onDismiss, title, modifier, content, anchor)

@Composable
private fun GlassPopoverBackend(expanded: Boolean, onDismiss: () -> Unit, title: String, modifier: Modifier, content: @Composable ColumnScope.() -> Unit, anchor: @Composable () -> Unit) = GlassAnchored(expanded, onDismiss, modifier, title, popup = {
    GlassPanel(style = GlassRole.PANEL_THICK, modifier = Modifier.widthIn(max = 340.dp), elevation = Space.Roomy) {
        Column(Modifier.padding(Space.Wide), verticalArrangement = Arrangement.spacedBy(Space.Compact)) {
            Text(title, Modifier.semantics { heading() }, style = MaterialTheme.typography.titleMedium)
            content()
        }
    }
}, anchor = anchor)

// ---- Sheets ----------------------------------------------------------------------

/** The heights a sheet rests at, as shares of the window. */
enum class SheetDetent(val fraction: Float) { PEEK(0.32f), HALF(0.55f), FULL(0.92f) }

/**
 * Where a released sheet goes: a flick picks the next stop its way, otherwise
 * the nearest; null means closed. [height] and [velocity] (up is positive) are
 * in window shares. Pure, tested.
 */
fun settleDetent(height: Float, velocity: Float, detents: List<SheetDetent>) : SheetDetent? = settleDetentBackend(height = height, velocity = velocity, detents = detents)

/**
 * A sheet of glass that rests at [detents]. It floats off the edges when low
 * and docks to them as it fills the window.
 */
@Composable
fun GlassSheet(visible: Boolean, onDismiss: () -> Unit, title: String, detents: List<SheetDetent> = listOf(SheetDetent.HALF, SheetDetent.FULL), actions: (@Composable RowScope.() -> Unit)? = null, content: @Composable ColumnScope.() -> Unit) = GlassSheetBackend(visible = visible, onDismiss = onDismiss, title = title, detents = detents, actions = actions, content = content)

/** A short list of choices rising from the bottom, with Cancel as its own drop. */
@Composable
fun GlassActionSheet(visible: Boolean, onDismiss: () -> Unit, title: String, items: List<GlassMenuItem>, message: String? = null) = GlassActionSheetBackend(visible = visible, onDismiss = onDismiss, title = title, items = items, message = message)

/** A decision. Two buttons sit side by side while they fit; the safe one is always first. */
@Composable
fun GlassAlert(visible: Boolean, onDismiss: () -> Unit, title: String, message: String, confirmLabel: String, onConfirm: () -> Unit, dismissLabel: String = "Cancel", destructive: Boolean = false, @DrawableRes icon: Int? = null,) = GlassAlertBackend(visible = visible, onDismiss = onDismiss, title = title, message = message, confirmLabel = confirmLabel, onConfirm = onConfirm, dismissLabel = dismissLabel, destructive = destructive, icon = icon)

// ---- Transient --------------------------------------------------------------------

/** A notification dropping from the top. Swipe it up to dismiss; it leaves by itself after [linger] ms. */
@Composable
fun GlassBanner(visible: Boolean, onDismiss: () -> Unit, title: String, text: String, @DrawableRes icon: Int = R.drawable.ic_notifications, actionLabel: String? = null, onAction: () -> Unit = {}, linger: Long = 6000,) = GlassBannerBackend(visible = visible, onDismiss = onDismiss, title = title, text = text, icon = icon, actionLabel = actionLabel, onAction = onAction, linger = linger)

/** "Deleted. Undo": a pill at the bottom with a draining ring, so the time left is visible. */
@Composable
fun GlassUndoBar(visible: Boolean, message: String, onUndo: () -> Unit, onTimeout: () -> Unit, modifier: Modifier = Modifier, bottomInset: Dp = 96.dp, millis: Int = 5000) = GlassUndoBarBackend(visible = visible, message = message, onUndo = onUndo, onTimeout = onTimeout, modifier = modifier, bottomInset = bottomInset, millis = millis)

/**
 * A live activity: a pill that says what is going on and opens into the whole
 * story in one piece of glass.
 */
@Composable
fun GlassLiveActivity(@DrawableRes icon: Int, title: String, status: String, expanded: Boolean, onExpandedChange: (Boolean) -> Unit, modifier: Modifier = Modifier, progress: Float? = null, details: @Composable ColumnScope.() -> Unit,) = GlassLiveActivityBackend(icon = icon, title = title, status = status, expanded = expanded, onExpandedChange = onExpandedChange, modifier = modifier, progress = progress, details = details)

/** One stop of a [GlassTour]: what to light up and what to say about it. */
data class TourStop(val bounds: Rect, val title: String, val text: String)

/** Walks people round a screen: the page dims except for a hole that glides from stop to stop. */
@Composable
fun GlassTour(stops: List<TourStop>, index: Int, onIndexChange: (Int) -> Unit, onDone: () -> Unit) = GlassTourBackend(stops = stops, index = index, onIndexChange = onIndexChange, onDone = onDone)

// Backends: the bodies behind the one-line presets above.

@Composable
private fun GlassAnchoredBackend(expanded: Boolean, onDismiss: () -> Unit, modifier: Modifier, paneName: String, popup: @Composable () -> Unit, anchor: @Composable () -> Unit) {
    var bounds by remember { mutableStateOf(IntRect.Zero) }
    Box(modifier.onGloballyPositioned { bounds = it.boundsInRoot().roundToIntRect() }) { anchor() }
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    GlassPresence(expanded, modal = true) { progress ->
        androidx.activity.compose.BackHandler(onBack = onDismiss)
        Box(Modifier.matchParentSize().clickable(remember { MutableInteractionSource() }, null, onClickLabel = "Close", onClick = onDismiss))
        var origin by remember { mutableStateOf(TransformOrigin.Center) }
        var hostAt by remember { mutableStateOf(IntOffset.Zero) }
        Layout(
            content = {
                Box(
                    Modifier
                        .graphicsLayer {
                            val p = progress.value
                            alpha = (p * 2.5f).coerceIn(0f, 1f)
                            scaleX = 0.35f + 0.65f * p
                            scaleY = 0.35f + 0.65f * p
                            transformOrigin = origin
                        }
                        .semantics { paneTitle = paneName; dismiss { onDismiss(); true } },
                ) { popup() }
            },
            modifier = Modifier.fillMaxSize().onGloballyPositioned { hostAt = it.positionInRoot().round() },
        ) { list, con ->
            val margin = Space.Medium.roundToPx()
            val p = list.first().measure(
                Constraints(maxWidth = (con.maxWidth - 2 * margin).coerceAtLeast(0), maxHeight = (con.maxHeight - 2 * margin).coerceAtLeast(0)),
            )
            val a = bounds.translate(-hostAt)
            val at = menuPosition(a, IntSize(p.width, p.height), IntSize(con.maxWidth, con.maxHeight), margin, rtl)
            origin = TransformOrigin(
                ((a.center.x - at.x).toFloat() / p.width.coerceAtLeast(1)).coerceIn(0f, 1f),
                if (at.y >= a.center.y) 0f else 1f,
            )
            layout(con.maxWidth, con.maxHeight) { p.place(at) }
        }
    }
}

@Composable
fun GlassSheetBackend(visible: Boolean, onDismiss: () -> Unit, title: String, detents: List<SheetDetent>, actions: (@Composable RowScope.() -> Unit)?, content: @Composable ColumnScope.() -> Unit) {
    GlassPresence(visible, modal = true) { progress ->
        androidx.activity.compose.BackHandler(onBack = onDismiss)
        val height = rememberDragSpring(detents.minOf { it.fraction })
        val settle = motion<Float>(Feel.STANDARD)
        var windowPx by remember { mutableFloatStateOf(1f) }
        var stops by remember { mutableStateOf(detents) }
        val drag = rememberDraggableState { d -> height.dragBy(-d / windowPx, 0.05f, 0.95f) }
        fun move(to: SheetDetent?) { if (to == null) onDismiss() else height.settle(to.fraction, settle) }
        // The drag lives on the still window, not on the sheet: a node that moves
        // under the finger reads each step as zero and lags or jitters.
        BoxWithConstraints(
            Modifier.matchParentSize().onSizeChanged { windowPx = it.height.toFloat().coerceAtLeast(1f) }
                .draggable(drag, Orientation.Vertical, onDragStopped = { v -> move(settleDetent(height.value, -v / windowPx, stops)) }),
            contentAlignment = Alignment.BottomCenter,
        ) {
            GlassScrim(progress, onDismiss = onDismiss)
            // A sheet with little in it is only as tall as that: no empty glass below, and nowhere further up to go.
            var natural by remember { mutableIntStateOf(0) }
            val low = detents.minOf { it.fraction }
            val snug = with(LocalDensity.current) { (natural.toDp() + 76.dp) / maxHeight }.takeIf { natural > 0 && it < low }
            SideEffect { stops = if (snug != null) listOf(detents.minBy { it.fraction }) else detents }
            fun shown(h: Float) = if (snug == null) h else if (h <= low) (snug + h - low).coerceAtLeast(0.02f) else snug + (h - low) * 0.12f
            val full by remember(snug == null) { derivedStateOf { if (snug != null) 0f else ((height.value - 0.6f) / 0.3f).coerceIn(0f, 1f) } }
            GlassPanel(style = glass(RoundedCornerShape(topStart = StudioShape.Huge, topEnd = StudioShape.Huge, bottomStart = StudioShape.Huge * (1f - full), bottomEnd = StudioShape.Huge * (1f - full)), GlassTone.THICK), modifier = Modifier
                    .padding(horizontal = Space.Compact * (1f - full))
                    .windowInsetsPadding(WindowInsets.ime)
                    .padding(bottom = Space.Compact * (1f - full))
                    .widthIn(max = 640.dp)
                    .fillMaxWidth()
                    .height(maxHeight * shown(height.value))
                    .graphicsLayer { translationY = (1f - progress.value) * size.height * 1.1f }
                    // Taps on the sheet's own empty space must not reach the scrim.
                    .pointerInput(Unit) { detectTapGestures { } }
                    .semantics { paneTitle = title; dismiss { onDismiss(); true } }, elevation = 18.dp, contentAlignment = Alignment.TopCenter) {
                Column(Modifier.fillMaxSize()) {
                    Column(
                        Modifier
                            .fillMaxWidth()
                            .padding(horizontal = Space.Loose),
                    ) {
                        Box(
                            Modifier
                                .align(Alignment.CenterHorizontally)
                                .clickable(remember { MutableInteractionSource() }, null, onClickLabel = "Resize") {
                                    val s = stops.sortedBy { it.fraction }
                                    move(s.firstOrNull { it.fraction > height.value + 0.02f } ?: s.first())
                                }
                                .semantics { contentDescription = "Sheet handle" }
                                .size(Space.Vast, Space.Deep),
                            contentAlignment = Alignment.Center,
                        ) { Box(Modifier.size(Space.Gap, 5.dp).background(LocalContentColor.current.copy(alpha = 0.36f), GlassPill)) }
                        Row(Modifier.fillMaxWidth().heightIn(min = Space.Broad), verticalAlignment = Alignment.CenterVertically) {
                            Text(title, Modifier.weight(1f).semantics { heading() }, style = MaterialTheme.typography.headlineSmall)
                            actions?.invoke(this)
                        }
                    }
                    Column(
                        Modifier.weight(1f, fill = false).fillMaxWidth().verticalScroll(rememberScrollState()).onSizeChanged { natural = it.height }
                            .padding(horizontal = Space.Loose).padding(top = Space.Medium, bottom = Space.Airy),
                        verticalArrangement = Arrangement.spacedBy(Space.Medium),
                        content = content,
                    )
                }
            }
        }
    }
}

@Composable
fun GlassActionSheetBackend(visible: Boolean, onDismiss: () -> Unit, title: String, items: List<GlassMenuItem>, message: String?) {
    GlassPresence(visible, modal = true) { progress ->
        androidx.activity.compose.BackHandler(onBack = onDismiss)
        GlassScrim(progress, onDismiss = onDismiss)
        val c = MaterialTheme.colorScheme
        Column(
            Modifier
                .align(Alignment.BottomCenter)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(Space.Medium)
                .widthIn(max = 480.dp)
                .graphicsLayer { translationY = (1f - progress.value) * (size.height + 60.dp.toPx()) }
                .semantics { paneTitle = title; dismiss { onDismiss(); true } },
            verticalArrangement = Arrangement.spacedBy(Space.Compact),
        ) {
            GlassPanel(style = GlassRole.PANEL_THICK, modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(vertical = Space.Small)) {
                    Column(Modifier.fillMaxWidth().padding(horizontal = Space.Wide, vertical = Space.Medium), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(title, Modifier.semantics { heading() }, style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center)
                        if (message != null) Text(message, style = MaterialTheme.typography.bodyMedium, color = c.onSurfaceVariant, textAlign = TextAlign.Center)
                    }
                    items.forEach { item ->
                        Row(
                            Modifier.padding(horizontal = Space.Compact).fillMaxWidth().heightIn(min = 60.dp).clip(GlassPill)
                                .clickable(enabled = item.enabled, role = Role.Button) { onDismiss(); item.onClick() }
                                .padding(horizontal = Space.Medium),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            val ink = (if (item.destructive) c.error else c.onSurface).copy(alpha = if (item.enabled) 1f else 0.38f)
                            if (item.icon != null) { ShapeBadge(item.icon, Modifier.graphicsLayer { alpha = if (item.enabled) 1f else 0.38f }, tone = if (item.destructive) ShapeTone.ERROR else ShapeTone.PRIMARY, size = 44.dp); Spacer(Modifier.width(Space.Roomy)) }
                            Text(item.label, color = ink, style = MaterialTheme.typography.titleMedium)
                        }
                    }
                }
            }
            GlassPanel(style = GlassRole.PILL_THICK, modifier = Modifier.fillMaxWidth().height(Space.Ledge), onClick = onDismiss) {
                Text("Cancel", style = MaterialTheme.typography.titleMedium)
            }
        }
    }
}

@Composable
fun GlassUndoBarBackend(visible: Boolean, message: String, onUndo: () -> Unit, onTimeout: () -> Unit, modifier: Modifier, bottomInset: Dp, millis: Int) {
    val left = remember { Animatable(1f) }
    val done by rememberUpdatedState(onTimeout)
    LaunchedEffect(visible) {
        if (visible) {
            left.snapTo(1f)
            // The clock is information, not decoration: it runs even with motion reduced.
            left.animateTo(0f, tween(millis, easing = LinearEasing))
            done()
        }
    }
    GlassPresence(visible) { progress ->
        val c = MaterialTheme.colorScheme
        GlassPanel(style = GlassRole.PILL_THICK, modifier = modifier.align(Alignment.BottomCenter).padding(bottom = bottomInset, start = Space.Roomy, end = Space.Roomy).graphicsLayer {
                val p = progress.value
                alpha = p.coerceIn(0f, 1f); translationY = (1f - p) * 60.dp.toPx(); scaleX = 0.9f + 0.1f * p; scaleY = 0.9f + 0.1f * p
            }.semantics { liveRegion = LiveRegionMode.Polite }) {
            Row(Modifier.padding(start = Space.Roomy, end = Space.Cozy), verticalAlignment = Alignment.CenterVertically) {
                Canvas(Modifier.size(Space.Wide)) {
                    val s = Stroke(3.dp.toPx(), cap = StrokeCap.Round)
                    drawArc(c.onSurface.copy(alpha = 0.16f), 0f, 360f, false, style = s)
                    drawArc(c.primary, -90f, 360f * left.value, false, style = s)
                }
                Text(message, Modifier.padding(horizontal = Space.Medium).weight(1f, fill = false), style = MaterialTheme.typography.bodyLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Box(
                    Modifier.padding(vertical = Space.Cozy).heightIn(min = Space.Broad).clip(GlassPill).background(c.primary).clickable(role = Role.Button, onClick = onUndo).padding(horizontal = Space.Wide),
                    contentAlignment = Alignment.Center,
                ) { Text("Undo", style = MaterialTheme.typography.labelLarge, color = c.onPrimary) }
            }
        }
    }
}

@Composable
fun GlassTourBackend(stops: List<TourStop>, index: Int, onIndexChange: (Int) -> Unit, onDone: () -> Unit) {
    val stop = stops.getOrNull(index)
    GlassPresence(stop != null, modal = true) { progress ->
        val shown = stop ?: stops.lastOrNull() ?: return@GlassPresence
        androidx.activity.compose.BackHandler(onBack = onDone)
        val hole by animateRectAsState(shown.bounds, motion(Feel.STANDARD), label = "tourHole")
        BoxWithConstraints(Modifier.matchParentSize().pointerInput(Unit) { detectTapGestures { } }) {
            Canvas(Modifier.matchParentSize().graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen; alpha = progress.value.coerceIn(0f, 1f) }) {
                drawRect(Color.Black.copy(alpha = 0.62f))
                val h = hole.inflate(Space.Small.toPx())
                val r = CornerRadius(minOf(h.height / 2, Space.Deep.toPx()))
                drawRoundRect(Color.Black, h.topLeft, h.size, r, blendMode = BlendMode.Clear)
                drawRoundRect(Color.White.copy(alpha = 0.7f), h.topLeft, h.size, r, style = Stroke(1.5.dp.toPx()))
            }
            val low = shown.bounds.center.y > constraints.maxHeight / 2
            GlassPanel(
                style = GlassRole.PANEL_THICK,
                modifier = Modifier.align(if (low) Alignment.TopCenter else Alignment.BottomCenter).safeDrawingPadding().padding(Space.Loose).widthIn(max = 420.dp)
                    .graphicsLayer { alpha = progress.value.coerceIn(0f, 1f) }
                    .semantics { paneTitle = shown.title; liveRegion = LiveRegionMode.Polite },
            ) {
                Column(Modifier.padding(Space.Wide), verticalArrangement = Arrangement.spacedBy(Space.Small)) {
                    Text(shown.title, style = MaterialTheme.typography.titleLarge)
                    Text(shown.text, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Row(Modifier.padding(top = Space.Small), verticalAlignment = Alignment.CenterVertically) {
                        Text("${index + 1} of ${stops.size}", Modifier.weight(1f), style = MaterialTheme.typography.labelLarge)
                        if (index < stops.lastIndex) {
                            GlassButton("Skip", onDone)
                            Spacer(Modifier.width(Space.Small))
                            GlassButton("Next", { onIndexChange(index + 1) }, tone = GlassTone.PROMINENT)
                        } else GlassButton("Got it", onDone, tone = GlassTone.PROMINENT)
                    }
                }
            }
        }
    }
}

// Backends: the bodies behind the one-line presets above.

@Composable
fun GlassAlertBackend(visible: Boolean, onDismiss: () -> Unit, title: String, message: String, confirmLabel: String, onConfirm: () -> Unit, dismissLabel: String, destructive: Boolean, icon: Int?) {
    GlassPresence(visible, modal = true) { progress ->
        androidx.activity.compose.BackHandler(onBack = onDismiss)
        GlassScrim(progress, onDismiss = onDismiss)
        GlassPanel(style = glass(RoundedCornerShape(StudioShape.Ledger), GlassTone.THICK), modifier = Modifier
                .align(Alignment.Center)
                .padding(Space.Loose)
                .widthIn(max = 400.dp)
                .pointerInput(Unit) { detectTapGestures { } }
                .graphicsLayer {
                    val p = progress.value
                    alpha = (p * 2f).coerceIn(0f, 1f); scaleX = 0.72f + 0.28f * p; scaleY = 0.72f + 0.28f * p
                }
                .semantics { paneTitle = title; dismiss { onDismiss(); true } }, elevation = Space.Wide) {
            Column(Modifier.padding(Space.Deep), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(Space.Medium)) {
                if (icon != null) ShapeBadge(icon, tone = if (destructive) ShapeTone.ERROR else ShapeTone.PRIMARY, size = 88.dp, shape = MaterialShapes.SoftBurst)
                Text(title, Modifier.semantics { heading() }, style = MaterialTheme.typography.headlineSmall, textAlign = TextAlign.Center)
                Text(message, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
                Row(Modifier.fillMaxWidth().padding(top = Space.Small), horizontalArrangement = Arrangement.spacedBy(Space.Compact)) {
                    GlassButton(dismissLabel, onDismiss, Modifier.weight(1f))
                    GlassButton(confirmLabel, { onDismiss(); onConfirm() }, Modifier.weight(1f), tone = if (destructive) GlassTone.DANGER else GlassTone.PROMINENT)
                }
            }
        }
    }
}

@Composable
fun GlassBannerBackend(visible: Boolean, onDismiss: () -> Unit, title: String, text: String, icon: Int, actionLabel: String?, onAction: () -> Unit, linger: Long) {
    val leave by rememberUpdatedState(onDismiss)
    LaunchedEffect(visible) { if (visible && linger > 0) { delay(linger); leave() } }
    GlassPresence(visible) { progress ->
        var pull by remember { mutableFloatStateOf(0f) }
        // Dragged on the still frame, drawn by the moving panel inside it.
        Box(
            Modifier
                .align(Alignment.TopCenter)
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(Space.Medium)
                .widthIn(max = 480.dp)
                .fillMaxWidth()
                .draggable(
                    rememberDraggableState { pull = (pull + it).coerceAtMost(12f) }, Orientation.Vertical,
                    onDragStopped = { if (pull < -40f || it < -800f) leave() else pull = 0f },
                ),
        ) { GlassPanel(style = GlassRole.PANEL_THICK, modifier = Modifier.fillMaxWidth()
                .graphicsLayer { translationY = pull - (1f - progress.value) * (size.height + 80.dp.toPx()) }
                .semantics(mergeDescendants = false) { liveRegion = LiveRegionMode.Polite; dismiss { leave(); true } }, elevation = Space.Trim) {
            Row(Modifier.padding(Space.Trim), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Space.Trim)) {
                ShapeBadge(icon, Modifier.wiggle(), tone = ShapeTone.VIVID, size = 46.dp)
                Column(Modifier.weight(1f)) {
                    Text(title, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(text, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2, overflow = TextOverflow.Ellipsis)
                }
                if (actionLabel != null) GlassButton(actionLabel, { leave(); onAction() }, tone = GlassTone.PROMINENT)
            }
        } }
    }
}

@Composable
fun GlassLiveActivityBackend(icon: Int, title: String, status: String, expanded: Boolean, onExpandedChange: (Boolean) -> Unit, modifier: Modifier, progress: Float?, details: @Composable ColumnScope.() -> Unit) {
    val c = MaterialTheme.colorScheme
    val radius by animateDpAsState(if (expanded) Space.Gap else Space.Deep, motion(Feel.STANDARD), label = "activityRadius")
    GlassPanel(style = glass(RoundedCornerShape(radius), GlassTone.THICK), modifier = modifier.widthIn(max = 420.dp), onClick = { onExpandedChange(!expanded) }) {
        Column(Modifier.animateContentSize(motion(Feel.STANDARD)).padding(horizontal = Space.Roomy, vertical = Space.Compact)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Space.Compact)) {
                val stir by animateFloatAsState(if (expanded) 1f else 0f, motion(Feel.EXPRESSIVE), label = "activityStir")
                ShapeBadge(icon, tone = ShapeTone.VIVID, size = 36.dp, excite = stir)
                Text(title, Modifier.weight(1f, fill = expanded), style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(status, style = MaterialTheme.typography.labelLarge, color = c.primary, maxLines = 1)
                if (progress != null && !expanded) {
                    Canvas(Modifier.size(Space.Wide).semantics { progressBarRangeInfo = ProgressBarRangeInfo(progress, 0f..1f) }) {
                        val s = Stroke(3.dp.toPx(), cap = StrokeCap.Round)
                        drawArc(c.onSurface.copy(alpha = 0.16f), 0f, 360f, false, style = s)
                        drawArc(c.primary, -90f, 360f * progress.coerceIn(0f, 1f), false, style = s)
                    }
                }
            }
            if (expanded) Column(Modifier.fillMaxWidth().padding(top = Space.Trim, bottom = Space.Cozy), verticalArrangement = Arrangement.spacedBy(Space.Medium), content = details)
        }
    }
}

// Backends: the bodies behind the one-line presets above.

fun menuPositionBackend(anchor: IntRect, menu: IntSize, window: IntSize, margin: Int, rtl: Boolean) : IntOffset {
    val endAligned = if (rtl) anchor.left + anchor.width / 2 < window.width / 2 else anchor.left + anchor.width / 2 > window.width / 2
    val alignRight = if (rtl) !endAligned else endAligned
    val x = (if (alignRight) anchor.right - menu.width else anchor.left)
        .coerceIn(margin, maxOf(margin, window.width - menu.width - margin))
    val below = anchor.bottom + margin / 2
    val above = anchor.top - menu.height - margin / 2
    val y = when {
        below + menu.height <= window.height - margin -> below
        above >= margin && above + menu.height <= window.height - margin -> above
        else -> (window.height - menu.height - margin).coerceAtLeast(margin)
    }
    return IntOffset(x, y)
}

fun settleDetentBackend(height: Float, velocity: Float, detents: List<SheetDetent>) : SheetDetent? {
    val sorted = detents.sortedBy { it.fraction }
    if (sorted.isEmpty()) return null
    if (velocity > 0.9f) return sorted.firstOrNull { it.fraction > height } ?: sorted.last()
    if (velocity < -0.9f) return sorted.lastOrNull { it.fraction < height }
    if (height < sorted.first().fraction * 0.6f) return null
    return sorted.minByOrNull { abs(it.fraction - height) }
}
