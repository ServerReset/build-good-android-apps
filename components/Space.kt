package com.lordreset.fnb58.ui.components

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * The spacing scale. Every padding, gap and inset that lands on a common step uses one of these,
 * so changing a step changes every screen that uses it. One-off element sizes stay as they are.
 */
object Space {
    val None: Dp = 0.dp
    val Hairline: Dp = 1.dp
    val Tiny: Dp = 2.dp
    val Snug: Dp = 4.dp
    val Cozy: Dp = 6.dp
    val Small: Dp = 8.dp
    val Compact: Dp = 10.dp
    val Medium: Dp = 12.dp
    val Trim: Dp = 14.dp
    val Roomy: Dp = 16.dp
    val Wide: Dp = 20.dp
    val Loose: Dp = 24.dp
    val Deep: Dp = 28.dp
    val Airy: Dp = 32.dp
    val Gap: Dp = 40.dp
    val Broad: Dp = 48.dp
    val Ledge: Dp = 56.dp
    val Vast: Dp = 64.dp
}
