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
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/** Gauge level 0..segments-1 from value/min/max. Pure, tested. */
fun gaugeLevel(value: Float, minValue: Float, maxValue: Float, segments: Int) : Int = gaugeLevelBackend(value = value, minValue = minValue, maxValue = maxValue, segments = segments)

/** Carousel next index (wraps). Pure, tested. */
fun carouselNext(current: Int, size: Int) : Int = carouselNextBackend(current = current, size = size)
fun carouselAdvance(current: Int, delta: Int, size: Int) : Int = carouselAdvanceBackend(current = current, delta = delta, size = size)

/** Masks digits except last N. Pure, tested. */
fun maskDigits(raw: String, visibleTail: Int = 4, maskChar: Char = '•') : String = maskDigitsBackend(raw = raw, visibleTail = visibleTail, maskChar = maskChar)

/** Formats SSN as ***-**-1234 style (masked, last 4 visible). Pure, tested. */
fun formatMaskedSsn(raw: String) : String = formatMaskedSsnBackend(raw = raw)

/** Formats PIN as bullets for entered count. Pure, tested. */
fun formatPinBullets(raw: String, length: Int = 4) : String = formatPinBulletsBackend(raw = raw, length = length)

/** Order tracking step. */
data class TrackStep(val label: String, val time: String?, val done: Boolean)

/** Build tracking states: marks steps done up to lastDoneIndex. Pure, tested. */
fun buildTrackSteps(labels: List<String>, times: List<String?>, lastDoneIndex: Int): List<TrackStep> =
    labels.mapIndexed { i, label -> TrackStep(label, times.getOrNull(i), i <= lastDoneIndex) }

/** Segmented gauge. */
@Composable
fun SegmentedGauge(label: String, value: Float, minValue: Float = 0f, maxValue: Float = 100f, segments: Int = 10, modifier: Modifier = Modifier) = SegmentedGaugeBackend(label = label, value = value, minValue = minValue, maxValue = maxValue, segments = segments, modifier = modifier)

/** Promo banner carousel. */
@Composable
fun PromoCarousel(banners: List<Pair<String, String>>, modifier: Modifier = Modifier) = PromoCarouselBackend(banners = banners, modifier = modifier)

/** Masked PIN/SSN inputs. */
@Composable
fun MaskedInputs(pin: String, onPinChange: (String) -> Unit, ssn: String, onSsnChange: (String) -> Unit, modifier: Modifier = Modifier) = MaskedInputsBackend(pin = pin, onPinChange = onPinChange, ssn = ssn, onSsnChange = onSsnChange, modifier = modifier)

/** Order tracking timeline with timestamps. */
@Composable
fun OrderTracking(steps: List<TrackStep>, modifier: Modifier = Modifier) = OrderTrackingBackend(steps = steps, modifier = modifier)

/** Expandable settings matrix. */
@Composable
fun SettingsMatrix(rows: List<Triple<String, String, Boolean>>, onToggle: (Int, Boolean) -> Unit, modifier: Modifier = Modifier) = SettingsMatrixBackend(rows = rows, onToggle = onToggle, modifier = modifier)

// Backends: the bodies behind the one-line presets above.

@Composable
fun SegmentedGaugeBackend(label: String, value: Float, minValue: Float, maxValue: Float, segments: Int, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    val level = gaugeLevel(value, minValue, maxValue, segments)
    Column(modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, style = MaterialTheme.typography.labelLarge)
            Text("${value.roundToInt()}/${maxValue.roundToInt()}", style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"), color = colors.onSurfaceVariant)
        }
        Spacer(Modifier.height(Space.Small))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(Space.Snug)) {
            repeat(segments.coerceAtLeast(1)) { i ->
                val active = i < level
                val color = when {
                    !active -> colors.surfaceContainerHighest
                    i < segments * 0.6 -> colors.primary
                    i < segments * 0.8 -> colors.tertiary
                    else -> colors.error
                }
                Box(Modifier.weight(1f).height(Space.Compact).clip(MaterialTheme.shapes.extraSmall).background(color))
            }
        }
    }
}

@Composable
fun PromoCarouselBackend(banners: List<Pair<String, String>>, modifier: Modifier) {
    var index by remember { mutableStateOf(0) }
    val safeIndex = carouselNext(index, banners.size)
    val (title, body) = banners.getOrNull(safeIndex) ?: ("No promos" to "")
    val colors = MaterialTheme.colorScheme
    Surface(shape = MaterialTheme.shapes.large, color = colors.primaryContainer, modifier = modifier.fillMaxWidth()) {
        Column(Modifier.padding(Space.Roomy)) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = colors.onPrimaryContainer)
            Spacer(Modifier.height(Space.Snug))
            Text(body, style = MaterialTheme.typography.bodySmall, color = colors.onPrimaryContainer.copy(alpha = 0.85f))
            Spacer(Modifier.height(Space.Compact))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("${safeIndex + 1}/${banners.size.coerceAtLeast(1)}", style = MaterialTheme.typography.labelSmall, color = colors.onPrimaryContainer)
                Row {
                    TextButton(onClick = { index = carouselAdvance(safeIndex, -1, banners.size) }) { Text("Prev") }
                    TextButton(onClick = { index = carouselAdvance(safeIndex, 1, banners.size) }) { Text("Next") }
                }
            }
        }
    }
}

