package com.lordreset.fnb58.ui.components

import com.lordreset.fnb58.ui.theme.StudioShape

import android.os.Build
import androidx.annotation.DrawableRes
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.FlowRowScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.geometry.Size
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.material3.toPath
import androidx.compose.material3.MaterialShapes
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.animation.animateColorAsState
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState
import kotlinx.coroutines.launch

/*
 * The liquid glass kit: one host, one panel, one press, one set of tones.
 *
 * Where glass goes: on what FLOATS (bars, controls over media, menus, sheets,
 * live pills). Content stays on Material 3 Expressive tonal surfaces. Glass on
 * glass is never sampled twice: a control inside a panel becomes a thin fill.
 *
 * Two looks, one API. With glass on, floating parts are liquid glass. With it
 * off (or on hardware that cannot bend light) they are solid Material 3
 * Expressive parts: tonal colour, connected groups, corners that change under
 * the finger. It is never glass with the glass taken out. Ask [glassOn].
 */

/** How much of itself a piece of glass shows. Pick by what has to be read on it. */
enum class GlassTone {
    /** Nearly clear: icons only, over calm content. */
    CLEAR,

    /** The default for bars and controls: labels stay legible over anything. */
    REGULAR,

    /** Menus, sheets, popovers: paragraphs can sit on it. */
    THICK,

    /** The one primary action: glass dyed with the accent. */
    PROMINENT,

    /** A second voice beside the primary one: the orb next to a tab bar, a highlight. */
    ACCENT,

    /** A destructive action. */
    DANGER,
}

/**
 * How clear a tone may get, whatever clarity the user chose, and how much dye
 * it carries. Bars hold short bold labels and may be clear; menus and sheets
 * hold sentences and may not. The bend at the edge is the same for all.
 */
data class GlassSpec(val ceiling: Float, val dye: Float = 0f)

/** The kit's single table of tones: pure, tested for legibility. */
fun glassSpec(tone: GlassTone, dark: Boolean) : GlassSpec = glassSpecBackend(tone = tone, dark = dark)

/** Shared geometry so every glass control lines up with every other. */
object GlassMetrics {
    val Control = Space.Broad
    val Bar = Space.Vast
    val Gap = Space.Small
    val Edge = Space.Roomy
    val PanelRadius = Space.Gap

    /** What a round Material button tightens to while it is held. */
    val PressCorner = Space.Trim
    val Icon = Space.Loose
}

/**
 * The one place the chrome's sizes and fades live. Every page takes its bottom
 * padding and its backing from here, so no page can drift from the others.
 */
object GlassChrome {
    /** Room the page keeps clear for the bottom bars: the mini player and tab bar, or the shorter pair. */
    fun bottomReserve(tab: Int, wide: Boolean): Dp = when {
        wide -> 120.dp
        tab == 1 || tab == 4 -> 112.dp
        else -> 184.dp
    }

    /** How far the bottom fade climbs above the bars, counted from the bottom of the window. */
    fun bottomFade(tab: Int, wide: Boolean): Dp = bottomReserve(tab, wide) + 26.dp

    /** Solid behind the title, then gone: a title must win over whatever scrolls under it. */
    fun topScrim(surface: Color, veil: Float): Brush = Brush.verticalGradient(
        0f to surface.copy(alpha = 0.98f * veil), 0.8f to surface.copy(alpha = 0.97f * veil), 1f to surface.copy(alpha = 0f),
    )
}

val GlassPill = RoundedCornerShape(StudioShape.Pill)
val GlassPanelShape = RoundedCornerShape(GlassMetrics.PanelRadius)

/** True inside a [GlassPanel]: nested controls draw a fill, not a second lens. */
val LocalInsideGlass = staticCompositionLocalOf { false }

/** The app's liquid glass setting. Off = Material 3 Expressive floating parts. Provided by [GlassHost]. */
val LocalGlassEnabled = compositionLocalOf { true }

/** Whether floating parts here are glass. When false, draw the Material 3 Expressive version. */
@Composable
fun glassOn(): Boolean = LocalGlassEnabled.current && LocalGlassHazeState.current != null &&
    LocalPowerTier.current != PowerTier.FLAT && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S

