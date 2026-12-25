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
import androidx.compose.foundation.lazy.*

// ---- Tree -------------------------------------------------------------------------

data class TreeNode(val id: String, val label: String, @DrawableRes val icon: Int? = null, val children: List<TreeNode> = emptyList())

/** The rows a tree shows when only [open] branches are expanded: node and depth, top to bottom. Pure, tested. */
fun flattenTree(roots: List<TreeNode>, open: Set<String>) : List<Pair<TreeNode, Int>> = flattenTreeBackend(roots = roots, open = open)

/** Files, categories, comments: anything that nests. */
@Composable
fun TreeView(roots: List<TreeNode>, open: Set<String>, onOpenChange: (Set<String>) -> Unit, modifier: Modifier = Modifier, selected: String? = null, onSelect: (TreeNode) -> Unit = {}) = TreeViewBackend(roots = roots, open = open, onOpenChange = onOpenChange, modifier = modifier, selected = selected, onSelect = onSelect)

// ---- Long lists -------------------------------------------------------------------

/** First list index for each letter; names that do not start with a letter share "#". Pure, tested. */
fun alphabetIndex(names: List<String>) : Map<Char, Int> = alphabetIndexBackend(names = names)

/** Contacts-style list with a glass letter strip: slide along it to jump, with the letter shown large. */
@Composable
fun AlphabetList(names: List<String>, modifier: Modifier = Modifier, onClick: (String) -> Unit = {}) = AlphabetListBackend(names = names, modifier = modifier, onClick = onClick)

/** Appears once the list has been scrolled away from its end; carries what arrived meanwhile. */
@Composable
fun JumpToLatest(visible: Boolean, unread: Int, onClick: () -> Unit, modifier: Modifier = Modifier) = JumpToLatestBackend(visible = visible, unread = unread, onClick = onClick, modifier = modifier)

/** The foot of an endless list: loading, failed with a retry, or the end. */
enum class ListTail { LOADING, ERROR, END }

@Composable
fun ListFooter(state: ListTail, onRetry: () -> Unit, modifier: Modifier = Modifier, endText: String = "You're all caught up") = ListFooterBackend(state = state, onRetry = onRetry, modifier = modifier, endText = endText)

// ---- Layouts ----------------------------------------------------------------------

/** Which column each tile goes to when tiles always join the shortest one. Pure, tested. */
fun masonryColumns(heights: List<Int>, columns: Int) : List<Int> = masonryColumnsBackend(heights = heights, columns = columns)

/** Uneven tiles packed into columns that follow the width. */
@Composable
fun Masonry(modifier: Modifier = Modifier, minColumn: Dp = 156.dp, gap: Dp = Space.Medium, content: @Composable () -> Unit) = MasonryBackend(modifier = modifier, minColumn = minColumn, gap = gap, content = content)

/** What a released card does: -1 left, 1 right, 0 back to the deck. Pure, tested. */
fun swipeVerdict(dx: Float, width: Float, velocity: Float) : Int = swipeVerdictBackend(dx = dx, width = width, velocity = velocity)

