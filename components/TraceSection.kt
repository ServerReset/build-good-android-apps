package com.lordreset.fnb58.ui.components

import androidx.compose.runtime.Composable

/**
 * Names the composition of [content] in a system trace, so a Perfetto trace
 * of a tab switch shows which screen costs what to build (BLOO Traced).
 * Marks composition only (children included), not measure/layout/draw.
 * With no trace running, [android.os.Trace.beginSection] returns at once,
 * so it is free to leave in. No try/finally: Compose does not allow one
 * around composable calls, and a composition that throws crashes anyway.
 */
@Composable
@Suppress("UnclosedTrace")
inline fun Traced(name: String, content: @Composable () -> Unit) {
    android.os.Trace.beginSection(name)
    content()
    android.os.Trace.endSection()
}
