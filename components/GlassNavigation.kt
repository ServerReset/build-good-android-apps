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

/** One place in the app: icon, label and an optional unread count. */
data class GlassDestination(@DrawableRes val icon: Int, val label: String, val badge: Int? = null)

/**
 * Whether scrolling has asked a bar to get out of the way. Down past
 * [threshold] px minimises, up past it restores, so small jitters do nothing.
 * Pure state machine, tested.
 */
@Stable
class GlassScrollState(private val threshold: Float = 48f) {
    var minimized by mutableStateOf(false)
        private set
    private var travel = 0f
    private var offset = 0f

    /** False once the page has left its top edge. */
    var atTop by mutableStateOf(true)
        private set

    /** How far down the page is, for parallax. */
    var depth by mutableFloatStateOf(0f)
        private set

    /** A new page: back at its top. */
    fun reset() { offset = 0f; depth = 0f; atTop = true; restore() }

    fun onScroll(dy: Float) {
        if (dy == 0f) return
        if (sign(dy) != sign(travel)) travel = 0f
        travel += dy
        if (travel <= -threshold) minimized = true
        if (travel >= threshold) minimized = false
    }

    fun restore() {
        minimized = false
        travel = 0f
    }

    /** Attach with `Modifier.nestedScroll(state.connection)`. */
    val connection = object : androidx.compose.ui.input.nestedscroll.NestedScrollConnection {
        override fun onPostScroll(
            consumed: Offset,
            available: Offset,
            source: androidx.compose.ui.input.nestedscroll.NestedScrollSource,
        ): Offset {
            onScroll(consumed.y)
            offset = (offset - consumed.y).coerceAtLeast(0f); depth = offset; atTop = offset < 24f
            // Pulling against the top edge means "show me everything".
            if (available.y > 0f) restore()
            return Offset.Zero
        }
    }
}

@Composable
fun rememberGlassScrollState() : GlassScrollState = rememberGlassScrollStateBackend()

/**
 * The floating tab bar. A lens rides between tabs; when [minimized] the pill
 * shrinks to the current tab so the page has the screen. [accessory] is one
 * detached orb (search, compose) that stays put beside it.
 */
@Composable
fun GlassTabBar(destinations: List<GlassDestination>, selected: Int, onSelect: (Int) -> Unit, modifier: Modifier = Modifier, minimized: Boolean = false, onRestore: () -> Unit = {}, accessory: GlassAction? = null) = GlassTabBarBackend(destinations = destinations, selected = selected, onSelect = onSelect, modifier = modifier, minimized = minimized, onRestore = onRestore, accessory = accessory)

@Composable
private fun TabFace(d: GlassDestination, active: Boolean) = TabFaceBackend(d = d, active = active)

/**
 * The top bar as separate drops of glass: back on one side, actions on the
 * other, the title between them on a soft scrim so it never needs a box.
 */
@Composable
fun GlassTopBar(title: String, modifier: Modifier = Modifier, subtitle: String? = null, onBack: (() -> Unit)? = null, actions: List<GlassAction> = emptyList(), scrim: Boolean = true,) = GlassTopBarBackend(title = title, modifier = modifier, subtitle = subtitle, onBack = onBack, actions = actions, scrim = scrim)

/** The same destinations as a side rail for medium and wider windows; labels appear when [expanded]. */
@Composable
fun GlassSideRail(destinations: List<GlassDestination>, selected: Int, onSelect: (Int) -> Unit, modifier: Modifier = Modifier, expanded: Boolean = false, header: (@Composable () -> Unit)? = null) = GlassSideRailBackend(destinations = destinations, selected = selected, onSelect = onSelect, modifier = modifier, expanded = expanded, header = header)

/** Search on glass: grows its clear button with the text, submits from the keyboard. */
@Composable
fun GlassSearchField(query: String, onQueryChange: (String) -> Unit, modifier: Modifier = Modifier, placeholder: String = "Search", onSearch: (String) -> Unit = {}, trailing: GlassAction? = null) = GlassSearchFieldBackend(query = query, onQueryChange = onQueryChange, modifier = modifier, placeholder = placeholder, onSearch = onSearch, trailing = trailing)