/** A corner part way between two others. */
private data class MixCorner(val from: CornerSize, val to: Dp, val f: Float) : CornerSize {
    override fun toPx(shapeSize: Size, density: Density): Float {
        val most = shapeSize.minDimension / 2f
        val a = from.toPx(shapeSize, density).coerceAtMost(most)
        val b = with(density) { to.toPx() }.coerceAtMost(most)
        return (a + (b - a) * f).coerceIn(0f, most)
    }
}

/** This shape with every corner [f] of the way to [corner]: the M3 Expressive press. */
fun RoundedCornerShape.towards(corner: Dp, f: Float): RoundedCornerShape =
    if (kotlin.math.abs(f) < 0.002f) this
    else RoundedCornerShape(MixCorner(topStart, corner, f), MixCorner(topEnd, corner, f), MixCorner(bottomEnd, corner, f), MixCorner(bottomStart, corner, f))

@Composable
internal fun isDarkSurface(): Boolean = MaterialTheme.colorScheme.surface.luminance() < 0.5f

/** The kit's settle spring, or no motion at all when motion is reduced. */
@Composable
fun <T> liquidSpring(
    damping: Float = 0.68f,
    stiffness: Float = Spring.StiffnessMediumLow,
): FiniteAnimationSpec<T> =
    if (LocalReduceMotion.current) snap() else spring(dampingRatio = damping, stiffness = stiffness)

/** One tappable thing on glass. */
data class GlassAction(
    @DrawableRes val icon: Int,
    val label: String,
    val enabled: Boolean = true,
    val badge: Int? = null,
    val onClick: () -> Unit,
)

/** Badge text: capped so it never widens a bar. Pure, tested. */
fun badgeText(count: Int): String = if (count > 99) "99+" else count.toString()

/**
 * The press. On glass, jelly: it swells towards the finger, lights up where it
 * was touched and wobbles as it settles. On Material, a state layer and a
 * small squeeze (the corners are the caller's to morph). Nothing is recomposed
 * per frame.
 */
@Composable
fun Modifier.liquidPress(interaction: MutableInteractionSource, shape: Shape, grow: Float = 0.06f,) : Modifier = liquidPressBackend(interaction = interaction, shape = shape, grow = grow)

/** The colours a tone resolves to in the current theme. */
@Composable
internal fun glassColors(tone: GlassTone) : Pair<Color, Color> = glassColorsBackend(tone = tone)

/** What a tone is in solid Material 3 Expressive: things you press are tonal, things that hold other things are surfaces. */
@Composable
internal fun expressiveColors(tone: GlassTone, tappable: Boolean, nested: Boolean) : Pair<Color, Color> = expressiveColorsBackend(tone = tone, tappable = tappable, nested = nested)

/**
 * The kit's one glass surface. Every bar, control, menu and sheet is this
 * panel at a different [tone] and [shape], so they always match. When
 * [glassOn] is false it is a solid Material 3 Expressive container instead,
 * whose corners tighten under the finger.
 */
/**
 * What a glass surface is for. Each role is one shape and one tone, so a screen
 * says the job ("a thick pill") and the look comes from here.
 */
/** A glass look: a shape and a tone. Roles are the named looks; [glass] builds one from values that only exist at runtime. */
interface GlassStyle {
    val shape: RoundedCornerShape
    val tone: GlassTone
}

/** A glass look built at runtime, for a surface whose shape or tone comes from state. */
private class RuntimeGlass(override val shape: RoundedCornerShape, override val tone: GlassTone) : GlassStyle

/** A glass look from a shape and a tone that are only known while the screen runs. */
fun glass(shape: RoundedCornerShape, tone: GlassTone = GlassTone.REGULAR): GlassStyle = RuntimeGlass(shape, tone)

