package com.example.app.ui.components

/**
 * Shared component from the build-android-material3 skill (ServerReset/build-good-android-apps).
 * Vendor-copy into your app: change the package line, add the Haze 2.0.0 deps
 * (dev.chrisbanes.haze:haze, haze-blur, haze-glass), and apply ONLY to floating
 * elements (toolbars, FABs, pills) — never to content cards.
 * Learned from BLOO (ServerReset/Bloo GlassSurface/GlassRefraction/AppBackdrop):
 * enable HazeFeatureFlags.isPlatformBackdropEnabled at process start and sample
 * HazeInput.Backdrop so glass refracts the actual content behind it.
 */

import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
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
 * Cheap glass for many small floating surfaces (BLOO `appHazeEffect(cheap = true)`):
 * a plain small-radius blur with no grain pass and no refraction — the bend is
 * invisible at chip size but costs extra passes on the most numerous nodes.
 */
@OptIn(ExperimentalHazeApi::class)
@Composable
fun Modifier.cheapGlassEffect(state: HazeState, shape: Shape): Modifier =
    this.hazeBlur(
        input = HazeInput.Backdrop(state),
        style = HazeBlurStyle {
            blurRadius(14.dp)
            noiseFactor(0f)
        },
        performanceMode = HazePerformanceMode.Performance,
    )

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
    val backing = colors.surface.copy(alpha = 0.18f)
    val style = remember(shape, backing) {
        GlassStyle.clear.then {
            shape(shape)
            backgroundColor(backing)
            optics(
                GlassOptics(
                    refractionStrength = 0.85f,
                    refractionHeightFraction = 0.35f,
                    refractionDisplacement = 18.dp,
                    depth = OpticalSizeValue.Fixed(1f),
                    blurRadius = OpticalSizeValue.Fixed(5.dp),
                    refractionFoldStrength = 0f,
                    refractionDetailIntensity = 0.7f,
                    refractionProfile = RefractionProfile.Edge(16.dp),
                ),
            )
            chromaticAberrationStrength(0.4f)
            chromaticAberrationMode(ChromaticAberrationMode.Simple)
            specularIntensity(0.7f)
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
    val rim = Brush.verticalGradient(
        colors = listOf(Color.White.copy(alpha = 0.45f), Color.White.copy(alpha = 0.12f)),
    )
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val pressScale by androidx.compose.animation.core.animateFloatAsState(
        targetValue = if (pressed) 0.94f else 1f,
        animationSpec = androidx.compose.animation.core.spring(
            dampingRatio = 0.55f,
            stiffness = androidx.compose.animation.core.Spring.StiffnessMediumLow,
        ),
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
    } else {
        Modifier
    }
    Box(
        modifier = modifier
            .clip(shape)
            .border(1.dp, rim, shape)
            .then(clickableModifier),
        contentAlignment = Alignment.Center,
    ) {
        val capable = hazeState != null && liquid && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
        if (capable) {
            Box(
                Modifier
                    .matchParentSize()
                    .clip(shape)
                    .liquidGlassEffect(hazeState, shape),
            )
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
