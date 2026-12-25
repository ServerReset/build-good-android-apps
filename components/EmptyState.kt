package com.lordreset.fnb58.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.lordreset.fnb58.core.R

/**
 * The "nothing here yet" state every app needs: one expressive shape holding
 * an icon, a title, a line of body text and an optional action.
 */
@Composable
fun EmptyState(
    icon: Int,
    title: String,
    message: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
) = EmptyStateBackend(icon = icon, title = title, message = message, modifier = modifier, actionLabel = actionLabel, onAction = onAction)

/**
 * The "something went wrong" state: same layout as [EmptyState], error tones,
 * and a retry action that is the point of the component.
 */
@Composable
fun ErrorState(
    title: String,
    message: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
    retryLabel: String = "Try again",
) = ErrorStateBackend(title = title, message = message, onRetry = onRetry, modifier = modifier, retryLabel = retryLabel)

// Backends: the bodies behind the one-line presets above.

@Composable
fun EmptyStateBackend(icon: Int, title: String, message: String, modifier: Modifier, actionLabel: String?, onAction: (() -> Unit)?) {
    val colors = MaterialTheme.colorScheme
    Column(
        modifier.fillMaxWidth().padding(vertical = Space.Loose, horizontal = Space.Small),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            Modifier.size(88.dp).background(colors.primaryContainer, MaterialShapes.Cookie9Sided.toShape()),
            contentAlignment = Alignment.Center,
        ) {
            Icon(painterResource(icon), null, Modifier.size(Space.Gap), tint = colors.onPrimaryContainer)
        }
        Spacer(Modifier.height(Space.Roomy))
        Text(title, style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.height(Space.Cozy))
        Text(
            message,
            style = MaterialTheme.typography.bodyMedium,
            color = colors.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        if (actionLabel != null && onAction != null) {
            Spacer(Modifier.height(Space.Roomy))
            MorphButton(onClick = onAction) { Text(actionLabel) }
        }
    }
}

@Composable
fun ErrorStateBackend(title: String, message: String, onRetry: () -> Unit, modifier: Modifier, retryLabel: String) {
    val colors = MaterialTheme.colorScheme
    Column(
        modifier.fillMaxWidth().padding(vertical = Space.Loose, horizontal = Space.Small),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            Modifier.size(88.dp).background(colors.errorContainer, MaterialShapes.SoftBurst.toShape()),
            contentAlignment = Alignment.Center,
        ) {
            Icon(painterResource(R.drawable.ic_warning), null, Modifier.size(Space.Gap), tint = colors.onErrorContainer)
        }
        Spacer(Modifier.height(Space.Roomy))
        Text(title, style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.height(Space.Cozy))
        Text(
            message,
            style = MaterialTheme.typography.bodyMedium,
            color = colors.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(Space.Roomy))
        MorphButton(
            onClick = onRetry,
            containerColor = colors.errorContainer,
            contentColor = colors.onErrorContainer,
        ) { Text(retryLabel) }
    }
}
