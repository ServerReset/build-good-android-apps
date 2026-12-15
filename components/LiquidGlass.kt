package com.example.app.ui.components

/**
 * Shared component from the build-android-material3 skill (ServerReset/build-good-android-apps).
 * Vendor-copy into your app: change the package line, add the Haze 2.0.0 deps
 * (dev.chrisbanes.haze:haze, haze-blur, haze-glass), and apply ONLY to floating
 * elements (toolbars, FABs, pills) — never to content cards.
 * Learned from BLOO (ServerReset/Bloo GlassSurface/GlassRefraction/AppBackdrop):
 * enable HazeFeatureFlags.isPlatformBackdropEnabled at process start and sample
 * HazeInput.Backdrop so glass refracts the actual content behind it.
 * Power tiers (BLOO DeviceStatus/PowerPolicy): battery saver / thermal
 * CRITICAL+ / manual lean -> CHEAP blur; low-tier hardware -> FLAT.
 * LocalGlassFrozen (BLOO InertFrost): provide true during page/pager
 * transitions so glass draws flat (veil+rim) and never re-samples smearing
 * backdrops mid-crossfade. LocalReduceMotion is resolved once at the app
 * root (system Remove animations / Battery Saver hold it on) and gates
 * pulses/springs/rolls. LocalTilt (Tilt.kt): tilt rim sheen on the LIQUID
 * tier only. focusRing (BLOO KeyboardFocus): 2dp keyboard focus outline
 * from the surface interaction source - needed once ripple indications are
 * removed. GlassCardShell: shared glass/opaque card shell for calm content
 * cards. AnimatedCornerShape + collapsedCornerDp: draw-time corner morph
 * for collapsible cards (collapsed pill = half header height).
 */

import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import dev.chrisbanes.haze.ExperimentalHazeApi
import dev.chrisbanes.haze.HazeInput
import dev.chrisbanes.haze.HazePerformanceMode
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.glass.ChromaticAberrationMode
import dev.chrisbanes.haze.glass.GlassOptics
import dev.chrisbanes.haze.glass.GlassStyle
import dev.chrisbanes.haze.glass.OpticalSizeValue
import dev.chrisbanes.haze.glass.RefractionProfile
import dev.chrisbanes.haze.glass.hazeGlass
import dev.chrisbanes.haze.blur.HazeBlurStyle
import dev.chrisbanes.haze.blur.hazeBlur
import dev.chrisbanes.haze.hazeSource

/**
 * Shared backdrop [HazeState] for glass chrome (BLOO's `LocalBackdropHaze` pattern):
 * the app root provides it once glass is enabled; floating elements read it
 * optionally instead of threading a parameter through every screen.
 */
val LocalGlassHazeState = androidx.compose.runtime.staticCompositionLocalOf<dev.chrisbanes.haze.HazeState?> { null }

/**
 * The user's glass choices (BLOO `GlassSettings`/`LocalGlassSettings`):
 * the app root provides it from Appearance settings; the optics read it so
 * backing opacity, blur, displacement, and edge profile interpolate
 * frosty → clear exactly like BLOO.
 */
@androidx.compose.runtime.Immutable
data class GlassSettings(
    /** Ultra glass: no backing, pure refraction, clearest blur, strongest bend. */
    val ultraGlass: Boolean = false,
    /** How clear the backing is, 0 (frosted) to 1 (clear). */
    val clarity: Float = 0.8f,
)

val LocalGlassSettings = androidx.compose.runtime.staticCompositionLocalOf { GlassSettings() }

/** BLOO power-lean tiers (DeviceStatus/PowerPolicy): full refraction, cheap blur, or flat. */
enum class PowerTier { LIQUID, CHEAP, FLAT }

val LocalPowerTier = androidx.compose.runtime.staticCompositionLocalOf { PowerTier.LIQUID }

/**
 * True while a page transition runs: glass draws flat (veil + rim, no
 * backdrop passes) so the outgoing/incoming pages crossfade without
 * re-sampling smearing blurs every frame (BLOO InertFrost). Provided at
 * the app root around tab transitions only.
 */
val LocalGlassFrozen = androidx.compose.runtime.staticCompositionLocalOf { false }

/** Effective tier under a freeze: frozen glass is flat glass. Pure, tested. */
internal fun effectiveTier(tier: PowerTier, frozen: Boolean): PowerTier =
    if (frozen) PowerTier.FLAT else tier

