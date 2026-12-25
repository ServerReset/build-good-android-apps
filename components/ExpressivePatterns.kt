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
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.toShape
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
/*
 * Whole patterns: the sections most apps end up needing, built only from the
 * kit so they sit together without adjusting anything.
 */

/** A plan on a [Paywall]. */
data class PaywallPlan(val name: String, val price: String, val per: String, val note: String? = null)

/** What you get, what it costs, and a way out that is as easy to find as the way in. */
@Composable
fun Paywall(
    title: String, benefits: List<Pair<Int, String>>, plans: List<PaywallPlan>, selected: Int, onSelect: (Int) -> Unit,
    onSubscribe: () -> Unit, onNotNow: () -> Unit, modifier: Modifier = Modifier, terms: String = "Cancel any time.",
) {
    val c = MaterialTheme.colorScheme
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        ExpressiveHero("Go further", title, tone = ShapeTone.TERTIARY)
        benefits.forEach { (icon, text) ->
            Row(verticalAlignment = Alignment.CenterVertically) { ShapeBadge(icon, tone = ShapeTone.TERTIARY, size = 40.dp); Text(text, Modifier.padding(start = 14.dp), style = MaterialTheme.typography.bodyLarge) }
        }
        Column(Modifier.selectableGroup(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            plans.forEachIndexed { i, p ->
                val on = i == selected
                val fill by animateColorAsState(if (on) c.primaryContainer else c.surfaceContainer, label = "planFill")
                val radius by animateDpAsState(if (on) 32.dp else 20.dp, motion(Feel.STANDARD), label = "planRadius")
                val shape = RoundedCornerShape(radius)
                Row(
                    Modifier.fillMaxWidth().clip(shape).background(fill).border(2.dp, if (on) c.primary else Color.Transparent, shape)
                        .selectable(on, role = Role.RadioButton) { onSelect(i) }.padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    val pick by animateFloatAsState(if (on) 1f else 0f, motion(Feel.EXPRESSIVE), label = "planPick")
                    Box(Modifier.size(32.dp), contentAlignment = Alignment.Center) {
                        Box(Modifier.size(24.dp).border(2.dp, c.outline, CircleShape))
                        Box(Modifier.matchParentSize().graphicsLayer { scaleX = pick; scaleY = pick; rotationZ = 120f * (pick - 1f) }.clip(MaterialShapes.Cookie7Sided.toShape()).background(c.primary), contentAlignment = Alignment.Center) {
                            Icon(painterResource(R.drawable.ic_check), null, Modifier.size(20.dp), tint = c.onPrimary)
                        }
                    }
                    SpreadRow(Modifier.weight(1f).padding(start = 14.dp)) {
                    Column {
                        Text(p.name, style = MaterialTheme.typography.titleMedium)
                        if (p.note != null) Text(p.note, style = MaterialTheme.typography.bodyMedium, color = if (on) c.onPrimaryContainer else c.onSurfaceVariant)
                    }
                    Column(horizontalAlignment = Alignment.End) { Text(p.price, style = MaterialTheme.typography.titleLarge); Text(p.per, style = MaterialTheme.typography.bodySmall) }
                    }
                }
            }
        }
        GlassButton("Subscribe", onSubscribe, Modifier.fillMaxWidth().height(60.dp), tone = GlassTone.PROMINENT)
        androidx.compose.material3.TextButton(onNotNow, Modifier.fillMaxWidth()) { Text("Not now") }
        Text(terms, Modifier.fillMaxWidth(), style = MaterialTheme.typography.bodySmall, color = c.onSurfaceVariant, textAlign = TextAlign.Center)
    }
}

/** Consent with refusing exactly as easy as accepting. */
@Composable
fun ConsentCard(title: String, text: String, onAccept: () -> Unit, onReject: () -> Unit, onChoose: () -> Unit, modifier: Modifier = Modifier) {
    GlassPanel(modifier.fillMaxWidth(), RoundedCornerShape(StudioShape.Huge), GlassTone.THICK) {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) { ShapeBadge(R.drawable.ic_cookie, size = 44.dp); Text(title, Modifier.padding(start = 14.dp).semantics { heading() }, style = MaterialTheme.typography.titleLarge) }
            Text(text, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
            ButtonPair(
                first = { GlassButton("Reject all", onReject, it, tone = GlassTone.PROMINENT) },
                second = { GlassButton("Accept all", onAccept, it, tone = GlassTone.PROMINENT) },
            )
            androidx.compose.material3.TextButton(onChoose, Modifier.fillMaxWidth()) { Text("Choose") }
        }
    }
}

/** Health of one service. */
enum class ServiceHealth(val label: String) { UP("Operational"), SLOW("Degraded"), DOWN("Down") }