enum class GlassRole(override val shape: RoundedCornerShape, override val tone: GlassTone) : GlassStyle {
    /** A pill: the default floating control, a tab, a chip, a small action. */
    PILL(GlassPill, GlassTone.REGULAR),
    PILL_THICK(GlassPill, GlassTone.THICK),
    PILL_PROMINENT(GlassPill, GlassTone.PROMINENT),
    PILL_ACCENT(GlassPill, GlassTone.ACCENT),
    PILL_DANGER(GlassPill, GlassTone.DANGER),
    PILL_CLEAR(GlassPill, GlassTone.CLEAR),
    /** A panel: a card-sized glass surface. */
    PANEL(GlassPanelShape, GlassTone.REGULAR),
    PANEL_THICK(GlassPanelShape, GlassTone.THICK),
    PANEL_PROMINENT(GlassPanelShape, GlassTone.PROMINENT),
    /** A hero block on a screen. */
    HERO(RoundedCornerShape(StudioShape.Huge), GlassTone.THICK),
    /** A showcase block: the biggest panel in a screen. */
    SHOWCASE(RoundedCornerShape(StudioShape.Showcase), GlassTone.THICK),
    /** A sheet that rises from an edge. */
    SHEET(RoundedCornerShape(StudioShape.Sheet), GlassTone.REGULAR),
    /** A tile in a grid or a row of tiles. */
    TILE(RoundedCornerShape(StudioShape.Glance), GlassTone.REGULAR),
    /** A navigation drawer or rail. */
    DRAWER(RoundedCornerShape(StudioShape.Drawer), GlassTone.REGULAR),
    /** A dialog. */
    DIALOG(RoundedCornerShape(StudioShape.Dialog), GlassTone.THICK),
    /** A popover or a menu. */
    POPOVER(RoundedCornerShape(StudioShape.Big), GlassTone.THICK),
}

/** A glass surface for a [GlassRole]. */
@Composable
fun GlassPanel(style: GlassStyle, modifier: Modifier = Modifier, elevation: Dp = Space.Compact, onClick: (() -> Unit)? = null, enabled: Boolean = true, contentDescription: String? = null, contentAlignment: Alignment = Alignment.Center, content: @Composable BoxScope.() -> Unit) = GlassPanel(modifier = modifier, shape = style.shape, tone = style.tone, elevation = elevation, onClick = onClick, enabled = enabled, contentDescription = contentDescription, contentAlignment = contentAlignment, content = content)  @Composable fun GlassPanel(modifier: Modifier = Modifier, shape: RoundedCornerShape = GlassPanelShape, tone: GlassTone = GlassTone.REGULAR, elevation: Dp = Space.Compact, onClick: (() -> Unit)? = null, enabled: Boolean = true, role: Role = Role.Button, contentDescription: String? = null, contentAlignment: Alignment = Alignment.Center, interactionSource: MutableInteractionSource? = null, content: @Composable BoxScope.() -> Unit) = GlassPanelBackend(modifier = modifier, shape = shape, tone = tone, elevation = elevation, onClick = onClick, enabled = enabled, role = role, contentDescription = contentDescription, contentAlignment = contentAlignment, interactionSource = interactionSource, content = content)

/** Opaque colour a veil resolves to over [backdrop]: what text is actually read against. Pure, tested. */
fun veilOver(veil: Color, backdrop: Color): Color = veil.compositeOver(backdrop)

// ---- Host and overlays --------------------------------------------------------

@Stable
class GlassOverlayEntry internal constructor(internal val modal: Boolean) {
    internal var content by mutableStateOf<@Composable BoxScope.() -> Unit>({})
}

/** What floats above the app: menus, sheets, banners, drawn in the app's own window so glass can bend it. */
@Stable
class GlassOverlayHostState {
    internal val entries = mutableStateListOf<GlassOverlayEntry>()

    /** True while something modal is up: the page behind then leaves the accessibility tree. */
    val modalOpen: Boolean get() = entries.any { it.modal }
}

val LocalGlassOverlayHost = staticCompositionLocalOf<GlassOverlayHostState?> { null }

/**
 * The app root for glass. [content] is what gets refracted; [chrome] (bars,
 * floating buttons) sits over it and refracts it; overlays go over both.
 *
 * Layers have rising haze z-indices, and Haze only lets a piece of glass
 * sample sources BELOW the one it lives in, so glass used inside [content]
 * bends the backdrop, chrome bends the content, and overlays bend everything.
 */