/**
 * True when motion should be calm: the user's Reduce motion switch, held
 * on by Android's Remove animations or Battery Saver (resolved once at
 * the app root by `resolveReduceMotion`; BLOO LocalReduceMotion).
 */
val LocalReduceMotion = androidx.compose.runtime.staticCompositionLocalOf { false }

/** Whether a keyboard focus ring shows: focused and enabled (pure, tested). */
fun focusRingVisible(focused: Boolean, enabled: Boolean = true): Boolean = focused && enabled

/**
 * Keyboard focus ring (BLOO KeyboardFocus ring behaviour): a 2dp outline in
 * [shape] while the control is focused. Ripple removal app-wide otherwise
 * leaves Tab focus invisible; pair with the surface's own interaction
 * source (clickable/toggleable already handle Enter/Space activation).
 */
@Composable
fun Modifier.focusRing(
    focused: Boolean,
    shape: androidx.compose.ui.graphics.Shape,
    enabled: Boolean = true,
    color: androidx.compose.ui.graphics.Color = MaterialTheme.colorScheme.primary,
): Modifier = if (focusRingVisible(focused, enabled)) {
    this.border(2.dp, color, shape)
} else {
    this
}


/** Whether Android's "Remove animations" is on (animator duration scale 0); a synchronous IPC, read at the root and on resume. */
fun systemReduceMotion(context: android.content.Context): Boolean = runCatching {
    val scale = android.provider.Settings.Global.getFloat(
        context.contentResolver,
        android.provider.Settings.Global.ANIMATOR_DURATION_SCALE,
        1f,
    )
    com.lordreset.fnb58.data.systemReduceMotionForScale(scale)
}.getOrDefault(false)

/**
 * Tier for the current device state (BLOO `PowerPolicy.of` + low-tier flat):
 * lean (battery saver, thermal CRITICAL+, or the manual switch) drops
 * refraction to a cheap blur; low-tier hardware or emergency thermals draw
 * glass flat (veil + rim only, no backdrop passes at all).
 */
internal fun tierFor(
    batterySaver: Boolean,
    thermalStatus: Int,
    manualLean: Boolean,
    lowTier: Boolean,
    struggling: Boolean = false,
): PowerTier = when {
    lowTier || struggling -> PowerTier.FLAT
    thermalStatus >= android.os.PowerManager.THERMAL_STATUS_EMERGENCY -> PowerTier.FLAT
    batterySaver || thermalStatus >= android.os.PowerManager.THERMAL_STATUS_CRITICAL || manualLean -> PowerTier.CHEAP
    else -> PowerTier.LIQUID
}

/** BLOO `DeviceStatus.isLowTier`: older/mid-range hardware draws glass flat from the start. */
fun isLowTierDevice(context: android.content.Context): Boolean {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return true
    val am = context.getSystemService(android.content.Context.ACTIVITY_SERVICE) as? android.app.ActivityManager ?: return false
    val info = android.app.ActivityManager.MemoryInfo().also { am.getMemoryInfo(it) }
    val gb = info.totalMem / (1024.0 * 1024 * 1024)
    if (am.isLowRamDevice || gb < 5.5) return true
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
        android.os.Build.VERSION.MEDIA_PERFORMANCE_CLASS >= 12
    ) return false
    return gb < 7.5 || Runtime.getRuntime().availableProcessors() < 8
}

/**
 * Skip drawing a glass surface while it is off-window (BLOO
 * `cullOffscreenDraw`): cheap glass sits on the most numerous nodes, and
 * off-screen ones (scrolled-out pills) should cost no blur passes.
 */
@Composable
fun Modifier.cullOffscreenDraw(): Modifier {
    val windowH = androidx.compose.ui.platform.LocalWindowInfo.current.containerSize.height.toFloat()
    val marginPx = with(androidx.compose.ui.platform.LocalDensity.current) { 48.dp.toPx() }
    var onScreen by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(true) }
    return this
        .onGloballyPositioned { c ->
            val y = c.positionInWindow().y
            val now = y < windowH + marginPx && y + c.size.height > -marginPx
            if (now != onScreen) onScreen = now
        }
        .drawWithContent { if (onScreen) drawContent() }
}

/**
 * Cheap glass for many small floating surfaces (BLOO `appHazeEffect(cheap = true)`):
 * a plain small-radius blur with no grain pass and no refraction — the bend is
 * invisible at chip size but costs extra passes on the most numerous nodes.
 */