/** Every service, its state in words, and its recent history as bars. */
@Composable
fun StatusBoard(services: List<Pair<String, List<ServiceHealth>>>, modifier: Modifier = Modifier) {
    val c = MaterialTheme.colorScheme
    val dark = isDarkSurface()
    fun ink(h: ServiceHealth) = when (h) {
        ServiceHealth.UP -> Status.good(dark)
        ServiceHealth.SLOW -> Status.warning(dark)
        ServiceHealth.DOWN -> c.error
    }
    val worst = services.mapNotNull { it.second.lastOrNull() }.maxOrNull() ?: ServiceHealth.UP
    Column(modifier.fillMaxWidth().clip(RoundedCornerShape(StudioShape.Huge)).background(c.surfaceContainerLow).padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            ShapeBadge(if (worst == ServiceHealth.UP) R.drawable.ic_check else R.drawable.ic_warning, tone = if (worst == ServiceHealth.DOWN) ShapeTone.ERROR else ShapeTone.PRIMARY)
            Text(if (worst == ServiceHealth.UP) "All systems operational" else "Some systems need attention", Modifier.padding(start = 14.dp).semantics { heading() }, style = MaterialTheme.typography.titleMedium)
        }
        services.forEach { (name, history) ->
            val now = history.lastOrNull() ?: ServiceHealth.UP
            Column(Modifier.semantics(mergeDescendants = true) { contentDescription = "$name, ${now.label}" }) {
                SpreadRow(Modifier.clearAndSetSemantics { }) {
                    Text(name, style = MaterialTheme.typography.bodyLarge)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(painterResource(when (now) { ServiceHealth.UP -> R.drawable.ic_check_circle; ServiceHealth.SLOW -> R.drawable.ic_warning; else -> R.drawable.ic_close }), null, Modifier.size(18.dp), tint = ink(now))
                    Text(now.label, Modifier.padding(start = 6.dp), style = MaterialTheme.typography.labelLarge)
                    }
                }
                Row(Modifier.padding(top = 8.dp).fillMaxWidth().height(24.dp), horizontalArrangement = Arrangement.spacedBy(2.dp), verticalAlignment = Alignment.Bottom) {
                    // Trouble is shorter as well as another colour.
                    history.forEach { h -> Box(Modifier.weight(1f).fillMaxHeight(when (h) { ServiceHealth.UP -> 1f; ServiceHealth.SLOW -> 0.7f; else -> 0.4f }).clip(GlassPill).background(ink(h))) }
                }
            }
        }
    }
}

/** One release in a [WhatsNew] list. */
data class Release(val version: String, val date: String, val changes: List<Pair<String, String>>)

/** Changes by version: a tag for the kind of change, then the change. */
@Composable
fun WhatsNew(releases: List<Release>, modifier: Modifier = Modifier) {
    val c = MaterialTheme.colorScheme
    val kinds = releases.flatMap { it.changes }.map { it.first }.distinct()
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(20.dp)) {
        releases.forEachIndexed { r, rel ->
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    ShapeBadge(if (r == 0) R.drawable.ic_rocket_launch else R.drawable.ic_check, Modifier.padding(end = 12.dp), shape = if (r == 0) MaterialShapes.Sunny else MaterialShapes.Cookie4Sided, tone = if (r == 0) ShapeTone.VIVID else ShapeTone.NEUTRAL, size = 44.dp)
                    Text(rel.version, Modifier.semantics { heading() }, style = MaterialTheme.typography.headlineSmall)
                    if (r == 0) Text("New", Modifier.padding(start = 10.dp).clip(GlassPill).background(c.primary).padding(horizontal = 10.dp, vertical = 3.dp), color = c.onPrimary, style = MaterialTheme.typography.labelMedium)
                    Spacer(Modifier.weight(1f))
                    Text(rel.date, style = MaterialTheme.typography.bodyMedium, color = c.onSurfaceVariant)
                }
                rel.changes.forEach { (kind, text) ->
                    Row {
                        // Each kind of change keeps its own colour from one release to the next.
                        val (fill, ink) = toneColors(ShapeTone.entries[kinds.indexOf(kind) % 3])
                        Text(kind, Modifier.width(84.dp).clip(GlassPill).background(fill).padding(vertical = 4.dp), color = ink, style = MaterialTheme.typography.labelMedium, textAlign = TextAlign.Center)
                        Text(text, Modifier.padding(start = 12.dp), style = MaterialTheme.typography.bodyLarge)
                    }
                }
            }
        }
    }
}

