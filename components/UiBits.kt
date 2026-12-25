package com.lordreset.fnb58.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.lordreset.fnb58.core.R

/** A selectable language row: native name, locale label, radio. */
@Composable
fun LanguageRow(
    language: String,
    nativeName: String,
    selected: Boolean,
    onSelect: () -> Unit,
    modifier: Modifier = Modifier,
) = LanguageRowBackend(language = language, nativeName = nativeName, selected = selected, onSelect = onSelect, modifier = modifier)

/**
 * A value that turns into a text field when tapped: edit in place, with
 * confirm and cancel, and the old value kept until confirmed.
 */
@Composable
fun InlineEditRow(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) = InlineEditRowBackend(label = label, value = value, onValueChange = onValueChange, modifier = modifier)

/** A testimonial: big quote with an accent edge, attributed. */
@Composable
fun PullQuote(
    quote: String,
    author: String,
    modifier: Modifier = Modifier,
    accent: Color = MaterialTheme.colorScheme.primary,
) = PullQuoteBackend(quote = quote, author = author, modifier = modifier, accent = accent)

// Backends: the bodies behind the one-line presets above.

@Composable
fun LanguageRowBackend(language: String, nativeName: String, selected: Boolean, onSelect: () -> Unit, modifier: Modifier) {
    Row(
        modifier.fillMaxWidth().clickable(onClick = onSelect).padding(vertical = Space.Cozy),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RadioButton(selected = selected, onClick = onSelect)
        Spacer(Modifier.width(Space.Snug))
        Column(Modifier.weight(1f)) {
            Text(language, style = MaterialTheme.typography.bodyLarge)
            Text(nativeName, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
fun InlineEditRowBackend(label: String, value: String, onValueChange: (String) -> Unit, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    var editing by remember { mutableStateOf(false) }
    var draft by remember { mutableStateOf(value) }
    Row(modifier.fillMaxWidth().padding(vertical = Space.Cozy), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
            if (editing) {
                OutlinedTextField(
                    value = draft,
                    onValueChange = { draft = it },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
            } else {
                Text(
                    value,
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.clickable {
                        draft = value
                        editing = true
                    },
                )
            }
        }
        if (editing) {
            MorphIconButton(onClick = { onValueChange(draft); editing = false }, description = "Save") {
                Icon(painterResource(R.drawable.ic_check), null)
            }
            MorphIconButton(onClick = { editing = false }, description = "Cancel") {
                Icon(painterResource(R.drawable.ic_close), null)
            }
        }
    }
}

@Composable
fun PullQuoteBackend(quote: String, author: String, modifier: Modifier, accent: Color) {
    val colors = MaterialTheme.colorScheme
    Row(modifier.fillMaxWidth().padding(vertical = Space.Small)) {
        Box(Modifier.width(Space.Snug).height(Space.Ledge).background(accent, CircleShape))
        Spacer(Modifier.width(Space.Medium))
        Column {
            Text("“$quote”", style = MaterialTheme.typography.bodyLarge)
            Spacer(Modifier.height(Space.Snug))
            Text("— $author", style = MaterialTheme.typography.labelMedium, color = colors.onSurfaceVariant)
        }
    }
}
