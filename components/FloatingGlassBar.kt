package com.example.app.ui.components

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FloatingToolbarDefaults
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import dev.chrisbanes.haze.HazeState

/**
 * Shared component from the build-android-material3 skill (ServerReset/build-good-android-apps).
 * Vendor-copy into your app: change the package line.
 *
 * Floating-element liquid glass for Material3 floating toolbars (the FNB Studio pattern):
 * apply [floatingGlass] to the toolbar's OWN modifier and make its container
 * transparent via [glassToolbarColors]; never wrap in a separate Box (ghost pill),
 * never apply to content cards. Pair with [GlassBackdrop] restricted to the bar
 * zone, and enable only after the first frame settles (see SKILL.md §10).
 */
fun Modifier.floatingGlass(hazeState: HazeState?, shape: Shape = RoundedCornerShape(50)): Modifier =
    if (hazeState != null && liquidGlassCapable()) {
        clip(shape).liquidGlassEffect(hazeState, shape)
    } else {
        this
    }

/** Vibrant toolbar colours with a transparent container, for glass bars. */
fun glassToolbarColors() =
    FloatingToolbarDefaults.vibrantFloatingToolbarColors(toolbarContainerColor = Color.Transparent)
