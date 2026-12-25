package com.lordreset.fnb58.ui.components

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
 * THE glass profile (owner direction 2026-12-15: CLEAR glass): BLOO clarity
 * 1.0 - near-zero backing and the clear blur stop, so the backdrop shows
 * through sharply and the refraction bend at the edges plus the specular
 * rim carry the glass. No user settings adjust it; the power tier still
 * steps the EFFECT down under saver/thermal/low-tier.
 */
internal data class GlassProfile(
    val backingAlpha: Float,
    val blurDp: Float,
    val displacementDp: Float,
    val edgeDp: Float,
    val specular: Float,
    val chromatic: Float,
)

/** BLOO clear profile constants (clarity 1.0, BackingMax 0.9, BlurClear 1.5); specular cut so the optics lighting doesn't wash the disc milky. Pure, tested. */
internal fun glassProfile() : GlassProfile = glassProfileBackend()

/** BLOO power-lean tiers (DeviceStatus/PowerPolicy): full refraction, cheap blur, or flat. */
enum class PowerTier { LIQUID, CHEAP, FLAT }

val LocalPowerTier = androidx.compose.runtime.staticCompositionLocalOf { PowerTier.LIQUID }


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
fun Modifier.focusRing(focused: Boolean, shape: androidx.compose.ui.graphics.Shape, enabled: Boolean = true, color: androidx.compose.ui.graphics.Color = MaterialTheme.colorScheme.primary,) : Modifier = focusRingBackend(focused = focused, shape = shape, enabled = enabled, color = color)


/** Whether Android's "Remove animations" is on (animator duration scale 0); a synchronous IPC, read at the root and on resume. */
fun systemReduceMotion(context: android.content.Context) : Boolean = systemReduceMotionBackend(context = context)

/**
 * Tier for the current device state (BLOO `PowerPolicy.of` + low-tier flat):
 * lean (battery saver, thermal CRITICAL+, or the manual switch) drops
 * refraction to a cheap blur; low-tier hardware or emergency thermals draw
 * glass flat (veil + rim only, no backdrop passes at all).
 */
fun tierFor(batterySaver: Boolean, thermalStatus: Int, lowTier: Boolean, struggling: Boolean = false,) : PowerTier = tierForBackend(batterySaver = batterySaver, thermalStatus = thermalStatus, lowTier = lowTier, struggling = struggling)

/** BLOO `DeviceStatus.isLowTier`: older/mid-range hardware draws glass flat from the start. */
fun isLowTierDevice(context: android.content.Context) : Boolean = isLowTierDeviceBackend(context = context)

/**
 * Skip drawing a glass surface while it is off-window (BLOO
 * `cullOffscreenDraw`): cheap glass sits on the most numerous nodes, and
 * off-screen ones (scrolled-out pills) should cost no blur passes.
 */
@Composable
fun Modifier.cullOffscreenDraw() : Modifier = cullOffscreenDrawBackend()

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
fun glassVeilTint() : Color = glassVeilTintBackend()

@OptIn(ExperimentalHazeApi::class)
@Composable
fun Modifier.liquidGlassEffect(state: HazeState, shape: Shape, blur: androidx.compose.ui.unit.Dp = glassProfile().blurDp.dp,) : Modifier = liquidGlassEffectBackend(state = state, shape = shape, blur = blur)

/**
 * The backdrop pass behind the glass kit's panels: the same optics as
 * [liquidGlassEffect] with a tone-dependent [blur], or a plain blur on the
 * [PowerTier.CHEAP] tier.
 */
@OptIn(ExperimentalHazeApi::class)
@Composable
internal fun Modifier.glassLens(state: HazeState, shape: RoundedCornerShape, blur: androidx.compose.ui.unit.Dp, tier: PowerTier,) : Modifier = glassLensBackend(state = state, shape = shape, blur = blur, tier = tier)

/** Tint veil with BLOO's sheen stops (white light from the top-left), composited as one fill. */
@Composable
private fun veilWithSheen(veil: Color) : Brush = veilWithSheenBackend(veil = veil)

/** A soft slanted band of light, [halfWidth] either side of [centre] along the sweep (BLOO sheenBrush). */
private fun sheenBrush(size: Size, centre: Float, halfWidth: Float, peak: Float, light: Color) : Brush = sheenBrushBackend(size = size, centre = centre, halfWidth = halfWidth, peak = peak, light = light)

