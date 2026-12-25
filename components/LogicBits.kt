package com.lordreset.fnb58.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import kotlin.math.max
import kotlin.math.min

/** Luhn checksum: true for a valid card number string (digits only, length>=2). Pure, tested. */
fun luhnValid(number: String) : Boolean = luhnValidBackend(number = number)

/** Formats card digits into groups of 4. Pure, tested. */
fun formatCardNumber(raw: String) : String = formatCardNumberBackend(raw = raw)

/** Masks a card number keeping last 4 digits. Pure, tested. */
fun maskCardNumber(raw: String) : String = maskCardNumberBackend(raw = raw)


/** Avatar overflow: how many to show vs "+N". Pure, tested. */
fun avatarOverflow(total: Int, maxVisible: Int) : Pair<Int, Int> = avatarOverflowBackend(total = total, maxVisible = maxVisible)

/** Collapses breadcrumbs to first + ellipsis + last N. Pure, tested. */
fun collapseBreadcrumbs(items: List<String>, maxVisible: Int = 3) : List<String> = collapseBreadcrumbsBackend(items = items, maxVisible = maxVisible)

/** Countdown state. */
data class CountdownState(val hours: Int, val minutes: Int, val seconds: Int, val finished: Boolean)

/** Breaks milliseconds into h/m/s countdown state. Pure, tested. */
fun countdownState(remainingMs: Long) : CountdownState = countdownStateBackend(remainingMs = remainingMs)

/** Formats countdown as HH:MM:SS or MM:SS. Pure, tested. */
fun formatCountdown(remainingMs: Long) : String = formatCountdownBackend(remainingMs = remainingMs)

/** A credit card visual. */
@Composable
fun CreditCardDisplay(number: String, name: String, expiry: String, modifier: Modifier = Modifier) = CreditCardDisplayBackend(number = number, name = name, expiry = expiry, modifier = modifier)

/** Avatar group with overflow. */
@Composable
fun AvatarGroup(names: List<String>, maxVisible: Int = 4, modifier: Modifier = Modifier) = AvatarGroupBackend(names = names, maxVisible = maxVisible, modifier = modifier)

/** Breadcrumb row with collapse. */
@Composable
fun BreadcrumbBar(items: List<String>, modifier: Modifier = Modifier) = BreadcrumbBarBackend(items = items, modifier = modifier)

/** Countdown display. */
@Composable
fun CountdownCard(remainingMs: Long, label: String = "Time left", modifier: Modifier = Modifier) = CountdownCardBackend(remainingMs = remainingMs, label = label, modifier = modifier)

// Backends: the bodies behind the one-line presets above.

@Composable
fun CreditCardDisplayBackend(number: String, name: String, expiry: String, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    val formatted = formatCardNumber(number).ifEmpty { "•••• •••• •••• ••••" }
    val valid = luhnValid(number.filter { it.isDigit() })
    Surface(shape = MaterialTheme.shapes.extraLarge, color = colors.primaryContainer, modifier = modifier.fillMaxWidth()) {
        Column(Modifier.padding(Space.Wide)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("CARD", style = MaterialTheme.typography.labelMedium, color = colors.onPrimaryContainer.copy(alpha = 0.7f))
                Text(if (valid) "VALID" else "CHECK", style = MaterialTheme.typography.labelSmall, color = colors.onPrimaryContainer.copy(alpha = 0.7f))
            }
            Spacer(Modifier.height(Space.Loose))
            Text(formatted, style = MaterialTheme.typography.titleLarge.copy(fontFeatureSettings = "tnum"), color = colors.onPrimaryContainer)
            Spacer(Modifier.height(Space.Roomy))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Column { Text("CARDHOLDER", style = MaterialTheme.typography.labelSmall, color = colors.onPrimaryContainer.copy(alpha = 0.7f)); Text(name.ifEmpty { "YOUR NAME" }, style = MaterialTheme.typography.bodyMedium, color = colors.onPrimaryContainer) }
                Column(horizontalAlignment = Alignment.End) { Text("EXPIRES", style = MaterialTheme.typography.labelSmall, color = colors.onPrimaryContainer.copy(alpha = 0.7f)); Text(expiry.ifEmpty { "MM/YY" }, style = MaterialTheme.typography.bodyMedium, color = colors.onPrimaryContainer) }
            }
        }
    }
}

