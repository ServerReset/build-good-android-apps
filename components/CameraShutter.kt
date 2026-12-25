// Shared component from the build-android-material3 skill (ServerReset/build-good-android-apps).
// Vendor-copy into your app: change the package line and the marked constants.

package com.example.m3e.components

import com.lordreset.fnb58.ui.components.Space

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp

/**
 * Camera shutter on a Material [Surface]: transparent disc, white ring, white
 * inner disc. The ring stays white over any preview. Alias the import as
 * `Surface as MaterialSurface` when `android.view.Surface` is also in the file.
 */
@Composable
fun CameraShutter(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) = CameraShutterBackend(label = label, onClick = onClick, modifier = modifier, enabled = enabled)

// Backends: the bodies behind the one-line presets above.

@Composable
fun CameraShutterBackend(label: String, onClick: () -> Unit, modifier: Modifier, enabled: Boolean) {
    Surface(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier
            .size(72.dp)
            .semantics(mergeDescendants = true) { contentDescription = label },
        shape = CircleShape,
        color = Color.Transparent,
        border = BorderStroke(3.dp, Color.White),
    ) {
        Box(Modifier.padding(Space.Cozy).fillMaxSize().background(Color.White, CircleShape))
    }
}
