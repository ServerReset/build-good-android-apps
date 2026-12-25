package com.lordreset.fnb58.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.InputChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.lordreset.fnb58.core.R

/**
 * Adds the comma-separated tags in [raw] to [existing]: trimmed, empties dropped,
 * case-insensitive duplicates skipped, order kept. Pure, so it is unit-tested.
 */
fun normalizedTags(existing: List<String>, raw: String) : List<String> = normalizedTagsBackend(existing = existing, raw = raw)

/**
 * Editable tags: each tag is an input chip (tap the chip or its x to remove),
 * and the field adds on enter or on a comma.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TagEditor(tags: List<String>, onTagsChange: (List<String>) -> Unit, modifier: Modifier = Modifier, placeholder: String = "Add a tag") = TagEditorBackend(tags = tags, onTagsChange = onTagsChange, modifier = modifier, placeholder = placeholder)

// Backends: the bodies behind the one-line presets above.

@Composable
fun TagEditorBackend(tags: List<String>, onTagsChange: (List<String>) -> Unit, modifier: Modifier, placeholder: String) {
    var draft by remember { mutableStateOf("") }
    fun commit() {
        val next = normalizedTags(tags, draft)
        if (next != tags) onTagsChange(next)
        draft = ""
    }
    FlowRow(
        modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(Space.Small),
        verticalArrangement = Arrangement.spacedBy(Space.Small),
        itemVerticalAlignment = Alignment.CenterVertically,
    ) {
        tags.forEach { tag ->
            InputChip(
                selected = true,
                onClick = { onTagsChange(tags - tag) },
                label = { Text(tag) },
                trailingIcon = {
                    Icon(painterResource(R.drawable.ic_close), "Remove $tag", Modifier.size(Space.Roomy))
                },
            )
        }
        OutlinedTextField(
            value = draft,
            onValueChange = { value ->
                draft = value
                if (value.contains(',')) {
                    val next = normalizedTags(tags, value)
                    if (next != tags) onTagsChange(next)
                    draft = ""
                }
            },
            placeholder = { Text(placeholder) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(onDone = { commit() }),
            modifier = Modifier.widthIn(min = 170.dp).width(210.dp),
            textStyle = MaterialTheme.typography.bodyMedium,
        )
    }
}

// Backends: the bodies behind the one-line presets above.

fun normalizedTagsBackend(existing: List<String>, raw: String) : List<String> {
    val added = raw.split(',').map { it.trim() }.filter { it.isNotEmpty() }
    return existing + added.filter { candidate -> existing.none { it.equals(candidate, ignoreCase = true) } }
        .filterIndexed { index, candidate -> added.take(index).none { it.equals(candidate, ignoreCase = true) } }
}
