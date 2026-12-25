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
import androidx.compose.material3.toShape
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
import androidx.compose.ui.input.key.*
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
import dev.chrisbanes.haze.hazeSource
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.*

/** A quick-settings tile: a labelled toggle that fills with the accent when on. */
@Composable
fun GlassControlTile(@DrawableRes icon: Int, label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit, modifier: Modifier = Modifier, detail: String = if (checked) "On" else "Off", enabled: Boolean = true,) = GlassControlTileBackend(icon = icon, label = label, checked = checked, onCheckedChange = onCheckedChange, modifier = modifier, detail = detail, enabled = enabled)

/** What a player shows. */
data class NowPlaying(val title: String, val artist: String, val lengthMs: Long)

/** m:ss, or h:mm:ss from an hour up. Pure, tested. */
fun playTime(ms: Long) : String = playTimeBackend(ms = ms)

/** The full player: art, a scrubber that swells under the finger, and transport in descending weight. */
@Composable
fun GlassNowPlaying(track: NowPlaying, positionMs: Long, playing: Boolean, onPlayPause: () -> Unit, onSeek: (Long) -> Unit, onPrevious: () -> Unit, onNext: () -> Unit, modifier: Modifier = Modifier, art: @Composable BoxScope.() -> Unit = { CoverArt(track.title) }) = GlassNowPlayingBackend(track = track, positionMs = positionMs, playing = playing, onPlayPause = onPlayPause, onSeek = onSeek, onPrevious = onPrevious, onNext = onNext, modifier = modifier, art = art)

/** Play is a circle, pause a rounded square: the shape itself says which. */
@Composable
fun PlayPauseButton(playing: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier, size: Dp = 88.dp) = PlayPauseButtonBackend(playing = playing, onClick = onClick, modifier = modifier, size = size)

/** The one-line player that sits on top of a tab bar. The hairline along the foot is the position. */
@Composable
fun GlassMiniPlayer(track: NowPlaying, fraction: Float, playing: Boolean, onPlayPause: () -> Unit, onNext: () -> Unit, onOpen: () -> Unit, modifier: Modifier = Modifier) = GlassMiniPlayerBackend(track = track, fraction = fraction, playing = playing, onPlayPause = onPlayPause, onNext = onNext, onOpen = onOpen, modifier = modifier)

/** In-call controls: toggles that read as toggles, and End as the only red thing on screen. */
@Composable
fun GlassCallBar(muted: Boolean, onMuted: (Boolean) -> Unit, video: Boolean, onVideo: (Boolean) -> Unit, speaker: Boolean, onSpeaker: (Boolean) -> Unit, onEnd: () -> Unit, modifier: Modifier = Modifier) = GlassCallBarBackend(muted = muted, onMuted = onMuted, video = video, onVideo = onVideo, speaker = speaker, onSpeaker = onSpeaker, onEnd = onEnd, modifier = modifier)

@Composable
private fun CallToggle(@DrawableRes icon: Int, label: String, on: Boolean, onChange: (Boolean) -> Unit) = CallToggleBackend(icon = icon, label = label, on = on, onChange = onChange)

/** Glass over a photo: caption and actions on one lens that keeps the picture visible. */
@Composable
fun GlassMediaCard(title: String, caption: String, modifier: Modifier = Modifier, liked: Boolean = false, onLikedChange: ((Boolean) -> Unit)? = null, onClick: (() -> Unit)? = null, aspect: Float = 1.5f, image: @Composable BoxScope.() -> Unit = { CoverArt(title) }) = GlassMediaCardBackend(title = title, caption = caption, modifier = modifier, liked = liked, onLikedChange = onLikedChange, onClick = onClick, aspect = aspect, image = image)

/** A heart that pops, and throws a handful of shapes when liked. */
@Composable
fun LikeButton(liked: Boolean, onLikedChange: (Boolean) -> Unit, modifier: Modifier = Modifier) = LikeButtonBackend(liked = liked, onLikedChange = onLikedChange, modifier = modifier)

/** A loose drop of glass on top of anything. Drag it (or use the arrow keys) and watch what is under it bend. */
@Composable
fun GlassLoupe(modifier: Modifier = Modifier, size: Dp = 132.dp, content: @Composable BoxScope.() -> Unit) = GlassLoupeBackend(modifier = modifier, size = size, content = content)

