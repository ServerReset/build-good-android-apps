package com.lordreset.fnb58.ui.components

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

/** Clamps a quantity to its allowed range. Pure, so it is unit-tested. */
fun clampQuantity(value: Int, min: Int, max: Int): Int = value.coerceIn(min, max)

/**
 * A −/+ stepper for a bounded integer (ticket counts, group numbers): the value
 * is the biggest thing in the row and the two round buttons carry the state
 * (disabled at the ends).
 */
@Composable
fun QuantityStepper(
    value: Int,
    onValueChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    min: Int = 0,
    max: Int = 99,
    step: Int = 1,
) = QuantityStepperBackend(value = value, onValueChange = onValueChange, modifier = modifier, min = min, max = max, step = step)

// Backends: the bodies behind the one-line presets above.

@Composable
fun QuantityStepperBackend(value: Int, onValueChange: (Int) -> Unit, modifier: Modifier, min: Int, max: Int, step: Int) {
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        MorphIconButton(
            onClick = { onValueChange(clampQuantity(value - step, min, max)) },
            description = "Decrease",
            enabled = value > min,
            filled = true,
        ) { Text("−", style = MaterialTheme.typography.titleLarge) }
        Text(
            "$value",
            modifier = Modifier.widthIn(min = 44.dp),
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.titleMedium.copy(fontFeatureSettings = "tnum"),
        )
        MorphIconButton(
            onClick = { onValueChange(clampQuantity(value + step, min, max)) },
            description = "Increase",
            enabled = value < max,
            filled = true,
        ) { Text("+", style = MaterialTheme.typography.titleLarge) }
    }
}
