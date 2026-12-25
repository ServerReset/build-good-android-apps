package com.lordreset.fnb58.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lordreset.fnb58.core.R
import com.lordreset.fnb58.data.Sample
import com.lordreset.fnb58.ui.theme.TileShape
import java.util.Locale
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

enum class ChartMetric(val label: String, @DrawableRes val icon: Int) {
    POWER("Power", R.drawable.ic_bolt),
    VOLT_AMP("Volts · Amps", R.drawable.ic_monitoring),
    DATA_LINES("Data lines", R.drawable.ic_cable),
    TEMP("Temp", R.drawable.ic_thermostat),
    ENERGY("Energy", R.drawable.ic_battery_charging_full),
}

data class SeriesStat(val label: String, val unit: String, val avg: Double, val min: Double, val max: Double)

data class ChartSelection(val startT: Long, val endT: Long, val sampleCount: Int, val stats: List<SeriesStat>) {
    val durationMs: Long get() = (endT - startT).coerceAtLeast(0L)
}

private data class SeriesSpec(
    val label: String,
    val unit: String,
    val color: Color,
    val values: (Sample) -> Double,
    val axis: Int = 0,
    val filled: Boolean = false,
)

private fun seriesFor(metric: ChartMetric, colors: androidx.compose.material3.ColorScheme) : List<SeriesSpec> = seriesForBackend(metric = metric, colors = colors)

fun visibleSamples(samples: List<Sample>, windowMs: Long?) : List<Sample> = visibleSamplesBackend(samples = samples, windowMs = windowMs)

private fun downsample(samples: List<Sample>, maxPoints: Int = 420) : List<Sample> = downsampleBackend(samples = samples, maxPoints = maxPoints)

fun buildSelection(samples: List<Sample>, metric: ChartMetric, t1: Long, t2: Long, colors: androidx.compose.material3.ColorScheme,) : ChartSelection? = buildSelectionBackend(samples = samples, metric = metric, t1 = t1, t2 = t2, colors = colors)

private fun formatRel(seconds: Long) : String = formatRelBackend(seconds = seconds)

private fun fmtTick(v: Float, step: Float) : String = fmtTickBackend(v = v, step = step)

