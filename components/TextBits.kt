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
import kotlin.math.ceil
import kotlin.math.max
import kotlin.math.roundToInt

/** Redact email: keep first char and domain. Pure, tested. */
fun redactEmail(email: String) : String = redactEmailBackend(email = email)

/** Word count. Pure, tested. */
fun wordCount(text: String): Int = text.trim().split(Regex("\\s+")).filter { it.isNotBlank() }.size

/** Reading time minutes (min 1 when words>0). Pure, tested. */
fun readingMinutes(text: String, wpm: Int = 200) : Int = readingMinutesBackend(text = text, wpm = wpm)

/** WIP limit status. Pure, tested. */
enum class WipStatus { OK, AT_LIMIT, OVER }
fun wipStatus(count: Int, limit: Int) : WipStatus = wipStatusBackend(count = count, limit = limit)

/** Unit price cents per unit. Pure, tested. */
fun unitPriceCents(totalCents: Int, quantity: Float) : Int = unitPriceCentsBackend(totalCents = totalCents, quantity = quantity)

/** Grade label from score 0..100. Pure, tested. */
fun gradeLabel(score: Int) : String = gradeLabelBackend(score = score)

/** Redaction demo card. */
@Composable
fun RedactionCard(email: String, modifier: Modifier = Modifier) = RedactionCardBackend(email = email, modifier = modifier)

/** Reading stats card. */
@Composable
fun ReadingStatsCard(text: String, modifier: Modifier = Modifier) = ReadingStatsCardBackend(text = text, modifier = modifier)

/** WIP/grade/unit-price card. */
@Composable
fun OpsCard(wipCount: Int, wipLimit: Int, score: Int, totalCents: Int, qty: Float, modifier: Modifier = Modifier) = OpsCardBackend(wipCount = wipCount, wipLimit = wipLimit, score = score, totalCents = totalCents, qty = qty, modifier = modifier)

// Backends: the bodies behind the one-line presets above.

@Composable
fun RedactionCardBackend(email: String, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    Surface(shape = MaterialTheme.shapes.large, color = colors.surfaceContainerLow, modifier = modifier.fillMaxWidth()) {
        Column(Modifier.padding(Space.Roomy)) {
            Text("Contact", style = MaterialTheme.typography.labelLarge, color = colors.onSurfaceVariant)
            Text(redactEmail(email), style = MaterialTheme.typography.titleMedium)
        }
    }
}

@Composable
fun ReadingStatsCardBackend(text: String, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    Surface(shape = MaterialTheme.shapes.large, color = colors.surfaceContainerLow, modifier = modifier.fillMaxWidth()) {
        Row(Modifier.padding(Space.Roomy), horizontalArrangement = Arrangement.SpaceEvenly) {
            Column { Text("${wordCount(text)}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold); Text("words", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant) }
            Column { Text("${readingMinutes(text)} min", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold); Text("read time", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant) }
        }
    }
}

@Composable
fun OpsCardBackend(wipCount: Int, wipLimit: Int, score: Int, totalCents: Int, qty: Float, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    val wip = wipStatus(wipCount, wipLimit)
    Surface(shape = MaterialTheme.shapes.large, color = colors.surfaceContainerLow, modifier = modifier.fillMaxWidth()) {
        Column(Modifier.padding(Space.Roomy)) {
            Text("Ops summary", style = MaterialTheme.typography.titleSmall)
            Spacer(Modifier.height(Space.Small))
            Text("WIP: $wipCount/$wipLimit (${wip.name.lowercase().replace('_',' ')})", style = MaterialTheme.typography.bodySmall, color = if (wip == WipStatus.OVER) colors.error else colors.onSurface)
            Text("Score: $score (${gradeLabel(score)})", style = MaterialTheme.typography.bodySmall)
            Text("Unit price: ${formatCents(unitPriceCents(totalCents, qty))}", style = MaterialTheme.typography.bodySmall)
        }
    }
}

// Backends: the bodies behind the one-line presets above.

fun redactEmailBackend(email: String) : String {
    val parts = email.trim().split("@")
    if (parts.size != 2 || parts[0].isEmpty() || parts[1].isEmpty()) return "***"
    val name = parts[0]
    val head = name.first()
    return "$head***@${parts[1]}"
}

fun readingMinutesBackend(text: String, wpm: Int) : Int {
    val words = wordCount(text)
    if (words == 0) return 0
    val rate = max(1, wpm)
    return max(1, ceil(words.toDouble() / rate.toDouble()).toInt())
}

fun wipStatusBackend(count: Int, limit: Int) : WipStatus {
    if (limit <= 0) return WipStatus.OK
    return when {
        count > limit -> WipStatus.OVER
        count == limit -> WipStatus.AT_LIMIT
        else -> WipStatus.OK
    }
}

fun unitPriceCentsBackend(totalCents: Int, quantity: Float) : Int {
    if (quantity <= 0f) return 0
    return ((max(0, totalCents).toFloat() / quantity)).roundToInt()
}

fun gradeLabelBackend(score: Int) : String {
    val s = score.coerceIn(0, 100)
    return when {
        s >= 90 -> "A"
        s >= 80 -> "B"
        s >= 70 -> "C"
        s >= 60 -> "D"
        else -> "F"
    }
}