/** A deck to sort by hand: swipe right to keep, left to pass. The same choices are buttons underneath. */
@Composable
fun <T> SwipeDeck(items: List<T>, onSwiped: (T, Boolean) -> Unit, modifier: Modifier = Modifier, passLabel: String = "Pass", keepLabel: String = "Keep", empty: @Composable () -> Unit = {}, card: @Composable BoxScope.(T) -> Unit) {
    val c = MaterialTheme.colorScheme
    val settle = motion<Float>(Feel.EXPRESSIVE)
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(Space.Wide)) {
        BoxWithConstraints(Modifier.fillMaxWidth().height(300.dp), contentAlignment = Alignment.Center) {
            if (items.isEmpty()) empty()
            val width = constraints.maxWidth.toFloat()
            items.take(3).withIndex().reversed().forEach { (depth, item) ->
                key(item) {
                    val x = rememberDragSpring(0f)
                    val back by animateFloatAsState(depth.toFloat(), settle, label = "deckDepth")
                    // The outer box stays put and feels the finger; the card inside it moves.
                    Box(
                        Modifier.fillMaxSize()
                            .then(
                                if (depth > 0) Modifier.clearAndSetSemantics { } else Modifier.draggable(
                                    rememberDraggableState { d -> x.dragBy(d) }, Orientation.Horizontal,
                                    onDragStopped = { v ->
                                        val to = swipeVerdict(x.value, width, v)
                                        if (to == 0) x.settle(0f, settle) else x.settle(to * width * 1.4f, tween(Timing.SHIFT)) { onSwiped(item, to > 0) }
                                    },
                                ),
                            ),
                    ) { Box(
                        Modifier.fillMaxSize().padding(bottom = Space.Loose).graphicsLayer {
                            translationX = x.value; rotationZ = x.value / width * 14f
                            translationY = back * Space.Medium.toPx(); scaleX = 1f - 0.06f * back
                            transformOrigin = TransformOrigin(0.5f, 1f)
                        }.clip(RoundedCornerShape(StudioShape.Showcase)).background(c.surfaceContainerHigh),
                    ) {
                        card(item)
                        // Cards behind are a stack's edge, not a second picture.
                        if (depth > 0) Box(Modifier.matchParentSize().background(lerp(c.primaryContainer, c.surfaceContainerHighest, depth / 2f)))
                        if (depth == 0) {
                            val lean = (x.value / (width * 0.33f)).coerceIn(-1f, 1f)
                            Text(
                                if (lean > 0) keepLabel else passLabel,
                                Modifier.align(if (lean > 0) Alignment.TopStart else Alignment.TopEnd).padding(Space.Wide).graphicsLayer { alpha = abs(lean) }
                                    .clip(GlassPill).background(if (lean > 0) c.primary else c.error).padding(horizontal = Space.Roomy, vertical = Space.Small).clearAndSetSemantics { },
                                color = if (lean > 0) c.onPrimary else c.onError, style = MaterialTheme.typography.titleMedium,
                            )
                        }
                    } }
                }
            }
        }
        if (items.isNotEmpty()) Row(horizontalArrangement = Arrangement.spacedBy(Space.Loose)) {
            GlassIconButton(R.drawable.ic_close, passLabel, { onSwiped(items.first(), false) }, size = Space.Vast)
            GlassIconButton(R.drawable.ic_favorite, keepLabel, { onSwiped(items.first(), true) }, size = Space.Vast, tone = GlassTone.PROMINENT)
        }
    }
}

// ---- Day schedule -----------------------------------------------------------------

/** Something with a start and an end, in minutes from midnight. */
data class DayEvent(val title: String, val start: Int, val end: Int, val tone: ShapeTone = ShapeTone.PRIMARY, val place: String? = null)

/** Lane and lane count for each event so overlapping ones sit side by side. Pure, tested. */
fun eventLanes(events: List<DayEvent>) : List<Pair<Int, Int>> = eventLanesBackend(events = events)

/** A day as a column of hours with events in place and a line at [now]. */
@Composable
fun DaySchedule(events: List<DayEvent>, modifier: Modifier = Modifier, from: Int = 8, to: Int = 18, now: Int? = null, hourHeight: Dp = Space.Vast, onClick: (DayEvent) -> Unit = {}) = DayScheduleBackend(events = events, modifier = modifier, from = from, to = to, now = now, hourHeight = hourHeight, onClick = onClick)

// ---- Board ------------------------------------------------------------------------

data class BoardTask(val id: String, val title: String, val tag: String? = null, val owner: String? = null)

/** Moves card [id] to column [to] (on top), leaving every other card where it was. Pure, tested. */
fun moveCard(board: Map<String, List<BoardTask>>, id: String, to: String) : Map<String, List<BoardTask>> = moveCardBackend(board = board, id = id, to = to)

