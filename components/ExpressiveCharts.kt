package com.lordreset.fnb58.ui.components

import com.lordreset.fnb58.ui.theme.StudioShape

import androidx.annotation.DrawableRes
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.*
import androidx.compose.foundation.interaction.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.*
import androidx.compose.foundation.shape.*
import androidx.compose.foundation.text.*
import androidx.compose.material3.toShape
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.*
import androidx.compose.ui.geometry.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.*
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.*
import androidx.compose.ui.platform.*
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.*
import com.lordreset.fnb58.core.R
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.*
/*
 * Charts that share one frame: title, legend, a plot that answers touch, and
 * a table behind the same button on every one of them. Series colours come
 * from one validated palette in a fixed order; text never wears them.
 */

/** Categorical colours in fixed order, checked for colour-blind separation on the light and dark card surfaces. */
@Composable
fun chartPalette(): List<Color> = if (isDarkSurface()) DarkSeries else LightSeries

private val LightSeries = listOf(0xFF257DE0, 0xFFF47230, 0xFF00B894, 0xFFF2A600, 0xFFEE7FAC, 0xFF008A17, 0xFF6A4CE2, 0xFFEC4647).map { Color(it) }
private val DarkSeries = listOf(0xFF338CED, 0xFFE76624, 0xFF00A888, 0xFFD28E05, 0xFFE24D8B, 0xFF0AAC23, 0xFF9887EF, 0xFFEB6263).map { Color(it) }

/** A named run of values. */
data class ChartSeries(val name: String, val values: List<Float>)

/** A named amount. */
data class ChartSlice(val name: String, val value: Float)

/** 0, 25, 50...: up to [target] round steps covering 0..[max]. Pure, tested. */
fun niceTicks(max: Float, target: Int = 4) : List<Float> = niceTicksBackend(max = max, target = target)

/** Round steps around [min]..[max] for a scale that need not start at zero. Pure, tested. */
fun tickRange(min: Float, max: Float, target: Int = 4) : List<Float> = tickRangeBackend(min = min, max = max, target = target)

/** 950, 1.2K, 12K, 3.4M. Pure, tested. */
fun compactNumber(v: Float) : String = compactNumberBackend(v = v)

/** The frame: heading, legend, plot, and the same data as a table on request. */
@Composable
fun ChartCard(title: String, columns: List<String>, rows: List<List<String>>, modifier: Modifier = Modifier, subtitle: String? = null, legend: List<Pair<String, Color>> = emptyList(), plot: @Composable () -> Unit) = ChartCardBackend(title = title, columns = columns, rows = rows, modifier = modifier, subtitle = subtitle, legend = legend, plot = plot)

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ChartLegend(items: List<Pair<String, Color>>) = ChartLegendBackend(items = items)

/** Touch anywhere on the plot to read the nearest column; sideways only, so the page still scrolls. */
@Composable
private fun Modifier.chartProbe(count: Int, left: Dp, onProbe: (Int?) -> Unit) : Modifier = chartProbeBackend(count = count, left = left, onProbe = onProbe)

/** Room for tick labels, growing with the reader's type size. */
private val AxisWidth: Dp @Composable get() = 44.dp * LocalDensity.current.fontScale.coerceIn(1f, 2f)
private val AxisFoot: Dp @Composable get() = 22.dp * LocalDensity.current.fontScale.coerceIn(1f, 2f)

/** Show every how-many-th label so that [count] labels up to [widest] wide never touch in [width]. Pure, tested. */
fun labelStep(count: Int, widest: Float, width: Float): Int =
    if (count <= 1 || width <= 0f) 1 else ceil(widest * count / width).toInt().coerceIn(1, count)

/** Lines or stacked areas over time with a crosshair that names every series at once. */
@Composable
fun TrendChart(title: String, labels: List<String>, series: List<ChartSeries>, modifier: Modifier = Modifier, subtitle: String? = null, stacked: Boolean = false, unit: String = "") = TrendChartBackend(title = title, labels = labels, series = series, modifier = modifier, subtitle = subtitle, stacked = stacked, unit = unit)

/** Side-by-side columns per group. Tap a group for its numbers. */
@Composable
fun GroupedBarChart(title: String, groups: List<String>, series: List<ChartSeries>, modifier: Modifier = Modifier, subtitle: String? = null, unit: String = "") = GroupedBarChartBackend(title = title, groups = groups, series = series, modifier = modifier, subtitle = subtitle, unit = unit)

/** How a few things compare across the same axes. Two series at most: a third makes it unreadable. */
@Composable
fun RadarChart(title: String, axes: List<String>, series: List<ChartSeries>, max: Float, modifier: Modifier = Modifier, subtitle: String? = null) = RadarChartBackend(title = title, axes = axes, series = series, max = max, modifier = modifier, subtitle = subtitle)

/** How many are left at each step, and the share that made it from the step before. */
@Composable
fun FunnelChart(title: String, stages: List<ChartSlice>, modifier: Modifier = Modifier, subtitle: String? = null) = FunnelChartBackend(title = title, stages = stages, modifier = modifier, subtitle = subtitle)

/** Splits [area] among [values] so each piece is as square as it can be. Pure, tested (squarified treemap). */
fun squarify(values: List<Float>, area: Rect) : List<Rect> = squarifyBackend(values = values, area = area)

