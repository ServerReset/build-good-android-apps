package com.lordreset.fnb58.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp

/** Password strength score 0..4 and a label. Pure, tested. */
data class PasswordStrength(val score: Int, val label: String)

fun passwordStrength(password: String) : PasswordStrength = passwordStrengthBackend(password = password)

/** Formats MMYY digits into MM/YY. Pure, tested. */
fun formatExpiry(raw: String) : String = formatExpiryBackend(raw = raw)

/** Basic expiry validation (MM 01-12, YY two digits, not obviously empty). Pure, tested. */
fun isExpiryPlausible(expiry: String) : Boolean = isExpiryPlausibleBackend(expiry = expiry)

/** Formats IBAN-like input: uppercase alphanumerics grouped by 4. Pure, tested. */
fun formatIban(raw: String) : String = formatIbanBackend(raw = raw)

/** Very light IBAN plausibility check (length 15-34, starts with 2 letters). Pure, tested. */
fun isIbanPlausible(iban: String) : Boolean = isIbanPlausibleBackend(iban = iban)

/** Coupon validation: uppercase alphanum/hyphen, 4-16 chars. Pure, tested. */
fun normalizeCoupon(raw: String): String = raw.trim().uppercase().filter { it.isLetterOrDigit() || it == '-' }.take(16)

fun isCouponValid(code: String) : Boolean = isCouponValidBackend(code = code)

/** A password field with strength meter. */
@Composable
fun PasswordStrengthField(value: String, onValueChange: (String) -> Unit, modifier: Modifier = Modifier,) = PasswordStrengthFieldBackend(value = value, onValueChange = onValueChange, modifier = modifier)

/** Expiry + IBAN fields. */
@Composable
fun PaymentFields(expiry: String, onExpiryChange: (String) -> Unit, iban: String, onIbanChange: (String) -> Unit, modifier: Modifier = Modifier,) = PaymentFieldsBackend(expiry = expiry, onExpiryChange = onExpiryChange, iban = iban, onIbanChange = onIbanChange, modifier = modifier)

/** Coupon code row. */
@Composable
fun CouponField(value: String, onValueChange: (String) -> Unit, onApply: () -> Unit, modifier: Modifier = Modifier,) = CouponFieldBackend(value = value, onValueChange = onValueChange, onApply = onApply, modifier = modifier)

// Backends: the bodies behind the one-line presets above.

@Composable
fun PasswordStrengthFieldBackend(value: String, onValueChange: (String) -> Unit, modifier: Modifier) {
    var visible by remember { mutableStateOf(false) }
    val strength = passwordStrength(value)
    val colors = MaterialTheme.colorScheme
    val barColor = when (strength.score) {
        0, 1 -> colors.error
        2 -> colors.tertiary
        else -> colors.primary
    }
    Column(modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            label = { Text("Password") },
            singleLine = true,
            visualTransformation = if (visible) VisualTransformation.None else PasswordVisualTransformation(),
            trailingIcon = { TextButton(onClick = { visible = !visible }) { Text(if (visible) "Hide" else "Show", style = MaterialTheme.typography.labelSmall) } },
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(Space.Cozy))
        LinearProgressIndicator(
            progress = { strength.score / 4f },
            modifier = Modifier.fillMaxWidth().height(Space.Cozy),
            color = barColor,
            trackColor = colors.surfaceContainerHighest,
        )
        Spacer(Modifier.height(Space.Snug))
        Text(strength.label, style = MaterialTheme.typography.labelSmall, color = barColor)
    }
}

@Composable
fun PaymentFieldsBackend(expiry: String, onExpiryChange: (String) -> Unit, iban: String, onIbanChange: (String) -> Unit, modifier: Modifier) {
    Column(modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = expiry,
            onValueChange = { onExpiryChange(formatExpiry(it)) },
            label = { Text("Expiry (MM/YY)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            supportingText = { Text(if (expiry.isEmpty()) " " else if (isExpiryPlausible(expiry)) "Looks ok" else "Check month") },
        )
        Spacer(Modifier.height(Space.Small))
        OutlinedTextField(
            value = iban,
            onValueChange = { onIbanChange(formatIban(it)) },
            label = { Text("IBAN") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            supportingText = { Text(if (iban.isEmpty()) " " else if (isIbanPlausible(iban)) "Format ok" else "Incomplete") },
        )
    }
}

@Composable
fun CouponFieldBackend(value: String, onValueChange: (String) -> Unit, onApply: () -> Unit, modifier: Modifier) {
    val normalized = normalizeCoupon(value)
    val valid = isCouponValid(normalized)
    Row(modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
        OutlinedTextField(
            value = normalized,
            onValueChange = { onValueChange(normalizeCoupon(it)) },
            label = { Text("Coupon code") },
            singleLine = true,
            modifier = Modifier.weight(1f),
            supportingText = { Text(if (normalized.isEmpty()) " " else if (valid) "Ready to apply" else "Code looks incomplete") },
        )
        Spacer(Modifier.width(Space.Small))
        TextButton(onClick = onApply, enabled = valid, modifier = Modifier.padding(top = Space.Small)) { Text("Apply") }
    }
}

// Backends: the bodies behind the one-line presets above.

fun passwordStrengthBackend(password: String) : PasswordStrength {
    if (password.isEmpty()) return PasswordStrength(0, "Empty")
    var score = 0
    if (password.length >= 8) score++
    if (password.length >= 12) score++
    if (password.any { it.isDigit() } && password.any { it.isLetter() }) score++
    if (password.any { !it.isLetterOrDigit() }) score++
    val label = when (score) {
        0 -> "Too short"
        1 -> "Weak"
        2 -> "Fair"
        3 -> "Strong"
        else -> "Very strong"
    }
    return PasswordStrength(score.coerceIn(0, 4), label)
}

fun formatExpiryBackend(raw: String) : String {
    val digits = raw.filter { it.isDigit() }.take(4)
    return when {
        digits.isEmpty() -> ""
        digits.length <= 2 -> digits
        else -> digits.take(2) + "/" + digits.drop(2)
    }
}

fun isExpiryPlausibleBackend(expiry: String) : Boolean {
    val m = Regex("""^(\d{2})/(\d{2})$""").matchEntire(expiry) ?: return false
    val month = m.groupValues[1].toInt()
    return month in 1..12
}

fun formatIbanBackend(raw: String) : String {
    val clean = raw.filter { it.isLetterOrDigit() }.uppercase().take(34)
    return clean.chunked(4).joinToString(" ")
}

fun isIbanPlausibleBackend(iban: String) : Boolean {
    val clean = iban.filter { it.isLetterOrDigit() }
    if (clean.length !in 15..34) return false
    if (!clean[0].isLetter() || !clean[1].isLetter()) return false
    return clean.all { it.isLetterOrDigit() }
}

fun isCouponValidBackend(code: String) : Boolean {
    val c = normalizeCoupon(code)
    return c.length in 4..16 && c.any { it.isLetter() } && c.any { it.isDigit() || it == '-' || c.length >= 6 }
}
