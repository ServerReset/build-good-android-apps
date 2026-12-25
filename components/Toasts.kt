package com.lordreset.fnb58.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.os.SystemClock
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.lordreset.fnb58.core.R
import com.lordreset.fnb58.data.ToastKind
import dev.chrisbanes.haze.HazeState
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * BLOO's toast layer (`ToastModel`/`ToastViews`/`Toasts` in ServerReset/Bloo),
 * condensed: glass pill toasts (kind badge/accent/duration) in one bottom
 * stack. The newest toast sits at the bottom; older ones fold behind it
 * (peek slivers) and fan out on tap or an upward swipe (auto-fold after 7s
 * idle, swipe down folds). Each toast owns its expiry clock (pauses while
 * backgrounded, held, or fanned out), rises in from below the screen on the
 * pop spring, drops back off on exit, and can be swiped away, dismissed, or
 * copied. Kind drives icon, accent, and linger; messages announce politely.
 * Deliberate simplifications vs BLOO: no search-anchor placement (our bar is
 * always docked at the bottom), fixed slot step, whole-card alpha folding.
 */

/** The newest toast's inset and the stack's lift, from where the floating bar is (BLOO ToastClearance). */
data class ToastClearance(val startInsetPx: Float, val endInsetPx: Float, val bottomLiftPx: Float)

/**
 * Where the toast stack goes around the floating bar. A bar docked to a side
 * lets the stack slot beside it (inset on that side) as long as at least
 * [minToastWidthPx] remains; a centred bar always lifts the whole stack
 * above itself. The lift is measured against the stack's own content bottom
 * (window minus nav/ime insets and the edge), plus one gap.
 */
fun toastClearance(barRect: androidx.compose.ui.geometry.Rect?, windowWidthPx: Float, windowHeightPx: Float, imeBottomPx: Float, navBottomPx: Float, baseEdgePx: Float, gapPx: Float, minToastWidthPx: Float = 0f,) : ToastClearance = toastClearanceBackend(barRect = barRect, windowWidthPx = windowWidthPx, windowHeightPx = windowHeightPx, imeBottomPx = imeBottomPx, navBottomPx = navBottomPx, baseEdgePx = baseEdgePx, gapPx = gapPx, minToastWidthPx = minToastWidthPx)

/** How long a message stays: longer text and errors linger longer, up to a cap (BLOO). */
fun toastDurationMs(message: String, type: ToastKind): Long =
    if (type == ToastKind.ERROR) (5_500L + message.length * 45L).coerceAtMost(10_000L)
    else (3_500L + message.length * 30L).coerceAtMost(6_500L)

/** One message on screen. Flipping [leaving] plays its exit; it is dropped once that finishes. */
@Stable
class ToastEntry(
    val id: Long,
    val message: String,
    val kind: ToastKind,
    expireAt: Long,
    hardExpireAt: Long = expireAt + 8_000L,
) {
    var expireAt by mutableLongStateOf(expireAt)
    /** The latest it may stay however the clocks pause: a message must still eventually go. */
    var hardExpireAt by mutableLongStateOf(hardExpireAt)
    var leaving by mutableStateOf(false)
    /** True when swiped away: already off screen, so it is dropped the moment it leaves. */
    var flung by mutableStateOf(false)
}

/** The app's one toast stack, for any composable that needs to tell the user something. */
@Stable
class ToastState {
    val items = mutableStateListOf<ToastEntry>()
    private var nextId = 0L

    /** While true no toast's clock runs (backgrounded, held, or fanned out). Set by the host. */
    var paused by mutableStateOf(false)
        private set
    private var pausedAt = 0L

    /** True while the collapsed pile is fanned out into one card per toast. */
    var expanded by mutableStateOf(false)
        private set

    fun fan(open: Boolean) { expanded = open }
    fun toggleStack() { expanded = !expanded }

    @Synchronized
    fun show(message: String, kind: ToastKind = ToastKind.INFO) {
        if (message.isBlank()) return
        val now = SystemClock.elapsedRealtime()
        // Toasts that overstayed while no host ran their clocks are gone, not replayed as a burst.
        items.removeAll { !paused && it.expireAt + 3_000L < now }
        val duration = toastDurationMs(message, kind)
        // Created while paused: resuming adds the whole pause to every live toast, so this one
        // starts the pause already owed and nets out to its intended duration.
        val expire = (now + duration) - (if (paused) now - pausedAt else 0L)
        items += ToastEntry(nextId++, message, kind, expire, now + duration + 8_000L)
        trimToLimit()
    }

