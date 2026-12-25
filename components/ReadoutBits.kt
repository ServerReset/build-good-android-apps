package com.lordreset.fnb58.ui.components

import com.lordreset.fnb58.ui.theme.StudioShape

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.toShape
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.*
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.lordreset.fnb58.core.R
import kotlin.math.roundToInt

/*
 * Small readouts for a device or a day: heading, battery, signal, weather, an
 * album, a level. ConnectionCard and the classic gallery are built on these.
 */

/** The nearest of the eight compass points to [heading] degrees; any angle wraps. Pure, tested. */
fun compassPoint(heading: Float): String =
    listOf("N", "NE", "E", "SE", "S", "SW", "W", "NW")[(heading / 45f).roundToInt().mod(8)]

/** The turn, in degrees from -180 to 180, that takes [from] to [to] the short way round. Pure, tested. */
fun shortestTurn(from: Float, to: Float): Float = ((to - from) % 360f + 540f) % 360f - 180f

/** A compass that always turns the short way round: 350 to 10 is 20 degrees, not 340. */
@Composable
fun Compass(heading: Float, modifier: Modifier = Modifier, size: Dp = 112.dp) = CompassBackend(heading = heading, modifier = modifier, size = size)

/** Battery as a filling pill with its number. Low is an error colour AND a changed word for screen readers. */
@Composable
fun BatteryChip(level: Float, charging: Boolean, modifier: Modifier = Modifier) = BatteryChipBackend(level = level, charging = charging, modifier = modifier)

/** Bars lit for a signal strength in dBm, 1 to 4. Pure, tested. */
fun signalLevel(rssi: Int) : Int = signalLevelBackend(rssi = rssi)

/** Four bars for a radio's strength. */
@Composable
fun SignalBars(rssi: Int, modifier: Modifier = Modifier) = SignalBarsBackend(rssi = rssi, modifier = modifier)

/** Today's weather in one line of a dashboard. [WeatherNow] is the full screen's version. */
@Composable
fun WeatherCard(location: String, temperature: Int, condition: String, high: Int, low: Int, modifier: Modifier = Modifier, @DrawableRes icon: Int = R.drawable.ic_sunny,) = WeatherCardBackend(location = location, temperature = temperature, condition = condition, high = high, low = low, modifier = modifier, icon = icon)

/** A square of artwork with its title. The whole tile plays. */
@Composable
fun AlbumTile(title: String, artist: String, onPlay: () -> Unit, modifier: Modifier = Modifier, artwork: @Composable BoxScope.() -> Unit = { CoverArt(title) }) = AlbumTileBackend(title = title, artist = artist, onPlay = onPlay, modifier = modifier, artwork = artwork)

/** Where a player stands: the level in a shape, and how far the next one is. */
@Composable
fun QuestCard(level: Int, xp: Int, xpToNext: Int, modifier: Modifier = Modifier) = QuestCardBackend(level = level, xp = xp, xpToNext = xpToNext, modifier = modifier)

// Backends: the bodies behind the one-line presets above.

@Composable
fun CompassBackend(heading: Float, modifier: Modifier, size: Dp) {
    val c = MaterialTheme.colorScheme
    val reduce = LocalReduceMotion.current
    val turn = remember { Animatable(heading) }
    LaunchedEffect(heading, reduce) {
        val goal = turn.value + shortestTurn(turn.value, heading)
        if (reduce) turn.snapTo(goal) else turn.animateTo(goal, Feel.STANDARD.spring())
    }
    val degrees = heading.roundToInt().mod(360)
    Box(
        modifier.size(size).clip(CircleShape).background(c.surfaceContainerHigh)
            .clearAndSetSemantics { contentDescription = "Heading $degrees degrees, ${compassPoint(heading)}" },
        contentAlignment = Alignment.Center,
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val r = this.size.minDimension / 2
            rotate(-turn.value) {
                repeat(24) { i ->
                    val major = i % 6 == 0
                    rotate(i * 15f) {
                        drawLine(
                            if (i == 0) c.error else if (major) c.onSurface else c.outlineVariant,
                            Offset(center.x, center.y - r * 0.92f), Offset(center.x, center.y - r * if (major) 0.76f else 0.84f),
                            strokeWidth = (if (major) 3.dp else 1.5.dp).toPx(), cap = androidx.compose.ui.graphics.StrokeCap.Round,
                        )
                    }
                }
            }
            val tip = Path().apply {
                moveTo(center.x, center.y - r * 0.68f); lineTo(center.x - r * 0.1f, center.y - r * 0.5f)
                lineTo(center.x + r * 0.1f, center.y - r * 0.5f); close()
            }
            drawPath(tip, c.primary)
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(compassPoint(heading), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = c.onSurface)
            Text("$degrees°", style = MaterialTheme.typography.labelMedium, color = c.onSurfaceVariant)
        }
    }
}

