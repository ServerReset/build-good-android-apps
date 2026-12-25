package com.lordreset.fnb58.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow

/** WCAG relative luminance of an opaque colour. Pure, tested. */
fun relativeLuminance(color: Color) : Float = relativeLuminanceBackend(color = color)

/** WCAG contrast ratio between two colours (1..21, order-independent). Pure, tested. */
fun contrastRatio(a: Color, b: Color) : Float = contrastRatioBackend(a = a, b = b)

/** The WCAG grade for a ratio: AAA >= 7, AA >= 4.5, AA large text >= 3, else fail. Pure, tested. */
fun contrastGrade(ratio: Float) : String = contrastGradeBackend(ratio = ratio)

/**
 * A two-colour contrast checker: swatches, the measured ratio and its WCAG
 * grade - the tool you want before shipping a palette.
 */
@Composable
fun ContrastChecker(foreground: Color, background: Color, modifier: Modifier = Modifier) = ContrastCheckerBackend(foreground = foreground, background = background, modifier = modifier)

/** One unit of a [UnitConverter]: its label and how many base units it is. */
data class UnitOption(val label: String, val factor: Float)

/** A unit list for one kind of measure (length, mass...), base unit first. */
data class UnitGroup(val name: String, val units: List<UnitOption>)

/** Converts through the shared base unit. Pure, tested. */
fun convertUnits(value: Float, from: UnitOption, to: UnitOption): Float =
    if (to.factor == 0f) 0f else value * from.factor / to.factor

/** Two dropdowns and a value field, converting live between the chosen units. */
@Composable
fun UnitConverter(groups: List<UnitGroup>, modifier: Modifier = Modifier) = UnitConverterBackend(groups = groups, modifier = modifier)

/**
 * Before/after comparison: two full-bleed panes with a draggable divider. The
 * fraction is clamped by [splitFraction], so neither side can vanish.
 */
@Composable
fun BeforeAfterSlider(modifier: Modifier = Modifier, beforeColor: Color = MaterialTheme.colorScheme.primaryContainer, afterColor: Color = MaterialTheme.colorScheme.tertiaryContainer, beforeLabel: String = "Before", afterLabel: String = "After") = BeforeAfterSliderBackend(modifier = modifier, beforeColor = beforeColor, afterColor = afterColor, beforeLabel = beforeLabel, afterLabel = afterLabel)

// Backends: the bodies behind the one-line presets above.

@Composable
fun ContrastCheckerBackend(foreground: Color, background: Color, modifier: Modifier) {
    val ratio = contrastRatio(foreground, background)
    val grade = contrastGrade(ratio)
    Surface(shape = MaterialTheme.shapes.largeIncreased, color = background, modifier = modifier.fillMaxWidth()) {
        Column(Modifier.padding(Space.Roomy)) {
            Text("The quick brown fox", color = foreground, style = MaterialTheme.typography.titleMedium)
            Text("jumps over the lazy dog", color = foreground, style = MaterialTheme.typography.bodySmall)
            Spacer(Modifier.height(Space.Compact))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.width(Space.Wide).height(Space.Wide).background(foreground))
                Spacer(Modifier.width(Space.Cozy))
                Text("ratio %.2f:1 · %s".format(ratio, grade), color = foreground, style = MaterialTheme.typography.labelMedium)
            }
        }
    }
}

@Composable
fun UnitConverterBackend(groups: List<UnitGroup>, modifier: Modifier) {
    val group = groups.firstOrNull() ?: return
    var raw by remember { mutableStateOf("1") }
    var from by remember { mutableStateOf(group.units.first()) }
    var to by remember { mutableStateOf(group.units.getOrElse(1) { group.units.first() }) }
    var open by remember { mutableStateOf(false) }
    val value = raw.toFloatOrNull() ?: 0f
    val result = convertUnits(value, from, to)
    Column(modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = raw,
            onValueChange = { raw = it },
            label = { Text("Value") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(Space.Small))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box {
                TextButton(onClick = { open = true }) { Text(from.label) }
                DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
                    group.units.forEach { unit ->
                        DropdownMenuItem(text = { Text(unit.label) }, onClick = {
                            from = unit
                            open = false
                        })
                    }
                }
            }
            Text("→", style = MaterialTheme.typography.titleMedium)
            TextButton(onClick = {
                val tmp = from
                from = to
                to = tmp
            }) { Text(to.label) }
        }
        Text(
            "%.3f %s".format(result, to.label),
            style = MaterialTheme.typography.titleMedium.copy(fontFeatureSettings = "tnum"),
        )
    }
}

@Composable
fun BeforeAfterSliderBackend(modifier: Modifier, beforeColor: Color, afterColor: Color, beforeLabel: String, afterLabel: String) {
    val colors = MaterialTheme.colorScheme
    var fraction by remember { mutableFloatStateOf(0.5f) }
    var widthPx by remember { mutableFloatStateOf(1f) }
    Box(
        modifier
            .fillMaxWidth()
            .height(160.dp)
            .background(afterColor)
            .pointerInput(Unit) {
                detectHorizontalDragGestures { change, _ ->
                    fraction = splitFraction(change.position.x, widthPx)
                }
            },
    ) {
        Box(Modifier.fillMaxSize().align(Alignment.BottomEnd).padding(Space.Small)) {
            Text(afterLabel, color = colors.onTertiaryContainer, modifier = Modifier.align(Alignment.BottomEnd))
        }
        Box(
            Modifier
                .fillMaxHeight()
                .fillMaxWidth(fraction)
                .background(beforeColor),
        ) {
            Text(
                beforeLabel,
                color = colors.onPrimaryContainer,
                modifier = Modifier.align(Alignment.BottomStart).padding(Space.Small),
            )
        }
        Box(
            Modifier
                .fillMaxHeight()
                .width(3.dp)
                .background(colors.onSurface)
                .align(Alignment.CenterStart)
                .offset { androidx.compose.ui.unit.IntOffset((fraction * widthPx).toInt(), 0) },
        )
    }
    Spacer(Modifier.height(Space.Tiny))
}

// Backends: the bodies behind the one-line presets above.

fun relativeLuminanceBackend(color: Color) : Float {
    fun channel(v: Float): Float = if (v <= 0.03928f) v / 12.92f else ((v + 0.055f) / 1.055f).pow(2.4f)
    return 0.2126f * channel(color.red) + 0.7152f * channel(color.green) + 0.0722f * channel(color.blue)
}

fun contrastRatioBackend(a: Color, b: Color) : Float {
    val la = relativeLuminance(a)
    val lb = relativeLuminance(b)
    return (max(la, lb) + 0.05f) / (min(la, lb) + 0.05f)
}

// Backends: the bodies behind the one-line presets above.

fun contrastGradeBackend(ratio: Float) : String = when {
    ratio >= 7f -> "AAA"
    ratio >= 4.5f -> "AA"
    ratio >= 3f -> "AA (large text)"
    else -> "Fail"
}