    /** Never more than [MaxLiveToasts] live; the oldest are sent out first. */
    private fun trimToLimit() {
        items.filter { !it.leaving }.dropLast(MaxLiveToasts).forEach { it.leaving = true }
    }

    @Synchronized
    fun dismiss(entry: ToastEntry) {
        entry.leaving = true
    }

    fun remove(entry: ToastEntry) {
        items.remove(entry)
    }

    /**
     * Stops or restarts every toast's clock. On resume each live toast gets
     * back the time it spent paused, so a message the user could not see
     * is not spent while they were away from it.
     */
    @Synchronized
    fun pauseClocks(value: Boolean) {
        if (value == paused) return
        val now = SystemClock.elapsedRealtime()
        if (value) {
            pausedAt = now
        } else {
            val spent = now - pausedAt
            items.forEach { if (!it.leaving) { it.expireAt += spent; it.hardExpireAt += spent } }
        }
        paused = value
    }

    companion object {
        const val MaxLiveToasts = 3
    }
}

/** The pop springs (BLOO floatingSpring enter, calm exit, settle reflow). */
private val ToastEnterSpec = spring<Float>(dampingRatio = 0.6f, stiffness = 200f)
private val ToastExitSpec = spring<Float>(dampingRatio = 0.9f, stiffness = Spring.StiffnessMedium)
private val ToastReflowSpec = spring<Float>(dampingRatio = 0.75f, stiffness = Spring.StiffnessMedium)

/** How much of each older toast peeks out above the newest while the pile is folded (BLOO). */
private val ToastPeekHeight = 9.dp

/** How far a vertical drag must go to fan the pile out (up) or fold it (down) (BLOO). */
private val ToastStackSwipe = 36.dp

/** How long a fanned-out pile stays open untouched before it folds back (BLOO). */
private const val ToastExpandedIdleMs = 7_000L

/** The widest a toast gets, however wide the display (BLOO). */
private val ToastMaxWidth = 420.dp

/**
 * The toast stack, drawn at the bottom of its [modifier] area: newest at the
 * bottom, older toasts folded behind it (peek slivers) until fanned out.
 * One shared-clock effect: clocks pause while backgrounded, held, or fanned.
 */
@Composable
fun ToastHost(state: ToastState, hazeState: HazeState?, modifier: Modifier = Modifier, barRect: androidx.compose.ui.geometry.Rect? = null) = ToastHostBackend(state = state, hazeState = hazeState, modifier = modifier, barRect = barRect)

@Composable
private fun BoxScope.ToastSlot(entry: ToastEntry, paused: Boolean, startInsetPx: Float, endInsetPx: Float, liftPx: Float, index: Int, stepPx: Float, expandFrac: () -> Float, stackSize: Int, hazeState: HazeState?, onToggleStack: () -> Unit, onSetExpanded: (Boolean) -> Unit, onHold: (Boolean) -> Unit, onGone: () -> Unit,) = ToastSlotBackend(entry = entry, paused = paused, startInsetPx = startInsetPx, endInsetPx = endInsetPx, liftPx = liftPx, index = index, stepPx = stepPx, expandFrac = expandFrac, stackSize = stackSize, hazeState = hazeState, onToggleStack = onToggleStack, onSetExpanded = onSetExpanded, onHold = onHold, onGone = onGone)

@Composable
private fun ToastCard(entry: ToastEntry, hazeState: HazeState?, onDismiss: () -> Unit, onTap: (() -> Unit)?) = ToastCardBackend(entry = entry, hazeState = hazeState, onDismiss = onDismiss, onTap = onTap)

/** Stack placement math, pure for tests: older-toast offset at fold fraction [expandFrac]. */
internal fun toastStackOffsetPx(slot: Float, stepPx: Float, peekPx: Float, expandFrac: Float) : Float = toastStackOffsetPxBackend(slot = slot, stepPx = stepPx, peekPx = peekPx, expandFrac = expandFrac)