/** Parts of a whole by area, one hue from strong to faint, labels only where they fit. */
@Composable
fun TreemapChart(title: String, parts: List<ChartSlice>, modifier: Modifier = Modifier, subtitle: String? = null, format: (Float) -> String = ::compactNumber) = TreemapChartBackend(title = title, parts = parts, modifier = modifier, subtitle = subtitle, format = format)

/** WCAG contrast between two opaque colours, 1..21. Pure, tested. */
fun contrast(a: Color, b: Color) : Float = contrastBackend(a = a, b = b)

/** One point of a [ScatterChart]; [size] 0..1 scales the dot for a bubble chart. */
data class ScatterPoint(val x: Float, val y: Float, val name: String = "", val size: Float = 0f)

/** Is this related to that? Tap a dot for its name. */
@Composable
fun ScatterChart(title: String, points: List<ScatterPoint>, xName: String, yName: String, modifier: Modifier = Modifier, subtitle: String? = null) = ScatterChartBackend(title = title, points = points, xName = xName, yName = yName, modifier = modifier, subtitle = subtitle)

/** One trading day. */
data class Candle(val label: String, val open: Float, val high: Float, val low: Float, val close: Float)

/** Open, high, low, close. Up days are filled, down days hollow, so direction survives greyscale. */
@Composable
fun CandlestickChart(title: String, candles: List<Candle>, modifier: Modifier = Modifier, subtitle: String? = null) = CandlestickChartBackend(title = title, candles = candles, modifier = modifier, subtitle = subtitle)

/** One bar of a [GanttChart]: [start] and [end] in whole units (days, weeks), [done] 0..1. */
data class GanttTask(val name: String, val start: Int, val end: Int, val done: Float = 0f)

/** Who does what when, with today marked and progress inside each bar. */
@Composable
fun GanttChart(title: String, tasks: List<GanttTask>, units: List<String>, modifier: Modifier = Modifier, now: Float? = null, subtitle: String? = null) = GanttChartBackend(title = title, tasks = tasks, units = units, modifier = modifier, now = now, subtitle = subtitle)

/** One measure against its target, with bands for poor, fair and good behind it. */
@Composable
fun BulletChart(label: String, value: Float, target: Float, max: Float, modifier: Modifier = Modifier, bands: List<Float> = listOf(0.5f, 0.8f), format: (Float) -> String = ::compactNumber) = BulletChartBackend(label = label, value = value, target = target, max = max, modifier = modifier, bands = bands, format = format)

// Backends: the bodies behind the one-line presets above.

@Composable
fun ChartCardBackend(title: String, columns: List<String>, rows: List<List<String>>, modifier: Modifier, subtitle: String?, legend: List<Pair<String, Color>>, plot: @Composable () -> Unit) {
    val c = MaterialTheme.colorScheme
    var table by remember { mutableStateOf(false) }
    Column(modifier.fillMaxWidth().clip(RoundedCornerShape(StudioShape.Huge)).background(c.surfaceContainerLow).padding(Space.Wide), verticalArrangement = Arrangement.spacedBy(Space.Medium)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(title, Modifier.semantics { heading() }, style = MaterialTheme.typography.titleMedium)
                if (subtitle != null) Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = c.onSurfaceVariant)
            }
            androidx.compose.material3.IconButton({ table = !table }) {
                Icon(painterResource(if (table) R.drawable.ic_bar_chart else R.drawable.ic_table_chart), if (table) "Show chart" else "Show as table", tint = c.onSurfaceVariant)
            }
        }
        if (table) {
            Column(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState())) {
                (listOf(columns) + rows).forEachIndexed { r, cells ->
                    Row(Modifier.semantics(mergeDescendants = true) { }) {
                        cells.forEachIndexed { i, cell ->
                            Text(
                                cell, Modifier.width(if (i == 0) 120.dp else 84.dp).padding(vertical = Space.Small),
                                style = (if (r == 0) MaterialTheme.typography.labelLarge else MaterialTheme.typography.bodyMedium).copy(fontFeatureSettings = "tnum"),
                                color = if (r == 0) c.onSurfaceVariant else c.onSurface, textAlign = if (i == 0) TextAlign.Start else TextAlign.End,
                            )
                        }
                    }
                }
            }
        } else {
            if (legend.size > 1) ChartLegend(legend)
            plot()
        }
    }
}

