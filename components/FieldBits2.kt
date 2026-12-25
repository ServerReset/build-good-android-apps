package com.lordreset.fnb58.ui.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation

/**
 * Digits typed become cents-first money: "1" -> "$0.01", "123" -> "$1.23".
 * Non-digits are ignored and the length is capped. Pure, tested.
 */
fun formatCurrencyInput(raw: String) : String = formatCurrencyInputBackend(raw = raw)

/**
 * A US phone number from any input: "(555) 123-4567" once it has enough
 * digits, grouped progressively while typing. Pure, tested.
 */
fun formatUsPhone(raw: String) : String = formatUsPhoneBackend(raw = raw)

/** A money field that formats while you type. */
@Composable
fun CurrencyField(value: String, onValueChange: (String) -> Unit, modifier: Modifier = Modifier, label: String = "Amount") = CurrencyFieldBackend(value = value, onValueChange = onValueChange, modifier = modifier, label = label)

/** A phone field that formats as US while you type. */
@Composable
fun PhoneField(value: String, onValueChange: (String) -> Unit, modifier: Modifier = Modifier, label: String = "Phone") = PhoneFieldBackend(value = value, onValueChange = onValueChange, modifier = modifier, label = label)

/** A password field with a Show/Hide toggle (no eye glyph needed). */
@Composable
fun PasswordField(value: String, onValueChange: (String) -> Unit, modifier: Modifier = Modifier, label: String = "Password") = PasswordFieldBackend(value = value, onValueChange = onValueChange, modifier = modifier, label = label)

// Backends: the bodies behind the one-line presets above.

@Composable
fun CurrencyFieldBackend(value: String, onValueChange: (String) -> Unit, modifier: Modifier, label: String) {
    OutlinedTextField(
        value = value,
        onValueChange = { onValueChange(formatCurrencyInput(it)) },
        label = { Text(label) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        modifier = modifier.fillMaxWidth(),
    )
}

@Composable
fun PhoneFieldBackend(value: String, onValueChange: (String) -> Unit, modifier: Modifier, label: String) {
    OutlinedTextField(
        value = value,
        onValueChange = { onValueChange(formatUsPhone(it)) },
        label = { Text(label) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
        modifier = modifier.fillMaxWidth(),
    )
}

@Composable
fun PasswordFieldBackend(value: String, onValueChange: (String) -> Unit, modifier: Modifier, label: String) {
    var visible by remember { mutableStateOf(false) }
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        singleLine = true,
        visualTransformation = if (visible) VisualTransformation.None else PasswordVisualTransformation(),
        trailingIcon = {
            TextButton(onClick = { visible = !visible }) {
                Text(if (visible) "Hide" else "Show", style = MaterialTheme.typography.labelMedium)
            }
        },
        modifier = modifier.fillMaxWidth(),
    )
}

// Backends: the bodies behind the one-line presets above.

fun formatCurrencyInputBackend(raw: String) : String {
    val digits = raw.filter { it.isDigit() }.trimStart('0').take(11)
    if (digits.isEmpty()) return ""
    val cents = digits.toLong()
    return "$%d.%02d".format(cents / 100, cents % 100)
}

fun formatUsPhoneBackend(raw: String) : String {
    var digits = raw.filter { it.isDigit() }
    // a leading country code is dropped, not grouped
    if (digits.startsWith("1") && digits.length > 10) digits = digits.drop(1)
    digits = digits.take(10)
    return when {
        digits.length < 4 -> digits
        digits.length < 7 -> "(${digits.take(3)}) ${digits.drop(3)}"
        else -> "(${digits.take(3)}) ${digits.drop(3).take(3)}-${digits.drop(6)}"
    }
}
