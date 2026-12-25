package com.lordreset.fnb58.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.lordreset.fnb58.ui.theme.StudioShape

/** Digits only, capped at [length]. Pure, so it is unit-tested. */
fun sanitizedPin(raw: String, length: Int): String = raw.filter { it.isDigit() }.take(length)

/**
 * A PIN / OTP entry: one hidden field drives a row of digit boxes, so paste,
 * autofill and the keyboard all behave like a normal text field while the
 * display stays tidy. [onComplete] fires the moment the last digit lands.
 */
@Composable
fun PinInput(
    modifier: Modifier = Modifier,
    length: Int = 6,
    onComplete: (String) -> Unit = {},
) = PinInputBackend(modifier = modifier, length = length, onComplete = onComplete)

// Backends: the bodies behind the one-line presets above.

@Composable
fun PinInputBackend(modifier: Modifier, length: Int, onComplete: (String) -> Unit) {
    var pin by remember { mutableStateOf("") }
    val colors = MaterialTheme.colorScheme
    Box(modifier) {
        Row(horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(Space.Small)) {
            repeat(length) { index ->
                val filled = index < pin.length
                val active = index == pin.length
                Box(
                    Modifier
                        .size(Space.Broad)
                        .background(
                            if (filled) colors.primaryContainer else colors.surfaceContainerHigh,
                            StudioShape.let { androidx.compose.foundation.shape.RoundedCornerShape(it.Small) },
                        )
                        .then(
                            if (active) Modifier.border(Space.Tiny, colors.primary, androidx.compose.foundation.shape.RoundedCornerShape(StudioShape.Small)) else Modifier,
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        if (filled) "•" else "",
                        style = MaterialTheme.typography.headlineSmall,
                        color = colors.onPrimaryContainer,
                    )
                }
            }
        }
        BasicTextField(
            value = pin,
            onValueChange = {
                pin = sanitizedPin(it, length)
                if (pin.length == length) onComplete(pin)
            },
            modifier = Modifier.fillMaxWidth().alpha(0.01f),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
            cursorBrush = SolidColor(colors.primary),
        )
        Spacer(Modifier.width(Space.None))
    }
}
