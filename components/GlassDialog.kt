package com.example.app.ui.components

/**
 * Shared component from the build-android-material3 skill (ServerReset/build-good-android-apps).
 * Vendor-copy into your app: change the package line; depends on
 * LiquidGlass.kt (LiquidGlassSurface/LocalGlassHazeState/liquidGlassCapable)
 * from the same components folder. Ported from BLOO GlassAlertDialog/
 * DsDialogCard + DialogMotion (ServerReset/Bloo): dialogs register as
 * entries on an app-root DialogHost and DialogLayer draws them in the
 * app's own window with BLOO's pop enter/exit (rise from below screen,
 * lift-and-retreat), stepped scrim, back handling, and keyboard focus;
 * reduced motion snaps. While a ModalBottomSheet window is open the host
 * count is non-zero and dialogs fall back to a platform Dialog so they
 * stack above the sheet. GlassSheetShell applies the same shell pattern
 * to ModalBottomSheet content (transparent container + glass surface).
 */

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.isTraversalGroup
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.traversalIndex
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import dev.chrisbanes.haze.HazeState

/**
 * BLOO's glass dialog shell (`GlassAlertDialog`/`DsDialogCard` in
 * ServerReset/Bloo): one elevated card per the M3 basic-dialog layout,
 * not AlertDialog's slots (which render as disconnected clipped boxes).
 * Glass on: a [LiquidGlassSurface] over the live app at BLOO's TabTint;
 * glass off: the same card as an opaque Surface. Body scrolls past 90%
 * of the screen height with a thin scrollbar; buttons stack full-width.
 */
@Composable
fun GlassAlertDialog(
    onDismissRequest: () -> Unit,
    title: String,
    text: @Composable ColumnScope.() -> Unit,
    buttons: @Composable ColumnScope.() -> Unit,
    icon: (@Composable () -> Unit)? = null,
    titleTrailing: (@Composable () -> Unit)? = null,
) {
    val colors = MaterialTheme.colorScheme
    val card: @Composable () -> Unit = {
        DialogCardContent(icon = icon, title = title, titleTrailing = titleTrailing, text = text, buttons = buttons)
    }
    // BLOO dialog layer: when the app root provides a host, this dialog is
    // drawn by DialogLayer in the app's own window (pop in/out, scrim,
    // back, focus), not a platform window. The platform Dialog below is
    // the no-host fallback (previews, secondary windows).
    val host = LocalDialogHost.current
    if (host != null && host.sheetWindowsOpen == 0) {
        val entry = remember { DialogEntry() }
        SideEffect {
            entry.onDismiss = onDismissRequest
            entry.content = card
        }
        DisposableEffect(entry) {
            host.entries.add(entry)
            onDispose { entry.leaving = true }
        }
        return
    }
    Dialog(
        onDismissRequest = onDismissRequest,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        val glassState = LocalGlassHazeState.current
        val shellModifier = Modifier.padding(horizontal = 16.dp).widthIn(max = 640.dp).fillMaxWidth()
        if (glassState != null && liquidGlassCapable()) {
            LiquidGlassSurface(
                shape = MaterialTheme.shapes.extraLarge,
                modifier = shellModifier,
                hazeState = glassState,
                tint = colors.surfaceContainerHigh.copy(alpha = 0.97f),
                contentColor = colors.onSurface,
            ) { card() }
        } else {
            androidx.compose.material3.Surface(
                shape = MaterialTheme.shapes.extraLarge,
                color = colors.surfaceContainerHigh,
                modifier = shellModifier,
            ) { card() }
        }
    }
}

@Composable
private fun DialogCardContent(
    icon: (@Composable () -> Unit)?,
    title: String,
    titleTrailing: (@Composable () -> Unit)?,
    text: @Composable ColumnScope.() -> Unit,
    buttons: @Composable ColumnScope.() -> Unit,
) {
    val screenHDp = with(LocalDensity.current) { LocalWindowInfo.current.containerSize.height.toDp() }
    val bodyScroll = rememberScrollState()
    Column(
        Modifier
            .animateContentSize(
                if (LocalReduceMotion.current) androidx.compose.animation.core.tween(1)
                else spring(dampingRatio = 0.9f, stiffness = Spring.StiffnessMediumLow),
            )
            .heightIn(max = screenHDp * 0.9f)
            .padding(24.dp),
    ) {
        if (icon != null) {
            icon()
            Spacer(Modifier.height(16.dp))
        }
        Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
            Text(
                title,
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.weight(1f),
            )
            titleTrailing?.invoke()
        }
        Spacer(Modifier.height(8.dp))
        Column(
            // fill = false: wrap the body while it fits, take only the leftover (and scroll) once capped.
            Modifier.weight(1f, fill = false).verticalScroll(bodyScroll).dialogScrollbar(bodyScroll),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            content = text,
        )
        Spacer(Modifier.height(16.dp))
        Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp), content = buttons)
    }
}