/** Even spacing that never falls under 18dp, so a scrolling row keeps its gaps. */
private val HourSpread = object : Arrangement.Horizontal {
    override val spacing = 18.dp
    override fun Density.arrange(totalSize: Int, sizes: IntArray, layoutDirection: LayoutDirection, outPositions: IntArray) =
        with(Arrangement.SpaceBetween) { arrange(totalSize, sizes, layoutDirection, outPositions) }
}

/** Weather now and the hours ahead on one tonal card. */
@Composable
fun WeatherNow(place: String, degrees: Int, summary: String, @DrawableRes icon: Int, hours: List<Triple<String, Int, Int>>, modifier: Modifier = Modifier) {
    val c = MaterialTheme.colorScheme
    Column(modifier.fillMaxWidth().clip(RoundedCornerShape(StudioShape.Showcase)).background(Brush.linearGradient(listOf(c.primaryContainer, c.tertiaryContainer))).padding(24.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(place, style = MaterialTheme.typography.titleMedium, color = c.onPrimaryContainer)
                Text("$degrees°", style = MaterialTheme.typography.displayLarge, color = c.onPrimaryContainer)
                Text(summary, style = MaterialTheme.typography.bodyLarge, color = c.onPrimaryContainer)
            }
            ShapeBadge(icon, shape = androidx.compose.material3.MaterialShapes.Sunny, tone = ShapeTone.TERTIARY, size = if (isLargeType()) 64.dp else 104.dp)
        }
        // The hours spread across the card when they fit, and scroll when they do not.
        BoxWithConstraints(Modifier.padding(top = 18.dp).fillMaxWidth()) {
        Row(Modifier.horizontalScroll(rememberScrollState()).widthIn(min = maxWidth), horizontalArrangement = HourSpread) {
            hours.forEach { (time, ic, deg) ->
                Column(Modifier.semantics(mergeDescendants = true) { }, horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(time, style = MaterialTheme.typography.labelMedium, color = c.onPrimaryContainer)
                    Icon(painterResource(ic), null, tint = c.onPrimaryContainer)
                    Text("$deg°", style = MaterialTheme.typography.titleSmall, color = c.onPrimaryContainer)
                }
            }
        }
        }
    }
}

/** A pass: what it is for, the code to scan, and the details people get asked for. */
@Composable
fun PassCard(title: String, subtitle: String, code: String, fields: List<Pair<String, String>>, modifier: Modifier = Modifier) {
    val c = MaterialTheme.colorScheme
    // Its own layer, so the ticket's notches are real holes and not painted dots.
    Column(modifier.fillMaxWidth().graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }.clip(RoundedCornerShape(StudioShape.Showcase)).background(c.primary)) {
        // Its own poster across the top, like any ticket worth keeping.
        Box(Modifier.fillMaxWidth().height(132.dp)) { CoverArt(title) }
        Column(Modifier.padding(24.dp)) {
            Text(subtitle, style = MaterialTheme.typography.labelLarge, color = c.onPrimary)
            Text(title, Modifier.semantics { heading() }, style = MaterialTheme.typography.headlineMedium, color = c.onPrimary)
            Row(Modifier.padding(top = 16.dp).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                fields.forEach { (k, v) ->
                    Column(Modifier.weight(1f).semantics(mergeDescendants = true) { }) { Text(k, style = MaterialTheme.typography.labelMedium, color = c.onPrimary); Text(v, style = MaterialTheme.typography.titleMedium, color = c.onPrimary, maxLines = 2, overflow = TextOverflow.Ellipsis) }
                }
            }
        }
        Canvas(Modifier.fillMaxWidth().height(24.dp)) {
            drawCircle(Color.Black, 12.dp.toPx(), Offset(0f, size.height / 2), blendMode = BlendMode.Clear); drawCircle(Color.Black, 12.dp.toPx(), Offset(size.width, size.height / 2), blendMode = BlendMode.Clear)
            drawLine(c.onPrimary.copy(alpha = 0.5f), Offset(24.dp.toPx(), size.height / 2), Offset(size.width - 24.dp.toPx(), size.height / 2), 2.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(6.dp.toPx(), 6.dp.toPx())))
        }
        QrCode(code, "Code for $title", Modifier.align(Alignment.CenterHorizontally).padding(20.dp).width(200.dp))
    }
}