@Composable
fun GlassHost(modifier: Modifier = Modifier, glassEnabled: Boolean = true, settings: GlassSettings = GlassSettings(), backdrop: @Composable () -> Unit = { AuroraBackdrop() }, chrome: @Composable BoxScope.() -> Unit = {}, content: @Composable BoxScope.() -> Unit) = GlassHostBackend(modifier = modifier, glassEnabled = glassEnabled, settings = settings, backdrop = backdrop, chrome = chrome, content = content)

/**
 * Puts [content] in the overlay layer for as long as this call is composed.
 * Without a [GlassHost] above it, it draws in place.
 */
@Composable
fun GlassOverlay(modal: Boolean = false, content: @Composable BoxScope.() -> Unit) = GlassOverlayBackend(modal = modal, content = content)

/**
 * Keeps an overlay composed until its exit has played. [content] receives the
 * 0..1 progress (it may pass 1 a little on the way in).
 */
@Composable
fun GlassPresence(visible: Boolean, modal: Boolean = false, enter: AnimationSpec<Float> = motion(Feel.STANDARD), exit: AnimationSpec<Float> = motion(Feel.QUICK), content: @Composable BoxScope.(progress: State<Float>) -> Unit) = GlassPresenceBackend(visible = visible, modal = modal, enter = enter, exit = exit, content = content)

/** Dims the page behind a modal and closes it on tap. */
@Composable
internal fun BoxScope.GlassScrim(progress: State<Float>, strength: Float = 0.32f, onDismiss: () -> Unit) = GlassScrimBackend(progress = progress, strength = strength, onDismiss = onDismiss)

/** Colour fields and big soft shapes in the theme's own hues: something worth refracting behind a page. */
@Composable
fun AuroraBackdrop(modifier: Modifier = Modifier, strength: Float = 1f) = AuroraBackdropBackend(modifier = modifier, strength = strength)

/** A hairline between glass rows. */
@Composable
internal fun GlassDivider(modifier: Modifier = Modifier) = GlassDividerBackend(modifier = modifier)

/** Only used where a border is wanted on a solid surface beside glass. */
@Composable
internal fun Modifier.hairline(shape: Shape): Modifier =
    border(Space.Hairline, MaterialTheme.colorScheme.outlineVariant, shape)

/** The [HazeState] in scope, for callers mixing the kit with [LiquidGlassSurface]. */
@Composable
fun currentGlassHaze(): HazeState? = LocalGlassHazeState.current

// ---- Large type ---------------------------------------------------------------

/** Type at 150% or more: rows that pair a label with controls should stack. */
@Composable
fun isLargeType(): Boolean = LocalDensity.current.fontScale >= 1.5f

/**
 * Stops type growing past [max] inside a bar whose height is fixed. Only for
 * labels that sit beside an icon and carry a spoken name; never for content.
 */
@Composable
fun CappedType(max: Float = 1.3f, content: @Composable () -> Unit) = CappedTypeBackend(max = max, content = content)

/** A label and its value at opposite ends; the value drops to its own line when both no longer fit. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SpreadRow(modifier: Modifier = Modifier, content: @Composable FlowRowScope.() -> Unit) = SpreadRowBackend(modifier = modifier, content = content)

/** Two or more buttons side by side, or stacked full width once type is large. */
@Composable
fun ButtonPair(modifier: Modifier = Modifier, first: @Composable (Modifier) -> Unit, second: @Composable (Modifier) -> Unit) = ButtonPairBackend(modifier = modifier, first = first, second = second)

/**
 * Softens the page into its own background behind bottom bars, so no slice of
 * text shows between two pieces of glass. Put it first in [GlassHost]'s chrome.
 */
@Composable
fun BoxScope.GlassEdgeFade(height: Dp, modifier: Modifier = Modifier) = GlassEdgeFadeBackend(height = height, modifier = modifier)

// ---- Dragging -------------------------------------------------------------------

/**
 * A number a finger moves and a spring settles. Each drag step lands at once:
 * an [Animatable] would need a coroutine per step, and a step that ran late
 * would cancel the release animation, leaving the gesture half done.
 */
@Stable
class DragSpring(initial: Float, private val scope: kotlinx.coroutines.CoroutineScope) {
    var value by mutableFloatStateOf(initial)
        private set
    var velocity by mutableFloatStateOf(0f)
        private set
    var target by mutableFloatStateOf(initial)
        private set
    private var settling: kotlinx.coroutines.Job? = null

