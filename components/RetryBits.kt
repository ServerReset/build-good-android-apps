package com.lordreset.fnb58.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow

/** Exponential backoff delay in ms. Pure, tested. */
fun backoffDelayMs(attempt: Int, baseMs: Long = 1000L, maxMs: Long = 30_000L) : Long = backoffDelayMsBackend(attempt = attempt, baseMs = baseMs, maxMs = maxMs)

/** Should retry given attempt count. Pure, tested. */
fun shouldRetry(attempt: Int, maxAttempts: Int): Boolean = attempt >= 0 && attempt < maxAttempts

/** Connectivity banner state. */
enum class ConnState { ONLINE, OFFLINE, DEGRADED }
fun connStateLabel(state: ConnState) : String = connStateLabelBackend(state = state)

/** Simple form validation result. Pure, tested. */
data class ValidationResult(val ok: Boolean, val errors: List<String>)
fun validateLogin(email: String, password: String) : ValidationResult = validateLoginBackend(email = email, password = password)

/** Changelog badge from version bump. Pure, tested. */
fun bumpBadge(oldCode: Int, newCode: Int) : String = bumpBadgeBackend(oldCode = oldCode, newCode = newCode)

/** Time slot label. Pure, tested. */
fun timeSlotLabel(hour24: Int, minute: Int) : String = timeSlotLabelBackend(hour24 = hour24, minute = minute)

/** Retry/backoff card. */
@Composable
fun RetryCard(attempt: Int, maxAttempts: Int, modifier: Modifier = Modifier) = RetryCardBackend(attempt = attempt, maxAttempts = maxAttempts, modifier = modifier)

/** Connectivity banner. */
@Composable
fun ConnectivityBanner(state: ConnState, modifier: Modifier = Modifier) = ConnectivityBannerBackend(state = state, modifier = modifier)

/** Login validation demo. */
@Composable
fun LoginValidationCard(email: String, password: String, modifier: Modifier = Modifier) = LoginValidationCardBackend(email = email, password = password, modifier = modifier)

/** Changelog badge row. */
@Composable
fun VersionBumpRow(oldCode: Int, newCode: Int, modifier: Modifier = Modifier) = VersionBumpRowBackend(oldCode = oldCode, newCode = newCode, modifier = modifier)

/** Time slot picker row. */
@Composable
fun TimeSlotRow(selectedHour: Int, onSelect: (Int) -> Unit, modifier: Modifier = Modifier) = TimeSlotRowBackend(selectedHour = selectedHour, onSelect = onSelect, modifier = modifier)

// Backends: the bodies behind the one-line presets above.

@Composable
fun RetryCardBackend(attempt: Int, maxAttempts: Int, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    val delay = backoffDelayMs(attempt)
    val can = shouldRetry(attempt, maxAttempts)
    Surface(shape = MaterialTheme.shapes.large, color = colors.surfaceContainerLow, modifier = modifier.fillMaxWidth()) {
        Column(Modifier.padding(Space.Roomy)) {
            Text("Sync failed", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            Text("Attempt ${attempt + 1} of $maxAttempts", style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
            Spacer(Modifier.height(Space.Cozy))
            Text(if (can) "Next retry in ${delay / 1000}s" else "No retries left", style = MaterialTheme.typography.labelMedium, color = if (can) colors.primary else colors.error)
        }
    }
}

@Composable
fun ConnectivityBannerBackend(state: ConnState, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    val (bg, fg) = when (state) {
        ConnState.ONLINE -> colors.primaryContainer to colors.onPrimaryContainer
        ConnState.OFFLINE -> colors.errorContainer to colors.onErrorContainer
        ConnState.DEGRADED -> colors.tertiaryContainer to colors.onTertiaryContainer
    }
    Surface(shape = MaterialTheme.shapes.medium, color = bg, modifier = modifier.fillMaxWidth()) {
        Row(Modifier.padding(Space.Medium), verticalAlignment = Alignment.CenterVertically) {
            Text(connStateLabel(state), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium, color = fg)
        }
    }
}

@Composable
fun LoginValidationCardBackend(email: String, password: String, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    val res = validateLogin(email, password)
    Surface(shape = MaterialTheme.shapes.large, color = colors.surfaceContainerLow, modifier = modifier.fillMaxWidth()) {
        Column(Modifier.padding(Space.Roomy)) {
            Text("Login check", style = MaterialTheme.typography.titleSmall)
            Spacer(Modifier.height(Space.Cozy))
            if (res.ok) Text("Looks good", color = colors.primary, style = MaterialTheme.typography.bodySmall)
            else res.errors.forEach { Text("• $it", color = colors.error, style = MaterialTheme.typography.bodySmall) }
        }
    }
}

@Composable
fun VersionBumpRowBackend(oldCode: Int, newCode: Int, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text("$oldCode → $newCode", style = MaterialTheme.typography.bodyMedium)
        Surface(shape = MaterialTheme.shapes.small, color = colors.secondaryContainer) {
            Text(bumpBadge(oldCode, newCode), modifier = Modifier.padding(horizontal = Space.Compact, vertical = Space.Snug), style = MaterialTheme.typography.labelSmall, color = colors.onSecondaryContainer)
        }
    }
}

@Composable
fun TimeSlotRowBackend(selectedHour: Int, onSelect: (Int) -> Unit, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(Space.Small)) {
        listOf(9, 12, 15, 18).forEach { h ->
            val selected = h == selectedHour
            Surface(shape = MaterialTheme.shapes.small, color = if (selected) colors.primary else colors.surfaceContainerHigh) {
                TextButton(onClick = { onSelect(h) }) { Text(timeSlotLabel(h, 0), color = if (selected) colors.onPrimary else colors.onSurface) }
            }
        }
    }
}

// Backends: the bodies behind the one-line presets above.

fun backoffDelayMsBackend(attempt: Int, baseMs: Long, maxMs: Long) : Long {
    val a = max(0, attempt)
    val factor = 2.0.pow(a.toDouble())
    val raw = (baseMs.toDouble() * factor).toLong().coerceAtLeast(baseMs)
    return min(raw, maxMs)
}

fun validateLoginBackend(email: String, password: String) : ValidationResult {
    val errs = mutableListOf<String>()
    val e = email.trim()
    if (!e.contains("@") || !e.contains(".")) errs += "Enter a valid email"
    if (password.length < 8) errs += "Password must be at least 8 characters"
    return ValidationResult(errs.isEmpty(), errs)
}

fun timeSlotLabelBackend(hour24: Int, minute: Int) : String {
    val h = ((hour24 % 24) + 24) % 24
    val m = minute.coerceIn(0, 59)
    val ampm = if (h < 12) "AM" else "PM"
    val h12 = when (val x = h % 12) { 0 -> 12; else -> x }
    return "%d:%02d %s".format(h12, m, ampm)
}

// Backends: the bodies behind the one-line presets above.

fun connStateLabelBackend(state: ConnState) : String = when (state) {
    ConnState.ONLINE -> "Online"
    ConnState.OFFLINE -> "Offline"
    ConnState.DEGRADED -> "Poor connection"
}

fun bumpBadgeBackend(oldCode: Int, newCode: Int) : String = when {
    newCode <= oldCode -> "no-change"
    newCode - oldCode == 1 -> "patch"
    newCode - oldCode <= 10 -> "minor"
    else -> "major"
}