// Backends: the bodies behind the one-line presets above.

@Composable
fun GlassNowPlayingBackend(track: NowPlaying, positionMs: Long, playing: Boolean, onPlayPause: () -> Unit, onSeek: (Long) -> Unit, onPrevious: () -> Unit, onNext: () -> Unit, modifier: Modifier, art: @Composable BoxScope.() -> Unit) {
    val c = MaterialTheme.colorScheme
    GlassPanel(style = GlassRole.HERO, modifier = modifier.fillMaxWidth()) {
        Column(Modifier.padding(Space.Wide)) {
            TurningCover(playing, Modifier.align(Alignment.CenterHorizontally).padding(top = Space.Snug, bottom = Space.Trim), art = art)
            Text(track.title, style = MaterialTheme.typography.headlineMedium, maxLines = 2, overflow = TextOverflow.Ellipsis)
            Text(track.artist, style = MaterialTheme.typography.bodyLarge, color = c.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
            GlassSlider(
                if (track.lengthMs > 0) positionMs.toFloat() / track.lengthMs else 0f,
                { onSeek((it * track.lengthMs).toLong()) }, "Position",
                Modifier.padding(top = Space.Compact), wavy = playing,
                valueText = "${playTime(positionMs)} of ${playTime(track.lengthMs)}",
            )
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                val s = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum")
                Text("\u200E" + playTime(positionMs), style = s, color = c.onSurfaceVariant)
                Text("\u200E-" + playTime(track.lengthMs - positionMs), style = s, color = c.onSurfaceVariant)
            }
            Row(Modifier.fillMaxWidth().padding(top = Space.Cozy), horizontalArrangement = Arrangement.spacedBy(Space.Roomy, Alignment.CenterHorizontally), verticalAlignment = Alignment.CenterVertically) {
                GlassIconButton(R.drawable.ic_skip_previous, "Previous", onPrevious, size = Space.Ledge)
                PlayPauseButton(playing, onPlayPause)
                GlassIconButton(R.drawable.ic_skip_next, "Next", onNext, size = Space.Ledge)
            }
        }
    }
}