/**
 * Tilt-driven rim sheen (BLOO `liquidRim` sheen strokes): a broad glow and a
 * brighter core stroke the outline, gliding with the held angle. The tilt is
 * read inside the draw cache, so a sample redraws the rim without
 * recomposing anything. Drawn only on the LIQUID tier with motion allowed
 * (null tilt -> this is a no-op and the plain rim border stands alone).
 */
@Composable
private fun Modifier.tiltRimSheen(shape: Shape, dark: Boolean) : Modifier = tiltRimSheenBackend(shape = shape, dark = dark)

/**
 * The one floating-glass surface. With a capable device, a [hazeState] whose
 * sources were marked by [GlassBackdrop], and [liquid] on, the backdrop is
 * refracted through the glass; otherwise it is a flat tinted surface with the
 * same rim, so callers never branch.
 */
@OptIn(ExperimentalHazeApi::class)
@Composable
fun LiquidGlassSurface(shape: Shape, modifier: Modifier = Modifier, hazeState: HazeState? = null, liquid: Boolean = true, tint: Color = glassVeilTint(), contentColor: Color = MaterialTheme.colorScheme.onSurface, onClick: (() -> Unit)? = null, contentDescription: String? = null, content: @Composable BoxScope.() -> Unit) = LiquidGlassSurfaceBackend(shape = shape, modifier = modifier, hazeState = hazeState, liquid = liquid, tint = tint, contentColor = contentColor, onClick = onClick, contentDescription = contentDescription, content = content)

/**
 * The app backdrop (BLOO `AppBackdrop` pattern): a full-window surface
 * gradient with two soft theme glows, marked as a Haze source under
 * everything. Floating glass primarily samples the real pixels behind it
 * via the platform backdrop ([HazeInput.Backdrop]); this layer is the
 * automatic fallback wherever that is unavailable. Its own offscreen
 * layer keeps the gradient painted once, not every frame.
 */
@Composable
fun GlassBackdrop(hazeState: HazeState, modifier: Modifier = Modifier) = GlassBackdropBackend(hazeState = hazeState, modifier = modifier)


/** Corner target in dp: the card corner (24) while expanded OR while the header is held; the collapsed pill corner otherwise. Pure, tested. */
fun cardCornerTargetDp(collapsed: Boolean, headerPressed: Boolean, collapsedCornerDp: Float): Float =
    if (!collapsed || headerPressed) 24f else collapsedCornerDp

/** Collapsed corner radius in dp: half the header row's height (true pill), or the 28dp pre-measure fallback. Pure, tested. */
fun collapsedCornerDp(headerHeightPx: Int, pxPerDp: Float): Float =
    if (headerHeightPx > 0 && pxPerDp > 0f) (headerHeightPx / 2f) / pxPerDp else 28f

/**
 * A rounded rectangle whose corner is read when the outline is drawn, not when
 * it is composed, so an animated corner reshapes the clip without recomposing
 * the card that wears it (BLOO AnimatedCornerShape). One-entry outline cache:
 * several consumers ask for the same outline in the same frame.
 */
class AnimatedCornerShape(private val corner: androidx.compose.runtime.State<androidx.compose.ui.unit.Dp>) :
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
fun GlassCardShell(shape: Shape, containerColor: Color, modifier: Modifier = Modifier, contentColor: Color = MaterialTheme.colorScheme.onSurface, content: @Composable () -> Unit) = GlassCardShellBackend(shape = shape, containerColor = containerColor, modifier = modifier, contentColor = contentColor, content = content)

// Backends: the bodies behind the one-line presets above.

@Composable
fun glassVeilTintBackend() : Color {
    val colors = MaterialTheme.colorScheme
    return if (colors.surface.luminance() < 0.5f) Color.White.copy(alpha = 0.02f)
    else colors.surfaceContainer.copy(alpha = 0.06f)
}

