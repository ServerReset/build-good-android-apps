package com.example.app.ui.components

/**
 * Shared component from the build-android-material3 skill (ServerReset/build-good-android-apps).
 * Vendor-copy into your app: change the package line; depends on
 * LiquidGlass.kt (LiquidGlassSurface/LocalGlassHazeState/liquidGlassCapable/
 * LocalReduceMotion) + IconBadge from the same components folder, and a
 * ToastKind/ToastMessage message type in your data layer. Ported condensed
 * from BLOO (ServerReset/Bloo ToastModel/ToastViews/Toasts): glass pill
 * toasts (kind icon/accent, kind+length durations) that rise in on the pop
 * spring, auto-dismiss, swipe/dismiss away, and pause clocks in background.
 * Deliberate simplifications: no folded pile/fan-out, no search anchoring,
 * no copy button, no hold-to-pause.
 */

import android.os.SystemClock
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.lordreset.fnb58.R
import com.lordreset.fnb58.data.ToastKind
import dev.chrisbanes.haze.HazeState
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * BLOO's toast layer, condensed (`ToastModel`/`ToastViews`/`Toasts` in
 * ServerReset/Bloo): a glass pill stack at the bottom of the screen. Each
 * toast rises in from below the screen on the pop spring (overshoot and
 * settle), sits for its kind's duration (longer text and errors linger),
 * then drops back off the screen; clocks pause while the app is
 * backgrounded. Deliberately simpler than BLOO: no folded pile/fan-out,
 * no search-bar anchoring, no copy button. Kind drives icon, accent and
 * linger; messages are announced politely to screen readers.
 */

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

    /** While true no toast's clock runs (the app is backgrounded). Set by the host. */
    var paused by mutableStateOf(false)
        private set
    private var pausedAt = 0L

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

/** The pop springs (BLOO floatingSpring enter, calm exit). */
private val ToastEnterSpec = spring<Float>(dampingRatio = 0.6f, stiffness = 200f)
private val ToastExitSpec = spring<Float>(dampingRatio = 0.9f, stiffness = Spring.StiffnessMedium)

/** The toast stack, drawn at the bottom of its [modifier] area, above the keyboard/navigation insets by the caller's padding. */
@Composable
fun ToastHost(state: ToastState, hazeState: HazeState?, modifier: Modifier = Modifier) {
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
    LaunchedEffect(resumed) { state.pauseClocks(!resumed) }
    DisposableEffect(state) { onDispose { state.pauseClocks(false) } }

    Box(modifier.fillMaxWidth()) {
        Column(
            Modifier.align(Alignment.BottomCenter).widthIn(max = 420.dp).fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            state.items.forEach { entry ->
                key(entry.id) {
                    ToastSlot(entry = entry, hazeState = hazeState, onGone = { state.remove(entry) })
                }
            }
        }
    }
}

@Composable
private fun ToastSlot(entry: ToastEntry, hazeState: HazeState?, onGone: () -> Unit) {
    // Its own clock, re-armed whenever the expiry moves (pause/resume shifts it).
    LaunchedEffect(entry.id, entry.expireAt, entry.hardExpireAt) {
        delay((minOf(entry.expireAt, entry.hardExpireAt) - SystemClock.elapsedRealtime()).coerceAtLeast(0L))
        entry.leaving = true
    }
    val reduceNow = rememberUpdatedState(LocalReduceMotion.current)
    // 0 = below the screen, 1 = resting; the enter spring overshoots past 1 (the jump).
    val enter = remember(entry.id) { Animatable(0f) }
    LaunchedEffect(entry.id) {
        if (reduceNow.value) enter.snapTo(1f) else enter.animateTo(1f, ToastEnterSpec)
    }
    // How it leaves: straight down and off the screen, then it is dropped.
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
    val flingPx = with(LocalDensity.current) { 96.dp.toPx() }
    val barPx = with(LocalDensity.current) { 56.dp.toPx() }
    var heightPx by remember(entry.id) { mutableStateOf(1f) }

    Box(
        Modifier
            .fillMaxWidth()
            .onSizeChanged { heightPx = it.height.toFloat().coerceAtLeast(1f) }
            .graphicsLayer {
                val e = enter.value
                val offscreen = heightPx + 64f
                var ty = if (e < 1f) (1f - e) * offscreen else (1f - e) * barPx * 0.6f
                ty += exit.value * offscreen
                translationY = ty
                translationX = swipeX.value
                alpha = e.coerceIn(0f, 1f)
            }
            .pointerInput(entry.id) {
                detectHorizontalDragGestures(
                    onDragEnd = {
                        if (kotlin.math.abs(swipeX.value) > flingPx) {
                            entry.flung = true
                            entry.leaving = true
                        } else {
                            scope.launch { swipeX.animateTo(0f, spring(dampingRatio = 0.9f, stiffness = Spring.StiffnessMedium)) }
                        }
                    },
                    onDragCancel = {
                        scope.launch { swipeX.animateTo(0f, spring(dampingRatio = 0.9f, stiffness = Spring.StiffnessMedium)) }
                    },
                    onHorizontalDrag = { change, amount ->
                        change.consume()
                        scope.launch { swipeX.snapTo(swipeX.value + amount) }
                    },
                )
            },
        contentAlignment = Alignment.Center,
    ) {
        ToastCard(entry = entry, hazeState = hazeState, onDismiss = { entry.leaving = true })
    }
}

@Composable
private fun ToastCard(entry: ToastEntry, hazeState: HazeState?, onDismiss: () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    val (iconRes, accent) = when (entry.kind) {
        ToastKind.SUCCESS -> R.drawable.ic_check_circle to scheme.primary
        ToastKind.INFO -> R.drawable.ic_info to scheme.tertiary
        ToastKind.ERROR -> R.drawable.ic_warning to scheme.error
    }
    val row: @Composable () -> Unit = {
        Row(
            Modifier.fillMaxWidth().padding(start = 12.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconBadge(icon = iconRes, container = accent.copy(alpha = 0.15f), content = accent, size = 36.dp)
            Spacer(Modifier.width(12.dp))
            Text(
                entry.message,
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            IconButton(onClick = onDismiss, modifier = Modifier.size(48.dp)) {
                Icon(painterResource(R.drawable.ic_close), "Dismiss", Modifier.size(20.dp))
            }
        }
    }
    val liveRegion = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
    if (hazeState != null && liquidGlassCapable()) {
        LiquidGlassSurface(
            shape = CircleShape,
            modifier = Modifier.heightIn(min = 56.dp).then(liveRegion),
            hazeState = hazeState,
            // Mostly clear glass with just enough tint to read (BLOO toast tint).
            tint = scheme.surface.copy(alpha = 0.16f),
            contentColor = scheme.onSurface,
            contentDescription = entry.message,
        ) { row() }
    } else {
        Surface(
            shape = CircleShape,
            color = scheme.surfaceContainerHigh,
            contentColor = scheme.onSurface,
            modifier = Modifier.heightIn(min = 56.dp).then(liveRegion),
        ) { row() }
    }
}