@Composable
fun MaskedInputsBackend(pin: String, onPinChange: (String) -> Unit, ssn: String, onSsnChange: (String) -> Unit, modifier: Modifier) {
    Column(modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = formatPinBullets(pin, 6),
            onValueChange = { onPinChange(it.filter { c -> c.isDigit() }.take(6)) },
            label = { Text("PIN (6 digits)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(Space.Small))
        OutlinedTextField(
            value = formatMaskedSsn(ssn),
            onValueChange = { onSsnChange(it.filter { c -> c.isDigit() }.take(9)) },
            label = { Text("SSN (masked)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
fun OrderTrackingBackend(steps: List<TrackStep>, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    Column(modifier.fillMaxWidth()) {
        steps.forEachIndexed { i, step ->
            Row(Modifier.fillMaxWidth()) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.width(Space.Deep)) {
                    Box(Modifier.size(Space.Roomy).clip(CircleShape).background(if (step.done) colors.primary else colors.outlineVariant))
                    if (i != steps.lastIndex) Box(Modifier.width(Space.Tiny).height(Space.Deep).background(if (step.done) colors.primary else colors.outlineVariant))
                }
                Spacer(Modifier.width(Space.Small))
                Column(Modifier.padding(bottom = if (i == steps.lastIndex) Space.None else Space.Small)) {
                    Text(step.label, style = MaterialTheme.typography.bodyMedium, fontWeight = if (step.done) FontWeight.Medium else FontWeight.Normal)
                    Text(step.time ?: "Pending", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
                }
            }
        }
    }
}

@Composable
fun SettingsMatrixBackend(rows: List<Triple<String, String, Boolean>>, onToggle: (Int, Boolean) -> Unit, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    Surface(shape = MaterialTheme.shapes.large, color = colors.surfaceContainerLow, modifier = modifier.fillMaxWidth()) {
        Column {
            rows.forEachIndexed { i, (title, subtitle, checked) ->
                Row(Modifier.fillMaxWidth().padding(horizontal = Space.Roomy, vertical = Space.Compact), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(title, style = MaterialTheme.typography.bodyMedium)
                        Text(subtitle, style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
                    }
                    Switch(checked = checked, onCheckedChange = { onToggle(i, it) })
                }
                if (i != rows.lastIndex) androidx.compose.material3.HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.4f))
            }
        }
    }
}

// Backends: the bodies behind the one-line presets above.

fun gaugeLevelBackend(value: Float, minValue: Float, maxValue: Float, segments: Int) : Int {
    val segs = max(1, segments)
    if (maxValue <= minValue) return 0
    val frac = ((value - minValue) / (maxValue - minValue)).coerceIn(0f, 1f)
    val level = (frac * segs).roundToInt()
    return level.coerceIn(0, segs)
}

fun carouselNextBackend(current: Int, size: Int) : Int {
    if (size <= 0) return 0
    return ((current % size) + size) % size
}

fun carouselAdvanceBackend(current: Int, delta: Int, size: Int) : Int {
    if (size <= 0) return 0
    val base = ((current % size) + size) % size
    return ((base + delta) % size + size) % size
}

fun maskDigitsBackend(raw: String, visibleTail: Int, maskChar: Char) : String {
    val digits = raw.filter { it.isDigit() }
    if (digits.isEmpty()) return ""
    val tail = visibleTail.coerceIn(0, digits.length)
    val head = digits.length - tail
    return maskChar.toString().repeat(head) + digits.takeLast(tail)
}

fun formatMaskedSsnBackend(raw: String) : String {
    val digits = raw.filter { it.isDigit() }.take(9)
    if (digits.isEmpty()) return ""
    val masked = maskDigits(digits, visibleTail = 4)
    val padded = masked.padStart(digits.length, '•')
    return when {
        padded.length <= 3 -> padded
        padded.length <= 5 -> padded.take(3) + "-" + padded.drop(3)
        else -> padded.take(3) + "-" + padded.drop(3).take(2) + "-" + padded.drop(5)
    }
}

fun formatPinBulletsBackend(raw: String, length: Int) : String {
    val count = raw.filter { it.isDigit() }.take(length).length
    return "•".repeat(count)
}