/** Columns of cards. Each card carries a move menu, so moving never depends on dragging. */
@Composable
fun BoardView(board: Map<String, List<BoardTask>>, onMove: (id: String, to: String) -> Unit, modifier: Modifier = Modifier) = BoardViewBackend(board = board, onMove = onMove, modifier = modifier)

// Backends: the bodies behind the one-line presets above.

@Composable
fun TreeViewBackend(roots: List<TreeNode>, open: Set<String>, onOpenChange: (Set<String>) -> Unit, modifier: Modifier, selected: String?, onSelect: (TreeNode) -> Unit) {
    val c = MaterialTheme.colorScheme
    Column(modifier.fillMaxWidth().animateContentSize(motion(Feel.STANDARD))) {
        flattenTree(roots, open).forEach { (n, depth) ->
            key(n.id) {
                val branch = n.children.isNotEmpty()
                val isOpen = n.id in open
                val turn by animateFloatAsState(if (isOpen) 90f else 0f, motion(Feel.STANDARD), label = "treeTurn")
                val on = n.id == selected
                Row(
                    Modifier.fillMaxWidth().padding(start = (depth * 20).dp).heightIn(min = Space.Broad).clip(GlassPill)
                        .background(if (on) c.secondaryContainer else Color.Transparent)
                        .clickable(role = Role.Button) { if (branch) onOpenChange(if (isOpen) open - n.id else open + n.id); onSelect(n) }
                        .semantics { if (branch) stateDescription = if (isOpen) "Expanded" else "Collapsed"; this.selected = on }
                        .padding(horizontal = Space.Medium),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (branch) Icon(painterResource(R.drawable.ic_chevron_right), null, Modifier.size(22.dp).graphicsLayer { rotationZ = turn }, tint = c.onSurfaceVariant) else Spacer(Modifier.width(22.dp))
                    Icon(painterResource(n.icon ?: if (branch) (if (isOpen) R.drawable.ic_folder_open else R.drawable.ic_folder) else R.drawable.ic_description), null, Modifier.padding(horizontal = Space.Compact).size(22.dp), tint = if (branch) c.primary else c.onSurfaceVariant)
                    Text(n.label, style = MaterialTheme.typography.bodyLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }
    }
}

@Composable
fun AlphabetListBackend(names: List<String>, modifier: Modifier, onClick: (String) -> Unit) {
    val c = MaterialTheme.colorScheme
    val sorted = remember(names) { names.sortedWith(String.CASE_INSENSITIVE_ORDER) }
    val index = remember(sorted) { alphabetIndex(sorted) }
    val letters = index.keys.toList()
    val list = rememberLazyListState()
    val scope = rememberCoroutineScope()
    var held by remember { mutableStateOf<Char?>(null) }
    Box(modifier) {
        LazyColumn(Modifier.fillMaxSize(), list, contentPadding = PaddingValues(end = Space.Gap)) {
            items(sorted.size) { i ->
                val first = index.values.contains(i)
                Row(Modifier.fillMaxWidth().heightIn(min = 60.dp).clip(RoundedCornerShape(StudioShape.Dialog)).clickable(role = Role.Button) { onClick(sorted[i]) }.padding(horizontal = Space.Small), verticalAlignment = Alignment.CenterVertically) {
                    Text(if (first) letters[index.values.indexOf(i)].toString() else "", Modifier.width(Space.Deep).clearAndSetSemantics { }, style = MaterialTheme.typography.titleMedium, color = c.primary)
                    ShapeAvatar(sorted[i], Modifier.clearAndSetSemantics { }, 42.dp)
                    Text(sorted[i], Modifier.padding(start = Space.Trim), style = MaterialTheme.typography.bodyLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }
        if (letters.size > 1) {
            GlassPanel(style = GlassRole.PILL, modifier = Modifier.align(Alignment.CenterEnd).padding(vertical = Space.Small).width(Space.Airy), elevation = 3.dp) {
                Column(
                    Modifier.padding(vertical = Space.Small).clearAndSetSemantics { }.pointerInput(letters) {
                        awaitEachGesture {
                            val down = awaitFirstDown()
                            fun at(y: Float) { val l = letters[slotAt(y, size.height.toFloat(), letters.size)]; if (l != held) { held = l; scope.launch { list.scrollToItem(index.getValue(l)) } } }
                            down.consume(); at(down.position.y)
                            drag(down.id) { it.consume(); at(it.position.y) }
                            held = null
                        }
                    },
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) { CappedType(1.15f) { Column(horizontalAlignment = Alignment.CenterHorizontally) { letters.forEach { Text(it.toString(), Modifier.width(Space.Airy), style = MaterialTheme.typography.labelSmall, color = if (it == held) c.primary else c.onSurface, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center) } } } }
            }
        }
        held?.let {
            GlassPanel(style = GlassRole.HERO, modifier = Modifier.align(Alignment.Center).size(96.dp)) { Text(it.toString(), style = MaterialTheme.typography.displaySmall) }
        }
    }
}

@Composable
fun JumpToLatestBackend(visible: Boolean, unread: Int, onClick: () -> Unit, modifier: Modifier) {
    AnimatedVisibility(visible, modifier, enter = scaleIn(motion(Feel.EXPRESSIVE)) + fadeIn(), exit = scaleOut() + fadeOut()) {
        if (unread > 0) GlassButton(if (unread == 1) "1 new message" else "${badgeText(unread)} new messages", onClick, icon = R.drawable.ic_keyboard_arrow_down, tone = GlassTone.PROMINENT)
        else GlassIconButton(R.drawable.ic_keyboard_arrow_down, "Jump to latest", onClick)
    }
}

@Composable
fun ListFooterBackend(state: ListTail, onRetry: () -> Unit, modifier: Modifier, endText: String) {
    val c = MaterialTheme.colorScheme
    Box(modifier.fillMaxWidth().heightIn(min = 72.dp), contentAlignment = Alignment.Center) {
        when (state) {
            ListTail.LOADING -> @OptIn(androidx.compose.material3.ExperimentalMaterial3ExpressiveApi::class) androidx.compose.material3.LoadingIndicator(Modifier.semantics { contentDescription = "Loading more" })
            ListTail.ERROR -> @OptIn(ExperimentalLayoutApi::class) FlowRow(itemVerticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Space.Medium, Alignment.CenterHorizontally)) {
                Text("Couldn't load more", style = MaterialTheme.typography.bodyLarge)
                androidx.compose.material3.FilledTonalButton(onRetry) { Text("Try again") }
            }
            ListTail.END -> Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Space.Small)) {
                ShapeBadge(R.drawable.ic_check, Modifier.popIn(), tone = ShapeTone.TERTIARY, size = 36.dp)
                Text(endText, style = MaterialTheme.typography.bodyLarge, color = c.onSurfaceVariant)
            }
        }
    }
}

@Composable
fun MasonryBackend(modifier: Modifier, minColumn: Dp, gap: Dp, content: @Composable () -> Unit) {
    Layout(content, modifier) { items, con ->
        val g = gap.roundToPx()
        val cols = ((con.maxWidth + g) / (minColumn.roundToPx() + g)).coerceAtLeast(1)
        val w = (con.maxWidth - g * (cols - 1)) / cols
        val placed = items.map { it.measure(Constraints.fixedWidth(w)) }
        val at = masonryColumns(placed.map { it.height + g }, cols)
        val y = IntArray(cols)
        val pos = placed.mapIndexed { i, p -> val o = IntOffset(at[i] * (w + g), y[at[i]]); y[at[i]] += p.height + g; o }
        layout(con.maxWidth, ((y.maxOrNull() ?: 0) - g).coerceAtLeast(0)) { placed.forEachIndexed { i, p -> p.placeRelative(pos[i]) } }
    }
}

@Composable
fun DayScheduleBackend(events: List<DayEvent>, modifier: Modifier, from: Int, to: Int, now: Int?, hourHeight: Dp, onClick: (DayEvent) -> Unit) {
    val c = MaterialTheme.colorScheme
    val lanes = remember(events) { eventLanes(events) }
    val big = LocalDensity.current.fontScale.coerceIn(1f, 2f)
    val rowHeight = hourHeight * big
    val time = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum")
    fun clock(m: Int) = "%d:%02d".format(java.util.Locale.ROOT, m / 60, m % 60)
    Row(modifier.fillMaxWidth().padding(top = Space.Small)) {
        Column(Modifier.width(Space.Broad * big)) { for (h in from until to) Box(Modifier.height(rowHeight)) { Text(clock(h * 60), Modifier.offset(y = (-8).dp), style = time, color = c.onSurfaceVariant, maxLines = 1, softWrap = false) } }
        BoxWithConstraints(
            Modifier.weight(1f).height(rowHeight * (to - from)).drawBehind {
                for (h in 0..to - from) drawLine(c.outlineVariant, Offset(0f, rowHeight.toPx() * h), Offset(size.width, rowHeight.toPx() * h), Space.Hairline.toPx())
            },
        ) {
            val w = maxWidth
            events.forEachIndexed { i, e ->
                val (lane, count) = lanes[i]
                val (fill, ink) = toneColors(e.tone)
                val s = e.start.coerceAtLeast(from * 60); val f = e.end.coerceAtMost(to * 60)
                if (f <= s) return@forEachIndexed
                Column(
                    Modifier.offset(w / count * lane, rowHeight * ((s - from * 60) / 60f)).size(w / count, rowHeight * ((f - s) / 60f)).padding(Space.Tiny)
                        .clip(RoundedCornerShape(StudioShape.Nested)).background(fill).clickable(role = Role.Button) { onClick(e) }
                        .semantics(mergeDescendants = true) { contentDescription = "${e.title}, ${clock(e.start)} to ${clock(e.end)}" + (e.place?.let { ", $it" } ?: "") }
                        .padding(horizontal = Space.Medium, vertical = if (f - s <= 30) Space.Tiny else Space.Small),
                ) {
                    Text(e.title, Modifier.clearAndSetSemantics { }, style = MaterialTheme.typography.titleSmall, color = ink, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    if (f - s > 45) Text(clock(e.start) + " to " + clock(e.end) + (e.place?.let { "  ·  $it" } ?: ""), Modifier.clearAndSetSemantics { }, style = MaterialTheme.typography.bodySmall, color = ink, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
            if (now != null && now in from * 60..to * 60) Canvas(Modifier.fillMaxWidth().height(Space.Small).offset(y = rowHeight * ((now - from * 60) / 60f) - Space.Snug).semantics { contentDescription = "Now, ${clock(now)}" }) {
                drawLine(c.error, Offset(0f, size.height / 2), Offset(size.width, size.height / 2), Space.Tiny.toPx())
                drawCircle(c.error, Space.Snug.toPx(), Offset(0f, size.height / 2))
            }
        }
    }
}

@Composable
fun BoardViewBackend(board: Map<String, List<BoardTask>>, onMove: (id: String, to: String) -> Unit, modifier: Modifier) {
    val c = MaterialTheme.colorScheme
    Row(modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(Space.Medium)) {
        board.forEach { (name, cards) ->
            Column(Modifier.width(240.dp).clip(RoundedCornerShape(StudioShape.Hero)).background(c.surfaceContainerLow).padding(Space.Medium).animateContentSize(), verticalArrangement = Arrangement.spacedBy(Space.Small)) {
                Row(Modifier.padding(horizontal = Space.Small, vertical = Space.Snug)) {
                    Text(name, Modifier.weight(1f).semantics { heading() }, style = MaterialTheme.typography.titleMedium)
                    Text("${cards.size}", style = MaterialTheme.typography.labelLarge, color = c.onSurfaceVariant)
                }
                cards.forEach { card ->
                    key(card.id) {
                        var menu by remember { mutableStateOf(false) }
                        Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(StudioShape.Large)).background(c.surfaceContainerHighest).padding(start = Space.Trim, bottom = Space.Medium)) {
                            Row(verticalAlignment = Alignment.Top) {
                                Text(card.title, Modifier.weight(1f).padding(top = Space.Medium), style = MaterialTheme.typography.bodyLarge)
                                GlassMenu(menu, { menu = false }, board.keys.filter { it != name }.map { GlassMenuItem("Move to $it", R.drawable.ic_arrow_forward) { onMove(card.id, it) } }) {
                                    androidx.compose.material3.IconButton({ menu = true }) { Icon(painterResource(R.drawable.ic_more_vert), "Move ${card.title}") }
                                }
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (card.tag != null) Text(card.tag, Modifier.clip(GlassPill).background(c.tertiaryContainer).padding(horizontal = Space.Compact, vertical = 3.dp), style = MaterialTheme.typography.labelMedium, color = c.onTertiaryContainer)
                                Spacer(Modifier.weight(1f))
                                if (card.owner != null) ShapeAvatar(card.owner, Modifier.padding(end = Space.Medium), Space.Deep)
                            }
                        }
                    }
                }
                if (cards.isEmpty()) Text("Nothing here", Modifier.padding(Space.Small), style = MaterialTheme.typography.bodyMedium, color = c.onSurfaceVariant)
            }
        }
    }
}

// Backends: the bodies behind the one-line presets above.

fun flattenTreeBackend(roots: List<TreeNode>, open: Set<String>) : List<Pair<TreeNode, Int>> {
    val out = mutableListOf<Pair<TreeNode, Int>>()
    fun walk(n: TreeNode, depth: Int) { out += n to depth; if (n.id in open) n.children.forEach { walk(it, depth + 1) } }
    roots.forEach { walk(it, 0) }
    return out
}

fun alphabetIndexBackend(names: List<String>) : Map<Char, Int> {
    val out = linkedMapOf<Char, Int>()
    names.forEachIndexed { i, n ->
        val k = n.trim().firstOrNull()?.uppercaseChar()?.takeIf { it.isLetter() } ?: '#'
        if (k !in out) out[k] = i
    }
    return out
}

fun masonryColumnsBackend(heights: List<Int>, columns: Int) : List<Int> {
    val tall = IntArray(columns.coerceAtLeast(1))
    return heights.map { h -> val col = tall.indices.minBy { tall[it] }; tall[col] += h; col }
}

fun eventLanesBackend(events: List<DayEvent>) : List<Pair<Int, Int>> {
    val order = events.indices.sortedWith(compareBy({ events[it].start }, { -events[it].end }))
    val lane = IntArray(events.size)
    val lanes = IntArray(events.size) { 1 }
    var group = mutableListOf<Int>()
    var ends = mutableListOf<Int>()
    var groupEnd = -1
    fun close() { group.forEach { lanes[it] = ends.size }; group = mutableListOf(); ends = mutableListOf() }
    order.forEach { i ->
        if (events[i].start >= groupEnd) close()
        val free = ends.indexOfFirst { it <= events[i].start }
        if (free >= 0) { lane[i] = free; ends[free] = events[i].end } else { lane[i] = ends.size; ends += events[i].end }
        group += i
        groupEnd = maxOf(groupEnd, events[i].end)
    }
    close()
    return events.indices.map { lane[it] to lanes[it] }
}

fun moveCardBackend(board: Map<String, List<BoardTask>>, id: String, to: String) : Map<String, List<BoardTask>> {
    val card = board.values.flatten().firstOrNull { it.id == id } ?: return board
    if (to !in board || board.getValue(to).any { it.id == id }) return board
    return board.mapValues { (name, cards) -> if (name == to) listOf(card) + cards else cards.filter { it.id != id } }
}

// Backends: the bodies behind the one-line presets above.

fun swipeVerdictBackend(dx: Float, width: Float, velocity: Float) : Int = when {
    velocity > 1200f && dx > 0f -> 1
    velocity < -1200f && dx < 0f -> -1
    dx > width * 0.33f -> 1
    dx < -width * 0.33f -> -1
    else -> 0
}