    fun dragBy(delta: Float, min: Float = Float.NEGATIVE_INFINITY, max: Float = Float.POSITIVE_INFINITY) {
        settling?.cancel()
        velocity = 0f
        value = (value + delta).coerceIn(min, max)
        target = value
    }

    /** Springs to [to], then calls [after] unless another drag took over. */
    fun settle(to: Float, spec: AnimationSpec<Float>, after: () -> Unit = {}) {
        settling?.cancel()
        target = to
        settling = scope.launch {
            animate(value, to, velocity, spec) { v, speed -> value = v; velocity = speed }
            velocity = 0f
            after()
        }
    }
}

@Composable
fun rememberDragSpring(initial: Float, vararg keys: Any?) : DragSpring = rememberDragSpringBackend(initial = initial, *keys)

// Backends: the bodies behind the one-line presets above.

@Composable
internal fun glassColorsBackend(tone: GlassTone) : Pair<Color, Color> {
    val c = MaterialTheme.colorScheme
    return when (tone) {
        GlassTone.PROMINENT -> c.primary to c.onPrimary
        GlassTone.ACCENT -> c.tertiaryContainer to c.onTertiaryContainer
        GlassTone.DANGER -> c.error to c.onError
        // BLOO's glassTint: next to nothing, so what you see is the glass and not a tint.
        else -> (if (isDarkSurface()) Color.White.copy(alpha = 0.02f) else c.surfaceContainer.copy(alpha = 0.06f)) to c.onSurface
    }
}

@Composable
internal fun expressiveColorsBackend(tone: GlassTone, tappable: Boolean, nested: Boolean) : Pair<Color, Color> {
    val c = MaterialTheme.colorScheme
    return when {
        tone == GlassTone.PROMINENT || tone == GlassTone.DANGER || tone == GlassTone.ACCENT -> glassColors(tone)
        tappable -> c.secondaryContainer to c.onSecondaryContainer
        nested -> c.surfaceContainerHighest to c.onSurface
        else -> c.surfaceContainerHigh to c.onSurface
    }
}