@OptIn(ExperimentalHazeApi::class)
@Composable
fun Modifier.cheapGlassEffect(state: HazeState, shape: Shape): Modifier {
    val tier = effectiveTier(LocalPowerTier.current, LocalGlassFrozen.current)
    if (tier == PowerTier.FLAT) return this
    return this.cullOffscreenDraw().hazeBlur(
        input = HazeInput.Backdrop(state),
        style = HazeBlurStyle {
            // BLOO: lean falls back to the cheap card blur (22dp); normal chips keep 14dp.
            blurRadius(if (tier == PowerTier.CHEAP) 22.dp else 14.dp)
            noiseFactor(0f)
        },
        performanceMode = HazePerformanceMode.Performance,
    )
}

/**
 * Liquid glass, BLOO-style (ServerReset/Bloo `GlassSurface`/`GlassRefraction`):
 * the backdrop is marked with [hazeSource]; floating surfaces sample it back
 * through Haze's glass optics — blurred, refracted along the curved edge,
 * colour-split, with a specular rim — under a tint veil with a top-left sheen.
 * Falls back to a flat tinted surface before Android 12 (API 31).
 */
fun liquidGlassCapable(): Boolean = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S

/**
 * BLOO's neutral glass veil ([glassTint] in ServerReset/Bloo): nearly clear
 * when blurred (white 2% in dark, surfaceContainer 6% in light) so the
 * refraction underneath actually shows — a heavy tint (our old 66%) smothers
 * the optics and the glass reads as a flat tinted pill.
 */
@Composable
fun glassVeilTint(): Color {
    val colors = MaterialTheme.colorScheme
    return if (colors.surface.luminance() < 0.5f) Color.White.copy(alpha = 0.02f)
    else colors.surfaceContainer.copy(alpha = 0.06f)
}

@OptIn(ExperimentalHazeApi::class)
@Composable
fun Modifier.liquidGlassEffect(state: HazeState, shape: Shape): Modifier {
    if (shape !is RoundedCornerShape) return this
    val colors = MaterialTheme.colorScheme
    val glass = LocalGlassSettings.current
    val ultra = glass.ultraGlass
    val clarity = if (ultra) 1f else glass.clarity.coerceIn(0f, 1f)
    // BLOO GlassRefraction: backing alpha BackingMax*(1-clarity), blur
    // Frosty(18dp) -> Clear(1.5dp) by clarity; ultra pushes every part of
    // the bend (displacement/edge/fringe/specular) to its ceiling.
    val backing = colors.surface.copy(alpha = 0.9f * (1f - clarity))
    val blur = (18f - (18f - 1.5f) * clarity).dp
    val style = remember(shape, backing, blur, ultra) {
        GlassStyle.clear.then {
            shape(shape)
            backgroundColor(backing)
            optics(
                GlassOptics(
                    refractionStrength = if (ultra) 1f else 0.85f,
                    refractionHeightFraction = 0.35f,
                    refractionDisplacement = if (ultra) 36.dp else 18.dp,
                    depth = OpticalSizeValue.Fixed(1f),
                    blurRadius = OpticalSizeValue.Fixed(blur),
                    refractionFoldStrength = 0f,
                    refractionDetailIntensity = 0.7f,
                    refractionProfile = RefractionProfile.Edge(if (ultra) 30.dp else 16.dp),
                ),
            )
            chromaticAberrationStrength(if (ultra) 1f else 0.4f)
            chromaticAberrationMode(ChromaticAberrationMode.Simple)
            specularIntensity(if (ultra) 1f else 0.7f)
            ambientResponse(0.45f)
            whitePoint(0.05f)
            chromaMultiplier(1.1f)
            contrast(0.04f)
        }
    }
    return this.hazeGlass(
        input = HazeInput.Backdrop(state),
        style = style,
        performanceMode = HazePerformanceMode.Performance,
    )
}

/** Tint veil with BLOO's sheen stops (white light from the top-left), composited as one fill. */
@Composable
private fun veilWithSheen(veil: Color): Brush {
    fun over(sheenAlpha: Float): Color {
        val av = veil.alpha
        val a = sheenAlpha + av * (1f - sheenAlpha)
        if (a <= 0f) return Color.Transparent
        fun ch(v: Float) = (sheenAlpha * 1f + v * av * (1f - sheenAlpha)) / a
        return Color(ch(veil.red), ch(veil.green), ch(veil.blue), a)
    }
    return remember(veil) {
        Brush.linearGradient(
            0f to over(0.09f),
            0.45f to over(0.01f),
            1f to over(0.04f),
            start = Offset.Zero,
            end = Offset.Infinite,
        )
    }
}

