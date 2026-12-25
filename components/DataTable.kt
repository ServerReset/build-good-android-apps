package com.lordreset.fnb58.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

/** One column of a [StudioTable]: its header, and whether its cells are numeric (right-aligned, tabular). */
data class TableColumn(val header: String, val numeric: Boolean = false)

/**
 * A plain data table for reports and details: a header row, zebra-free rows
 * with dividers, equal column widths unless you weight them by repeating a
 * column. Cells are one line, ellipsized - a table is for scanning.
 */
@Composable
fun StudioTable(
    columns: List<TableColumn>,
    rows: List<List<String>>,
    modifier: Modifier = Modifier,
) = StudioTableBackend(columns = columns, rows = rows, modifier = modifier)

// Backends: the bodies behind the one-line presets above.

@Composable
fun StudioTableBackend(columns: List<TableColumn>, rows: List<List<String>>, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    Column(modifier.fillMaxWidth()) {
        Row(
            Modifier
                .fillMaxWidth()
                .background(colors.surfaceContainerHigh)
                .padding(horizontal = Space.Trim, vertical = Space.Small),
        ) {
            columns.forEach { column ->
                Text(
                    column.header,
                    Modifier.weight(1f),
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.onSurfaceVariant,
                    textAlign = if (column.numeric) TextAlign.End else TextAlign.Start,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        rows.forEachIndexed { index, row ->
            Row(Modifier.fillMaxWidth().padding(horizontal = Space.Trim, vertical = Space.Compact)) {
                columns.forEachIndexed { c, column ->
                    Text(
                        row.getOrElse(c) { "" },
                        Modifier.weight(1f),
                        style = if (column.numeric) {
                            MaterialTheme.typography.bodyMedium.copy(fontFeatureSettings = "tnum")
                        } else {
                            MaterialTheme.typography.bodyMedium
                        },
                        textAlign = if (column.numeric) TextAlign.End else TextAlign.Start,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            if (index < rows.lastIndex) HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.5f))
        }
    }
}