@OptIn(ExperimentalMaterial3Api::class, androidx.compose.material3.ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun MeterChartCard(samples: List<Sample>, modifier: Modifier = Modifier, title: String = "Trends", relativeLabels: Boolean = true, initialWindowMs: Long? = 120_000L, initialMetric: ChartMetric = ChartMetric.POWER) = MeterChartCardBackend(samples = samples, modifier = modifier, title = title, relativeLabels = relativeLabels, initialWindowMs = initialWindowMs, initialMetric = initialMetric)

// Backends: the bodies behind the one-line presets above.

@Composable
fun MeterChartCardBackend(samples: List<Sample>, modifier: Modifier, title: String, relativeLabels: Boolean, initialWindowMs: Long?, initialMetric: ChartMetric) {
    val colors = MaterialTheme.colorScheme
    var metric by remember { mutableStateOf(initialMetric) }
    var windowMs by remember { mutableStateOf(initialWindowMs) }
    var selection by remember { mutableStateOf<ChartSelection?>(null) }
    val windows = listOf(30_000L to "30 s", 120_000L to "2 min", 600_000L to "10 min", null to "All")
    val chartWidthDp = LocalWindowInfo.current.containerDpSize.width.value
    val specs = seriesFor(metric, colors)
    val visible = remember(samples, windowMs) { visibleSamples(samples, windowMs) }
    val drawList = remember(visible) { downsample(visible) }
    val measurer = rememberTextMeasurer()

    val chartContent: @Composable () -> Unit = {
        Column(Modifier.padding(18.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.weight(1f)) {
                    Text(title, style = MaterialTheme.typography.titleLarge)
                    Text("Tap and drag to measure a range", style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
                }
                if (selection != null) {
                    MorphIconButton(onClick = { selection = null }, description = "Clear selection") {
                        Icon(painterResource(R.drawable.ic_close), null, tint = colors.onSurfaceVariant)
                    }
                }
            }
            Spacer(Modifier.height(Space.Compact))
            PressGrowthGroup(Modifier.fillMaxWidth()) {
                windows.forEach { (ms, label) ->
                    toggleItem(
                        checked = windowMs == ms,
                        label = label,
                        onSelect = { windowMs = ms; selection = null },
                        weight = 1f,
                    )
                }
            }
            Spacer(Modifier.height(Space.Compact))
            PressGrowthGroup(Modifier.fillMaxWidth()) {
                ChartMetric.entries.forEach { m ->
                    toggleItem(
                        checked = metric == m,
                        label = m.label,
                        onSelect = { metric = m; selection = null },
                        icon = { Icon(painterResource(m.icon), contentDescription = null, modifier = Modifier.size(18.dp)) },
                    )
                }
            }
            Spacer(Modifier.height(Space.Small))
            val sel = selection
            if (sel != null) {
                Surface(shape = MaterialTheme.shapes.medium, color = colors.secondaryContainer, contentColor = colors.onSecondaryContainer) {
                    Column(Modifier.padding(horizontal = Space.Trim, vertical = Space.Compact).fillMaxWidth()) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(painterResource(R.drawable.ic_swipe), null, Modifier.size(Space.Roomy))
                            Spacer(Modifier.width(Space.Cozy))
                            Text(
                                "Range · ${formatRel(sel.durationMs / 1000)} · ${sel.sampleCount} samples",
                                style = MaterialTheme.typography.labelMedium,
                            )
                        }
                        Spacer(Modifier.height(Space.Cozy))
                        sel.stats.forEach { st ->
                            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                Text("${st.label} avg", style = MaterialTheme.typography.labelMedium, modifier = Modifier.weight(1f))
                                Text(
                                    "${String.format(Locale.US, "%.2f", st.avg)} ${st.unit} · min ${String.format(Locale.US, "%.2f", st.min)} · max ${String.format(Locale.US, "%.2f", st.max)}",
                                    style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
                                )
                            }
                        }
                    }
                }
            } else {
                Row(horizontalArrangement = Arrangement.spacedBy(Space.Roomy), verticalAlignment = Alignment.CenterVertically) {
                    specs.forEach { spec ->
                        val last = visible.lastOrNull()?.let { spec.values(it) }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(Modifier.size(9.dp).background(spec.color, CircleShape))
                            Spacer(Modifier.width(Space.Cozy))
                            Text(
                                "${spec.label} (${spec.unit})" + (last?.let { " · ${String.format(Locale.US, "%.2f", it)}" } ?: ""),
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.height(Space.Small))

            val dualAxis = specs.any { it.axis == 1 }
            val labelColor = colors.onSurfaceVariant
            val gridColor = colors.outlineVariant.copy(alpha = 0.55f)

            val chartDesc = buildString {
                append("Chart, ${metric.label}")
                visible.lastOrNull()?.let { last ->
                    specs.forEach { spec -> append(", ${spec.label} ${String.format(Locale.US, "%.2f", spec.values(last))} ${spec.unit}") }
                }
                append(". Drag to select a range for average, minimum and maximum.")
            }
            val chartHeightDp = when {
                chartWidthDp >= 1200f -> 300.dp
                chartWidthDp >= 840f -> 260.dp
                chartWidthDp >= 600f -> 240.dp
                else -> 220.dp
            }
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(chartHeightDp)
                    .semantics { contentDescription = chartDesc }
                    .pointerInput(metric, windowMs) {
                        val leftPx = 46.dp.toPx()
                        val rightPx = if (dualAxis) 46.dp.toPx() else Space.Trim.toPx()
                        val slop = viewConfiguration.touchSlop
                        awaitEachGesture {
                            val down = awaitFirstDown(requireUnconsumed = false)
                            val vis = visibleSamples(samples, windowMs)
                            if (vis.size < 2) return@awaitEachGesture
                            val x0 = down.position.x.coerceIn(leftPx, size.width - rightPx)
                            val width = (size.width - leftPx - rightPx).coerceAtLeast(1f)
                            val minT = vis.first().t
                            val maxT = vis.last().t
                            val span = max(1L, maxT - minT)
                            fun timeAt(x: Float): Long =
                                minT + ((x.coerceIn(leftPx, size.width - rightPx) - leftPx) / width * span).toLong()
                            val startT = timeAt(x0)
                            var decided = false
                            var vertical = false
                            while (true) {
                                val event = awaitPointerEvent()
                                val change = event.changes.firstOrNull { it.id == down.id } ?: break
                                val dx = change.position.x - down.position.x
                                val dy = change.position.y - down.position.y
                                if (!decided && !vertical) {
                                    if (abs(dx) > slop && abs(dx) >= abs(dy)) {
                                        decided = true
                                        selection = buildSelection(visibleSamples(samples, windowMs), metric, startT, timeAt(change.position.x), colors)
                                        change.consume()
                                    } else if (abs(dy) > slop && abs(dy) > abs(dx)) {
                                        vertical = true
                                    }
                                } else if (decided) {
                                    selection = buildSelection(visibleSamples(samples, windowMs), metric, startT, timeAt(change.position.x), colors)
                                    change.consume()
                                }
                                if (!change.pressed) break
                            }
                            if (!decided && !vertical) selection = null
                        }
                    },
            ) {
                val left = 46.dp.toPx()
                val right = size.width - (if (dualAxis) 46.dp.toPx() else Space.Trim.toPx())
                val top = Space.Compact.toPx()
                val bottom = size.height - 26.dp.toPx()
                val plotW = (right - left).coerceAtLeast(1f)
                val plotH = (bottom - top).coerceAtLeast(1f)
                val tickStyle = TextStyle(fontSize = 10.sp, color = labelColor, fontWeight = FontWeight.Medium, fontFeatureSettings = "tnum")

                if (drawList.size < 2) {
                    val msg = if (samples.isEmpty()) "Waiting for samples…" else "No samples in this window"
                    val layout = measurer.measure(AnnotatedString(msg), tickStyle.copy(fontSize = 13.sp))
                    drawText(layout, topLeft = Offset(left + (plotW - layout.size.width) / 2f, top + (plotH - layout.size.height) / 2f))
                    return@Canvas
                }

                val firstT = drawList.first().t
                val lastT = drawList.last().t.coerceAtLeast(firstT + 1)
                val spanT = (lastT - firstT).coerceAtLeast(1L)
                fun xOf(t: Long): Float = left + ((t - firstT).toFloat() / spanT) * plotW

                data class Range(val min: Float, val max: Float)
                fun rangeFor(axis: Int): Range {
                    var mn = Float.MAX_VALUE
                    var mx = -Float.MAX_VALUE
                    for (s in drawList) {
                        val v = specs.first { it.axis == axis }.values(s).toFloat()
                        if (v < mn) mn = v
                        if (v > mx) mx = v
                    }
                    if (mx - mn < 1e-6f) {
                        val pad = max(1f, kotlin.math.abs(mx) * 0.15f)
                        mn -= pad; mx += pad
                    }
                    val span = mx - mn
                    mn = if (mn >= 0f) max(0f, mn - span * 0.08f) else mn - span * 0.08f
                    mx += span * 0.08f
                    return Range(mn, mx)
                }
                val ranges = specs.map { it.axis }.distinct().associateWith { rangeFor(it) }
                fun yOf(v: Float, axis: Int): Float {
                    val r = ranges.getValue(axis)
                    val frac = ((v - r.min) / (r.max - r.min)).coerceIn(0f, 1f)
                    return bottom - frac * plotH
                }

                val primary = ranges.getValue(0)
                val ticks = 4
                for (i in 0..ticks) {
                    val frac = i / ticks.toFloat()
                    val y = bottom - frac * plotH
                    val lv = primary.min + frac * (primary.max - primary.min)
                    drawLine(gridColor, Offset(left, y), Offset(right, y), strokeWidth = Space.Hairline.toPx())
                    val step = (primary.max - primary.min) / ticks
                    val layout = measurer.measure(AnnotatedString(fmtTick(lv, step)), tickStyle)
                    drawText(layout, topLeft = Offset(left - layout.size.width - Space.Cozy.toPx(), y - layout.size.height / 2f))
                    if (dualAxis) {
                        val rr = ranges.getValue(1)
                        val rv = rr.min + frac * (rr.max - rr.min)
                        val rStep = (rr.max - rr.min) / ticks
                        val rLayout = measurer.measure(
                            AnnotatedString(fmtTick(rv, rStep)),
                            tickStyle.copy(color = specs.first { it.axis == 1 }.color),
                        )
                        drawText(rLayout, topLeft = Offset(right + Space.Cozy.toPx(), y - rLayout.size.height / 2f))
                    }
                }

                val spanSec = spanT / 1000.0
                for (i in 0..3) {
                    val frac = i / 3f
                    val x = left + frac * plotW
                    drawLine(gridColor.copy(alpha = 0.3f), Offset(x, top), Offset(x, bottom), strokeWidth = Space.Hairline.toPx())
                    val label = if (relativeLabels) {
                        if (i == 3) "now" else "−${formatRel((spanSec * (1.0 - frac)).toLong())}"
                    } else {
                        formatRel((spanSec * frac).toLong())
                    }
                    val layout = measurer.measure(AnnotatedString(label), tickStyle)
                    val lx = when (i) {
                        0 -> left
                        3 -> right - layout.size.width
                        else -> x - layout.size.width / 2f
                    }
                    drawText(layout, topLeft = Offset(lx, bottom + Space.Small.toPx()))
                }

                clipRect(left = left, top = top - Space.Snug.toPx(), right = right, bottom = bottom + Space.Small.toPx()) {
                    selection?.let { sel ->
                        val sx1 = xOf(sel.startT.coerceIn(firstT, lastT))
                        val sx2 = xOf(sel.endT.coerceIn(firstT, lastT))
                        val lo = min(sx1, sx2)
                        val hi = max(sx1, sx2)
                        if (hi - lo > 1f) {
                            drawRect(colors.onSurface.copy(alpha = 0.08f), Offset(lo, top), androidx.compose.ui.geometry.Size(hi - lo, plotH))
                        }
                        drawLine(colors.onSurface.copy(alpha = 0.55f), Offset(lo, top), Offset(lo, bottom), strokeWidth = 1.5.dp.toPx())
                        drawLine(colors.onSurface.copy(alpha = 0.55f), Offset(hi, top), Offset(hi, bottom), strokeWidth = 1.5.dp.toPx())
                        drawCircle(colors.surface, radius = Space.Cozy.toPx(), center = Offset(lo, top))
                        drawCircle(colors.onSurface, radius = Space.Snug.toPx(), center = Offset(lo, top))
                        drawCircle(colors.surface, radius = Space.Cozy.toPx(), center = Offset(hi, top))
                        drawCircle(colors.onSurface, radius = Space.Snug.toPx(), center = Offset(hi, top))
                    }

                    for (spec in specs) {
                        val pts = drawList.map { Offset(xOf(it.t), yOf(spec.values(it).toFloat(), spec.axis)) }
                        if (pts.size < 2) continue
                        val path = Path().apply {
                            moveTo(pts[0].x, pts[0].y)
                            for (idx in 1 until pts.size) {
                                val prev = pts[idx - 1]
                                val cur = pts[idx]
                                quadraticBezierTo(prev.x, prev.y, (prev.x + cur.x) / 2f, (prev.y + cur.y) / 2f)
                            }
                            lineTo(pts.last().x, pts.last().y)
                        }
                        if (spec.filled) {
                            val fill = Path().apply {
                                addPath(path)
                                lineTo(pts.last().x, bottom)
                                lineTo(pts.first().x, bottom)
                                close()
                            }
                            drawPath(
                                fill,
                                brush = Brush.verticalGradient(
                                    colors = listOf(spec.color.copy(alpha = 0.34f), spec.color.copy(alpha = 0.02f)),
                                    startY = top, endY = bottom,
                                ),
                            )
                        }
                        drawPath(path, color = spec.color, style = Stroke(width = 2.6.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
                        val last = pts.last()
                        drawCircle(spec.color.copy(alpha = 0.22f), radius = 9.dp.toPx(), center = last)
                        drawCircle(spec.color, radius = 4.5.dp.toPx(), center = last)
                        drawCircle(colors.surface, radius = 1.8.dp.toPx(), center = last)
                    }
                }
            }
        }
    }
    // Material always (owner direction): liquid glass touches only the FAB.
    Surface(shape = TileShape, color = colors.surfaceContainerLow, modifier = modifier.fillMaxWidth()) {
        chartContent()
    }
}

// Backends: the bodies behind the one-line presets above.

fun visibleSamplesBackend(samples: List<Sample>, windowMs: Long?) : List<Sample> {
    if (samples.isEmpty() || windowMs == null) return samples
    val cutoff = samples.last().t - windowMs
    val idx = samples.indexOfFirst { it.t >= cutoff }
    return if (idx < 0) emptyList() else samples.subList(idx, samples.size)
}

private fun downsampleBackend(samples: List<Sample>, maxPoints: Int) : List<Sample> {
    if (samples.size <= maxPoints) return samples
    val stride = (samples.size + maxPoints - 1) / maxPoints
    val out = ArrayList<Sample>(maxPoints + 1)
    var i = 0
    while (i < samples.size) {
        out += samples[i]
        i += stride
    }
    if (out.last() !== samples.last()) out += samples.last()
    return out
}

fun buildSelectionBackend(samples: List<Sample>, metric: ChartMetric, t1: Long, t2: Long, colors: androidx.compose.material3.ColorScheme) : ChartSelection? {
    val lo = min(t1, t2)
    val hi = max(t1, t2)
    val picked = samples.filter { it.t in lo..hi }
    if (picked.isEmpty()) return null
    val stats = seriesFor(metric, colors).map { spec ->
        var sum = 0.0
        var mn = Double.MAX_VALUE
        var mx = -Double.MAX_VALUE
        for (s in picked) {
            val v = spec.values(s)
            sum += v
            mn = min(mn, v)
            mx = max(mx, v)
        }
        SeriesStat(spec.label, spec.unit, sum / picked.size, mn, mx)
    }
    return ChartSelection(lo, hi, picked.size, stats)
}

private fun formatRelBackend(seconds: Long) : String {
    val s = abs(seconds)
    return when {
        s < 60 -> "${s}s"
        s < 3600 -> "%d:%02d".format(s / 60, s % 60)
        else -> "%d:%02d:%02d".format(s / 3600, (s % 3600) / 60, s % 60)
    }
}

private fun fmtTickBackend(v: Float, step: Float) : String {
    val d = when {
        step >= 1f -> 0
        step >= 0.1f -> 1
        step >= 0.01f -> 2
        else -> 3
    }
    return String.format(Locale.US, "%.${d}f", v)
}

// Backends: the bodies behind the one-line presets above.

private fun seriesForBackend(metric: ChartMetric, colors: androidx.compose.material3.ColorScheme) : List<SeriesSpec> = when (metric) {
    ChartMetric.POWER -> listOf(SeriesSpec("Power", "W", colors.primary, { it.power }, filled = true))
    ChartMetric.VOLT_AMP -> listOf(
        SeriesSpec("Voltage", "V", colors.primary, { it.voltage }, axis = 0),
        SeriesSpec("Current", "A", colors.tertiary, { it.current }, axis = 1),
    )
    ChartMetric.DATA_LINES -> listOf(
        SeriesSpec("D+", "V", colors.primary, { it.dPlus }),
        SeriesSpec("D−", "V", colors.tertiary, { it.dMinus }),
    )
    ChartMetric.TEMP -> listOf(SeriesSpec("Temperature", "°C", colors.primary, { it.tempC }, filled = true))
    ChartMetric.ENERGY -> listOf(SeriesSpec("Energy", "Wh", colors.primary, { it.wh }, filled = true))
}