/** A soft slanted band of light, [halfWidth] either side of [centre] along the sweep (BLOO sheenBrush). */
private fun sheenBrush(size: Size, centre: Float, halfWidth: Float, peak: Float, light: Color): Brush {
    val clear = light.copy(alpha = 0f)
    // The sweep runs along a direction leaning 0.45 (rise over run), so the
    // band's stripes slant; 0..1 spans the surface corner to corner along it.
    val slant = 0.45f
    val norm = kotlin.math.sqrt(1f + slant * slant)
    val ux = 1f / norm
    val uy = slant / norm
    val extent = size.width * ux + size.height * uy
    return Brush.linearGradient(
        0f to clear,
        (centre - halfWidth).coerceIn(0f, 1f) to clear,
        centre.coerceIn(0f, 1f) to light.copy(alpha = peak),
        (centre + halfWidth).coerceIn(0f, 1f) to clear,
        1f to clear,
        start = Offset.Zero,
        end = Offset(ux * extent, uy * extent),
    )
}

/**
 * Tilt-driven rim sheen (BLOO `liquidRim` sheen strokes): a broad glow and a
 * brighter core stroke the outline, gliding with the held angle. The tilt is
 * read inside the draw cache, so a sample redraws the rim without
 * recomposing anything. Drawn only on the LIQUID tier with motion allowed
 * (null tilt -> this is a no-op and the plain rim border stands alone).
 */
@Composable
private fun Modifier.tiltRimSheen(shape: Shape, dark: Boolean): Modifier {
    val scheme = MaterialTheme.colorScheme
    val motion = effectiveTier(LocalPowerTier.current, LocalGlassFrozen.current) == PowerTier.LIQUID &&
        !LocalReduceMotion.current
    val tilt = if (motion) LocalTilt.current else null
    if (tilt == null) return this
    // White on a dark surface; on a pale one white would vanish, so the light
    // is the theme's own primary there, softened (BLOO SheenLightSoften).
    val light = if (dark) Color.White else scheme.primary
    val soften = if (dark) 1f else 0.8f
    return this.drawWithCache {
        val outline = shape.createOutline(size, layoutDirection, this)
        val centre = sheenCentre(tilt.holdX, tilt.holdY)
        val strength = sheenStrength(glintStrength(tilt.x, tilt.y))
        val glow = sheenBrush(size, centre, 0.40f, 0.40f * soften * strength, light)
        val core = sheenBrush(size, centre, 0.13f, 0.85f * soften * strength, light)
        val line = 1.25.dp.toPx()
        onDrawWithContent {
            drawContent()
            drawOutline(outline, glow, style = Stroke(line * 3f))
            drawOutline(outline, core, style = Stroke(line * 1.5f))
        }
    }
}

/**
 * The one floating-glass surface. With a capable device, a [hazeState] whose
 * sources were marked by [GlassBackdrop], and [liquid] on, the backdrop is
 * refracted through the glass; otherwise it is a flat tinted surface with the
 * same rim, so callers never branch.
 */
