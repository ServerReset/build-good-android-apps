// Shared component from the build-android-material3 skill (ServerReset/build-good-android-apps).
// Vendor-copy into your app: change the package line and the marked constants.

package com.example.m3e.components

import com.lordreset.fnb58.ui.components.Space

import com.lordreset.fnb58.ui.theme.StudioShape

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.unit.dp

/**
 * Chat bubble fill (M3 has no bubble component): the tonal
 * secondary-container role, with an outlined variant on outlineVariant.
 * Keep custom geometry (run corners, reveal glow) in the caller and draw
 * the fill through this modifier.
 */
@Composable
fun Modifier.m3BubbleFill(pending: Boolean = false, outlined: Boolean = false) : Modifier = m3BubbleFillBackend(pending = pending, outlined = outlined)

enum class TrailingFace { Send, Stop, Mic, Call }

/** Morphing send/stop/call face colors, from scheme roles. */
object TrailingFaceRoles {
    @Composable
    fun foreground(face: TrailingFace, enabled: Boolean = true) = when (face) {
        TrailingFace.Send -> if (enabled) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
        TrailingFace.Stop -> MaterialTheme.colorScheme.onErrorContainer
        TrailingFace.Call -> MaterialTheme.colorScheme.onSecondaryContainer
        TrailingFace.Mic -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    @Composable
    fun background(face: TrailingFace, enabled: Boolean = true) = when (face) {
        TrailingFace.Send -> if (enabled) MaterialTheme.colorScheme.primary else androidx.compose.ui.graphics.Color.Transparent
        TrailingFace.Stop -> MaterialTheme.colorScheme.errorContainer
        TrailingFace.Call -> MaterialTheme.colorScheme.secondaryContainer
        TrailingFace.Mic -> androidx.compose.ui.graphics.Color.Transparent
    }

    /** The dimmed disabled-send face. */
    @Composable
    fun dimmed() = MaterialTheme.colorScheme.surfaceContainerHighest
}

// Backends: the bodies behind the one-line presets above.

@Composable
fun Modifier.m3BubbleFillBackend(pending: Boolean, outlined: Boolean) : Modifier {
    val scheme = MaterialTheme.colorScheme
    val fill = scheme.secondaryContainer.copy(alpha = if (pending) 0.55f else 1f)
    val shape = RoundedCornerShape(StudioShape.Medium)
    return drawBehind {
        val corner = CornerRadius(shape.topStart.toPx(), shape.topStart.toPx())
        if (outlined) {
            drawRoundRect(
                color = scheme.outlineVariant,
                topLeft = Offset.Zero,
                size = Size(size.width, size.height),
                cornerRadius = corner,
                style = androidx.compose.ui.graphics.drawscope.Stroke(Space.Hairline.toPx()),
            )
        } else {
            drawRoundRect(color = fill, topLeft = Offset.Zero, size = Size(size.width, size.height), cornerRadius = corner)
        }
    }.fillMaxWidth()
}
