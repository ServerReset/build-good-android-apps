package com.lordreset.fnb58.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import kotlinx.coroutines.launch

/**
 * The standard text entrance, condensed from BLOO `RevealText`: a block is
 * revealed line by line, top to bottom, as a draw-phase clip over laid-out
 * text (no recomposition; nothing once settled, and single-line text is
 * marked done on its first layout so most labels pay no animation at all).
 * A text CHANGE fades the new value in over 180 ms (not on first
 * composition, which the reveal owns). Off under reduced motion, on the
 * lean/flat power tiers, and for text over [MaxRevealChars]. Deliberate
 * simplification vs BLOO: number-only changes fade instead of rolling
 * digits - use RollingNumber where rolling digits are wanted.
 */

/** How long a changed value takes to fade in. Short: a change is not an entrance. */
private const val TextChangeMs = 180

/** Per-line reveal pacing and total bounds (BLOO MsPerLine/MinRevealMs/MaxRevealMs). */
private const val MsPerLine = 110
private const val MinRevealMs = 160
private const val MaxRevealMs = 900

/** Text longer than this draws settled (BLOO MaxRevealChars). */
const val MaxRevealChars = 320

/** Reveal duration for [lineCount] lines: 110 ms/line clamped to 160..900. Pure, tested. */
fun revealDurationMs(lineCount: Int): Int =
    (lineCount * MsPerLine).coerceIn(MinRevealMs, MaxRevealMs)

/** How many of [lineCount] lines are revealed at [progress]: line i shows once progress*count passes i. Pure, tested. */
fun revealedLineCount(progress: Float, lineCount: Int) : Int = revealedLineCountBackend(progress = progress, lineCount = lineCount)

/**
 * Whether the text entrance may play right now: full-motion tier and
 * motion allowed. The page-transition glass freeze deliberately does NOT
 * gate this: it is true for ~450 ms around every tab switch, exactly when
 * entering text composes, so gating on it would settle every reveal.
 */
@Composable
private fun textRevealAllowed(): Boolean =
    !LocalReduceMotion.current && LocalPowerTier.current == PowerTier.LIQUID

@Composable
fun RevealText(text: String, modifier: Modifier = Modifier, color: Color = Color.Unspecified, textAlign: TextAlign = TextAlign.Start, overflow: TextOverflow = TextOverflow.Clip, softWrap: Boolean = true, maxLines: Int = Int.MAX_VALUE, onTextLayout: ((TextLayoutResult) -> Unit)? = null, style: TextStyle = LocalTextStyle.current) = RevealTextBackend(text = text, modifier = modifier, color = color, textAlign = textAlign, overflow = overflow, softWrap = softWrap, maxLines = maxLines, onTextLayout = onTextLayout, style = style)

// Backends: the bodies behind the one-line presets above.

@Composable
fun RevealTextBackend(text: String, modifier: Modifier, color: Color, textAlign: TextAlign, overflow: TextOverflow, softWrap: Boolean, maxLines: Int, onTextLayout: ((TextLayoutResult) -> Unit)?, style: TextStyle) {
    // Draw settled, with no reveal machinery at all, when the entrance is
    // off or the text is too long to animate cheaply.
    if (!textRevealAllowed() || text.length > MaxRevealChars) {
        Text(
            text = text,
            modifier = modifier,
            color = color,
            textAlign = textAlign,
            overflow = overflow,
            softWrap = softWrap,
            maxLines = maxLines,
            onTextLayout = onTextLayout,
            style = style,
        )
        return
    }
    // The layout and progress are read only in the draw phase and the reveal
    // is started from the layout callback: reading the layout in composition
    // made every text compose twice.
    val progress = remember { Animatable(0f) }
    val layoutState = remember(text) { mutableStateOf<TextLayoutResult?>(null) }
    val scope = rememberCoroutineScope()
    // A text CHANGE fades the new value in (not on first composition, which
    // the reveal owns). On the layer, so a fade frame is a re-composite,
    // not a recomposition.
    val changeFade = remember { Animatable(1f) }
    var seenOnce by remember { mutableStateOf(false) }
    val changeSpec = MaterialTheme.motionScheme.fastEffectsSpec<Float>()
    LaunchedEffect(text) {
        if (!seenOnce) {
            seenOnce = true
            return@LaunchedEffect
        }
        changeFade.snapTo(0f)
        changeFade.animateTo(1f, changeSpec)
    }
    val motion = Modifier.graphicsLayer { alpha = changeFade.value }
    val settled by remember { derivedStateOf { progress.value >= 1f } }
    // A single line is drawn whole from the first frame, so its reveal
    // animation is invisible work: this marks it done without launching
    // one coroutine per label (most text in the app is one line).
    var revealDone by remember { mutableStateOf(false) }
    // One Path reused for the whole reveal, rather than a native allocation per text per frame.
    val revealPath = remember { Path() }
    val callerOnTextLayout by rememberUpdatedState(onTextLayout)
    val textModifier = (if (settled || revealDone) {
        // Done: the plain modifier, so nothing of the reveal is a node any more.
        modifier
    } else {
        modifier.drawWithContent {
            val lr = layoutState.value
            val p = progress.value
            if (lr == null || p >= 1f || lr.lineCount <= 1) {
                drawContent()
                return@drawWithContent
            }
            // One full-width band per revealed line; later lines (and their
            // shadows) are not drawn.
            revealPath.reset()
            val shown = revealedLineCount(p, lr.lineCount)
            for (i in 0 until shown) {
                revealPath.addRect(Rect(0f, lr.getLineTop(i), size.width, lr.getLineBottom(i)))
            }
            clipPath(revealPath) { this@drawWithContent.drawContent() }
        }
    }).then(motion)
    val onLayout: (TextLayoutResult) -> Unit = { result ->
        // The layout is kept only while the reveal still needs it, avoiding a state write per layout after.
        if (progress.value < 1f) layoutState.value = result
        // Start the reveal here, in layout, where the line count becomes known.
        if (progress.value == 0f && result.lineCount > 0) {
            if (result.lineCount == 1) {
                // One line: the clip has a single band, already fully shown.
                revealDone = true
                layoutState.value = null
            } else {
                scope.launch {
                    progress.animateTo(
                        1f,
                        tween(durationMillis = revealDurationMs(result.lineCount), easing = LinearEasing),
                    )
                }
            }
        }
        callerOnTextLayout?.invoke(result)
    }
    Text(
        text = text,
        modifier = textModifier,
        color = color,
        textAlign = textAlign,
        overflow = overflow,
        softWrap = softWrap,
        maxLines = maxLines,
        onTextLayout = onLayout,
        style = style,
    )
}

// Backends: the bodies behind the one-line presets above.

fun revealedLineCountBackend(progress: Float, lineCount: Int) : Int {
    if (lineCount <= 0) return 0
    var shown = 0
    val p = progress.coerceIn(0f, 1f)
    while (shown < lineCount && p * lineCount > shown) shown++
    return shown
}