@OptIn(ExperimentalHazeApi::class)
@Composable
fun LiquidGlassSurface(
    shape: Shape,
    modifier: Modifier = Modifier,
    hazeState: HazeState? = null,
    liquid: Boolean = true,
    tint: Color = glassVeilTint(),
    contentColor: Color = MaterialTheme.colorScheme.onSurface,
    onClick: (() -> Unit)? = null,
    contentDescription: String? = null,
    content: @Composable BoxScope.() -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val darkTheme = scheme.surface.luminance() < 0.5f
    // BLOO glassEdge rim: frosted rim tinted from onSurface (adapts to light
    // theme; a hardcoded white rim vanished on light backgrounds).
    val rim = Brush.verticalGradient(
        colors = listOf(scheme.onSurface.copy(alpha = 0.45f), scheme.onSurface.copy(alpha = 0.12f)),
    )
    // BLOO glassEdge drop shadow: strong soft shadow in dark, faint contact
    // shadow in light (Shadow.Dark alpha .38 blur 14dp / LightContact .06).
    val shadowColor = Color.Black.copy(alpha = if (darkTheme) 0.38f else 0.06f)
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val focused by interaction.collectIsFocusedAsState()
    val pressScale by androidx.compose.animation.core.animateFloatAsState(
        targetValue = if (pressed) 0.94f else 1f,
        // Reduced motion: settle without the spring (BLOO bouncySprings gate).
        animationSpec = if (LocalReduceMotion.current) {
            androidx.compose.animation.core.tween(120)
        } else {
            androidx.compose.animation.core.spring(
                dampingRatio = 0.55f,
                stiffness = androidx.compose.animation.core.Spring.StiffnessMediumLow,
            )
        },
        label = "glassPressScale",
    )
    val clickableModifier = if (onClick != null) {
        Modifier
            .graphicsLayer {
                scaleX = pressScale
                scaleY = pressScale
            }
            .clip(shape)
            .clickable(
                interactionSource = interaction,
                indication = androidx.compose.material3.ripple(),
                role = Role.Button,
                onClickLabel = contentDescription,
                onClick = onClick,
            )
            .then(
                if (contentDescription != null) {
                    Modifier.semantics { this.contentDescription = contentDescription }
                } else {
                    Modifier
                },
            )
            .focusRing(focused, shape)
    } else {
        Modifier
    }
    Box(
        modifier = modifier
            .shadow(
                elevation = if (darkTheme) 10.dp else 2.dp,
                shape = shape,
                clip = false,
                ambientColor = shadowColor,
                spotColor = shadowColor,
            )
            .clip(shape)
            .border(1.dp, rim, shape)
            .tiltRimSheen(shape, darkTheme)
            .then(clickableModifier),
        contentAlignment = Alignment.Center,
    ) {
        val capable = hazeState != null && liquid && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
        when {
            capable && effectiveTier(LocalPowerTier.current, LocalGlassFrozen.current) == PowerTier.LIQUID -> {
                Box(
                    Modifier
                        .matchParentSize()
                        .clip(shape)
                        .liquidGlassEffect(hazeState, shape),
                )
            }
            capable && effectiveTier(LocalPowerTier.current, LocalGlassFrozen.current) == PowerTier.CHEAP -> {
                // BLOO power-lean: cheap blur instead of refraction.
                Box(
                    Modifier
                        .matchParentSize()
                        .clip(shape)
                        .hazeBlur(
                            input = HazeInput.Backdrop(hazeState),
                            style = HazeBlurStyle {
                                blurRadius(22.dp)
                                noiseFactor(0f)
                            },
                            performanceMode = HazePerformanceMode.Performance,
                        ),
                )
            }
            // FLAT tier (or incapable): veil + rim only, no backdrop pass.
        }
        Box(Modifier.matchParentSize().clip(shape).background(veilWithSheen(tint)))
        CompositionLocalProvider(LocalContentColor provides contentColor) {
            content()
        }
    }
}

/**
 * The app backdrop (BLOO `AppBackdrop` pattern): a full-window surface
 * gradient with two soft theme glows, marked as a Haze source under
 * everything. Floating glass primarily samples the real pixels behind it
 * via the platform backdrop ([HazeInput.Backdrop]); this layer is the
 * automatic fallback wherever that is unavailable. Its own offscreen
 * layer keeps the gradient painted once, not every frame.
 */
@Composable
fun GlassBackdrop(hazeState: HazeState, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    Box(
        modifier
            .fillMaxSize()
            .hazeSource(hazeState)
            .graphicsLayer { compositingStrategy = androidx.compose.ui.graphics.CompositingStrategy.Offscreen }
            .background(colors.surface),
    ) {
        Box(
            Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(colors.surfaceContainerHigh, colors.surface, colors.surfaceContainerLow),
                    ),
                ),
        )
        Box(
            Modifier
                .align(Alignment.TopStart)
                .offset(x = (-90).dp, y = (-70).dp)
                .size(320.dp)
                .clip(CircleShape)
                .background(Brush.radialGradient(listOf(colors.primary.copy(alpha = 0.22f), Color.Transparent))),
        )
        Box(
            Modifier
                .align(Alignment.BottomEnd)
                .offset(x = 90.dp, y = 70.dp)
                .size(320.dp)
                .clip(CircleShape)
                .background(Brush.radialGradient(listOf(colors.tertiary.copy(alpha = 0.18f), Color.Transparent))),
        )
    }
}


