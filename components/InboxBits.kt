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
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlin.math.max
import kotlin.math.roundToInt

/** Normalize subject by stripping Re:/Fwd: prefixes. Pure, tested. */
fun normalizeSubject(subject: String) : String = normalizeSubjectBackend(subject = subject)

/** Step goal progress percent. Pure, tested. */
fun stepGoalPercent(steps: Int, goal: Int) : Int = stepGoalPercentBackend(steps = steps, goal = goal)

/** Parking cost in cents (ceil to hour blocks). Pure, tested. */
fun parkingCostCents(minutes: Int, centsPerHour: Int) : Int = parkingCostCentsBackend(minutes = minutes, centsPerHour = centsPerHour)

/** Split a payment into interest and principal. Pure, tested. */
data class PaymentSplit(val interestCents: Int, val principalCents: Int)
fun paymentSplit(balanceCents: Int, monthlyRatePercent: Float, paymentCents: Int) : PaymentSplit = paymentSplitBackend(balanceCents = balanceCents, monthlyRatePercent = monthlyRatePercent, paymentCents = paymentCents)

/** Dedupe filename by adding (n) suffix. Pure, tested. */
fun dedupeName(name: String, existing: Set<String>) : String = dedupeNameBackend(name = name, existing = existing)

@Composable
fun SubjectStepsCard(subject: String, steps: Int, goal: Int, modifier: Modifier = Modifier) = SubjectStepsCardBackend(subject = subject, steps = steps, goal = goal, modifier = modifier)

@Composable
fun ParkingSplitCard(minutes: Int, centsPerHour: Int, balanceCents: Int, monthlyRatePercent: Float, paymentCents: Int, modifier: Modifier = Modifier) = ParkingSplitCardBackend(minutes = minutes, centsPerHour = centsPerHour, balanceCents = balanceCents, monthlyRatePercent = monthlyRatePercent, paymentCents = paymentCents, modifier = modifier)

@Composable
fun DedupeCard(name: String, existing: List<String>, modifier: Modifier = Modifier) = DedupeCardBackend(name = name, existing = existing, modifier = modifier)

// Backends: the bodies behind the one-line presets above.

@Composable
fun SubjectStepsCardBackend(subject: String, steps: Int, goal: Int, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    Surface(shape = MaterialTheme.shapes.large, color = colors.surfaceContainerLow, modifier = modifier.fillMaxWidth()) {
        Column(Modifier.padding(Space.Roomy)) {
            Text(normalizeSubject(subject).ifEmpty { "(no subject)" }, style = MaterialTheme.typography.titleSmall)
            Spacer(Modifier.height(Space.Snug))
            Text("Steps ${max(0, steps)} / $goal (${stepGoalPercent(steps, goal)}%)", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
        }
    }
}

@Composable
fun ParkingSplitCardBackend(minutes: Int, centsPerHour: Int, balanceCents: Int, monthlyRatePercent: Float, paymentCents: Int, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    val split = paymentSplit(balanceCents, monthlyRatePercent, paymentCents)
    Surface(shape = MaterialTheme.shapes.large, color = colors.surfaceContainerLow, modifier = modifier.fillMaxWidth()) {
        Column(Modifier.padding(Space.Roomy)) {
            Text("Parking: ${formatCents(parkingCostCents(minutes, centsPerHour))}", style = MaterialTheme.typography.titleSmall)
            Text("Payment: ${formatCents(split.principalCents)} principal + ${formatCents(split.interestCents)} interest", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
        }
    }
}

@Composable
fun DedupeCardBackend(name: String, existing: List<String>, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    Surface(shape = MaterialTheme.shapes.large, color = colors.surfaceContainerLow, modifier = modifier.fillMaxWidth()) {
        Column(Modifier.padding(Space.Roomy)) {
            Text("Save as: ${dedupeName(name, existing.toSet())}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
        }
    }
}

// Backends: the bodies behind the one-line presets above.

fun normalizeSubjectBackend(subject: String) : String {
    var s = subject.trim()
    val re = Regex("""^(?i:(re|fwd|fw)\s*:\s*)+""")
    s = s.replace(re, "").trim()
    return s
}

fun stepGoalPercentBackend(steps: Int, goal: Int) : Int {
    if (goal <= 0) return 0
    return ((max(0, steps) * 100f) / goal).roundToInt().coerceIn(0, 200)
}

fun parkingCostCentsBackend(minutes: Int, centsPerHour: Int) : Int {
    val m = max(0, minutes)
    val rate = max(0, centsPerHour)
    val hours = (m + 59) / 60 // ceil
    return hours * rate
}

fun paymentSplitBackend(balanceCents: Int, monthlyRatePercent: Float, paymentCents: Int) : PaymentSplit {
    val bal = max(0, balanceCents)
    val pay = max(0, paymentCents)
    val interest = ((bal * monthlyRatePercent.coerceAtLeast(0f)) / 100f).roundToInt().coerceAtMost(pay)
    val principal = (pay - interest).coerceAtMost(bal)
    return PaymentSplit(interest, principal)
}

fun dedupeNameBackend(name: String, existing: Set<String>) : String {
    if (name !in existing) return name
    val dot = name.lastIndexOf('.')
    val base = if (dot > 0) name.substring(0, dot) else name
    val ext = if (dot > 0) name.substring(dot) else ""
    var n = 2
    while (true) {
        val candidate = "$base ($n)$ext"
        if (candidate !in existing) return candidate
        n++
    }
}