/** A thin scrollbar on a dialog body, shown only while there is more to scroll (BLOO). */
@Composable
private fun Modifier.dialogScrollbar(state: ScrollState): Modifier {
    val thumb = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
    return drawWithContent {
        drawContent()
        val max = state.maxValue
        if (max <= 0) return@drawWithContent
        val trackH = size.height
        val contentH = trackH + max
        val w = 4.dp.toPx()
        val thumbH = (trackH * (trackH / contentH)).coerceIn(24.dp.toPx().coerceAtMost(trackH), trackH)
        val y = (trackH - thumbH) * (state.value.toFloat() / max).coerceIn(0f, 1f)
        drawRoundRect(
            color = thumb,
            topLeft = Offset(size.width - w - 3.dp.toPx(), y),
            size = Size(w, thumbH),
            cornerRadius = CornerRadius(w / 2f),
        )
    }
}

/**
 * Glass shell for a [androidx.compose.material3.ModalBottomSheet] (BLOO
 * GlassSurface-shell pattern): pair with a transparent sheet container
 * color so the liquid glass surface defines the sheet, top corners
 * rounded to the sheet shape. Falls back to an opaque Surface at the
 * same shape when glass is off or unavailable. Drag-to-dismiss is the
 * sheet's own; the shell is ordinary content inside it.
 */
@Composable
fun GlassSheetShell(
    hazeState: dev.chrisbanes.haze.HazeState?,
    fallbackColor: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val shape = androidx.compose.foundation.shape.RoundedCornerShape(
        topStart = 28.dp, topEnd = 28.dp, bottomStart = 0.dp, bottomEnd = 0.dp,
    )
    if (hazeState != null && liquidGlassCapable()) {
        LiquidGlassSurface(
            shape = shape,
            modifier = modifier,
            hazeState = hazeState,
            tint = fallbackColor.copy(alpha = 0.97f),
            contentColor = colors.onSurface,
        ) { content() }
    } else {
        androidx.compose.material3.Surface(shape = shape, color = fallbackColor, modifier = modifier) {
            content()
        }
    }
}

// --- BLOO dialog layer (DialogMotion.kt): every dialog drawn by one host in
// the app's own window, with the app's one pop motion in and out. ---

/** How dark the page behind a dialog gets once the dialog is fully up (BLOO DialogScrimAlpha). */
internal const val DialogScrimAlpha = 0.34f

/** One open dialog; [GlassAlertDialog] hands up its content on every recomposition, so it stays live. */
@Stable
class DialogEntry {
    var content by mutableStateOf<@Composable () -> Unit>({})
    var onDismiss by mutableStateOf({})

    /** True once the caller has stopped showing it; the layer plays the exit, then drops it. */
    var leaving by mutableStateOf(false)
}

/** Where every dialog is drawn: one layer in the app's own window, above everything, not a platform window each. */
@Stable
class DialogHost(val hazeState: HazeState) {
    val entries = mutableStateListOf<DialogEntry>()
    /**
     * How many ModalBottomSheet windows are currently open. M3 sheets live in
     * their own platform windows ABOVE this activity-window layer, so a layer
     * dialog opened from a sheet would render hidden underneath it; while
     * this is non-zero, GlassAlertDialog falls back to a platform Dialog
     * (which stacks above the sheet). Sheets increment/decrement on
     * compose/dispose.
     */
    var sheetWindowsOpen by mutableStateOf(0)
}

val LocalDialogHost = staticCompositionLocalOf<DialogHost?> { null }

/** Draws every open dialog, oldest first. Put it last in the app's root so it covers everything. */
@Composable
fun DialogLayer(host: DialogHost) {
    host.entries.forEachIndexed { index, entry ->
        key(entry) {
            DialogEntryView(host, entry, isTop = index == host.entries.lastIndex)
        }
    }
}