/** Corner target in dp: the card corner (24) while expanded OR while the header is held; the collapsed pill corner otherwise. Pure, tested. */
internal fun cardCornerTargetDp(collapsed: Boolean, headerPressed: Boolean, collapsedCornerDp: Float): Float =
    if (!collapsed || headerPressed) 24f else collapsedCornerDp

/** Collapsed corner radius in dp: half the header row's height (true pill), or the 28dp pre-measure fallback. Pure, tested. */
internal fun collapsedCornerDp(headerHeightPx: Int, pxPerDp: Float): Float =
    if (headerHeightPx > 0 && pxPerDp > 0f) (headerHeightPx / 2f) / pxPerDp else 28f

/**
 * A rounded rectangle whose corner is read when the outline is drawn, not when
 * it is composed, so an animated corner reshapes the clip without recomposing
 * the card that wears it (BLOO AnimatedCornerShape). One-entry outline cache:
 * several consumers ask for the same outline in the same frame.
 */
internal class AnimatedCornerShape(private val corner: androidx.compose.runtime.State<androidx.compose.ui.unit.Dp>) :
    androidx.compose.ui.graphics.Shape {
    private var atSize: androidx.compose.ui.geometry.Size? = null
    private var atCorner: androidx.compose.ui.unit.Dp? = null
    private var cached: androidx.compose.ui.graphics.Outline? = null

    override fun createOutline(
        size: androidx.compose.ui.geometry.Size,
        layoutDirection: androidx.compose.ui.unit.LayoutDirection,
        density: androidx.compose.ui.unit.Density,
    ): androidx.compose.ui.graphics.Outline {
        val c = corner.value
        val hit = cached
        if (hit != null && atSize == size && atCorner == c) return hit
        val fresh = RoundedCornerShape(c).createOutline(size, layoutDirection, density)
        atSize = size
        atCorner = c
        cached = fresh
        return fresh
    }
}

/**
 * Shared glass-card shell for plain content cards (BLOO PebbleShell/GlassSurface
 * pattern as used by LogCard/chart heroes): the card's container colour at 50%
 * over the platform backdrop (full liquid refraction, power-tier aware), with
 * an opaque [androidx.compose.material3.Surface] fallback at the same shape
 * when glass is off, unavailable, or drawn flat by the power tier. Content
 * stays sharp on top; nested controls keep working. Use for calm content
 * cards, never for alert/code surfaces that need full opacity.
 */
@Composable
fun GlassCardShell(
    shape: Shape,
    containerColor: Color,
    modifier: Modifier = Modifier,
    contentColor: Color = MaterialTheme.colorScheme.onSurface,
    content: @Composable () -> Unit,
) {
    val glassState = LocalGlassHazeState.current
    if (glassState != null && liquidGlassCapable()) {
        LiquidGlassSurface(
            shape = shape,
            modifier = modifier,
            hazeState = glassState,
            tint = containerColor.copy(alpha = 0.5f),
            contentColor = contentColor,
        ) { content() }
    } else {
        androidx.compose.material3.Surface(
            shape = shape,
            color = containerColor,
            contentColor = contentColor,
            modifier = modifier,
        ) { content() }
    }
}

/**
 * Status-bar scrim (BLOO `StatusBarScrim` in ServerReset/Bloo Widgets):
 * a tapering tint gradient over the status-bar strip so system icons sit
 * on a calm pane while content shows through; both tint and (in BLOO's
 * map mode) blur fall to zero at the strip's bottom edge. BLOO measured
 * the frost blur itself not worth its cost over smooth backdrops, so
 * this port draws the tint gradient only. Drawn last at the app root,
 * under sheets/dialogs.
 */
@Composable
fun StatusBarScrim(modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    val topInset = androidx.compose.foundation.layout.WindowInsets.statusBars
        .asPaddingValues().calculateTopPadding()
    if (topInset <= 0.dp) return
    val dark = colors.surface.luminance() < 0.5f
    val tint = if (dark) Color.White else colors.surfaceContainer
    val topAlpha = if (dark) 0.18f else 0.36f
    val stripTint = remember(tint, topAlpha) {
        Brush.verticalGradient(
            0f to tint.copy(alpha = topAlpha),
            0.45f to tint.copy(alpha = topAlpha * 0.55f),
            0.8f to tint.copy(alpha = topAlpha * 0.12f),
            1f to Color.Transparent,
        )
    }
    Box(
        modifier
            .fillMaxWidth()
            .height(topInset)
            .clipToBounds()
            .background(stripTint),
    )
}
