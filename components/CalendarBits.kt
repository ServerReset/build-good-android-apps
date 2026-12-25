package com.lordreset.fnb58.ui.components

import com.lordreset.fnb58.ui.theme.StudioShape

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.temporal.TemporalAdjusters

/**
 * The cells of a month grid, Monday first: null for the leading/trailing
 * blanks, otherwise the day of month. Pure, tested.
 */
fun monthCells(year: Int, month: Int) : List<Int?> = monthCellsBackend(year = year, month = month)

/** The seven ISO dates (Monday..Sunday) of the week containing [isoDate]. Pure, tested. */
fun weekDates(isoDate: String) : List<String> = weekDatesBackend(isoDate = isoDate)

/** A week of day chips, dotted where something happens. */
@Composable
fun WeekStrip(isoDate: String, selected: String, onSelect: (String) -> Unit, modifier: Modifier = Modifier, dotted: Set<String> = emptySet()) = WeekStripBackend(isoDate = isoDate, selected = selected, onSelect = onSelect, modifier = modifier, dotted = dotted)

/** A compact month grid with event dots, tappable days. */
@Composable
fun CalendarMonth(year: Int, month: Int, selected: Int?, onSelect: (Int) -> Unit, modifier: Modifier = Modifier, dotted: Set<Int> = emptySet()) = CalendarMonthBackend(year = year, month = month, selected = selected, onSelect = onSelect, modifier = modifier, dotted = dotted)

/** A habit row: name on the left, a week of check circles on the right. */
@Composable
fun HabitRow(name: String, done: Set<Int>, onToggle: (Int) -> Unit, modifier: Modifier = Modifier, days: Int = 7) = HabitRowBackend(name = name, done = done, onToggle = onToggle, modifier = modifier, days = days)

// Backends: the bodies behind the one-line presets above.

@Composable
fun WeekStripBackend(isoDate: String, selected: String, onSelect: (String) -> Unit, modifier: Modifier, dotted: Set<String>) {
    val colors = MaterialTheme.colorScheme
    Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(Space.Snug)) {
        weekDates(isoDate).forEach { day ->
            val date = LocalDate.parse(day)
            val active = day == selected
            Column(
                Modifier
                    .weight(1f)
                    .clickable { onSelect(day) }
                    .padding(vertical = Space.Cozy),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    date.dayOfWeek.name.take(1) + date.dayOfWeek.name.drop(1).lowercase().take(2),
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.onSurfaceVariant,
                )
                Spacer(Modifier.height(Space.Snug))
                Box(
                    Modifier
                        .size(30.dp)
                        .background(if (active) colors.primary else androidx.compose.ui.graphics.Color.Transparent, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        "${date.dayOfMonth}",
                        style = MaterialTheme.typography.labelLarge,
                        color = if (active) colors.onPrimary else colors.onSurface,
                    )
                }
                Spacer(Modifier.height(3.dp))
                Box(
                    Modifier
                        .size(Space.Snug)
                        .background(if (day in dotted) colors.primary else androidx.compose.ui.graphics.Color.Transparent, CircleShape),
                )
            }
        }
    }
}

@Composable
fun CalendarMonthBackend(year: Int, month: Int, selected: Int?, onSelect: (Int) -> Unit, modifier: Modifier, dotted: Set<Int>) {
    val colors = MaterialTheme.colorScheme
    val cells = monthCells(year, month)
    Column(modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth()) {
            listOf("Mo", "Tu", "We", "Th", "Fr", "Sa", "Su").forEach { label ->
                Text(
                    label,
                    Modifier.weight(1f),
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
            }
        }
        Spacer(Modifier.height(Space.Snug))
        cells.chunked(7).forEach { week ->
            Row(Modifier.fillMaxWidth()) {
                week.forEach { day ->
                    Box(Modifier.weight(1f).padding(Space.Tiny), contentAlignment = Alignment.Center) {
                        if (day != null) {
                            val active = day == selected
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Box(
                                    Modifier
                                        .size(30.dp)
                                        .background(if (active) colors.primary else androidx.compose.ui.graphics.Color.Transparent, CircleShape)
                                        .clickable { onSelect(day) },
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        "$day",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = if (active) colors.onPrimary else colors.onSurface,
                                    )
                                }
                                Box(
                                    Modifier
                                        .size(Space.Snug)
                                        .background(if (day in dotted) colors.tertiary else androidx.compose.ui.graphics.Color.Transparent, CircleShape),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun HabitRowBackend(name: String, done: Set<Int>, onToggle: (Int) -> Unit, modifier: Modifier, days: Int) {
    val colors = MaterialTheme.colorScheme
    Row(modifier.fillMaxWidth().padding(vertical = Space.Cozy), verticalAlignment = Alignment.CenterVertically) {
        Text(name, Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
        Row(horizontalArrangement = Arrangement.spacedBy(Space.Snug)) {
            repeat(days) { index ->
                val checked = index in done
                Box(
                    Modifier
                        .size(Space.Loose)
                        .background(
                            if (checked) colors.primary else colors.surfaceContainerHighest,
                            RoundedCornerShape(StudioShape.Compact),
                        )
                        .then(if (!checked) Modifier.border(Space.Hairline, colors.outlineVariant, RoundedCornerShape(StudioShape.Compact)) else Modifier)
                        .clickable { onToggle(index) },
                    contentAlignment = Alignment.Center,
                ) {
                    if (checked) {
                        androidx.compose.material3.Icon(
                            androidx.compose.ui.res.painterResource(com.lordreset.fnb58.core.R.drawable.ic_check),
                            null,
                            Modifier.size(Space.Trim),
                            tint = colors.onPrimary,
                        )
                    }
                }
            }
        }
    }
}

// Backends: the bodies behind the one-line presets above.

fun monthCellsBackend(year: Int, month: Int) : List<Int?> {
    val first = YearMonth.of(year, month).atDay(1)
    val offset = first.dayOfWeek.value - DayOfWeek.MONDAY.value
    val days = YearMonth.of(year, month).lengthOfMonth()
    val cells = MutableList<Int?>(offset) { null }
    (1..days).forEach { cells.add(it) }
    while (cells.size % 7 != 0) cells.add(null)
    return cells
}

fun weekDatesBackend(isoDate: String) : List<String> {
    val date = LocalDate.parse(isoDate)
    val monday = date.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
    return (0..6).map { monday.plusDays(it.toLong()).toString() }
}
