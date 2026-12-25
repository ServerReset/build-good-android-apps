package com.lordreset.fnb58.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.lordreset.fnb58.core.R

/**
 * Password strength 0..4: length tiers, mixed case, a digit and a symbol each
 * add a step. Pure, so it is unit-tested.
 */
fun passwordScore(password: String) : Int = passwordScoreBackend(password = password)

/** The strength label for a [passwordScore]. Pure, tested. */
fun passwordLabel(score: Int): String = listOf("Too short", "Weak", "Fair", "Good", "Strong")[score.coerceIn(0, 4)]

/**
 * A password field with a four-step strength meter underneath: segments fill
 * as the score rises and the tone moves from error to primary.
 */
@Composable
fun PasswordStrength(password: String, onPasswordChange: (String) -> Unit, modifier: Modifier = Modifier, label: String = "Password") = PasswordStrengthBackend(password = password, onPasswordChange = onPasswordChange, modifier = modifier, label = label)

/** A chat composer: growing message field plus the send FAB (disabled while empty). */
@Composable
fun ChatInputBar(value: String, onValueChange: (String) -> Unit, onSend: () -> Unit, modifier: Modifier = Modifier, placeholder: String = "Message") = ChatInputBarBackend(value = value, onValueChange = onValueChange, onSend = onSend, modifier = modifier, placeholder = placeholder)

/**
 * A card that expands to show its content: the chevron turns on the expressive
 * spring and the content grows in. Collapsed by default so a long page of them
 * is a scannable stack.
 */
@Composable
fun ExpandableCard(title: String, modifier: Modifier = Modifier, initiallyExpanded: Boolean = false, content: @Composable () -> Unit) = ExpandableCardBackend(title = title, modifier = modifier, initiallyExpanded = initiallyExpanded, content = content)

// Backends: the bodies behind the one-line presets above.

@Composable
fun PasswordStrengthBackend(password: String, onPasswordChange: (String) -> Unit, modifier: Modifier, label: String) {
    val colors = MaterialTheme.colorScheme
    val score = passwordScore(password)
    val tone = when (score) {
        0, 1 -> colors.error
        2 -> colors.tertiary
        else -> colors.primary
    }
    Column(modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = password,
            onValueChange = onPasswordChange,
            label = { Text(label) },
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(Space.Cozy))
        Row(horizontalArrangement = Arrangement.spacedBy(Space.Snug)) {
            repeat(4) { index ->
                Box(
                    Modifier
                        .weight(1f)
                        .height(Space.Snug)
                        .clip(CircleShape)
                        .background(if (index < score) tone else colors.surfaceContainerHighest),
                )
            }
        }
        Spacer(Modifier.height(Space.Tiny))
        Text(passwordLabel(score), style = MaterialTheme.typography.labelSmall, color = tone)
    }
}

@Composable
fun ChatInputBarBackend(value: String, onValueChange: (String) -> Unit, onSend: () -> Unit, modifier: Modifier, placeholder: String) {
    Row(modifier.fillMaxWidth(), verticalAlignment = Alignment.Bottom) {
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            placeholder = { Text(placeholder) },
            shape = CircleShape,
            maxLines = 3,
            modifier = Modifier.weight(1f),
        )
        Spacer(Modifier.width(Space.Small))
        MorphIconButton(
            onClick = onSend,
            description = "Send",
            filled = true,
            enabled = value.isNotBlank(),
        ) {
            Icon(painterResource(R.drawable.ic_arrow_forward), null)
        }
    }
}

@Composable
fun ExpandableCardBackend(title: String, modifier: Modifier, initiallyExpanded: Boolean, content: @Composable () -> Unit) {
    val colors = MaterialTheme.colorScheme
    var expanded by remember { mutableStateOf(initiallyExpanded) }
    val reduce = LocalReduceMotion.current
    val rotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = if (reduce) androidx.compose.animation.core.tween(Timing.INSTANT) else MaterialTheme.motionScheme.fastSpatialSpec(),
        label = "chevron",
    )
    Surface(shape = MaterialTheme.shapes.largeIncreased, color = colors.surfaceContainerLow, modifier = modifier.fillMaxWidth()) {
        Column {
            Row(
                Modifier.fillMaxWidth().clickable { expanded = !expanded }.padding(Space.Roomy),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(title, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                Icon(
                    painterResource(R.drawable.ic_expand_more),
                    contentDescription = if (expanded) "Collapse" else "Expand",
                    modifier = Modifier.rotate(rotation),
                )
            }
            AnimatedVisibility(visible = expanded) {
                Box(Modifier.padding(start = Space.Roomy, end = Space.Roomy, bottom = Space.Roomy)) { content() }
            }
        }
    }
}

// Backends: the bodies behind the one-line presets above.

fun passwordScoreBackend(password: String) : Int {
    if (password.isEmpty()) return 0
    var score = 0
    if (password.length >= 8) score++
    if (password.length >= 12) score++
    if (password.any { it.isUpperCase() } && password.any { it.isLowerCase() }) score++
    if (password.any { it.isDigit() }) score++
    if (password.any { !it.isLetterOrDigit() }) score++
    return score.coerceIn(0, 4)
}