@Composable
private fun ChartLegendBackend(items: List<Pair<String, Color>>) {
    FlowRow(horizontalArrangement = Arrangement.spacedBy(Space.Roomy), verticalArrangement = Arrangement.spacedBy(Space.Snug)) {
        items.forEach { (name, color) ->
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Space.Small)) {
                Box(Modifier.size(Space.Compact).background(color, CircleShape))
                Text(name, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
fun TrendChartBackend(title: String, labels: List<String>, series: List<ChartSeries>, modifier: Modifier, subtitle: String?, stacked: Boolean, unit: String) {
    val colors = chartPalette()
    val axis = AxisWidth
    val footRoom = AxisFoot
    val c = MaterialTheme.colorScheme
    val measurer = rememberTextMeasurer()
    val tick = MaterialTheme.typography.labelSmall.copy(color = c.onSurfaceVariant, fontFeatureSettings = "tnum")
    var probe by remember { mutableStateOf<Int?>(null) }
    val shown = series.take(colors.size)
    val n = shown.maxOfOrNull { it.values.size } ?: 0
    fun v(s: Int, i: Int) = shown[s].values.getOrElse(i) { 0f }
    fun base(s: Int, i: Int) = if (stacked) (0 until s).sumOf { v(it, i).toDouble() }.toFloat() else 0f
    val top = (0 until n).maxOfOrNull { i -> shown.indices.maxOfOrNull { s -> base(s, i) + v(s, i) } ?: 0f } ?: 0f
    ChartCard(
        title, listOf("") + shown.map { it.name }, (0 until n).map { i -> listOf(labels.getOrElse(i) { "" }) + shown.indices.map { compactNumber(v(it, i)) + unit } },
        modifier, subtitle, shown.mapIndexed { i, s -> s.name to colors[i] },
    ) {
        val at = probe?.takeIf { it < n }
        Text(
            if (n == 0) "No data" else (at ?: (n - 1)).let { i -> labels.getOrElse(i) { "" } + "  ·  " + shown.indices.joinToString("  ·  ") { (if (shown.size > 1) shown[it].name + " " else "") + compactNumber(v(it, i)) + unit } },
            Modifier.semantics { liveRegion = LiveRegionMode.Polite }, style = MaterialTheme.typography.labelLarge,
        )
        Canvas(
            Modifier.fillMaxWidth().height(200.dp).chartProbe(n, axis) { probe = it }
                .semantics { contentDescription = "$title, ${shown.size} series over $n points" },
        ) {
            val l = axis.toPx()
            val foot = footRoom.toPx()
            val head = Space.Small.toPx()
            val h = size.height - foot - head
            val w = size.width - l - Space.Cozy.toPx()
            val ticks = niceTicks(top)
            fun y(value: Float) = head + h * (1 - value / ticks.last())
            fun x(i: Int) = l + if (n <= 1) w / 2 else w * i / (n - 1)
            ticks.forEach {
                drawLine(c.outlineVariant.copy(alpha = 0.6f), Offset(l, y(it)), Offset(l + w, y(it)), Space.Hairline.toPx())
                val t = measurer.measure(compactNumber(it), tick)
                drawText(t, topLeft = Offset(l - t.size.width - Space.Small.toPx(), y(it) - t.size.height / 2))
            }
            val widest = labels.maxOfOrNull { measurer.measure(it, tick).size.width } ?: 0
            val every = maxOf(ceil(n / 7f).toInt(), labelStep(n, widest + Space.Compact.toPx(), w))
            for (i in 0 until n step every) {
                val t = measurer.measure(labels.getOrElse(i) { "" }, tick)
                drawText(t, topLeft = Offset((x(i) - t.size.width / 2).coerceIn(l - Space.Small.toPx(), size.width - t.size.width), size.height - t.size.height))
            }
            // Stacked areas paint top-down so each surface-coloured edge separates neighbours.
            shown.indices.reversed().forEach { s ->
                if (n == 0) return@forEach
                val line = Path().apply { for (i in 0 until n) { val p = y(base(s, i) + v(s, i)); if (i == 0) moveTo(x(i), p) else lineTo(x(i), p) } }
                if (stacked || shown.size == 1) {
                    val area = Path().apply { addPath(line); for (i in n - 1 downTo 0) lineTo(x(i), y(base(s, i))); close() }
                    drawPath(area, colors[s].copy(alpha = if (stacked) 0.85f else 0.12f))
                }
                drawPath(line, if (stacked) c.surfaceContainerLow else colors[s], style = Stroke(Space.Tiny.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
            }
            val i = at ?: (n - 1)
            if (i in 0 until n) {
                if (at != null) drawLine(c.onSurfaceVariant, Offset(x(i), head), Offset(x(i), head + h), Space.Hairline.toPx())
                if (!stacked || at != null) shown.indices.forEach { s ->
                    val p = Offset(x(i), y(base(s, i) + v(s, i)))
                    drawCircle(c.surfaceContainerLow, 6.5.dp.toPx(), p)
                    drawCircle(colors[s], 4.5.dp.toPx(), p)
                }
            }
        }
    }
}

@Composable
fun GroupedBarChartBackend(title: String, groups: List<String>, series: List<ChartSeries>, modifier: Modifier, subtitle: String?, unit: String) {
    val colors = chartPalette()
    val axis = AxisWidth
    val footRoom = AxisFoot
    val c = MaterialTheme.colorScheme
    val measurer = rememberTextMeasurer()
    val tick = MaterialTheme.typography.labelSmall.copy(color = c.onSurfaceVariant, fontFeatureSettings = "tnum")
    var picked by remember { mutableStateOf<Int?>(null) }
    val shown = series.take(4)
    val top = shown.maxOfOrNull { it.values.maxOrNull() ?: 0f } ?: 0f
    ChartCard(
        title, listOf("") + shown.map { it.name }, groups.mapIndexed { i, g -> listOf(g) + shown.map { compactNumber(it.values.getOrElse(i) { 0f }) + unit } },
        modifier, subtitle, shown.mapIndexed { i, s -> s.name to colors[i] },
    ) {
        Text(
            picked?.let { i -> groups[i] + "  ·  " + shown.joinToString("  ·  ") { it.name + " " + compactNumber(it.values.getOrElse(i) { 0f }) + unit } } ?: "Tap a group for its numbers",
            style = MaterialTheme.typography.labelLarge, color = if (picked == null) c.onSurfaceVariant else c.onSurface,
        )
        Canvas(
            Modifier.fillMaxWidth().height(200.dp).semantics { contentDescription = "$title, ${groups.size} groups of ${shown.size}" }
                .pointerInput(groups.size) { detectTapGestures { val i = ((it.x - axis.toPx()) / ((size.width - axis.toPx()) / groups.size)).toInt(); picked = i.takeIf { g -> g in groups.indices && g != picked } } },
        ) {
            val l = axis.toPx()
            val foot = footRoom.toPx()
            val head = Space.Small.toPx()
            val h = size.height - foot - head
            val slot = (size.width - l) / groups.size.coerceAtLeast(1)
            val ticks = niceTicks(top)
            fun y(v: Float) = head + h * (1 - v / ticks.last())
            ticks.forEach {
                drawLine(c.outlineVariant.copy(alpha = 0.6f), Offset(l, y(it)), Offset(size.width, y(it)), Space.Hairline.toPx())
                val t = measurer.measure(compactNumber(it), tick)
                drawText(t, topLeft = Offset(l - t.size.width - Space.Small.toPx(), y(it) - t.size.height / 2))
            }
            val gap = Space.Tiny.toPx()
            val bw = minOf(Space.Loose.toPx(), (slot * 0.72f - gap * (shown.size - 1)) / shown.size.coerceAtLeast(1))
            val wide = (groups.maxOfOrNull { measurer.measure(it, tick).size.width } ?: 0) + Space.Small.toPx()
            groups.forEachIndexed { g, name ->
                val start = l + slot * g + (slot - bw * shown.size - gap * (shown.size - 1)) / 2
                shown.forEachIndexed { s, ser ->
                    val v = ser.values.getOrElse(g) { 0f }
                    val r = CornerRadius(Space.Snug.toPx())
                    val p = Path().apply { addRoundRect(RoundRect(Rect(start + s * (bw + gap), y(v), start + s * (bw + gap) + bw, y(0f)), topLeft = r, topRight = r)) }
                    drawPath(p, colors[s].copy(alpha = if (picked == null || picked == g) 1f else 0.35f))
                }
                val t = measurer.measure(name, tick)
                if (g % labelStep(groups.size, wide, size.width - l) == 0) drawText(t, topLeft = Offset(l + slot * g + (slot - t.size.width) / 2, size.height - t.size.height))
            }
        }
    }
}

@Composable
fun RadarChartBackend(title: String, axes: List<String>, series: List<ChartSeries>, max: Float, modifier: Modifier, subtitle: String?) {
    val colors = chartPalette()
    val c = MaterialTheme.colorScheme
    val measurer = rememberTextMeasurer()
    // Five words around a circle leave no web at 200% type; the table view has them in full size.
    val shrink = 1.4f / LocalDensity.current.fontScale.coerceAtLeast(1.4f)
    val label = MaterialTheme.typography.labelMedium.let { it.copy(color = c.onSurfaceVariant, fontSize = it.fontSize * shrink, lineHeight = it.lineHeight * shrink) }
    val shown = series.take(2)
    ChartCard(title, listOf("") + shown.map { it.name }, axes.mapIndexed { i, a -> listOf(a) + shown.map { compactNumber(it.values.getOrElse(i) { 0f }) } }, modifier, subtitle, shown.mapIndexed { i, s -> s.name to colors[i] }) {
        Canvas(Modifier.fillMaxWidth().height(260.dp).semantics { contentDescription = "$title, ${axes.size} axes" }) {
            if (axes.size < 3) return@Canvas
            // The web gives way to its labels, not the other way round.
            val tall = measurer.measure(axes[0], label).size.height
            val wide = axes.maxOf { measurer.measure(it, label).size.width }
            val r = minOf(size.height / 2 - tall - Space.Medium.toPx(), size.width / 2 - wide - Space.Snug.toPx()).coerceAtLeast(Space.Ledge.toPx())
            fun at(i: Int, f: Float): Offset { val a = -PI / 2 + 2 * PI * i / axes.size; return center + Offset((cos(a) * r * f).toFloat(), (sin(a) * r * f).toFloat()) }
            fun ring(f: (Int) -> Float) = Path().apply { axes.indices.forEach { i -> val p = at(i, f(i)); if (i == 0) moveTo(p.x, p.y) else lineTo(p.x, p.y) }; close() }
            for (k in 1..4) drawPath(ring { k / 4f }, c.outlineVariant.copy(alpha = 0.7f), style = Stroke(Space.Hairline.toPx()))
            axes.forEachIndexed { i, a ->
                drawLine(c.outlineVariant.copy(alpha = 0.7f), center, at(i, 1f), Space.Hairline.toPx())
                val t = measurer.measure(a, label)
                val p = at(i, 1f + Space.Roomy.toPx() / r)
                val dx = when { abs(p.x - center.x) < 4f -> -t.size.width / 2f; p.x < center.x -> -t.size.width + Space.Small.toPx(); else -> -Space.Small.toPx() }
                drawText(t, topLeft = Offset((p.x + dx).coerceIn(0f, size.width - t.size.width), p.y - t.size.height / 2))
            }
            shown.forEachIndexed { s, ser ->
                val f = { i: Int -> (ser.values.getOrElse(i) { 0f } / max.coerceAtLeast(0.001f)).coerceIn(0f, 1f) }
                drawPath(ring(f), colors[s].copy(alpha = 0.14f))
                drawPath(ring(f), colors[s], style = Stroke(Space.Tiny.toPx(), join = StrokeJoin.Round))
                axes.indices.forEach { drawCircle(c.surfaceContainerLow, Space.Cozy.toPx(), at(it, f(it))); drawCircle(colors[s], Space.Snug.toPx(), at(it, f(it))) }
            }
        }
    }
}

@Composable
fun FunnelChartBackend(title: String, stages: List<ChartSlice>, modifier: Modifier, subtitle: String?) {
    val c = MaterialTheme.colorScheme
    val top = stages.firstOrNull()?.value?.coerceAtLeast(0.001f) ?: 1f
    fun kept(i: Int) = if (i == 0) "" else "${(stages[i].value / stages[i - 1].value.coerceAtLeast(0.001f) * 100).roundToInt()}% kept"
    ChartCard(title, listOf("", "Count", "Kept"), stages.mapIndexed { i, s -> listOf(s.name, compactNumber(s.value), kept(i).removeSuffix(" kept")) }, modifier, subtitle) {
        Column {
            stages.forEachIndexed { i, s ->
                val now = (s.value / top).coerceIn(0.01f, 1f)
                Column(Modifier.semantics(mergeDescendants = true) { }) {
                    // What is lost pours away: a pale stream narrows from the last bar to this one.
                    SpreadRow(Modifier.drawBehind {
                        if (i == 0) return@drawBehind
                        val from = (stages[i - 1].value / top).coerceIn(0.01f, 1f) * size.width; val to = now * size.width
                        scale(if (layoutDirection == LayoutDirection.Rtl) -1f else 1f, 1f) {
                            drawPath(Path().apply { moveTo(0f, 0f); lineTo(from, 0f); cubicTo(from, size.height * 0.6f, to, size.height * 0.4f, to, size.height); lineTo(0f, size.height); close() }, c.primary.copy(alpha = 0.14f))
                        }
                    }.padding(vertical = Space.Compact, horizontal = Space.Compact)) {
                        Text(s.name, style = MaterialTheme.typography.bodyLarge)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(kept(i), Modifier.padding(end = Space.Medium), style = MaterialTheme.typography.bodyMedium, color = c.onSurfaceVariant)
                            Text(compactNumber(s.value), style = MaterialTheme.typography.titleSmall)
                        }
                    }
                    Box(Modifier.fillMaxWidth(now).height(26.dp).clip(RoundedCornerShape(topEnd = 13.dp, bottomEnd = 13.dp, topStart = Space.Cozy, bottomStart = Space.Cozy)).background(c.primary))
                }
            }
        }
    }
}

@Composable
fun TreemapChartBackend(title: String, parts: List<ChartSlice>, modifier: Modifier, subtitle: String?, format: (Float) -> String) {
    val c = MaterialTheme.colorScheme
    val measurer = rememberTextMeasurer()
    val name = MaterialTheme.typography.labelLarge
    val sub = MaterialTheme.typography.labelMedium
    val max = parts.maxOfOrNull { it.value }?.coerceAtLeast(0.001f) ?: 1f
    ChartCard(title, listOf("", "Value"), parts.sortedByDescending { it.value }.map { listOf(it.name, format(it.value)) }, modifier, subtitle) {
        Canvas(Modifier.fillMaxWidth().height(220.dp).semantics { contentDescription = "$title: " + parts.joinToString { it.name + " " + format(it.value) } }) {
            squarify(parts.map { it.value }, Rect(Offset.Zero, size)).forEachIndexed { i, r0 ->
                val r = r0.deflate(Space.Hairline.toPx())
                if (r.width <= 0f || r.height <= 0f) return@forEachIndexed
                val f = parts[i].value / max
                val fill = lerp(c.primaryContainer, c.primary, f * f)
                val ink = if (contrast(fill, c.onPrimary) >= contrast(fill, c.onPrimaryContainer)) c.onPrimary else c.onPrimaryContainer
                drawRoundRect(fill, r.topLeft, r.size, CornerRadius(minOf(Space.Medium.toPx(), r.minDimension / 3)))
                val pad = Space.Compact.toPx()
                val a = measurer.measure(parts[i].name, name.copy(color = ink))
                val b = measurer.measure(format(parts[i].value), sub.copy(color = ink))
                if (a.size.width + 2 * pad <= r.width && a.size.height + 2 * pad <= r.height) {
                    drawText(a, topLeft = r.topLeft + Offset(pad, pad))
                    if (a.size.height + b.size.height + 2 * pad <= r.height && b.size.width + 2 * pad <= r.width) drawText(b, topLeft = r.topLeft + Offset(pad, pad + a.size.height))
                }
            }
        }
    }
}

@Composable
fun ScatterChartBackend(title: String, points: List<ScatterPoint>, xName: String, yName: String, modifier: Modifier, subtitle: String?) {
    val axis = AxisWidth
    val footRoom = AxisFoot
    val c = MaterialTheme.colorScheme
    val color = chartPalette()[0]
    val measurer = rememberTextMeasurer()
    val tick = MaterialTheme.typography.labelSmall.copy(color = c.onSurfaceVariant)
    var picked by remember { mutableStateOf<Int?>(null) }
    val xt = niceTicks(points.maxOfOrNull { it.x } ?: 0f)
    val yt = niceTicks(points.maxOfOrNull { it.y } ?: 0f)
    ChartCard(title, listOf("", xName, yName), points.map { listOf(it.name, compactNumber(it.x), compactNumber(it.y)) }, modifier, subtitle) {
        Text(picked?.let { points[it] }?.let { "${it.name}  ·  $xName ${compactNumber(it.x)}  ·  $yName ${compactNumber(it.y)}" } ?: "$yName by $xName", style = MaterialTheme.typography.labelLarge, color = if (picked == null) c.onSurfaceVariant else c.onSurface)
        Canvas(
            Modifier.fillMaxWidth().height(220.dp).semantics { contentDescription = "$title, ${points.size} points" }.pointerInput(points) {
                detectTapGestures { t ->
                    val l = axis.toPx(); val h = size.height - footRoom.toPx() - Space.Small.toPx(); val w = size.width - l - Space.Compact.toPx()
                    picked = points.indices.minByOrNull { i -> (Offset(l + w * points[i].x / xt.last(), Space.Small.toPx() + h * (1 - points[i].y / yt.last())) - t).getDistance() }
                        ?.takeIf { i -> (Offset(l + w * points[i].x / xt.last(), Space.Small.toPx() + h * (1 - points[i].y / yt.last())) - t).getDistance() < Space.Airy.toPx() }
                }
            },
        ) {
            val l = axis.toPx(); val head = Space.Small.toPx(); val h = size.height - footRoom.toPx() - head; val w = size.width - l - Space.Compact.toPx()
            fun p(x: Float, y: Float) = Offset(l + w * x / xt.last(), head + h * (1 - y / yt.last()))
            yt.forEach { v -> drawLine(c.outlineVariant.copy(alpha = 0.6f), p(0f, v), p(xt.last(), v), Space.Hairline.toPx()); val t = measurer.measure(compactNumber(v), tick); drawText(t, topLeft = Offset(l - t.size.width - Space.Small.toPx(), p(0f, v).y - t.size.height / 2)) }
            val xe = labelStep(xt.size, (xt.maxOfOrNull { measurer.measure(compactNumber(it), tick).size.width } ?: 0) + Space.Medium.toPx(), w)
            xt.forEachIndexed { i, v -> if (i % xe != 0) return@forEachIndexed; val t = measurer.measure(compactNumber(v), tick); drawText(t, topLeft = Offset((p(v, 0f).x - t.size.width / 2).coerceAtMost(size.width - t.size.width), size.height - t.size.height)) }
            points.forEachIndexed { i, it ->
                val r = 5.dp.toPx() + Space.Roomy.toPx() * sqrt(it.size.coerceIn(0f, 1f))
                drawCircle(c.surfaceContainerLow, r + Space.Tiny.toPx(), p(it.x, it.y))
                drawCircle(color.copy(alpha = if (picked == null || picked == i) 0.85f else 0.3f), r, p(it.x, it.y))
            }
        }
    }
}

@Composable
fun CandlestickChartBackend(title: String, candles: List<Candle>, modifier: Modifier, subtitle: String?) {
    val axis = AxisWidth
    val c = MaterialTheme.colorScheme
    val palette = chartPalette()
    val measurer = rememberTextMeasurer()
    val tick = MaterialTheme.typography.labelSmall.copy(color = c.onSurfaceVariant, fontFeatureSettings = "tnum")
    var picked by remember { mutableStateOf<Int?>(null) }
    ChartCard(title, listOf("", "Open", "High", "Low", "Close"), candles.map { listOf(it.label, compactNumber(it.open), compactNumber(it.high), compactNumber(it.low), compactNumber(it.close)) }, modifier, subtitle, listOf("Up (filled)" to palette[0], "Down (hollow)" to palette[1])) {
        val k = candles.getOrNull(picked ?: candles.lastIndex)
        if (k != null) Text("${k.label}  ·  O ${compactNumber(k.open)}  H ${compactNumber(k.high)}  L ${compactNumber(k.low)}  C ${compactNumber(k.close)}", style = MaterialTheme.typography.labelLarge)
        Canvas(Modifier.fillMaxWidth().height(200.dp).chartProbe(candles.size, axis) { picked = it }.semantics { contentDescription = "$title, ${candles.size} days" }) {
            if (candles.isEmpty()) return@Canvas
            val steps = tickRange(candles.minOf { it.low }, candles.maxOf { it.high }); val lo = steps.first(); val span = steps.last() - lo
            val l = axis.toPx(); val head = Space.Small.toPx(); val h = size.height - 2 * head; val slot = (size.width - l) / candles.size
            fun y(v: Float) = head + h * (1 - (v - lo) / span)
            steps.forEach { v -> drawLine(c.outlineVariant.copy(alpha = 0.6f), Offset(l, y(v)), Offset(size.width, y(v)), Space.Hairline.toPx()); val t = measurer.measure(compactNumber(v), tick); drawText(t, topLeft = Offset(l - t.size.width - Space.Small.toPx(), y(v) - t.size.height / 2)) }
            val bw = minOf(Space.Roomy.toPx(), slot * 0.62f)
            candles.forEachIndexed { i, d ->
                val up = d.close >= d.open
                val col = palette[if (up) 0 else 1]
                val x = l + slot * (i + 0.5f)
                drawLine(col, Offset(x, y(d.high)), Offset(x, y(d.low)), 1.5.dp.toPx())
                val t = y(maxOf(d.open, d.close)); val bh = (y(minOf(d.open, d.close)) - t).coerceAtLeast(Space.Tiny.toPx())
                val r = CornerRadius(3.dp.toPx())
                drawRoundRect(if (up) col else c.surfaceContainerLow, Offset(x - bw / 2, t), Size(bw, bh), r)
                if (!up) drawRoundRect(col, Offset(x - bw / 2, t), Size(bw, bh), r, style = Stroke(1.5.dp.toPx()))
            }
        }
    }
}

@Composable
fun GanttChartBackend(title: String, tasks: List<GanttTask>, units: List<String>, modifier: Modifier, now: Float?, subtitle: String?) {
    val c = MaterialTheme.colorScheme
    val n = units.size.coerceAtLeast(1)
    ChartCard(title, listOf("", "From", "To", "Done"), tasks.map { listOf(it.name, units.getOrElse(it.start) { "" }, units.getOrElse(it.end - 1) { "" }, "${(it.done * 100).roundToInt()}%") }, modifier, subtitle) {
        Column {
            CappedType(if (units.size > 5) 1.2f else 1.6f) { Row(Modifier.fillMaxWidth()) { units.forEach { Text(it, Modifier.weight(1f), style = MaterialTheme.typography.labelSmall, color = c.onSurfaceVariant, textAlign = TextAlign.Center, maxLines = 1, softWrap = false) } } }
            Column(
                Modifier.padding(top = Space.Cozy).drawWithContent {
                    for (i in 0..n) drawLine(c.outlineVariant.copy(alpha = 0.5f), Offset(size.width * i / n, 0f), Offset(size.width * i / n, size.height), Space.Hairline.toPx())
                    drawContent()
                    if (now != null) { val x = size.width * now / n; drawLine(c.error, Offset(x, 0f), Offset(x, size.height), Space.Tiny.toPx()); drawCircle(c.error, Space.Snug.toPx(), Offset(x, 0f)) }
                },
                verticalArrangement = Arrangement.spacedBy(Space.Small),
            ) {
                tasks.forEach { t ->
                    val len = (t.end - t.start).coerceAtLeast(1)
                    Column(Modifier.fillMaxWidth().semantics(mergeDescendants = true) { contentDescription = "${t.name}, ${units.getOrElse(t.start) { "" }} to ${units.getOrElse(t.end - 1) { "" }}, ${(t.done * 100).roundToInt()}% done" }) {
                        // The name sits above its bar: inside a one-unit bar no name would fit.
                        Text(t.name, Modifier.clearAndSetSemantics { }.background(c.surfaceContainerLow), style = MaterialTheme.typography.labelMedium, maxLines = 1)
                        Row(Modifier.fillMaxWidth()) {
                            if (t.start > 0) Spacer(Modifier.weight(t.start.toFloat()))
                            Box(Modifier.weight(len.toFloat()).padding(Space.Hairline).height(18.dp).clip(GlassPill).background(c.primaryContainer)) {
                                Box(Modifier.fillMaxHeight().fillMaxWidth(t.done.coerceIn(0f, 1f)).background(c.primary))
                            }
                            if (n - t.end > 0) Spacer(Modifier.weight((n - t.end).toFloat()))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun BulletChartBackend(label: String, value: Float, target: Float, max: Float, modifier: Modifier, bands: List<Float>, format: (Float) -> String) {
    val c = MaterialTheme.colorScheme
    Column(modifier.fillMaxWidth().semantics(mergeDescendants = true) { contentDescription = "$label, ${format(value)} of a ${format(target)} target" }) {
        SpreadRow(Modifier.clearAndSetSemantics { }) {
            Text(label, style = MaterialTheme.typography.titleSmall)
            Row(horizontalArrangement = Arrangement.spacedBy(Space.Small)) {
                Text(format(value), style = MaterialTheme.typography.titleSmall)
                Text("target ${format(target)}", style = MaterialTheme.typography.bodyMedium, color = c.onSurfaceVariant)
            }
        }
        val star = androidx.compose.material3.MaterialShapes.Sunny.toShape()
        Canvas(Modifier.padding(top = Space.Small).fillMaxWidth().height(30.dp)) {
            scale(if (layoutDirection == LayoutDirection.Rtl) -1f else 1f, 1f) {
            val m = max.coerceAtLeast(0.001f)
            var from = 0f
            (bands + 1f).forEachIndexed { i, b ->
                val w = size.width * (b - from) - if (i < bands.size) Space.Tiny.toPx() else 0f
                val ends = CornerRadius(size.height / 2); val mid = CornerRadius(Space.Snug.toPx())
                val first = if (i == 0) ends else mid; val last = if (i == bands.size) ends else mid
                drawPath(Path().apply { addRoundRect(RoundRect(Rect(Offset(size.width * from, 0f), Size(w, size.height)), first, last, last, first)) }, lerp(c.surfaceContainerHighest, c.surfaceContainer, i / bands.size.coerceAtLeast(1).toFloat()))
                from = b
            }
            val inset = size.height * 0.25f
            val long = (size.width * (value / m).coerceIn(0f, 1f) - inset).coerceAtLeast(size.height * 0.5f)
            drawRoundRect(c.primary, Offset(inset, inset), Size(long, size.height * 0.5f), CornerRadius(size.height / 4))
            // The target is a star to reach: hollow until it is passed.
            val x = (size.width * (target / m).coerceIn(0f, 1f)).coerceIn(size.height / 2, size.width - size.height / 2); val d = size.height * 0.92f
            translate(x - d / 2, (size.height - d) / 2) {
                val o = star.createOutline(Size(d, d), layoutDirection, this)
                drawOutline(o, if (value >= target) c.tertiary else c.surface); drawOutline(o, if (value >= target) c.surface else c.onSurface, style = Stroke(Space.Tiny.toPx()))
            }
            }
        }
    }
}

// Backends: the bodies behind the one-line presets above.

fun niceTicksBackend(max: Float, target: Int) : List<Float> {
    if (max <= 0f || !max.isFinite()) return listOf(0f, 1f)
    val rough = max / target
    val mag = 10f.pow(floor(log10(rough)))
    val step = listOf(1f, 2f, 2.5f, 5f, 10f).first { it * mag >= rough * 0.999f } * mag
    val n = ceil(max / step - 0.001f).toInt()
    return (0..n).map { it * step }
}

fun tickRangeBackend(min: Float, max: Float, target: Int) : List<Float> {
    val span = (max - min).takeIf { it > 0f && it.isFinite() } ?: return listOf(min - 1f, min, min + 1f)
    val step = niceTicks(span, target).let { it[1] - it[0] }
    val from = floor(min / step + 0.001f).toInt(); val to = ceil(max / step - 0.001f).toInt()
    return (from..to).map { it * step }
}

fun compactNumberBackend(v: Float) : String {
    fun short(x: Float, unit: String): String {
        val t = (x * 10).roundToInt() / 10f
        return (if (abs(t) >= 10f || t == t.roundToInt().toFloat()) t.roundToInt().toString() else t.toString()) + unit
    }
    return when {
        abs(v) >= 1_000_000f -> short(v / 1_000_000f, "M")
        abs(v) >= 10_000f -> short(v / 1_000f, "K")
        v == v.roundToInt().toFloat() -> "%,d".format(java.util.Locale.ROOT, v.roundToInt())
        else -> "%.1f".format(java.util.Locale.ROOT, v)
    }
}

fun squarifyBackend(values: List<Float>, area: Rect) : List<Rect> {
    val order = values.indices.filter { values[it] > 0f }.sortedByDescending { values[it] }
    val out = MutableList(values.size) { Rect.Zero }
    val total = order.sumOf { values[it].toDouble() }.toFloat()
    if (total <= 0f || area.width <= 0f || area.height <= 0f) return out
    val scale = area.width * area.height / total
    var free = area
    var i = 0
    fun worst(row: List<Float>, side: Float): Float { val s = row.sum(); return row.maxOf { maxOf(side * side * it / (s * s), s * s / (side * side * it)) } }
    while (i < order.size) {
        val side = minOf(free.width, free.height).coerceAtLeast(0.001f)
        val row = mutableListOf(values[order[i]] * scale)
        var j = i + 1
        while (j < order.size && worst(row + values[order[j]] * scale, side) <= worst(row, side)) { row += values[order[j]] * scale; j++ }
        val thick = row.sum() / side
        var at = 0f
        row.forEachIndexed { k, a ->
            val len = a / thick
            out[order[i + k]] = if (free.width >= free.height) Rect(free.left, free.top + at, free.left + thick, free.top + at + len) else Rect(free.left + at, free.top, free.left + at + len, free.top + thick)
            at += len
        }
        free = if (free.width >= free.height) Rect(free.left + thick, free.top, free.right, free.bottom) else Rect(free.left, free.top + thick, free.right, free.bottom)
        i = j
    }
    return out
}

fun contrastBackend(a: Color, b: Color) : Float {
    val x = a.luminance() + 0.05f
    val y = b.luminance() + 0.05f
    return maxOf(x, y) / minOf(x, y)
}

// Backends: the bodies behind the one-line presets above.

@Composable
private fun Modifier.chartProbeBackend(count: Int, left: Dp, onProbe: (Int?) -> Unit) : Modifier {
    val set by rememberUpdatedState(onProbe)
    val rtl = false
    return pointerInput(count, rtl) {
        val l = left.toPx()
        fun at(x: Float) = if (count <= 1) 0 else (((x - l) / (size.width - l).coerceAtLeast(1f)) * (count - 1)).roundToInt().coerceIn(0, count - 1)
        detectTapGestures(onPress = { set(at(it.x)); tryAwaitRelease() })
    }.pointerInput(count) {
        val l = left.toPx()
        fun at(x: Float) = if (count <= 1) 0 else (((x - l) / (size.width - l).coerceAtLeast(1f)) * (count - 1)).roundToInt().coerceIn(0, count - 1)
        detectHorizontalDragGestures(onDragEnd = { }) { ch, _ -> set(at(ch.position.x)) }
    }
}