@Composable
fun GlassPanelBackend(modifier: Modifier, shape: RoundedCornerShape, tone: GlassTone, elevation: Dp, onClick: (() -> Unit)?, enabled: Boolean, role: Role, contentDescription: String?, contentAlignment: Alignment, interactionSource: MutableInteractionSource?, content: @Composable BoxScope.() -> Unit) {
    val dark = isDarkSurface()
    val nested = LocalInsideGlass.current
    val glass = glassOn()
    val (fill, ink) = if (glass) glassColors(tone) else expressiveColors(tone, onClick != null, nested)
    val dyed = tone == GlassTone.PROMINENT || tone == GlassTone.DANGER || tone == GlassTone.ACCENT
    val interaction = interactionSource ?: remember { MutableInteractionSource() }
    val focused by interaction.collectIsFocusedAsState()
    val pressed by interaction.collectIsPressedAsState()
    val spec = glassSpec(tone, dark)
    val haze = LocalGlassHazeState.current
    val tier = LocalPowerTier.current
    val lens = glass && !nested
    val dim by animateFloatAsState(if (enabled) 1f else 0.42f, label = "glassEnabled")
    val squeeze by animateFloatAsState(if (pressed && !glass && onClick != null) 1f else 0f, motion(Feel.QUICK), label = "glassSqueeze")
    @Suppress("NAME_SHADOWING") val shape = shape.towards(GlassMetrics.PressCorner, squeeze)
    val veil by animateColorAsState(
        when {
            !glass -> fill
            dyed -> fill.copy(alpha = if (lens) spec.dye else 1f)
            nested -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)
            // Haze only paints its own backing where nothing is behind the glass, so the part that keeps words readable is laid on here.
            tone != GlassTone.CLEAR -> MaterialTheme.colorScheme.surface.copy(alpha = glassBacking(minOf(LocalGlassSettings.current.clarity, spec.ceiling)))
            else -> fill
        },
        label = "glassVeil",
    )
    // Material lifts bars and overlays a little and leaves buttons flat.
    val lift = when {
        nested || elevation == Space.None -> Space.None
        !glass -> if (elevation >= Space.Cozy) minOf(elevation, Space.Cozy) else Space.None
        dark -> elevation
        else -> elevation * 0.8f
    }
    val shade = Color.Black.copy(alpha = if (dark) 0.38f else 0.16f)
    val face = remember(veil, glass) { if (glass) veilSheen(veil) else androidx.compose.ui.graphics.SolidColor(veil) }
    Box(
        modifier
            .graphicsLayer { alpha = dim }
            .then(if (lift == Space.None) Modifier else if (glass) Modifier.glassShadow(shape, shade, Space.Cozy + lift * 0.7f, Space.Hairline + lift * 0.3f) else Modifier.shadow(lift, shape, clip = false, ambientColor = shade, spotColor = shade))
            .then(if (onClick != null) Modifier.liquidPress(interaction, shape) else Modifier.clip(shape))
            .then(
                if (onClick != null) {
                    Modifier
                        .clickable(interaction, indication = null, enabled = enabled, role = role, onClick = onClick)
                        .focusRing(focused, shape)
                } else Modifier,
            )
            .then(
                if (contentDescription != null) {
                    Modifier.semantics { this.contentDescription = contentDescription }
                } else Modifier,
            ),
        contentAlignment = contentAlignment,
    ) {
        if (lens) {
            Box(
                Modifier.matchParentSize().then(
                    // Lean power: the same clarity as a plain blur, no refraction passes.
                    if (tier == PowerTier.CHEAP) Modifier.glassLens(haze!!, shape, glassBlur(spec.ceiling).dp, tier)
                    else Modifier.clip(shape).appGlassEffect(haze!!, shape, spec.ceiling, clear = tone == GlassTone.CLEAR),
                ),
            )
        }
        Box(
            Modifier.matchParentSize().clip(shape).background(face)
                .then(if (!glass || (nested && onClick == null)) Modifier else Modifier.liquidRim(shape, if (dyed) 0.7f else if (nested) 0.5f else 1f)),
        )
        CompositionLocalProvider(
            LocalContentColor provides if (glass && nested && !dyed) LocalContentColor.current else ink,
            LocalInsideGlass provides true,
        ) {
            val halo = LocalHaloType.current
            if (lens && !dyed && halo != null) MaterialTheme(typography = halo) { content() } else content()
        }
    }
}

@Composable
fun GlassHostBackend(modifier: Modifier, glassEnabled: Boolean, settings: GlassSettings, backdrop: @Composable () -> Unit, chrome: @Composable BoxScope.() -> Unit, content: @Composable BoxScope.() -> Unit) {
    val haze = rememberHazeState()
    val overlays = remember { GlassOverlayHostState() }
    CompositionLocalProvider(
        LocalGlassHazeState provides haze,
        LocalGlassOverlayHost provides overlays,
        LocalGlassEnabled provides glassEnabled,
        LocalGlassSettings provides settings,
        // The rim's shimmer follows the phone. One listener for the app, and none when it would not show.
        LocalTilt provides rememberTilt(glassEnabled && !LocalReduceMotion.current && LocalPowerTier.current == PowerTier.LIQUID),
        LocalInsideGlass provides false,
        LocalHaloType provides rememberHaloType(),
        LocalContentColor provides MaterialTheme.colorScheme.onSurface,
    ) {
        Box(modifier.fillMaxSize()) {
            val behind = if (overlays.modalOpen) Modifier.clearAndSetSemantics { } else Modifier
            Box(Modifier.fillMaxSize().then(behind)) {
                Box(Modifier.fillMaxSize().hazeSource(haze, zIndex = 0f)) { backdrop() }
                Box(Modifier.fillMaxSize().hazeSource(haze, zIndex = 1f), content = content)
                Box(Modifier.fillMaxSize().hazeSource(haze, zIndex = 2f), content = chrome)
            }
            overlays.entries.forEach { entry ->
                key(entry) { Box(Modifier.fillMaxSize()) { entry.content(this) } }
            }
        }
    }
}