/** Page dots where the current page is a stretched drop that flows to the next one. */
@Composable
fun GlassPageDots(count: Int, position: Float, modifier: Modifier = Modifier) = GlassPageDotsBackend(count = count, position = position, modifier = modifier)

/** Formatting and quick keys docked above the keyboard; scrolls when it does not fit. */
@Composable
fun GlassAccessoryBar(actions: List<GlassAction>, modifier: Modifier = Modifier, done: (() -> Unit)? = null) = GlassAccessoryBarBackend(actions = actions, modifier = modifier, done = done)

/** A primary button that opens into labelled actions, each its own drop, last one nearest the thumb. */
@Composable
fun GlassFabMenu(expanded: Boolean, onExpandedChange: (Boolean) -> Unit, actions: List<GlassAction>, modifier: Modifier = Modifier, @DrawableRes icon: Int = R.drawable.ic_add, label: String = "Create",) = GlassFabMenuBackend(expanded = expanded, onExpandedChange = onExpandedChange, actions = actions, modifier = modifier, icon = icon, label = label)

// Backends: the bodies behind the one-line presets above.

@Composable
fun rememberGlassScrollStateBackend() : GlassScrollState {
    val px = with(LocalDensity.current) { Space.Gap.toPx() }
    return remember(px) { GlassScrollState(px) }
}

@Composable
fun GlassTabBarBackend(destinations: List<GlassDestination>, selected: Int, onSelect: (Int) -> Unit, modifier: Modifier, minimized: Boolean, onRestore: () -> Unit, accessory: GlassAction?) {
    val c = MaterialTheme.colorScheme
    val glass = glassOn()
    Row(
        modifier.widthIn(max = 520.dp),
        horizontalArrangement = Arrangement.spacedBy(Space.Compact),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
            // Two pieces of glass at one place: the full bar and its folded form.
            val fold by animateFloatAsState(if (minimized) 1f else 0f, motion(Feel.STANDARD), label = "tabFold")
            BoxWithConstraints(Modifier.fillMaxWidth()) {
                val full = maxWidth
                val width = lerp(full, Space.Vast, fold.coerceIn(0f, 1.05f)).coerceAtLeast(Space.Ledge)
                GlassPanel(style = GlassRole.PILL, modifier = Modifier.size(width, GlassMetrics.Bar)) {
                    if (fold < 0.5f) {
                        LiquidSelector(
                            destinations.size, selected, onSelect,
                            lensColor = if (glass) c.primaryContainer.copy(alpha = 0.92f) else c.primary,
                            indicator = if (glass) null else DpSize(Space.Ledge, Space.Airy),
                            modifier = Modifier.requiredWidth(full).fillMaxHeight().graphicsLayer { alpha = (1f - fold * 2.2f).coerceIn(0f, 1f) },
                        ) { i, active -> TabFace(destinations[i], active) }
                    } else {
                        val d = destinations.getOrNull(selected) ?: return@GlassPanel
                        Box(
                            Modifier
                                .fillMaxSize()
                                .clickableNoRipple(remember { MutableInteractionSource() }, onClick = onRestore)
                                .semantics { contentDescription = "${d.label}, show all tabs" }
                                .graphicsLayer { alpha = ((fold - 0.5f) * 2f).coerceIn(0f, 1f) },
                            contentAlignment = Alignment.Center,
                        ) {
                            Box(Modifier.size(Space.Broad).background(if (glass) c.primaryContainer else c.primary, GlassPill), contentAlignment = Alignment.Center) { Icon(painterResource(d.icon), null, Modifier.size(26.dp), tint = if (glass) c.onPrimaryContainer else c.onPrimary) }
                        }
                    }
                }
            }
        }
        if (accessory != null) {
            // Glass: a second drop. Material: the bar's own FAB, squarer and in the other accent.
            GlassIconButton(
                accessory.icon, accessory.label, accessory.onClick, size = GlassMetrics.Bar, enabled = accessory.enabled, badge = accessory.badge,
                tone = if (glass) GlassTone.REGULAR else GlassTone.ACCENT, shape = if (glass) GlassPill else RoundedCornerShape(StudioShape.Large),
            )
        }
    }
}

