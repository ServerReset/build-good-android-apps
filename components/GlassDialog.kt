package com.example.app.ui.components

/**
 * Shared component from the build-android-material3 skill (ServerReset/build-good-android-apps).
 * Vendor-copy into your app: change the package line; depends on
 * LiquidGlass.kt (LiquidGlassSurface/LocalGlassHazeState/liquidGlassCapable)
 * from the same components folder. Ported from BLOO GlassAlertDialog/
 * DsDialogCard (ServerReset/Bloo): one elevated glass card per the M3
 * basic-dialog layout, not AlertDialog's disconnected clipped slots.
 * GlassSheetShell applies the same shell pattern to ModalBottomSheet
 * content (transparent container + top-rounded glass surface).
 */

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties

/**
 * BLOO's glass dialog shell (`GlassAlertDialog`/`DsDialogCard` in
 * ServerReset/Bloo): one elevated card per the M3 basic-dialog layout,
 * not AlertDialog's slots (which render as disconnected clipped boxes).
 * Glass on: a [LiquidGlassSurface] over the live app at BLOO's TabTint;
 * glass off: the same card as an opaque Surface. Body scrolls past 90%
 * of the screen height with a thin scrollbar; buttons stack full-width.
 */
@Composable
fun GlassAlertDialog(
    onDismissRequest: () -> Unit,
    title: String,
    text: @Composable ColumnScope.() -> Unit,
    buttons: @Composable ColumnScope.() -> Unit,
    icon: (@Composable () -> Unit)? = null,
    titleTrailing: (@Composable () -> Unit)? = null,
) {
    val colors = MaterialTheme.colorScheme
    Dialog(
        onDismissRequest = onDismissRequest,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        val card: @Composable () -> Unit = {
            DialogCardContent(icon = icon, title = title, titleTrailing = titleTrailing, text = text, buttons = buttons)
        }
        val glassState = LocalGlassHazeState.current
        val shellModifier = Modifier.padding(horizontal = 16.dp).widthIn(max = 640.dp).fillMaxWidth()
        if (glassState != null && liquidGlassCapable()) {
            LiquidGlassSurface(
                shape = MaterialTheme.shapes.extraLarge,
                modifier = shellModifier,
                hazeState = glassState,
                tint = colors.surfaceContainerHigh.copy(alpha = 0.97f),
                contentColor = colors.onSurface,
            ) { card() }
        } else {
            androidx.compose.material3.Surface(
                shape = MaterialTheme.shapes.extraLarge,
                color = colors.surfaceContainerHigh,
                modifier = shellModifier,
            ) { card() }
        }
    }
}

@Composable
private fun DialogCardContent(
    icon: (@Composable () -> Unit)?,
    title: String,
    titleTrailing: (@Composable () -> Unit)?,
    text: @Composable ColumnScope.() -> Unit,
    buttons: @Composable ColumnScope.() -> Unit,
) {
    val screenHDp = with(LocalDensity.current) { LocalWindowInfo.current.containerSize.height.toDp() }
    val bodyScroll = rememberScrollState()
    Column(
        Modifier
            .animateContentSize(
                if (LocalReduceMotion.current) androidx.compose.animation.core.tween(1)
                else spring(dampingRatio = 0.9f, stiffness = Spring.StiffnessMediumLow),
            )
            .heightIn(max = screenHDp * 0.9f)
            .padding(24.dp),
    ) {
        if (icon != null) {
            icon()
            Spacer(Modifier.height(16.dp))
        }
        Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
            Text(
                title,
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.weight(1f),
            )
            titleTrailing?.invoke()
        }
        Spacer(Modifier.height(8.dp))
        Column(
            // fill = false: wrap the body while it fits, take only the leftover (and scroll) once capped.
            Modifier.weight(1f, fill = false).verticalScroll(bodyScroll).dialogScrollbar(bodyScroll),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            content = text,
        )
        Spacer(Modifier.height(16.dp))
        Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp), content = buttons)
    }
}

/** A thin scrollbar on a dialog body, shown only while there is more to scroll (BLOO). */
@Composable
private fun Modifier.dialogScrollbar(state: ScrollState): Modifier {
    val thumb = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
    return drawWithContent {
        drawContent()
        val max = state.maxValue
        if (max <= 0) return@drawWithContent
        val trackH = size.height
        val contentH = trackH + max
        val w = 4.dp.toPx()
        val thumbH = (trackH * (trackH / contentH)).coerceIn(24.dp.toPx().coerceAtMost(trackH), trackH)
        val y = (trackH - thumbH) * (state.value.toFloat() / max).coerceIn(0f, 1f)
        drawRoundRect(
            color = thumb,
            topLeft = Offset(size.width - w - 3.dp.toPx(), y),
            size = Size(w, thumbH),
            cornerRadius = CornerRadius(w / 2f),
        )
    }
}

/**
 * Glass shell for a [androidx.compose.material3.ModalBottomSheet] (BLOO
 * GlassSurface-shell pattern): pair with a transparent sheet container
 * color so the liquid glass surface defines the sheet, top corners
 * rounded to the sheet shape. Falls back to an opaque Surface at the
 * same shape when glass is off or unavailable. Drag-to-dismiss is the
 * sheet's own; the shell is ordinary content inside it.
 */
@Composable
fun GlassSheetShell(
    hazeState: dev.chrisbanes.haze.HazeState?,
    fallbackColor: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val shape = androidx.compose.foundation.shape.RoundedCornerShape(
        topStart = 28.dp, topEnd = 28.dp, bottomStart = 0.dp, bottomEnd = 0.dp,
    )
    if (hazeState != null && liquidGlassCapable()) {
        LiquidGlassSurface(
            shape = shape,
            modifier = modifier,
            hazeState = hazeState,
            tint = fallbackColor.copy(alpha = 0.97f),
            contentColor = colors.onSurface,
        ) { content() }
    } else {
        androidx.compose.material3.Surface(shape = shape, color = fallbackColor, modifier = modifier) {
            content()
        }
    }
}
