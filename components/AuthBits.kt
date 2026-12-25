package com.lordreset.fnb58.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.lordreset.fnb58.core.R

/** True when [email] is a plausible address (one @, a dot after it). Pure, tested. */
fun isPlausibleEmail(email: String) : Boolean = isPlausibleEmailBackend(email = email)

/**
 * A sign-in form: email and password fields with their own validation, the
 * primary action (disabled until both are valid), and a helper row underneath.
 */
@Composable
fun SignInForm(modifier: Modifier = Modifier, onSubmit: (email: String, password: String) -> Unit = { _, _ -> }, onForgot: () -> Unit = {}) = SignInFormBackend(modifier = modifier, onSubmit = onSubmit, onForgot = onForgot)

/**
 * The permission gate every app needs: why it is asked, and the two honest
 * answers. [onAllow] is the primary action; [onDeny] is quiet.
 */
@Composable
fun PermissionCard(title: String, message: String, onAllow: () -> Unit, onDeny: () -> Unit, modifier: Modifier = Modifier, icon: Int = R.drawable.ic_bluetooth) = PermissionCardBackend(title = title, message = message, onAllow = onAllow, onDeny = onDeny, modifier = modifier, icon = icon)

// Backends: the bodies behind the one-line presets above.

@Composable
fun SignInFormBackend(modifier: Modifier, onSubmit: (email: String, password: String) -> Unit, onForgot: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    val emailOk = isPlausibleEmail(email)
    val canSubmit = emailOk && password.length >= 8
    Column(modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("Email") },
            singleLine = true,
            isError = email.isNotEmpty() && !emailOk,
            supportingText = if (email.isNotEmpty() && !emailOk) ({ Text("Enter a valid address") }) else null,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(Space.Small))
        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Password") },
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            supportingText = { Text("At least 8 characters") },
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(Space.Medium))
        MorphButton(onClick = { onSubmit(email.trim(), password) }, enabled = canSubmit, modifier = Modifier.fillMaxWidth()) {
            Text("Sign in")
        }
        Row(Modifier.fillMaxWidth().padding(top = Space.Cozy), verticalAlignment = Alignment.CenterVertically) {
            Spacer(Modifier.weight(1f))
            androidx.compose.material3.TextButton(onClick = onForgot) { Text("Forgot password?") }
        }
        Text(
            "Signed-in actions stay on this device.",
            style = MaterialTheme.typography.labelSmall,
            color = colors.onSurfaceVariant,
        )
    }
}

@Composable
fun PermissionCardBackend(title: String, message: String, onAllow: () -> Unit, onDeny: () -> Unit, modifier: Modifier, icon: Int) {
    val colors = MaterialTheme.colorScheme
    Surface(shape = MaterialTheme.shapes.largeIncreased, color = colors.surfaceContainerLow, modifier = modifier) {
        Column(Modifier.padding(18.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(painterResource(icon), null, Modifier.size(26.dp), tint = colors.primary)
                Spacer(Modifier.width(Space.Compact))
                Text(title, style = MaterialTheme.typography.titleMedium)
            }
            Spacer(Modifier.height(Space.Small))
            Text(message, style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
            Spacer(Modifier.height(Space.Trim))
            Row {
                MorphButton(onClick = onAllow, modifier = Modifier.weight(1f)) { Text("Allow") }
                Spacer(Modifier.width(Space.Small))
                androidx.compose.material3.TextButton(onClick = onDeny) { Text("Not now") }
            }
        }
    }
}

// Backends: the bodies behind the one-line presets above.

fun isPlausibleEmailBackend(email: String) : Boolean {
    val trimmed = email.trim()
    val at = trimmed.indexOf('@')
    return at > 0 && at < trimmed.length - 1 &&
        trimmed.indexOf('@', at + 1) == -1 &&
        trimmed.substring(at + 1).contains('.')
}