@Composable
private fun veilWithSheenBackend(veil: Color) : Brush {
    fun over(sheenAlpha: Float): Color {
        val av = veil.alpha
        val a = sheenAlpha + av * (1f - sheenAlpha)
        if (a <= 0f) return Color.Transparent
        fun ch(v: Float) = (sheenAlpha * 1f + v * av * (1f - sheenAlpha)) / a
        return Color(ch(veil.red), ch(veil.green), ch(veil.blue), a)
    }
    return remember(veil) {
        Brush.linearGradient(
            0f to over(0.035f),
            0.45f to over(0.005f),
            1f to over(0.015f),
            start = Offset.Zero,
            end = Offset.Infinite,
        )
    }
}

@Composable
fun LiquidGlassSurfaceBackend(shape: Shape, modifier: Modifier, hazeState: HazeState?, liquid: Boolean, tint: Color, contentColor: Color, onClick: (() -> Unit)?, contentDescription: String?, content: @Composable BoxScope.() -> Unit) {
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
        animationSpec = motion(Feel.EXPRESSIVE),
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
                elevation = if (darkTheme) Space.Compact else Space.Tiny,
                shape = shape,
                clip = false,
                ambientColor = shadowColor,
                spotColor = shadowColor,
            )
            .clip(shape)
            .border(Space.Hairline, rim, shape)
            .tiltRimSheen(shape, darkTheme)
            .then(clickableModifier),
        contentAlignment = Alignment.Center,
    ) {
        val capable = hazeState != null && liquid && LocalGlassEnabled.current && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
        when {
            capable && LocalPowerTier.current == PowerTier.LIQUID -> {
                Box(
                    Modifier
                        .matchParentSize()
                        .clip(shape)
                        .liquidGlassEffect(hazeState, shape),
                )
            }
            capable && LocalPowerTier.current == PowerTier.CHEAP -> {
                // BLOO power-lean: cheap blur instead of refraction.
                Box(
                    Modifier
                        .matchParentSize()
                        .clip(shape)
                        .hazeBlur(
                            input = HazeInput.Backdrop(hazeState),
                            style = HazeBlurStyle {
                                blurRadius(Space.Small)
                                noiseFactor(0f)
                            },
                            performanceMode = HazePerformanceMode.Performance,
                        ),
                )
            }
            // FLAT tier (or incapable): veil + rim only, no backdrop pass.
        }
        // Glass off: a solid Material container, not a clear one with nothing behind it.
        if (LocalGlassEnabled.current) Box(Modifier.matchParentSize().clip(shape).background(veilWithSheen(tint)))
        else Box(Modifier.matchParentSize().clip(shape).background(scheme.primaryContainer))
        CompositionLocalProvider(LocalContentColor provides contentColor) {
            content()
        }
    }
}

@Composable
fun GlassBackdropBackend(hazeState: HazeState, modifier: Modifier) {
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
                // Fainter + pushed out (owner: clearer FAB glass): the FAB
                // docks bottom-end, dead-center on this glow's hotspot, which
                // made the clear disc read milky purple-grey (measured lum
                // 62 against a 14-lum page). Faint tail only under the FAB.
                .offset(x = 150.dp, y = 110.dp)
                .size(320.dp)
                .clip(CircleShape)
                .background(Brush.radialGradient(listOf(colors.tertiary.copy(alpha = 0.07f), Color.Transparent))),
        )
    }
}

@Composable
fun GlassCardShellBackend(shape: Shape, containerColor: Color, modifier: Modifier, contentColor: Color, content: @Composable () -> Unit) {
    // Material always (owner direction): liquid glass touches only the FAB.
    androidx.compose.material3.Surface(
        shape = shape,
        color = containerColor,
        contentColor = contentColor,
        modifier = modifier,
    ) { content() }
}

// Backends: the bodies behind the one-line presets above.

