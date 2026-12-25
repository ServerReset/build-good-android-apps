package com.lordreset.fnb58.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.lordreset.fnb58.core.R

/** Appends [digit] to a PIN-ish string, digits only, capped at [max]. Pure, tested. */
fun appendDigit(current: String, digit: Char, max: Int): String =
    if (!digit.isDigit() || current.length >= max) current else current + digit

/** Drops the last character. Pure, tested. */
fun backspace(current: String): String = current.dropLast(1)

/**
 * A dial pad for PIN / amount entry: round keys, a quiet backspace, and the
 * zero row balanced so the pad stays symmetric at any width.
 */
@Composable
fun NumberPad(
    onDigit: (Char) -> Unit,
    onBackspace: () -> Unit,
    modifier: Modifier = Modifier,
) = NumberPadBackend(onDigit = onDigit, onBackspace = onBackspace, modifier = modifier)

/**
 * A grid of colour swatches; the selected one carries a ring. Used for theme
 * or tag colours.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ColorSwatchPicker(
    colors: List<Color>,
    selected: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) = ColorSwatchPickerBackend(colors = colors, selected = selected, onSelect = onSelect, modifier = modifier)

// Backends: the bodies behind the one-line presets above.

@Composable
fun NumberPadBackend(onDigit: (Char) -> Unit, onBackspace: () -> Unit, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    @Composable
    fun key(label: String, onClick: () -> Unit) {
        Surface(
            shape = CircleShape,
            color = colors.surfaceContainerHigh,
            modifier = Modifier.size(Space.Ledge).clip(CircleShape).clickable(onClick = onClick),
        ) {
            Box(contentAlignment = Alignment.Center) {
                if (label == "⌫") {
                    Icon(painterResource(R.drawable.ic_close), "Backspace", Modifier.size(Space.Wide), tint = colors.onSurfaceVariant)
                } else {
                    Text(label, style = MaterialTheme.typography.titleLarge)
                }
            }
        }
    }
    Column(modifier, verticalArrangement = Arrangement.spacedBy(Space.Compact), horizontalAlignment = Alignment.CenterHorizontally) {
        listOf("123", "456", "789").forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(Space.Compact)) {
                row.forEach { digit -> key(digit.toString()) { onDigit(digit) } }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(Space.Compact), verticalAlignment = Alignment.CenterVertically) {
            Spacer(Modifier.size(Space.Ledge))
            key("0") { onDigit('0') }
            key("⌫") { onBackspace() }
        }
    }
}

@Composable
fun ColorSwatchPickerBackend(colors: List<Color>, selected: Int, onSelect: (Int) -> Unit, modifier: Modifier) {
    val outline = MaterialTheme.colorScheme.onSurface
    FlowRow(
        modifier,
        horizontalArrangement = Arrangement.spacedBy(Space.Compact),
        verticalArrangement = Arrangement.spacedBy(Space.Compact),
    ) {
        colors.forEachIndexed { index, color ->
            Box(
                Modifier
                    .size(Space.Gap)
                    .clip(CircleShape)
                    .background(color)
                    .then(
                        if (index == selected) Modifier.border(3.dp, outline, CircleShape) else Modifier,
                    )
                    .clickable { onSelect(index) },
            )
        }
    }
}
