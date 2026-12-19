// Shared component from the build-android-material3 skill (ServerReset/build-good-android-apps).
// Vendor-copy into your app: change the package line and the marked constants.

package com.example.m3e.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.Hyphens
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp

/**
 * Markdown text styles derived from Material typography roles: each style is
 * its role `copy(...)` with the app's tuned size/leading/weight applied on
 * top, so the roles carry family, letter-spacing, and platform behavior
 * while product tuning still wins on size. Greedy line breaking (no
 * hyphens) keeps streamed text from reflowing laid-out lines — keep that
 * in the copy() overrides.
 */
class MarkdownTypography(
    val typography: Typography = Typography(),
) {
    private fun tuned(base: TextStyle, size: TextUnit, lineHeight: TextUnit, weight: FontWeight) = base.copy(
        fontFamily = FontFamily.Default,
        fontWeight = weight,
        fontSize = size,
        lineHeight = lineHeight,
        lineHeightStyle = LineHeightStyle(LineHeightStyle.Alignment.Proportional, LineHeightStyle.Trim.Both),
        lineBreak = LineBreak.Simple,
        hyphens = Hyphens.None,
    )

    fun body(size: TextUnit = 17.sp, leading: TextUnit = 22.sp) =
        tuned(typography.bodyLarge, size, leading, FontWeight.Normal)

    fun listNumber(size: TextUnit = 13.sp) =
        tuned(typography.labelMedium, size, (size.value * 18f / 13f).sp, FontWeight.Normal)
            .copy(fontFeatureSettings = "tnum")

    fun heading(level: Int, size: TextUnit, lineHeight: TextUnit, weight: FontWeight = FontWeight.SemiBold) =
        tuned(
            base = when (level) {
                1 -> typography.headlineLarge
                2 -> typography.headlineMedium
                3 -> typography.headlineSmall
                else -> typography.titleMedium
            },
            size = size,
            lineHeight = lineHeight,
            weight = weight,
        )

    /** Code stays monospace on the small role; static contexts pass Typography() themselves. */
    fun code(leading: TextUnit = 21.sp) = typography.bodySmall.copy(
        fontFamily = FontFamily.Monospace,
        lineHeight = leading,
        lineHeightStyle = LineHeightStyle(LineHeightStyle.Alignment.Proportional, LineHeightStyle.Trim.Both),
        lineBreak = LineBreak.Simple,
        hyphens = Hyphens.None,
    )
}

@Composable
fun rememberMarkdownTypography() = MarkdownTypography(MaterialTheme.typography)