/** Folded depth shrink (pure, tested): deeper in the pile, slightly smaller. */
internal fun toastFoldShrink(slot: Float, expandFrac: Float): Float =
    1f - 0.05f * minOf(slot, 2f) * (1f - expandFrac)

/**
 * Per-slot beside inset (pure, tested): only the newest toast (slot 0) keeps
 * the full beside inset; older slots share it while folded and widen to full
 * width as the pile fans out (BLOO ToastHost inset rule).
 */
internal fun toastSlotInsetPx(newestInsetPx: Float, slotIndex: Int, expandFrac: Float): Float =
    if (slotIndex == 0) newestInsetPx else newestInsetPx * (1f - expandFrac)

/** Folded visibility (pure, tested): at most two slivers show behind the newest. */
internal fun toastFoldAlpha(slot: Float, expandFrac: Float): Float =
    1f - (1f - expandFrac) * (slot - 2f).coerceIn(0f, 1f)

// Backends: the bodies behind the one-line presets above.

@Composable
fun ToastHostBackend(state: ToastState, hazeState: HazeState?, modifier: Modifier, barRect: androidx.compose.ui.geometry.Rect?) {
    val lifecycleOwner = LocalLifecycleOwner.current
    var resumed by remember {
        mutableStateOf(lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED))
    }
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, _ ->
            resumed = lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }
    var held by remember { mutableIntStateOf(0) }
    val visible = state.items
    val liveCount = visible.count { !it.leaving }
    val canExpand = liveCount > 1
    val expandedNow = state.expanded && canExpand
    LaunchedEffect(canExpand) { if (!canExpand) state.fan(false) }
    LaunchedEffect(expandedNow, liveCount) {
        if (expandedNow) {
            delay(ToastExpandedIdleMs)
            state.fan(false)
        }
    }
    // The pile's openness, animated; each slot's layer reads it per frame.
    val expandFrac by animateFloatAsState(
        targetValue = if (expandedNow) 1f else 0f,
        animationSpec = motion(Feel.STANDARD),
        label = "toastExpand",
    )
    // Fanned out, backgrounded, or held: the clocks stand still so toasts can be read/handled.
    val shouldPause = !resumed || held > 0 || expandedNow
    LaunchedEffect(shouldPause) { state.pauseClocks(shouldPause) }
    DisposableEffect(state) { onDispose { state.pauseClocks(false) } }

    val stepPx = with(LocalDensity.current) { (Space.Ledge + Space.Small).toPx() }
    // Placement around the floating bar (BLOO toastClearance): beside a
    // side-docked bar when it fits, lifted above a centred one. Animated so
    // the stack slides when the bar moves instead of snapping.
    val density = LocalDensity.current
    val windowSize = androidx.compose.ui.platform.LocalWindowInfo.current.containerSize
    val imeBottomPx = androidx.compose.foundation.layout.WindowInsets.ime.getBottom(density).toFloat()
    val navBottomPx = androidx.compose.foundation.layout.WindowInsets.navigationBars.getBottom(density).toFloat()
    val edgePx = with(density) { Space.Roomy.toPx() }
    val gapPx = with(density) { Space.Medium.toPx() }
    val minWidthPx = with(density) { 220.dp.toPx() }
    val clearance = if (state.items.isNotEmpty()) {
        toastClearance(
            barRect = barRect,
            windowWidthPx = windowSize.width.toFloat(),
            windowHeightPx = windowSize.height.toFloat(),
            imeBottomPx = imeBottomPx,
            navBottomPx = navBottomPx,
            baseEdgePx = edgePx,
            gapPx = gapPx,
            minToastWidthPx = minWidthPx,
        )
    } else {
        ToastClearance(0f, 0f, 0f)
    }
    val placeSpec = if (LocalReduceMotion.current || LocalPowerTier.current == PowerTier.FLAT) {
        androidx.compose.animation.core.tween<Float>(Timing.INSTANT)
    } else {
        spring<Float>(dampingRatio = 0.6f, stiffness = 200f)
    }
    val startInset by animateFloatAsState(clearance.startInsetPx, placeSpec, label = "toastStartInset")
    val endInset by animateFloatAsState(clearance.endInsetPx, placeSpec, label = "toastEndInset")
    val bottomLift by animateFloatAsState(clearance.bottomLiftPx, placeSpec, label = "toastLift")
    Box(
        modifier
            .fillMaxWidth()
            .windowInsetsPadding(
                androidx.compose.foundation.layout.WindowInsets.navigationBars.union(
                    androidx.compose.foundation.layout.WindowInsets.ime,
                ),
            )
            .padding(start = Space.Roomy, end = Space.Roomy, bottom = Space.Roomy),
    ) {
        visible.forEachIndexed { i, entry ->
            key(entry.id) {
                // Slot 0 is the NEWEST (bottom); older toasts count up from it. Only LIVE
                // toasts count: the moment one starts to leave, the rest close the gap
                // while it plays its exit. A leaving toast keeps its resting slot.
                val liveIndex = (i + 1 until visible.size).count { !visible[it].leaving }
                var restingIndex by remember(entry.id) { mutableIntStateOf(liveIndex) }
                if (!entry.leaving) restingIndex = liveIndex
                ToastSlot(
                    entry = entry,
                    paused = state.paused,
                    startInsetPx = toastSlotInsetPx(startInset, restingIndex, expandFrac),
                    endInsetPx = toastSlotInsetPx(endInset, restingIndex, expandFrac),
                    liftPx = bottomLift,
                    index = restingIndex,
                    stepPx = stepPx,
                    expandFrac = { expandFrac },
                    stackSize = liveCount,
                    hazeState = hazeState,
                    onToggleStack = { state.toggleStack() },
                    onSetExpanded = { state.fan(it) },
                    onHold = { down -> held = (held + if (down) 1 else -1).coerceAtLeast(0) },
                    onGone = { state.remove(entry) },
                )
            }
        }
    }
}

