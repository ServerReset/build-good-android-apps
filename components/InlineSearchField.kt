// Shared component from the build-android-material3 skill (ServerReset/build-good-android-apps).
// Vendor-copy into your app: change the package line and the marked constants.

package com.example.m3e.components

import com.lordreset.fnb58.ui.components.Space

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SearchBar
import androidx.compose.material3.SearchBarDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp

/**
 * An inline filter field (no full-screen expansion) as a pinned-collapsed
 * [SearchBar] with the string-query InputField form. On BOM 2026.x the
 * direct-params SearchBar overload does not resolve and InputField takes
 * no keyboardOptions (its default IME search action submits). Keep
 * focus/semantics/testTag on the InputField modifier.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InlineSearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    onSearch: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    focusRequester: FocusRequester? = null,
    onFocusChanged: (Boolean) -> Unit = {},
    trailingIcon: (@Composable () -> Unit)? = null,
) = InlineSearchFieldBackend(query = query, onQueryChange = onQueryChange, onSearch = onSearch, placeholder = placeholder, modifier = modifier, focusRequester = focusRequester, onFocusChanged = onFocusChanged, trailingIcon = trailingIcon)

// Backends: the bodies behind the one-line presets above.

@Composable
fun InlineSearchFieldBackend(query: String, onQueryChange: (String) -> Unit, onSearch: (String) -> Unit, placeholder: String, modifier: Modifier, focusRequester: FocusRequester?, onFocusChanged: (Boolean) -> Unit, trailingIcon: (@Composable () -> Unit)?) {
    SearchBar(
        inputField = {
            SearchBarDefaults.InputField(
                query = query,
                onQueryChange = onQueryChange,
                onSearch = onSearch,
                expanded = false,
                onExpandedChange = {},
                placeholder = { Text(placeholder, maxLines = 1) },
                leadingIcon = {
                    Icon(
                        Icons.Filled.Search,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                },
                trailingIcon = trailingIcon,
                modifier = Modifier
                    .then(if (focusRequester != null) Modifier.focusRequester(focusRequester) else Modifier)
                    .onFocusChanged { onFocusChanged(it.isFocused) }
                    .semantics { contentDescription = placeholder }
                    .testTag("inline-search"),
            )
        },
        expanded = false,
        onExpandedChange = {},
        modifier = modifier.fillMaxWidth().padding(horizontal = Space.Medium, vertical = Space.Tiny),
    ) { }
}