@Composable
private fun TabFaceBackend(d: GlassDestination, active: Boolean) {
    val c = MaterialTheme.colorScheme
    val glass = glassOn()
    val ink by animateColorAsState(if (!active) c.onSurface else if (glass) c.onPrimaryContainer else c.onPrimary, motion(Feel.FADE), label = "tabInk")
    val pop by animateFloatAsState(if (active) 1.08f else 0.92f, motion(Feel.EXPRESSIVE), label = "tabPop")
    CappedType {
    Column(
        // No merging here: the slot around it is the tab, and takes this name.
        Modifier.then(if (glass) Modifier else Modifier.fillMaxHeight().padding(top = Space.Snug)).semantics {
            contentDescription = if ((d.badge ?: 0) > 0) "${d.label}, ${d.badge} new" else d.label
        },
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(if (glass) Modifier else Modifier.height(Space.Airy), contentAlignment = Alignment.Center) {
            Icon(painterResource(d.icon), null, Modifier.size(Space.Loose).graphicsLayer { scaleX = pop; scaleY = pop }, tint = ink)
            GlassBadge(d.badge, Modifier.align(Alignment.TopEnd).offset(x = Space.Medium, y = (-6).dp))
        }
        Text(
            d.label,
            Modifier.padding(horizontal = 3.dp).clearAndSetSemantics { },
            color = if (glass) ink else if (active) c.primary else c.onSurfaceVariant,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            // Five tabs on a small phone with large type: shrink to fit rather than cut the word.
            autoSize = androidx.compose.foundation.text.TextAutoSize.StepBased(9.sp, 11.sp, 0.5.sp),
        )
    }
    }
}