@Composable
fun AvatarGroupBackend(names: List<String>, maxVisible: Int, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    val (shown, overflow) = avatarOverflow(names.size, maxVisible)
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        names.take(shown).forEachIndexed { i, name ->
            val initials = name.split(" ").filter { it.isNotBlank() }.take(2).map { it.first().uppercaseChar() }.joinToString("")
            Surface(shape = CircleShape, color = listOf(colors.primaryContainer, colors.secondaryContainer, colors.tertiaryContainer)[i % 3], modifier = Modifier.size(36.dp)) {
                Box(contentAlignment = Alignment.Center) { Text(initials, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold) }
            }
            Spacer(Modifier.width(Space.Snug))
        }
        if (overflow > 0) {
            Surface(shape = CircleShape, color = colors.surfaceContainerHigh, modifier = Modifier.size(36.dp)) {
                Box(contentAlignment = Alignment.Center) { Text("+$overflow", style = MaterialTheme.typography.labelSmall) }
            }
        }
    }
}

@Composable
fun BreadcrumbBarBackend(items: List<String>, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    val shown = collapseBreadcrumbs(items, maxVisible = 4)
    Row(modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        shown.forEachIndexed { i, item ->
            val last = i == shown.lastIndex
            Text(
                item,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = if (last) FontWeight.Bold else FontWeight.Normal,
                color = if (last) colors.onSurface else colors.primary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (!last) Text("  /  ", style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
        }
    }
}

@Composable
fun CountdownCardBackend(remainingMs: Long, label: String, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    val state = countdownState(remainingMs)
    Surface(shape = MaterialTheme.shapes.large, color = if (state.finished) colors.errorContainer else colors.surfaceContainerLow, modifier = modifier.fillMaxWidth()) {
        Column(Modifier.padding(Space.Roomy), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(label, style = MaterialTheme.typography.labelMedium, color = if (state.finished) colors.onErrorContainer else colors.onSurfaceVariant)
            Spacer(Modifier.height(Space.Cozy))
            Text(
                formatCountdown(remainingMs),
                style = MaterialTheme.typography.displaySmall.copy(fontFeatureSettings = "tnum"),
                fontWeight = FontWeight.Bold,
                color = if (state.finished) colors.onErrorContainer else colors.onSurface,
            )
            if (state.finished) Text("Finished", style = MaterialTheme.typography.labelSmall, color = colors.onErrorContainer)
        }
    }
}

// Backends: the bodies behind the one-line presets above.

fun luhnValidBackend(number: String) : Boolean {
    val digits = number.filter { it.isDigit() }
    if (digits.length < 2 || digits.length != number.length) return false
    var sum = 0
    var dbl = false
    for (i in digits.indices.reversed()) {
        var d = digits[i] - '0'
        if (dbl) {
            d *= 2
            if (d > 9) d -= 9
        }
        sum += d
        dbl = !dbl
    }
    return sum % 10 == 0
}

fun formatCardNumberBackend(raw: String) : String {
    val digits = raw.filter { it.isDigit() }.take(19)
    return digits.chunked(4).joinToString(" ")
}

fun maskCardNumberBackend(raw: String) : String {
    val digits = raw.filter { it.isDigit() }
    if (digits.length <= 4) return digits
    val masked = "•".repeat(digits.length - 4) + digits.takeLast(4)
    return masked.chunked(4).joinToString(" ")
}

fun avatarOverflowBackend(total: Int, maxVisible: Int) : Pair<Int, Int> {
    val maxV = max(0, maxVisible)
    if (total <= 0) return 0 to 0
    if (maxV == 0) return 0 to total
    if (total <= maxV) return total to 0
    val shown = max(1, maxV - 1)
    return shown to (total - shown)
}

fun collapseBreadcrumbsBackend(items: List<String>, maxVisible: Int) : List<String> {
    if (items.size <= maxVisible || maxVisible < 2) return items
    val tail = maxVisible - 2
    return listOf(items.first(), "…") + items.takeLast(tail)
}

fun countdownStateBackend(remainingMs: Long) : CountdownState {
    val total = max(0L, remainingMs) / 1000
    val h = (total / 3600).toInt()
    val m = ((total % 3600) / 60).toInt()
    val s = (total % 60).toInt()
    return CountdownState(h, m, s, remainingMs <= 0L)
}

fun formatCountdownBackend(remainingMs: Long) : String {
    val c = countdownState(remainingMs)
    return if (c.hours > 0) "%d:%02d:%02d".format(c.hours, c.minutes, c.seconds)
    else "%02d:%02d".format(c.minutes, c.seconds)
}