@Composable
fun PlayPauseButtonBackend(playing: Boolean, onClick: () -> Unit, modifier: Modifier, size: Dp) {
    val c = MaterialTheme.colorScheme
    val calm = LocalReduceMotion.current
    val interaction = remember { MutableInteractionSource() }
    val focused by interaction.collectIsFocusedAsState()
    val pressed by interaction.collectIsPressedAsState()
    val bloom by animateFloatAsState(if (pressed) 0.35f else if (playing) 1f else 0f, motion(Feel.EXPRESSIVE), label = "playShape")
    val turn = if (playing && !calm) rememberInfiniteTransition(label = "play").animateFloat(0f, 360f, infiniteRepeatable(tween(Timing.SPIN, easing = LinearEasing)), label = "playTurn") else null
    val sheen = if (glassOn()) 0.30f else 0f
    Box(
        modifier.size(size).liquidPress(interaction, RoundedCornerShape(size * 0.3f), 0.08f)
            .clickable(interaction, null, role = Role.Button, onClick = onClick)
            .semantics { contentDescription = if (playing) "Pause" else "Play" }.focusRing(focused, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        // Paused it is a still circle; playing it is a cookie that dances round.
        Box(
            Modifier.matchParentSize().graphicsLayer { rotationZ = turn?.value ?: 0f }
                .clip(MorphShape(rememberMorph(MaterialShapes.Circle, MaterialShapes.Cookie9Sided), bloom)).background(c.primary),
        )
        if (sheen > 0f) Box(Modifier.matchParentSize().padding(size * 0.08f).clip(CircleShape).background(Brush.verticalGradient(0f to Color.White.copy(alpha = sheen), 0.55f to Color.Transparent)))
        val spring = motion<Float>(Feel.EXPRESSIVE)
        AnimatedContent(playing, transitionSpec = { (scaleIn(spring) + fadeIn()) togetherWith (scaleOut() + fadeOut()) }, label = "playIcon") {
            Icon(painterResource(if (it) R.drawable.ic_pause else R.drawable.ic_play_arrow), null, Modifier.size(size * 0.46f), tint = c.onPrimary)
        }
    }
}

@Composable
fun GlassMiniPlayerBackend(track: NowPlaying, fraction: Float, playing: Boolean, onPlayPause: () -> Unit, onNext: () -> Unit, onOpen: () -> Unit, modifier: Modifier) {
    val c = MaterialTheme.colorScheme
    GlassPanel(style = GlassRole.PILL, modifier = modifier.fillMaxWidth().height(GlassMetrics.Bar), onClick = onOpen) {
        Row(Modifier.padding(start = Space.Compact, end = Space.Small), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(46.dp).clip(MaterialShapes.Cookie9Sided.toShape())) { CoverArt(track.title) }
            CappedType { Column(Modifier.weight(1f).padding(horizontal = Space.Medium)) {
                Text(track.title, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(track.artist, style = MaterialTheme.typography.bodySmall, color = c.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
            } }
            GlassClusterItem(GlassAction(if (playing) R.drawable.ic_pause else R.drawable.ic_play_arrow, if (playing) "Pause" else "Play", onClick = onPlayPause))
            GlassClusterItem(GlassAction(R.drawable.ic_skip_next, "Next", onClick = onNext))
        }
        // The song's progress sits inside the pill, clear of its curved ends.
        Box(Modifier.align(Alignment.BottomCenter).padding(start = 68.dp, end = 34.dp, bottom = 5.dp).fillMaxWidth().height(3.dp).drawBehind {
            drawRoundRect(c.onSurface.copy(alpha = 0.14f), cornerRadius = CornerRadius(size.height))
            drawRoundRect(c.primary, size = Size(size.width * fraction.coerceIn(0f, 1f), size.height), cornerRadius = CornerRadius(size.height))
        })
    }
}

@Composable
fun GlassCallBarBackend(muted: Boolean, onMuted: (Boolean) -> Unit, video: Boolean, onVideo: (Boolean) -> Unit, speaker: Boolean, onSpeaker: (Boolean) -> Unit, onEnd: () -> Unit, modifier: Modifier) {
    GlassPanel(style = GlassRole.SHEET, modifier = modifier) {
        Row(Modifier.padding(Space.Medium), horizontalArrangement = Arrangement.spacedBy(Space.Compact)) {
            CallToggle(if (muted) R.drawable.ic_mic_off else R.drawable.ic_mic, "Mute", muted, onMuted)
            CallToggle(if (video) R.drawable.ic_videocam else R.drawable.ic_videocam_off, "Camera", video, onVideo)
            CallToggle(if (speaker) R.drawable.ic_volume_up else R.drawable.ic_volume_off, "Speaker", speaker, onSpeaker)
            GlassPanel(style = GlassRole.PILL_DANGER, modifier = Modifier.size(60.dp), onClick = onEnd, contentDescription = "End call") {
                Icon(painterResource(R.drawable.ic_call_end), null, Modifier.size(Space.Deep))
            }
        }
    }
}

@Composable
fun GlassMediaCardBackend(title: String, caption: String, modifier: Modifier, liked: Boolean, onLikedChange: ((Boolean) -> Unit)?, onClick: (() -> Unit)?, aspect: Float, image: @Composable BoxScope.() -> Unit) {
    val c = MaterialTheme.colorScheme
    Box(modifier.fillMaxWidth().aspectRatio(aspect).clip(RoundedCornerShape(StudioShape.Huge)).then(if (onClick != null) Modifier.clickable(role = Role.Button, onClick = onClick) else Modifier)) {
        // The picture is its own haze source, so the caption bends the picture and not the page.
        val haze = dev.chrisbanes.haze.rememberHazeState()
        Box(Modifier.matchParentSize().hazeSource(haze), content = image)
        CompositionLocalProvider(LocalGlassHazeState provides haze) {
        GlassPanel(style = GlassRole.DIALOG, modifier = Modifier.align(Alignment.BottomStart).padding(Space.Medium).fillMaxWidth(), elevation = Space.None, contentAlignment = Alignment.CenterStart) {
            Row(Modifier.padding(start = Space.Roomy, end = Space.Snug, top = Space.Small, bottom = Space.Small), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(title, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(caption, style = MaterialTheme.typography.bodySmall, color = c.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                if (onLikedChange != null) LikeButton(liked, onLikedChange)
            }
        }
        }
    }
}

@Composable
fun LikeButtonBackend(liked: Boolean, onLikedChange: (Boolean) -> Unit, modifier: Modifier) {
    val c = MaterialTheme.colorScheme
    val interaction = remember { MutableInteractionSource() }
    val focused by interaction.collectIsFocusedAsState()
    val burst = remember { BurstState() }
    var was by remember { mutableStateOf(liked) }
    LaunchedEffect(liked) { if (liked && !was) burst.fire(); was = liked }
    val pop by animateFloatAsState(if (liked) 1.08f else 0.82f, motion(Feel.EXPRESSIVE), label = "likePop")
    Box(
        modifier.size(Space.Broad).toggleable(liked, interaction, null, true, Role.Checkbox, onLikedChange)
            .semantics { contentDescription = "Like" }.focusRing(focused, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        ShapeBurst(burst, Modifier.requiredSize(120.dp), pieces = 12, reach = 52.dp)
        Icon(painterResource(R.drawable.ic_favorite), null, Modifier.size(26.dp).graphicsLayer { scaleX = pop; scaleY = pop },
            tint = if (liked) c.error else LocalContentColor.current.copy(alpha = 0.55f))
    }
}

@Composable
fun GlassLoupeBackend(modifier: Modifier, size: Dp, content: @Composable BoxScope.() -> Unit) {
    val haze = dev.chrisbanes.haze.rememberHazeState()
    val glass = LocalGlassEnabled.current
    var at by remember { mutableStateOf(Offset(0.68f, 0.45f)) }
    var box by remember { mutableStateOf(IntSize(1, 1)) }
    var held by remember { mutableStateOf(false) }
    val interaction = remember { MutableInteractionSource() }
    val focused by interaction.collectIsFocusedAsState()
    val swell by animateFloatAsState(if (held) 1f else 0f, motion(Feel.EXPRESSIVE), label = "loupe")
    fun move(dx: Float, dy: Float) { at = Offset((at.x + dx).coerceIn(0f, 1f), (at.y + dy).coerceIn(0f, 1f)) }
    Box(modifier.clip(GlassPanelShape).onSizeChanged { box = it }) {
        Box(Modifier.matchParentSize().hazeSource(haze), content = content)
        CompositionLocalProvider(LocalGlassHazeState provides haze) {
            GlassPanel(
                style = glass(GlassPill, GlassTone.CLEAR),
                elevation = Space.Trim,
                modifier = Modifier.offset { IntOffset((at.x * (box.width - size.toPx())).roundToInt(), (at.y * (box.height - size.toPx())).roundToInt()) }
                    .size(size)
                    // Solid Material would only hide the picture, so there it is a tinted disc.
                    .graphicsLayer { scaleX = 1f + 0.14f * swell; scaleY = 1f + 0.14f * swell; alpha = if (glass) 1f else 0.6f }
                    .semantics { contentDescription = "Glass drop, drag to move"; if (!glass) stateDescription = "Glass is off" }
                    .onKeyEvent {
                        if (it.type != KeyEventType.KeyDown) return@onKeyEvent false
                        when (it.key) { Key.DirectionLeft -> move(-0.08f, 0f); Key.DirectionRight -> move(0.08f, 0f); Key.DirectionUp -> move(0f, -0.08f); Key.DirectionDown -> move(0f, 0.08f); else -> return@onKeyEvent false }
                        true
                    }
                    .focusRing(focused, GlassPill).focusable(interactionSource = interaction)
                    .pointerInput(Unit) {
                        // Read against the picture, not the moving drop, so it stays under the finger.
                        detectDragGestures(onDragStart = { held = true }, onDragEnd = { held = false }, onDragCancel = { held = false }) { change, d ->
                            change.consume()
                            move(d.x / (box.width - size.toPx()).coerceAtLeast(1f), d.y / (box.height - size.toPx()).coerceAtLeast(1f))
                        }
                    },
            ) { }
        }
    }
}

// Backends: the bodies behind the one-line presets above.

@Composable
fun GlassControlTileBackend(icon: Int, label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit, modifier: Modifier, detail: String, enabled: Boolean) {
    val c = MaterialTheme.colorScheme
    val interaction = remember { MutableInteractionSource() }
    val focused by interaction.collectIsFocusedAsState()
    val pressed by interaction.collectIsPressedAsState()
    // On = rounder; the M3 Expressive shape change says "on" without relying on colour.
    val radius by animateDpAsState(if (pressed) Space.Wide else if (checked) Space.Gap else 26.dp, motion(Feel.EXPRESSIVE), label = "tileRadius")
    val shape = RoundedCornerShape(radius.coerceAtLeast(Space.None))
    // The icon sits on a shape that blooms and turns as the tile comes on.
    val bloom by animateFloatAsState(if (checked) 1f else 0f, motion(Feel.EXPRESSIVE), label = "tileBloom")
    val face = MorphShape(rememberMorph(MaterialShapes.Circle, MaterialShapes.Cookie9Sided), bloom, 80f * bloom)
    val disc by animateColorAsState(if (checked) c.onPrimary else c.onSurface.copy(alpha = 0.10f), motion(Feel.FADE), label = "tileDisc")
    val glyph by animateColorAsState(if (checked) c.primary else c.onSurface, motion(Feel.FADE), label = "tileGlyph")
    val badge: @Composable () -> Unit = { Box(Modifier.size(42.dp).clip(face).background(disc), contentAlignment = Alignment.Center) { Icon(painterResource(icon), null, Modifier.size(Space.Loose), tint = glyph) } }
    val fill by animateColorAsState(if (checked) c.primary else Color.Transparent, motion(Feel.FADE), label = "tileFill")
    val ink by animateColorAsState(if (checked) c.onPrimary else c.onSurface, motion(Feel.FADE), label = "tileInk")
    GlassPanel(style = glass(shape, GlassTone.REGULAR), modifier = modifier
            .heightIn(min = 72.dp)
            .toggleable(checked, interaction, null, enabled, Role.Switch, onCheckedChange)
            .focusRing(focused, shape), enabled = enabled, contentAlignment = Alignment.CenterStart) {
        Box(Modifier.matchParentSize().background(fill))
        val words: @Composable () -> Unit = {
            Text(label, color = ink, style = MaterialTheme.typography.titleSmall.solid(), maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(detail, color = ink.copy(alpha = 0.82f), style = MaterialTheme.typography.bodySmall.solid(), maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        if (isLargeType()) Column(Modifier.padding(horizontal = Space.Roomy, vertical = Space.Trim)) {
            badge(); words()
        } else Row(Modifier.padding(horizontal = Space.Trim, vertical = Space.Trim), verticalAlignment = Alignment.CenterVertically) {
            badge()
            Column(Modifier.padding(start = Space.Medium)) { words() }
        }
    }
}

@Composable
private fun CallToggleBackend(icon: Int, label: String, on: Boolean, onChange: (Boolean) -> Unit) {
    val c = MaterialTheme.colorScheme
    val fill by animateColorAsState(if (on) c.inverseSurface else c.onSurface.copy(alpha = 0.10f), label = "callFill")
    val interaction = remember { MutableInteractionSource() }
    val focused by interaction.collectIsFocusedAsState()
    // On is a soft square, off is round.
    val square by animateFloatAsState(if (on) 1f else 0f, motion(Feel.EXPRESSIVE), label = "callShape")
    val shape = GlassPill.towards(Space.Wide, square)
    Box(
        Modifier.size(60.dp).liquidPress(interaction, shape, 0.08f).background(fill)
            .toggleable(on, interaction, null, true, Role.Switch, onChange)
            .semantics { contentDescription = label }.focusRing(focused, shape),
        contentAlignment = Alignment.Center,
    ) { Icon(painterResource(icon), null, Modifier.size(26.dp), tint = if (on) c.inverseOnSurface else c.onSurface) }
}

// Backends: the bodies behind the one-line presets above.

fun playTimeBackend(ms: Long) : String {
    val s = (ms / 1000).coerceAtLeast(0)
    val h = s / 3600
    val m = s % 3600 / 60
    return if (h > 0) "%d:%02d:%02d".format(java.util.Locale.ROOT, h, m, s % 60) else "%d:%02d".format(java.util.Locale.ROOT, m, s % 60)
}
