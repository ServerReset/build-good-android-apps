package com.lordreset.fnb58.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import com.lordreset.fnb58.ui.theme.StudioShape

/**
 * A read-only code / log block: a caption row with an optional copy action,
 * then monospace lines on a dark-toned panel that scrolls horizontally rather
 * than wrapping (code wraps badly).
 */
@Composable
fun CodeBlock(
    code: String,
    modifier: Modifier = Modifier,
    caption: String? = null,
    onCopy: (() -> Unit)? = null,
) = CodeBlockBackend(code = code, modifier = modifier, caption = caption, onCopy = onCopy)

// Backends: the bodies behind the one-line presets above.

@Composable
fun CodeBlockBackend(code: String, modifier: Modifier, caption: String?, onCopy: (() -> Unit)?) {
    val colors = MaterialTheme.colorScheme
    Column(modifier.fillMaxWidth()) {
        if (caption != null || onCopy != null) {
            Row(Modifier.fillMaxWidth().padding(bottom = Space.Snug), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    caption ?: "Code",
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.onSurfaceVariant,
                    modifier = Modifier.weight(1f),
                )
                if (onCopy != null) {
                    MorphIconButton(onClick = onCopy, description = "Copy code") {
                        androidx.compose.material3.Icon(
                            androidx.compose.ui.res.painterResource(com.lordreset.fnb58.core.R.drawable.ic_content_copy),
                            null,
                        )
                    }
                }
            }
        }
        androidx.compose.material3.Surface(
            shape = RoundedCornerShape(StudioShape.Standard),
            color = colors.surfaceContainerHighest,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(
                code.trimIndent(),
                Modifier
                    .horizontalScroll(rememberScrollState())
                    .padding(Space.Trim),
                style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                color = colors.onSurface,
            )
        }
    }
}