fun isLowTierDeviceBackend(context: android.content.Context) : Boolean {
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

private fun sheenBrushBackend(size: Size, centre: Float, halfWidth: Float, peak: Float, light: Color) : Brush {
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

// Backends: the bodies behind the one-line presets above.

@Composable
fun Modifier.cullOffscreenDrawBackend() : Modifier {
    val windowH = androidx.compose.ui.platform.LocalWindowInfo.current.containerSize.height.toFloat()
    val marginPx = with(androidx.compose.ui.platform.LocalDensity.current) { Space.Broad.toPx() }
    var onScreen by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(true) }
    return this
        .onGloballyPositioned { c ->
            val y = c.positionInWindow().y
            val now = y < windowH + marginPx && y + c.size.height > -marginPx
            if (now != onScreen) onScreen = now
        }
        .drawWithContent { if (onScreen) drawContent() }
}

@Composable
fun Modifier.liquidGlassEffectBackend(state: HazeState, shape: Shape, blur: androidx.compose.ui.unit.Dp) : Modifier {
    if (shape !is RoundedCornerShape) return this
    val colors = MaterialTheme.colorScheme
    // One fixed profile (BLOO normal): mostly transparent backing, the
    // bend concentrated at the edges. No clarity/ultra settings.
    val profile = glassProfile()
    val backing = colors.surface.copy(alpha = profile.backingAlpha)
    val style = remember(shape, backing, blur) {
        GlassStyle.clear.then {
            shape(shape)
            backgroundColor(backing)
            optics(
                GlassOptics(
                    refractionStrength = 0.85f,
                    refractionHeightFraction = 0.35f,
                    refractionDisplacement = profile.displacementDp.dp,
                    depth = OpticalSizeValue.Fixed(1f),
                    blurRadius = OpticalSizeValue.Fixed(blur),
                    refractionFoldStrength = 0f,
                    refractionDetailIntensity = 0.7f,
                    refractionProfile = RefractionProfile.Edge(profile.edgeDp.dp),
                ),
            )
            chromaticAberrationStrength(profile.chromatic)
            chromaticAberrationMode(ChromaticAberrationMode.Simple)
            specularIntensity(profile.specular)
            ambientResponse(0.15f)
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

@Composable
internal fun Modifier.glassLensBackend(state: HazeState, shape: RoundedCornerShape, blur: androidx.compose.ui.unit.Dp, tier: PowerTier) : Modifier {
    if (tier == PowerTier.CHEAP) {
        return clip(shape).hazeBlur(
            input = HazeInput.Backdrop(state),
            style = HazeBlurStyle {
                blurRadius(maxOf(blur, Space.Small))
                noiseFactor(0f)
            },
            performanceMode = HazePerformanceMode.Performance,
        )
    }
    return clip(shape).liquidGlassEffect(state, shape, blur)
}

@Composable
private fun Modifier.tiltRimSheenBackend(shape: Shape, dark: Boolean) : Modifier {
    val scheme = MaterialTheme.colorScheme
    val motion = LocalPowerTier.current == PowerTier.LIQUID &&
        !LocalReduceMotion.current
    val tilt = if (motion) LocalTilt.current else null
    if (tilt == null || !LocalGlassEnabled.current) return this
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

// Backends: the bodies behind the one-line presets above.

internal fun glassProfileBackend() : GlassProfile = GlassProfile(
    backingAlpha = 0.9f * (1f - 1.0f) + 0.02f,
    blurDp = 1.5f,
    displacementDp = 18f,
    edgeDp = 16f,
    specular = 0.3f,
    chromatic = 0.4f,
)

@Composable
fun Modifier.focusRingBackend(focused: Boolean, shape: androidx.compose.ui.graphics.Shape, enabled: Boolean, color: androidx.compose.ui.graphics.Color) : Modifier = if (focusRingVisible(focused, enabled)) {
    this.border(Space.Tiny, color, shape)
} else {
    this
}

fun systemReduceMotionBackend(context: android.content.Context) : Boolean = runCatching {
    val scale = android.provider.Settings.Global.getFloat(
        context.contentResolver,
        android.provider.Settings.Global.ANIMATOR_DURATION_SCALE,
        1f,
    )
    com.lordreset.fnb58.data.systemReduceMotionForScale(scale)
}.getOrDefault(false)

fun tierForBackend(batterySaver: Boolean, thermalStatus: Int, lowTier: Boolean, struggling: Boolean) : PowerTier = when {
    lowTier || struggling -> PowerTier.FLAT
    thermalStatus >= android.os.PowerManager.THERMAL_STATUS_EMERGENCY -> PowerTier.FLAT
    batterySaver || thermalStatus >= android.os.PowerManager.THERMAL_STATUS_CRITICAL -> PowerTier.CHEAP
    else -> PowerTier.LIQUID
}