/** Buy box that stays with the reader: price, quantity and the button on one piece of glass. */
@Composable
fun GlassBuyBar(price: String, quantity: Int, onQuantity: (Int) -> Unit, onBuy: () -> Unit, modifier: Modifier = Modifier, buyLabel: String = "Add to cart") {
    GlassPanel(modifier.fillMaxWidth(), RoundedCornerShape(StudioShape.Showcase), GlassTone.THICK) {
        // The price is what must never be cut, so with large type the button takes its own line.
        if (isLargeType()) Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            SpreadRow { Text(price, Modifier.padding(start = 10.dp), style = MaterialTheme.typography.titleLarge, maxLines = 1); GlassStepper(quantity, onQuantity, "Quantity", range = 1..9) }
            GlassButton(buyLabel, onBuy, Modifier.fillMaxWidth(), tone = GlassTone.PROMINENT)
        } else Row(Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(price, Modifier.padding(start = 10.dp).weight(1f), style = MaterialTheme.typography.titleLarge, maxLines = 1)
            GlassStepper(quantity, onQuantity, "Quantity", range = 1..9)
            GlassButton(buyLabel, onBuy, tone = GlassTone.PROMINENT)
        }
    }
}

/** Compose box on glass: grows to five lines, and the send button only exists when there is something to send. */
@Composable
fun GlassComposer(value: String, onValueChange: (String) -> Unit, onSend: () -> Unit, modifier: Modifier = Modifier, placeholder: String = "Message", onAttach: (() -> Unit)? = null) {
    val c = MaterialTheme.colorScheme
    Row(modifier.fillMaxWidth(), verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        if (onAttach != null) GlassIconButton(R.drawable.ic_add, "Attach", onAttach, size = 52.dp)
        GlassPanel(Modifier.weight(1f).heightIn(min = 52.dp), RoundedCornerShape(StudioShape.Glance), contentAlignment = Alignment.CenterStart) {
            Row(verticalAlignment = Alignment.Bottom) {
                BasicTextField(
                    value, onValueChange, Modifier.weight(1f).padding(horizontal = 18.dp, vertical = 14.dp).semantics { contentDescription = placeholder },
                    textStyle = MaterialTheme.typography.bodyLarge.copy(color = c.onSurface), maxLines = 5, cursorBrush = SolidColor(c.primary),
                    decorationBox = { f -> if (value.isEmpty()) Text(placeholder, style = MaterialTheme.typography.bodyLarge, color = c.onSurfaceVariant); f() },
                )
                AnimatedVisibility(value.isNotBlank(), enter = scaleIn(motion(Feel.EXPRESSIVE)) + fadeIn(), exit = scaleOut() + fadeOut()) {
                    GlassPanel(Modifier.padding(2.dp).size(48.dp), GlassPill, GlassTone.PROMINENT, onClick = onSend, contentDescription = "Send") { Icon(painterResource(R.drawable.ic_send), null, Modifier.size(22.dp)) }
                }
            }
        }
    }
}

/** Corner radii of bubble [index]: runs from one person nest together, the last one keeps its tail corner. Pure, tested. */
fun bubbleRun(senders: List<Boolean>, index: Int): Pair<Boolean, Boolean> =
    (index == 0 || senders[index - 1] != senders[index]) to (index == senders.lastIndex || senders[index + 1] != senders[index])

/** One message in a run; [first] and [last] come from [bubbleRun]. */
@Composable
fun RunBubble(text: String, mine: Boolean, first: Boolean, last: Boolean, modifier: Modifier = Modifier, time: String? = null, reaction: String? = null) {
    val c = MaterialTheme.colorScheme
    val big = 26.dp; val tight = 8.dp
    val shape = if (mine) RoundedCornerShape(big, if (first) big else tight, if (last) big else tight, big) else RoundedCornerShape(if (first) big else tight, big, big, if (last) big else tight)
    Column(modifier.fillMaxWidth(), horizontalAlignment = if (mine) Alignment.End else Alignment.Start) {
        Box {
            Text(
                text, Modifier.padding(bottom = if (reaction != null) 12.dp else 0.dp).widthIn(max = 280.dp).clip(shape).background(if (mine) Brush.linearGradient(listOf(c.primary, androidx.compose.ui.graphics.lerp(c.primary, c.tertiary, 0.55f))) else SolidColor(c.surfaceContainerHighest)).padding(horizontal = 16.dp, vertical = 10.dp),
                color = if (mine) c.onPrimary else c.onSurface, style = MaterialTheme.typography.bodyLarge,
            )
            if (reaction != null) Text(reaction, Modifier.align(if (mine) Alignment.BottomStart else Alignment.BottomEnd).padding(horizontal = 8.dp).clip(GlassPill).background(c.surface).border(1.dp, c.outlineVariant, GlassPill).padding(horizontal = 8.dp, vertical = 2.dp), style = MaterialTheme.typography.labelMedium)
        }
        if (last && time != null) Text(time, Modifier.padding(horizontal = 8.dp, vertical = 4.dp), style = MaterialTheme.typography.labelSmall, color = c.onSurfaceVariant)
    }
}
