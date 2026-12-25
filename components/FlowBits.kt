package com.lordreset.fnb58.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch

/**
 * Inclusive-exclusive ranges of [query] inside [text], case-insensitive, all
 * occurrences, empty query -> none. Pure, so it is unit-tested.
 */
fun highlightRanges(text: String, query: String) : List<IntRange> = highlightRangesBackend(text = text, query = query)

/** Builds the annotated string with every match bolded - pure, tested. */
fun highlighted(text: String, query: String, style: SpanStyle = SpanStyle(fontWeight = FontWeight.Bold)): AnnotatedString =
    buildAnnotatedString {
        append(text)
        highlightRanges(text, query).forEach { range ->
            addStyle(style, range.first, range.last + 1)
        }
    }

/** Search result text with the query highlighted. */
@Composable
fun SearchHighlightText(text: String, query: String, modifier: Modifier = Modifier, color: androidx.compose.ui.graphics.Color = MaterialTheme.colorScheme.onSurface) = SearchHighlightTextBackend(text = text, query = query, modifier = modifier, color = color)

/** Tabs and their pages swipe together: the tab row follows the pager. */
@Composable
fun SwipeTabs(labels: List<String>, modifier: Modifier = Modifier) = SwipeTabsBackend(labels = labels, modifier = modifier)

/** A blocking progress dialog with an optional cancel - for work the user must wait on. */
@Composable
fun ProgressDialog(visible: Boolean, message: String, progress: Float? = null, onCancel: (() -> Unit)? = null) = ProgressDialogBackend(visible = visible, message = message, progress = progress, onCancel = onCancel)

/** An "update available" card: version, notes and an install action. */
@Composable
fun UpdateCard(version: String, notes: String, onInstall: () -> Unit, modifier: Modifier = Modifier, onDismiss: (() -> Unit)? = null) = UpdateCardBackend(version = version, notes = notes, onInstall = onInstall, modifier = modifier, onDismiss = onDismiss)

// Backends: the bodies behind the one-line presets above.

@Composable
fun SearchHighlightTextBackend(text: String, query: String, modifier: Modifier, color: androidx.compose.ui.graphics.Color) {
    Text(
        highlighted(text, query, SpanStyle(fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)),
        modifier = modifier,
        style = MaterialTheme.typography.bodyMedium,
        color = color,
    )
}

@Composable
fun SwipeTabsBackend(labels: List<String>, modifier: Modifier) {
    val pager = rememberPagerState { labels.size }
    val scope = rememberCoroutineScope()
    Column(modifier.fillMaxWidth()) {
        TabRow(selectedTabIndex = pager.currentPage) {
            labels.forEachIndexed { index, label ->
                Tab(
                    selected = pager.currentPage == index,
                    onClick = { scope.launch { pager.animateScrollToPage(index) } },
                    text = { Text(label) },
                )
            }
        }
        HorizontalPager(state = pager, modifier = Modifier.fillMaxWidth().height(120.dp)) { page ->
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Page ${page + 1}: ${labels.getOrElse(page) { "" }}", style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

@Composable
fun ProgressDialogBackend(visible: Boolean, message: String, progress: Float?, onCancel: (() -> Unit)?) {
    if (!visible) return
    androidx.compose.material3.AlertDialog(
        onDismissRequest = { onCancel?.invoke() },
        confirmButton = {
            if (onCancel != null) {
                OutlinedButton(onClick = onCancel) { Text("Cancel") }
            }
        },
        icon = {
            if (progress == null) {
                CircularProgressIndicator(Modifier.size(Space.Deep), strokeWidth = 3.dp)
            }
        },
        title = { Text(message) },
        text = {
            if (progress != null) {
                androidx.compose.material3.LinearProgressIndicator(
                    progress = { progress.coerceIn(0f, 1f) },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
    )
}

@Composable
fun UpdateCardBackend(version: String, notes: String, onInstall: () -> Unit, modifier: Modifier, onDismiss: (() -> Unit)?) {
    val colors = MaterialTheme.colorScheme
    Surface(shape = MaterialTheme.shapes.largeIncreased, color = colors.primaryContainer, contentColor = colors.onPrimaryContainer, modifier = modifier.fillMaxWidth()) {
        Column(Modifier.padding(Space.Roomy)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Update available", style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                Text(version, style = MaterialTheme.typography.labelMedium)
            }
            Spacer(Modifier.height(Space.Snug))
            Text(notes, style = MaterialTheme.typography.bodySmall)
            Spacer(Modifier.height(Space.Medium))
            Row {
                MorphButton(
                    onClick = onInstall,
                    containerColor = colors.primary,
                    contentColor = colors.onPrimary,
                ) { Text("Install") }
                if (onDismiss != null) {
                    Spacer(Modifier.width(Space.Small))
                    androidx.compose.material3.TextButton(onClick = onDismiss) { Text("Later") }
                }
            }
        }
    }
}

// Backends: the bodies behind the one-line presets above.

fun highlightRangesBackend(text: String, query: String) : List<IntRange> {
    if (query.isEmpty()) return emptyList()
    val ranges = mutableListOf<IntRange>()
    var start = text.indexOf(query, ignoreCase = true)
    while (start >= 0) {
        ranges.add(start until (start + query.length))
        start = text.indexOf(query, start + query.length.coerceAtLeast(1), ignoreCase = true)
    }
    return ranges
}