@Composable
private fun DialogEntryView(host: DialogHost, entry: DialogEntry, isTop: Boolean) {
    val progress = rememberPop(entry.leaving) { host.entries.remove(entry) }
    BackHandler(enabled = isTop && !entry.leaving) { entry.onDismiss() }

    val scheme = MaterialTheme.colorScheme
    // Keyboard focus moves into the dialog as it opens, so Tab and Enter work on it and not on the page behind.
    val cardFocus = remember { FocusRequester() }
    // Only with a physical keyboard attached: on a touch-only phone it would take focus from a field about to autofocus.
    val hasKeyboard = LocalConfiguration.current.keyboard != android.content.res.Configuration.KEYBOARD_NOKEYS
    LaunchedEffect(entry) { if (hasKeyboard) runCatching { cardFocus.requestFocus() } }
    val screenHeightPx = LocalWindowInfo.current.containerSize.height.toFloat()
    Box(
        Modifier.fillMaxSize()
            // A screen reader reads the dialog first, ahead of the page it covers.
            .semantics { isTraversalGroup = true; traversalIndex = -1f }
            // A leaving dialog swallows touches, so a second tap cannot land on what it covers.
            .then(
                if (entry.leaving) {
                    Modifier.pointerInput(Unit) {
                        awaitPointerEventScope { while (true) awaitPointerEvent().changes.forEach { it.consume() } }
                    }
                } else {
                    Modifier
                },
            ),
    ) {
        // The page behind, dimmed in step with the card; tapping it dismisses.
        Box(
            Modifier.fillMaxSize()
                .drawBehind { drawRect(Color.Black, alpha = DialogScrimAlpha * progress.value.coerceIn(0f, 1f)) }
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClickLabel = "Close dialog",
                    role = Role.Button,
                ) {
                    if (!entry.leaving) entry.onDismiss()
                },
        )
        Box(Modifier.fillMaxSize().systemBarsPadding().imePadding(), contentAlignment = Alignment.Center) {
            val shellModifier = Modifier.padding(horizontal = 16.dp).widthIn(max = 640.dp).fillMaxWidth()
                .focusRequester(cardFocus)
                .focusable()
                // Rises from below the screen (BLOO pop).
                .popGraphics(progress = { progress.value }, fromY = { screenHeightPx })
                // Swallows taps on the card so they do not fall through to the scrim.
                .pointerInput(Unit) { detectTapGestures { } }
            val glassState = LocalGlassHazeState.current
            if (glassState != null && liquidGlassCapable()) {
                LiquidGlassSurface(
                    shape = MaterialTheme.shapes.extraLarge,
                    modifier = shellModifier,
                    hazeState = host.hazeState,
                    // BLOO DialogVeil where blur is available; frosted either way so text reads.
                    tint = scheme.surfaceContainerHigh.copy(alpha = 0.86f),
                    contentColor = scheme.onSurface,
                ) { entry.content() }
            } else {
                androidx.compose.material3.Surface(
                    shape = MaterialTheme.shapes.extraLarge,
                    color = scheme.surfaceContainerHigh,
                    modifier = shellModifier,
                ) { entry.content() }
            }
        }
    }
}

// --- BLOO pop motion (PopMotion.kt): the app's one enter/exit for surfaces
// over everything. Enter: floatingSpring (damping 0.6, stiffness 200);
// exit: anticipatory lift to 1.06, then retreat on a gentle spring.
// Reduced motion: snap straight to each end state. ---

private val PopEnterSpec = spring<Float>(dampingRatio = 0.6f, stiffness = 200f)
private val PopLiftSpec = spring<Float>(dampingRatio = 0.6f, stiffness = 200f)
private val PopExitSpec = spring<Float>(dampingRatio = 0.9f, stiffness = Spring.StiffnessMediumLow)

@Composable
private fun rememberPop(leaving: Boolean, onGone: () -> Unit): Animatable<Float, AnimationVector1D> {
    val progress = remember { Animatable(0f) }
    val gone by rememberUpdatedState(onGone)
    val reduce by rememberUpdatedState(LocalReduceMotion.current)
    LaunchedEffect(Unit) {
        if (reduce) progress.snapTo(1f) else progress.animateTo(1f, PopEnterSpec)
    }
    LaunchedEffect(leaving) {
        if (!leaving) return@LaunchedEffect
        if (reduce) {
            progress.snapTo(0f)
        } else {
            progress.animateTo(1.06f, PopLiftSpec)
            progress.animateTo(0f, PopExitSpec)
        }
        gone()
    }
    return progress
}

/** Scale at pop [progress]: grows from [minScale] to 1 over the first stretch (pure, tested). */
internal fun popScaleFor(progress: Float, minScale: Float = 0.94f): Float =
    minScale + (1f - minScale) * progress.coerceIn(0f, 1f)

/** Alpha at pop [progress]: fades in [alphaGain] times faster than the travel (pure, tested). */
internal fun popAlphaFor(progress: Float, alphaGain: Float = 4f): Float =
    (progress * alphaGain).coerceIn(0f, 1f)

/**
 * Draws a surface at pop [progress]: it travels from [fromY] px away (below
 * the screen) to its own place, grows from 0.94 and fades in quickly. All
 * read in the layer block, so the animation never recomposes anything.
 */
private fun Modifier.popGraphics(
    progress: () -> Float,
    fromY: () -> Float,
): Modifier = graphicsLayer {
    val p = progress()
    translationY = fromY() * (1f - p)
    val s = popScaleFor(p)
    scaleX = s
    scaleY = s
    alpha = popAlphaFor(p)
}