@Composable
fun GlassOverlayBackend(modal: Boolean, content: @Composable BoxScope.() -> Unit) {
    val host = LocalGlassOverlayHost.current
    if (host == null) {
        Box { content() }
        return
    }
    val entry = remember(host, modal) { GlassOverlayEntry(modal) }
    SideEffect { entry.content = content }
    DisposableEffect(entry) {
        host.entries.add(entry)
        onDispose { host.entries.remove(entry) }
    }
}

@Composable
fun GlassPresenceBackend(visible: Boolean, modal: Boolean, enter: AnimationSpec<Float>, exit: AnimationSpec<Float>, content: @Composable BoxScope.(progress: State<Float>) -> Unit) {
    val progress = remember { Animatable(0f) }
    var present by remember { mutableStateOf(visible) }
    LaunchedEffect(visible) {
        if (visible) {
            present = true
            progress.animateTo(1f, enter)
        } else {
            progress.animateTo(0f, exit)
            present = false
        }
    }
    if (present) GlassOverlay(modal) { content(progress.asState()) }
}

@Composable
fun AuroraBackdropBackend(modifier: Modifier, strength: Float) {
    val c = MaterialTheme.colorScheme
    val dark = isDarkSurface()
    val a = (if (dark) 0.34f else 0.85f) * strength
    val hue = if (dark) listOf(c.primary, c.tertiary, c.secondary)
    else listOf(c.primaryContainer, c.tertiaryContainer, c.secondaryContainer)
    val shapes = listOf(MaterialShapes.Cookie12Sided, MaterialShapes.Clover4Leaf, MaterialShapes.Sunny).map { it.toPath() }
    Box(
        modifier.fillMaxSize().background(c.surface).drawWithCache {
            fun glow(color: Color, x: Float, y: Float, r: Float) = Brush.radialGradient(
                listOf(color.copy(alpha = a), color.copy(alpha = 0f)),
                center = Offset(size.width * x, size.height * y),
                radius = maxOf(1f, size.maxDimension * r),
            )
            val fields = listOf(
                glow(hue[0], 0.05f, 0.02f, 0.50f),
                glow(hue[1], 1.0f, 0.34f, 0.44f),
                glow(hue[2], 0.0f, 0.70f, 0.40f),
                glow(hue[0], 1.0f, 1.0f, 0.42f),
            )
            val big = size.minDimension
            onDrawBehind {
                fields.forEach { drawRect(it) }
                fun motif(i: Int, x: Float, y: Float, d: Float, turn: Float) = withTransform({
                    translate(size.width * x - big * d / 2, size.height * y - big * d / 2)
                    rotate(turn, Offset(big * d / 2, big * d / 2))
                    scale(big * d, big * d, Offset.Zero)
                }) { drawPath(shapes[i], hue[i].copy(alpha = a * if (dark) 0.22f else 0.42f)) }
                motif(0, 0.96f, 0.10f, 0.78f, 12f)
                motif(1, 0.02f, 0.50f, 0.66f, 24f)
                motif(2, 0.92f, 0.86f, 0.72f, 0f)
            }
        },
    )
}

@Composable
internal fun GlassDividerBackend(modifier: Modifier) {
    Box(
        modifier
            .background(LocalContentColor.current.copy(alpha = 0.12f)),
    )
}

@Composable
fun CappedTypeBackend(max: Float, content: @Composable () -> Unit) {
    val d = LocalDensity.current
    CompositionLocalProvider(LocalDensity provides Density(d.density, d.fontScale.coerceAtMost(max)), content = content)
}

@Composable
fun ButtonPairBackend(modifier: Modifier, first: @Composable (Modifier) -> Unit, second: @Composable (Modifier) -> Unit) {
    if (isLargeType()) Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(Space.Small)) { first(Modifier.fillMaxWidth()); second(Modifier.fillMaxWidth()) }
    else Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(Space.Small)) { first(Modifier.weight(1f)); second(Modifier.weight(1f)) }
}

@Composable
fun rememberDragSpringBackend(initial: Float, vararg keys: Any?) : DragSpring {
    val scope = rememberCoroutineScope()
    return remember(*keys) { DragSpring(initial, scope) }
}

// Backends: the bodies behind the one-line presets above.