@Composable
fun BatteryChipBackend(level: Float, charging: Boolean, modifier: Modifier) {
    val c = MaterialTheme.colorScheme
    val part = level.coerceIn(0f, 1f)
    val low = part <= 0.2f && !charging
    val fill = if (low) c.errorContainer else c.primaryContainer
    Row(
        modifier.clip(CircleShape).background(c.surfaceContainerHighest)
            .drawBehind { drawRect(fill, size = size.copy(width = size.width * part)) }
            .clearAndSetSemantics {
                contentDescription = "Battery ${(part * 100).roundToInt()} percent" + if (charging) ", charging" else if (low) ", low" else ""
            }
            .padding(horizontal = Space.Medium, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (charging) Icon(painterResource(R.drawable.ic_bolt), null, Modifier.padding(end = Space.Snug).size(Space.Roomy), tint = c.onSurface)
        Text("${(part * 100).roundToInt()}%", style = MaterialTheme.typography.labelLarge, color = c.onSurface)
    }
}

@Composable
fun SignalBarsBackend(rssi: Int, modifier: Modifier) {
    val c = MaterialTheme.colorScheme
    val lit = signalLevel(rssi)
    Row(
        modifier.clearAndSetSemantics { contentDescription = "Signal $lit of 4 bars" },
        verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(Space.Tiny),
    ) {
        for (i in 1..4) Box(Modifier.width(3.dp).height((5 + i * 3).dp).clip(CircleShape).background(if (i <= lit) c.primary else c.outlineVariant))
    }
}

@Composable
fun AlbumTileBackend(title: String, artist: String, onPlay: () -> Unit, modifier: Modifier, artwork: @Composable BoxScope.() -> Unit) {
    val c = MaterialTheme.colorScheme
    Column(modifier.clip(RoundedCornerShape(StudioShape.Dialog)).clickable(onClickLabel = "Play", role = Role.Button, onClick = onPlay).padding(bottom = Space.Small)) {
        Box(Modifier.fillMaxWidth().aspectRatio(1f).clip(RoundedCornerShape(StudioShape.Dialog))) {
            artwork()
            ShapeBadge(R.drawable.ic_play_arrow, Modifier.align(Alignment.BottomEnd).padding(Space.Compact), shape = MaterialShapes.Cookie9Sided, tone = ShapeTone.PRIMARY, size = Space.Broad)
        }
        Text(title, Modifier.padding(start = Space.Snug, top = Space.Compact), style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Text(artist, Modifier.padding(start = Space.Snug), style = MaterialTheme.typography.bodySmall, color = c.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
fun QuestCardBackend(level: Int, xp: Int, xpToNext: Int, modifier: Modifier) {
    val c = MaterialTheme.colorScheme
    val part = if (xpToNext <= 0) 1f else (xp.toFloat() / xpToNext).coerceIn(0f, 1f)
    Row(
        modifier.fillMaxWidth().clip(RoundedCornerShape(StudioShape.Dialog)).background(c.primaryContainer).padding(Space.Wide)
            .semantics(mergeDescendants = true) { },
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Space.Roomy),
    ) {
        Box(Modifier.size(Space.Vast).clip(MaterialShapes.Cookie7Sided.toShape()).background(c.primary), contentAlignment = Alignment.Center) {
            Text("$level", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = c.onPrimary)
        }
        Column(Modifier.weight(1f)) {
            Text("Level $level", style = MaterialTheme.typography.titleMedium, color = c.onPrimaryContainer)
            Text(if (part >= 1f) "Ready for level ${level + 1}" else "${xpToNext - xp} XP to level ${level + 1}", style = MaterialTheme.typography.bodyMedium, color = c.onPrimaryContainer)
            Box(Modifier.padding(top = Space.Compact).fillMaxWidth().height(Space.Compact).clip(CircleShape).background(c.onPrimaryContainer.copy(alpha = 0.18f))) {
                Box(Modifier.fillMaxHeight().fillMaxWidth(part).clip(CircleShape).background(c.primary))
            }
        }
    }
}

// Backends: the bodies behind the one-line presets above.

@Composable
fun WeatherCardBackend(location: String, temperature: Int, condition: String, high: Int, low: Int, modifier: Modifier, icon: Int) {
    val c = MaterialTheme.colorScheme
    Row(
        modifier.fillMaxWidth().clip(RoundedCornerShape(StudioShape.Dialog)).background(c.surfaceContainerLow).padding(Space.Wide)
            .semantics(mergeDescendants = true) { },
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Space.Roomy),
    ) {
        ShapeBadge(icon, shape = MaterialShapes.Sunny, tone = ShapeTone.TERTIARY, size = Space.Vast)
        Column(Modifier.weight(1f)) {
            Text(location, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(condition, style = MaterialTheme.typography.bodyMedium, color = c.onSurfaceVariant)
            Text("High $high°, low $low°", style = MaterialTheme.typography.bodyMedium, color = c.onSurfaceVariant)
        }
        Text("$temperature°", style = MaterialTheme.typography.displaySmall, fontWeight = FontWeight.Bold)
    }
}

// Backends: the bodies behind the one-line presets above.

fun signalLevelBackend(rssi: Int) : Int = when {
    rssi >= -60 -> 4
    rssi >= -70 -> 3
    rssi >= -80 -> 2
    else -> 1
}
