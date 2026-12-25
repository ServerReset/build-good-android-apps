package com.lordreset.fnb58.ui.components

import com.lordreset.fnb58.ui.theme.StudioShape

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/**
 * Studio text field (M3 Expressive): stadium-shaped outlined field with
 * the app's border tokens. One component for every labeled input so
 * density, shape and focus/border colors stay identical app-wide.
 */
@Composable
fun StudioTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    placeholder: String? = null,
    singleLine: Boolean = true,
    enabled: Boolean = true,
    trailingIcon: (@Composable () -> Unit)? = null,
) = StudioTextFieldBackend(value = value, onValueChange = onValueChange, label = label, modifier = modifier, placeholder = placeholder, singleLine = singleLine, enabled = enabled, trailingIcon = trailingIcon)

// Backends: the bodies behind the one-line presets above.

@Composable
fun StudioTextFieldBackend(value: String, onValueChange: (String) -> Unit, label: String, modifier: Modifier, placeholder: String?, singleLine: Boolean, enabled: Boolean, trailingIcon: (@Composable () -> Unit)?) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier,
        label = { Text(label) },
        placeholder = placeholder?.let { { Text(it) } },
        singleLine = singleLine,
        enabled = enabled,
        shape = RoundedCornerShape(StudioShape.Pill),
        trailingIcon = trailingIcon,
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = MaterialTheme.colorScheme.primary,
            unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
        ),
    )
}