@Composable
fun Modifier.liquidPressBackend(interaction: MutableInteractionSource, shape: Shape, grow: Float) : Modifier {
    val press = remember { Animatable(0f) }
    var at by remember { mutableStateOf(Offset.Unspecified) }
    val calm = LocalReduceMotion.current
    val glass = glassOn()
    val ink = LocalContentColor.current
    LaunchedEffect(interaction, calm) {
        var back: kotlinx.coroutines.Job? = null
        interaction.interactions.collect {
            when (it) {
                is PressInteraction.Press -> {
                    back?.cancel()
                    at = it.pressPosition
                    // Finishes even when the finger is already gone, so a quick tap still shows.
                    if (calm) press.snapTo(1f) else press.animateTo(1f, Feel.QUICK.spring())
                }
                is PressInteraction.Release, is PressInteraction.Cancel ->
                    back = launch { if (calm) press.snapTo(0f) else press.animateTo(0f, Feel.EXPRESSIVE.spring()) }
            }
        }
    }
    return graphicsLayer {
        val p = press.value
        if (calm || size.width <= 0f) return@graphicsLayer
        // Big panels swell by the same few pixels as a button, not by the same share.
        val share = minOf(grow, Space.Medium.toPx() / size.width)
        // Wide while tall is short, and back: what makes it read as jelly.
        val wobble = (press.velocity / 14f).coerceIn(-1f, 1f) * share * 0.7f
        val dir = if (glass) 1f else -0.5f
        scaleX = 1f + dir * share * p - wobble
        scaleY = 1f + dir * share * p + wobble
        if (glass && at != Offset.Unspecified) {
            val lean = 3.dp.toPx() * p
            translationX = lean * ((at.x / size.width) * 2f - 1f).coerceIn(-1f, 1f)
            translationY = lean * ((at.y / size.height.coerceAtLeast(1f)) * 2f - 1f).coerceIn(-1f, 1f)
        }
    }.clip(shape).drawWithContent {
        drawContent()
        val p = press.value.coerceIn(0f, 1f)
        if (p <= 0.01f) return@drawWithContent
        if (!glass) return@drawWithContent drawRect(ink.copy(alpha = 0.10f * p))
        val centre = if (at == Offset.Unspecified) Offset(size.width / 2, size.height / 2) else at
        drawRect(
            Brush.radialGradient(
                listOf(Color.White.copy(alpha = 0.42f * p), Color.White.copy(alpha = 0.05f * p)),
                center = centre,
                radius = maxOf(size.minDimension, Space.Ledge.toPx()),
            ),
        )
    }
}

@Composable
internal fun BoxScope.GlassScrimBackend(progress: State<Float>, strength: Float, onDismiss: () -> Unit) {
    val scrim = MaterialTheme.colorScheme.scrim
    Box(
        Modifier
            .matchParentSize()
            .graphicsLayer { alpha = progress.value.coerceIn(0f, 1f) }
            .background(scrim.copy(alpha = strength))
            .clickable(remember { MutableInteractionSource() }, indication = null, onClickLabel = "Close", onClick = onDismiss),
    )
}

@Composable
fun BoxScope.GlassEdgeFadeBackend(height: Dp, modifier: Modifier) {
    val c = MaterialTheme.colorScheme.surface
    // Solid on every page: nothing of the scrolled content shows between the bars.
    Box(modifier.align(Alignment.BottomCenter).fillMaxWidth().height(height).background(Brush.verticalGradient(0f to c.copy(alpha = 0f), 0.3f to c, 1f to c)))
}

// Backends: the bodies behind the one-line presets above.

fun glassSpecBackend(tone: GlassTone, dark: Boolean) : GlassSpec = when (tone) {
    GlassTone.CLEAR -> GlassSpec(1f)
    GlassTone.REGULAR -> GlassSpec(if (dark) 0.58f else 0.62f)
    GlassTone.THICK -> GlassSpec(if (dark) 0.24f else 0.36f)
    GlassTone.PROMINENT, GlassTone.DANGER -> GlassSpec(0.9f, 0.80f)
    GlassTone.ACCENT -> GlassSpec(0.9f, 0.62f)
}

@Composable
fun SpreadRowBackend(modifier: Modifier, content: @Composable FlowRowScope.() -> Unit) = FlowRow(
    modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, itemVerticalAlignment = Alignment.CenterVertically, content = content,
)