@Composable
private fun ToastCardBackend(entry: ToastEntry, hazeState: HazeState?, onDismiss: () -> Unit, onTap: (() -> Unit)?) {
    val scheme = MaterialTheme.colorScheme
    val (iconRes, accent) = when (entry.kind) {
        ToastKind.SUCCESS -> R.drawable.ic_check_circle to scheme.primary
        ToastKind.INFO -> R.drawable.ic_info to scheme.tertiary
        ToastKind.ERROR -> R.drawable.ic_warning to scheme.error
    }
    val context = LocalContext.current
    var copied by remember(entry.id) { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val row: @Composable () -> Unit = {
        Row(
            Modifier.fillMaxWidth().padding(start = Space.Medium, end = Space.Snug, top = Space.Snug, bottom = Space.Snug),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconBadge(icon = iconRes, container = accent.copy(alpha = 0.15f), content = accent, size = 36.dp)
            Spacer(Modifier.width(Space.Medium))
            Text(
                entry.message,
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            // The copy glyph swaps to a check for a moment so the tap visibly registers (BLOO).
            MorphIconButton(
                onClick = {
                    runCatching {
                        val clipboard = context.getSystemService(ClipboardManager::class.java)
                        clipboard?.setPrimaryClip(ClipData.newPlainText("toast", entry.message))
                    }
                    copied = true
                    scope.launch {
                        delay(Timing.REFRESH)
                        copied = false
                    }
                },
                description = if (copied) "Copied" else "Copy message",
            ) {
                Icon(
                    painterResource(if (copied) R.drawable.ic_check else R.drawable.ic_content_copy),
                    if (copied) "Copied" else "Copy message",
                    Modifier.size(Space.Wide),
                    tint = if (copied) accent else LocalContentColor.current,
                )
            }
            MorphIconButton(onClick = onDismiss, description = "Dismiss") {
                Icon(painterResource(R.drawable.ic_close), null, Modifier.size(Space.Wide))
            }
        }
    }
    val liveRegion = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
    val cardModifier = Modifier.widthIn(max = ToastMaxWidth).fillMaxWidth().heightIn(min = Space.Ledge).then(liveRegion)
    // Material always (owner direction): liquid glass touches only the FAB.
    if (onTap != null) {
        Surface(
            onClick = onTap,
            shape = CircleShape,
            color = scheme.surfaceContainerHigh,
            contentColor = scheme.onSurface,
            modifier = cardModifier,
        ) { row() }
    } else {
        Surface(
            shape = CircleShape,
            color = scheme.surfaceContainerHigh,
            contentColor = scheme.onSurface,
            modifier = cardModifier,
        ) { row() }
    }
}

// Backends: the bodies behind the one-line presets above.

fun toastClearanceBackend(barRect: androidx.compose.ui.geometry.Rect?, windowWidthPx: Float, windowHeightPx: Float, imeBottomPx: Float, navBottomPx: Float, baseEdgePx: Float, gapPx: Float, minToastWidthPx: Float) : ToastClearance {
    if (barRect == null || windowWidthPx <= 0f) return ToastClearance(0f, 0f, 0f)
    val contentBottom = windowHeightPx - maxOf(imeBottomPx, navBottomPx) - baseEdgePx
    val lift = ToastClearance(
        startInsetPx = 0f,
        endInsetPx = 0f,
        bottomLiftPx = (contentBottom - barRect.top + gapPx).coerceAtLeast(0f),
    )
    val contentWidth = windowWidthPx - 2 * baseEdgePx
    val frac = ((barRect.left + barRect.right) / 2f) / windowWidthPx
    return when {
        frac < 0.34f -> {
            val inset = (barRect.right + gapPx - baseEdgePx).coerceAtLeast(0f)
            if (contentWidth - inset < minToastWidthPx) lift else ToastClearance(inset, 0f, 0f)
        }
        frac > 0.66f -> {
            val inset = ((windowWidthPx - baseEdgePx) - (barRect.left - gapPx)).coerceAtLeast(0f)
            if (contentWidth - inset < minToastWidthPx) lift else ToastClearance(0f, inset, 0f)
        }
        else -> lift
    }
}

internal fun toastStackOffsetPxBackend(slot: Float, stepPx: Float, peekPx: Float, expandFrac: Float) : Float {
    val depth = minOf(slot, 2f)
    return -depth * peekPx + (-slot * stepPx + depth * peekPx) * expandFrac
}

// Backends: the bodies behind the one-line presets above.

@Composable
private fun BoxScope.ToastSlotBackend(entry: ToastEntry, paused: Boolean, startInsetPx: Float, endInsetPx: Float, liftPx: Float, index: Int, stepPx: Float, expandFrac: () -> Float, stackSize: Int, hazeState: HazeState?, onToggleStack: () -> Unit, onSetExpanded: (Boolean) -> Unit, onHold: (Boolean) -> Unit, onGone: () -> Unit) {
    // Its own clock, re-armed whenever the expiry moves or the pause flips:
    // while paused the delay never starts; on resume it runs to the shifted expiry.
    LaunchedEffect(entry.id, entry.expireAt, entry.hardExpireAt, paused) {
        if (paused) return@LaunchedEffect
        delay((minOf(entry.expireAt, entry.hardExpireAt) - SystemClock.elapsedRealtime()).coerceAtLeast(0L))
        entry.leaving = true
    }
    // A finger resting on the toast holds every clock (BLOO). Observe-only in the
    // Initial pass so buttons and swipes still work; released on dispose too.
    var pressing by remember(entry.id) { mutableStateOf(false) }
    DisposableEffect(entry.id) { onDispose { if (pressing) onHold(false) } }
    // The slot it rests in, animated toward [index] so the pile glides as toasts come and go.
    val slot = remember(entry.id) { Animatable(index.toFloat()) }
    LaunchedEffect(index) { slot.animateTo(index.toFloat(), ToastReflowSpec) }
    val reduceNow = rememberUpdatedState(LocalReduceMotion.current)
    // 0 = below the screen, 1 = resting; the enter spring overshoots past 1 (the jump).
    val enter = remember(entry.id) { Animatable(0f) }
    LaunchedEffect(entry.id) {
        if (reduceNow.value) enter.snapTo(1f) else enter.animateTo(1f, ToastEnterSpec)
    }
    val exit = remember(entry.id) { Animatable(0f) }
    LaunchedEffect(entry.leaving) {
        if (!entry.leaving) return@LaunchedEffect
        if (!entry.flung) {
            if (reduceNow.value) exit.snapTo(1f) else exit.animateTo(1f, ToastExitSpec)
        }
        onGone()
    }
    // Horizontal swipe: follow the finger, fling off past the threshold, spring back otherwise.
    val swipeX = remember(entry.id) { Animatable(0f) }
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val flingPx = with(density) { 96.dp.toPx() }
    val barPx = with(density) { Space.Ledge.toPx() }
    val peekPx = with(density) { ToastPeekHeight.toPx() }
    val swipePx = with(density) { ToastStackSwipe.toPx() }
    // Fold/fan state read in the drag callbacks without recomposing per frame.
    val folded by remember(entry.id) { derivedStateOf { expandFrac() < 0.5f } }
    val foldedNow by rememberUpdatedState(folded)
    val toggle by rememberUpdatedState(onSetExpanded)
    var vDrag by remember(entry.id) { mutableFloatStateOf(0f) }
    var heightPx by remember(entry.id) { mutableStateOf(1f) }

    Box(
        Modifier
            .align(Alignment.BottomCenter)
            .zIndex(if (entry.leaving) -1f else 0f)
            .fillMaxWidth()
            .padding(start = with(density) { startInsetPx.coerceAtLeast(0f).toDp() }, end = with(density) { endInsetPx.coerceAtLeast(0f).toDp() })
            .onSizeChanged { heightPx = it.height.toFloat().coerceAtLeast(1f) }
            .graphicsLayer {
                val e = expandFrac()
                val s = slot.value
                val enterV = enter.value
                // Folded, each older toast peeks a sliver above the newest (two at most);
                // fanned out, each takes its own full slot above it.
                val stackY = toastStackOffsetPx(s, stepPx, peekPx, e) - liftPx
                val offscreen = heightPx + 64f
                var ty = stackY
                val merge = 1f - enterV
                if (merge > 0f) {
                    ty += merge * offscreen
                } else if (merge < 0f) {
                    // The overshoot of the rise: a touch past the slot, then settling.
                    ty += merge * barPx * 0.6f
                }
                ty += exit.value * offscreen
                // Stretches tall in flight, shrinks as it sits deeper in the folded pile.
                val stretch = 1f + 0.09f * kotlin.math.sin(Math.PI.toFloat() * enterV.coerceIn(0f, 1f))
                val shrink = toastFoldShrink(s, e)
                translationX = swipeX.value
                translationY = ty
                scaleX = shrink
                scaleY = stretch * shrink
                transformOrigin = TransformOrigin(0.5f, 1f)
                // Deeper than two behind the newest, a folded toast is not there at all.
                alpha = enterV.coerceIn(0f, 1f) * toastFoldAlpha(s, e)
            }
            .pointerInput(entry.id) {
                // Observes only (Initial pass, never consumes), so buttons and swipes still work.
                awaitEachGesture {
                    awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                    pressing = true
                    onHold(true)
                    waitForUpOrCancellation(pass = PointerEventPass.Initial)
                    pressing = false
                    onHold(false)
                }
            }
            .pointerInput(entry.id) {
                detectHorizontalDragGestures(
                    onDragEnd = {
                        if (kotlin.math.abs(swipeX.value) > flingPx) {
                            entry.flung = true
                            entry.leaving = true
                        } else {
                            scope.launch { swipeX.animateTo(0f, ToastExitSpec) }
                        }
                    },
                    onDragCancel = {
                        scope.launch { swipeX.animateTo(0f, ToastExitSpec) }
                    },
                    onHorizontalDrag = { change, amount ->
                        change.consume()
                        scope.launch { swipeX.snapTo(swipeX.value + amount) }
                    },
                )
            }
            // Up fans the pile out, down folds it back (BLOO).
            .pointerInput(entry.id, stackSize > 1) {
                if (stackSize > 1) {
                    detectVerticalDragGestures(
                        onDragStart = { vDrag = 0f },
                        onVerticalDrag = { change, amount -> change.consume(); vDrag += amount },
                        onDragEnd = {
                            if (vDrag < -swipePx && foldedNow) toggle(true)
                            else if (vDrag > swipePx && !foldedNow) toggle(false)
                            vDrag = 0f
                        },
                        onDragCancel = { vDrag = 0f },
                    )
                }
            },
        contentAlignment = Alignment.Center,
    ) {
        ToastCard(
            entry = entry,
            hazeState = hazeState,
            onDismiss = { entry.leaving = true },
            onTap = if (stackSize > 1) onToggleStack else null,
        )
    }
}