@Composable
fun GlassSideRailBackend(destinations: List<GlassDestination>, selected: Int, onSelect: (Int) -> Unit, modifier: Modifier, expanded: Boolean, header: (@Composable () -> Unit)?) {
    val c = MaterialTheme.colorScheme
    val glass = glassOn()
    val width by animateDpAsState(if (expanded) 220.dp else 76.dp, motion(Feel.STANDARD), label = "railWidth")
    val at by animateFloatAsState(selected.toFloat(), motion(Feel.STANDARD), label = "railAt")
    GlassPanel(style = GlassRole.DRAWER, modifier = modifier.width(width)) {
        Column(Modifier.padding(Space.Small), horizontalAlignment = Alignment.CenterHorizontally) {
            if (header != null) { header(); Spacer(Modifier.height(Space.Medium)) }
            Column(
                Modifier.fillMaxWidth().selectableGroup().drawBehind {
                    if (destinations.isEmpty()) return@drawBehind
                    val h = 60.dp.toPx()
                    drawLens(0f, at * h + Space.Tiny.toPx(), size.width, h - Space.Snug.toPx(), if (glass) c.primaryContainer else c.primary, if (glass) 1f else 0f)
                },
            ) {
                destinations.forEachIndexed { i, d ->
                    val interaction = remember { MutableInteractionSource() }
                    val focused by interaction.collectIsFocusedAsState()
                    val ink = if (i != selected) c.onSurface else if (glass) c.onPrimaryContainer else c.onPrimary
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .height(60.dp)
                            .selectable(i == selected, interaction, null, role = Role.Tab) { onSelect(i) }
                            .semantics { contentDescription = if ((d.badge ?: 0) > 0) "${d.label}, ${d.badge} new" else d.label }
                            .focusRing(focused, GlassPill),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(Modifier.width(60.dp), contentAlignment = Alignment.Center) {
                            Icon(painterResource(d.icon), null, tint = ink)
                            GlassBadge(d.badge, Modifier.align(Alignment.TopEnd).padding(end = Space.Small))
                        }
                        if (expanded) {
                            Text(d.label, Modifier.clearAndSetSemantics { }, color = ink, style = MaterialTheme.typography.labelLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun GlassSearchFieldBackend(query: String, onQueryChange: (String) -> Unit, modifier: Modifier, placeholder: String, onSearch: (String) -> Unit, trailing: GlassAction?) {
    val c = MaterialTheme.colorScheme
    val interaction = remember { MutableInteractionSource() }
    val focused by interaction.collectIsFocusedAsState()
    GlassPanel(style = GlassRole.PILL, modifier = modifier.fillMaxWidth().heightIn(min = Space.Ledge).focusRing(focused, GlassPill), elevation = Space.Cozy) {
        Row(Modifier.padding(start = 18.dp, end = Space.Snug), verticalAlignment = Alignment.CenterVertically) {
            Icon(painterResource(R.drawable.ic_search), null, Modifier.size(22.dp), tint = c.onSurfaceVariant)
            BasicTextField(
                query, onQueryChange,
                Modifier.weight(1f).padding(horizontal = Space.Medium, vertical = Space.Trim).semantics { contentDescription = placeholder },
                textStyle = MaterialTheme.typography.bodyLarge.copy(color = c.onSurface),
                singleLine = true,
                interactionSource = interaction,
                cursorBrush = SolidColor(c.primary),
                keyboardOptions = KeyboardOptions(imeAction = androidx.compose.ui.text.input.ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { onSearch(query) }),
                decorationBox = { field ->
                    if (query.isEmpty()) Text(placeholder, style = MaterialTheme.typography.bodyLarge, color = c.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    field()
                },
            )
            AnimatedVisibility(query.isNotEmpty(), enter = scaleIn() + fadeIn(), exit = scaleOut() + fadeOut()) {
                GlassClusterItem(GlassAction(R.drawable.ic_close, "Clear search") { onQueryChange("") })
            }
            if (trailing != null && query.isEmpty()) GlassClusterItem(trailing)
        }
    }
}

@Composable
fun GlassPageDotsBackend(count: Int, position: Float, modifier: Modifier) {
    val c = MaterialTheme.colorScheme
    GlassPanel(style = GlassRole.PILL, modifier = modifier.semantics { contentDescription = "Page ${position.roundToInt() + 1} of $count" }, elevation = 3.dp) {
        val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
        Canvas(Modifier.padding(horizontal = Space.Medium, vertical = Space.Compact).size((count * 14 + 10).dp, Space.Small)) {
            val step = Space.Trim.toPx()
            val d = size.height
            repeat(count) { i ->
                // Room opens for the drop: dots after it sit one drop-length on.
                val push = Space.Compact.toPx() * (i - position).coerceIn(0f, 1f)
                val near = (1f - abs(i - position)).coerceIn(0f, 1f)
                val w = d + Space.Compact.toPx() * near
                val x = i * step + push * 1f
                val left = if (rtl) size.width - x - w else x
                drawRoundRect(
                    lerp(c.onSurface.copy(alpha = 0.28f), c.primary, near),
                    Offset(left, 0f), Size(w, d), CornerRadius(d / 2),
                )
            }
        }
    }
}

@Composable
fun GlassAccessoryBarBackend(actions: List<GlassAction>, modifier: Modifier, done: (() -> Unit)?) {
    GlassPanel(style = GlassRole.PILL, modifier = modifier.fillMaxWidth()) {
        Row(Modifier.padding(horizontal = Space.Cozy), verticalAlignment = Alignment.CenterVertically) {
            Row(Modifier.weight(1f).horizontalScroll(rememberScrollState())) { actions.forEach { GlassClusterItem(it) } }
            if (done != null) GlassClusterItem(GlassAction(R.drawable.ic_keyboard_arrow_down, "Hide keyboard", onClick = done))
        }
    }
}

// Backends: the bodies behind the one-line presets above.

@Composable
fun GlassTopBarBackend(title: String, modifier: Modifier, subtitle: String?, onBack: (() -> Unit)?, actions: List<GlassAction>, scrim: Boolean) {
    val c = MaterialTheme.colorScheme
    val veil by animateFloatAsState(if (scrim) 1f else 0f, motion(Feel.FADE), label = "topVeil")
    Row(
        modifier
            .fillMaxWidth()
            // Solid behind the words, then gone: a title must win over whatever scrolls under it.
            .drawBehind { val foot = size.height + 18.dp.toPx(); drawRect(GlassChrome.topScrim(c.surface, veil), size = Size(size.width, foot)) }
            .windowInsetsPadding(WindowInsets.statusBars)
            .padding(horizontal = GlassMetrics.Edge, vertical = Space.Small)
            .heightIn(min = GlassMetrics.Control),
        horizontalArrangement = Arrangement.spacedBy(Space.Medium),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (onBack != null) GlassIconButton(R.drawable.ic_arrow_back, "Back", onBack)
        Column(Modifier.weight(1f)) {
            Text(title, Modifier.semantics { heading() }.then(if (isLargeType()) Modifier.heightIn(max = if (subtitle == null) 68.dp else 60.dp) else Modifier), style = MaterialTheme.typography.titleLarge.copy(lineHeight = if (isLargeType()) 1.05.em else MaterialTheme.typography.titleLarge.lineHeight), maxLines = if (isLargeType()) 2 else 1, overflow = TextOverflow.Ellipsis,
                // Beside a row of buttons, huge type takes a second line and shrinks before it is cut.
                autoSize = androidx.compose.foundation.text.TextAutoSize.StepBased(11.sp, MaterialTheme.typography.titleLarge.fontSize, 1.sp))
            if (subtitle != null) {
                CappedType(1.3f) { Text(subtitle, style = MaterialTheme.typography.bodySmall, color = c.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis) }
            }
        }
        when (actions.size) {
            0 -> {}
            1 -> actions[0].let { GlassIconButton(it.icon, it.label, it.onClick, enabled = it.enabled, badge = it.badge) }
            else -> GlassButtonCluster(actions)
        }
    }
}

// Backends: the bodies behind the one-line presets above.

@Composable
fun GlassFabMenuBackend(expanded: Boolean, onExpandedChange: (Boolean) -> Unit, actions: List<GlassAction>, modifier: Modifier, icon: Int, label: String) {
    val turn by animateFloatAsState(if (expanded) 1f else 0f, motion(Feel.EXPRESSIVE), label = "fabTurn")
    Column(modifier, horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(Space.Compact)) {
        actions.forEachIndexed { i, a ->
            val wait = if (expanded) (actions.lastIndex - i) * 35 else i * 20
            AnimatedVisibility(
                expanded,
                enter = fadeIn(tween(Timing.PRESS, wait)) + scaleIn(tween(Timing.STANDARD, wait, EaseOutBack), 0.6f, TransformOrigin(1f, 1f)),
                exit = fadeOut(tween(Timing.TAP, wait)) + scaleOut(tween(Timing.PRESS, wait), 0.7f, TransformOrigin(1f, 1f)),
            ) {
                GlassButton(a.label, { onExpandedChange(false); a.onClick() }, Modifier.heightIn(min = 60.dp), icon = a.icon, enabled = a.enabled)
            }
        }
        GlassPanel(style = glass(RoundedCornerShape((26 + 10 * turn).dp.coerceIn(Space.None, StudioShape.Hero)), GlassTone.PROMINENT), modifier = Modifier.size(72.dp), onClick = { onExpandedChange(!expanded) }, contentDescription = if (expanded) "Close menu" else label) { Icon(painterResource(icon), null, Modifier.size(Space.Airy).graphicsLayer { rotationZ = 45f * turn }) }
    }
}
