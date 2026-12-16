package com.lordreset.fnb58.ui.components

import androidx.compose.ui.semantics.heading
import androidx.annotation.DrawableRes
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lordreset.fnb58.R
import com.lordreset.fnb58.data.AlertKind
import com.lordreset.fnb58.data.ConnectionPhase
import com.lordreset.fnb58.data.MeterUiState
import com.lordreset.fnb58.data.Source
import com.lordreset.fnb58.ui.theme.TileShape

@Composable
fun BrandMark(modifier: Modifier = Modifier, size: Dp = 32.dp, container: Color = MaterialTheme.colorScheme.primary, content: Color = MaterialTheme.colorScheme.onPrimary) {
    Box(
        modifier = modifier
            .size(size)
            .clip(MaterialShapes.Sunny.toShape())
            .background(container),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_bolt),
            contentDescription = null,
            tint = content,
            modifier = Modifier.size(size * 0.62f),
        )
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
/** Marks a status line a screen reader should announce politely when it changes, without taking focus (BLOO announcesChanges). */
fun Modifier.announcesChanges(): Modifier = semantics { liveRegion = LiveRegionMode.Polite }

@Composable
fun StatusPill(
    ui: MeterUiState,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val phase = ui.phase
    val label = when (phase) {
        ConnectionPhase.STREAMING -> if (ui.source == Source.DEMO) "Demo" else "Live"
        ConnectionPhase.PAUSED -> "Paused"
        ConnectionPhase.IDLE -> "Connect"
        ConnectionPhase.ERROR -> "Retry"
        ConnectionPhase.SCANNING -> "Scanning"
        ConnectionPhase.CONNECTING -> "Linking"
        ConnectionPhase.INITIALIZING -> "Starting"
    }
    val container by animateColorAsState(
        targetValue = when {
            phase == ConnectionPhase.STREAMING && ui.source == Source.DEMO -> colors.secondaryContainer
            phase == ConnectionPhase.STREAMING -> colors.tertiaryContainer
            phase == ConnectionPhase.ERROR -> colors.errorContainer
            phase == ConnectionPhase.IDLE -> colors.surfaceContainerHighest
            else -> colors.primaryContainer
        },
        label = "statusContainer",
    )
    val content = when {
        phase == ConnectionPhase.STREAMING && ui.source == Source.DEMO -> colors.onSecondaryContainer
        phase == ConnectionPhase.STREAMING -> colors.onTertiaryContainer
        phase == ConnectionPhase.ERROR -> colors.onErrorContainer
        phase == ConnectionPhase.IDLE -> colors.onSurfaceVariant
        else -> colors.onPrimaryContainer
    }
    val busy = phase == ConnectionPhase.CONNECTING || phase == ConnectionPhase.INITIALIZING || phase == ConnectionPhase.SCANNING
    val glassState = LocalGlassHazeState.current
    val glassPill = glassState != null && liquidGlassCapable()
    val pillContent: @Composable () -> Unit = {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(7.dp),
        ) {
            if (busy) {
                LoadingIndicator(modifier = Modifier.size(16.dp), color = content)
            } else {
                PulsingDot(
                    color = if (phase == ConnectionPhase.STREAMING) content else content.copy(alpha = 0.6f),
                    pulsing = phase == ConnectionPhase.STREAMING,
                )
            }
            Text(label, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.announcesChanges())
            if (phase == ConnectionPhase.STREAMING && !ui.live.rateHz.isNaN() && ui.live.rateHz > 0.0) {
                Text(
                    "${"%.1f".format(ui.live.rateHz)} Hz",
                    style = MaterialTheme.typography.labelSmall,
                    color = content.copy(alpha = 0.75f),
                    maxLines = 1,
                )
            }
        }
    }
    if (glassPill) {
        // BLOO MetaChip pattern: small glass chips get the full liquid
        // refraction (not cheap blur) — the bend at the rim is the point.
        LiquidGlassSurface(
            shape = CircleShape,
            modifier = modifier
                .defaultMinSize(minHeight = 48.dp)
                .pointerHoverIcon(PointerIcon.Hand),
            hazeState = glassState,
            tint = container.copy(alpha = 0.45f),
            contentColor = content,
            onClick = onClick,
            contentDescription = label,
        ) {
            pillContent()
        }
    } else {
        Surface(
            onClick = onClick,
            shape = CircleShape,
            color = container,
            contentColor = content,
            modifier = modifier
                .defaultMinSize(minHeight = 48.dp)
                .pointerHoverIcon(PointerIcon.Hand),
        ) {
            pillContent()
        }
    }
}

@Composable
fun PulsingDot(color: Color, pulsing: Boolean, size: Dp = 8.dp) {
    if (!pulsing || LocalPowerTier.current == PowerTier.FLAT || LocalReduceMotion.current) {
        Box(Modifier.size(size).clip(CircleShape).background(color))
        return
    }
    val transition = rememberInfiniteTransition(label = "liveDot")
    val alpha by transition.animateFloat(
        initialValue = 1f,
        targetValue = 0.35f,
        animationSpec = infiniteRepeatable(tween(900), RepeatMode.Reverse),
        label = "dotAlpha",
    )
    Box(Modifier.size(size).alpha(alpha).clip(CircleShape).background(color))
}

@Composable
fun PageHeader(
    eyebrow: String,
    title: String,
    subtitle: String?,
    ui: MeterUiState,
    onStatusClick: () -> Unit,
    onSettingsClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            BrandMark(size = 30.dp)
            Spacer(Modifier.width(9.dp))
            Text(
                eyebrow.uppercase(),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                letterSpacing = 1.4.sp,
                modifier = Modifier.weight(1f),
                maxLines = 1,
            )
            StatusPill(ui = ui, onClick = onStatusClick)
            Spacer(Modifier.width(2.dp))
            MorphIconButton(onClick = onSettingsClick, description = "Settings", modifier = Modifier.size(48.dp)) {
                Icon(painterResource(R.drawable.ic_settings), null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        Spacer(Modifier.height(12.dp))
        Text(title, style = MaterialTheme.typography.headlineLarge, color = MaterialTheme.colorScheme.onSurface)
        if (!subtitle.isNullOrBlank()) {
            Spacer(Modifier.height(3.dp))
            Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
fun SectionTitle(title: String, subtitle: String? = null, modifier: Modifier = Modifier, trailing: (@Composable () -> Unit)? = null) {
    Row(modifier = modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleLarge)
            if (subtitle != null) {
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        trailing?.invoke()
    }
}

@Composable
fun AlertBanner(alerts: Set<AlertKind>, modifier: Modifier = Modifier) {
    if (alerts.isEmpty()) return
    val colors = MaterialTheme.colorScheme
    Surface(shape = TileShape, color = colors.errorContainer, contentColor = colors.onErrorContainer, modifier = modifier.fillMaxWidth()) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.Top) {
            Icon(painterResource(R.drawable.ic_warning), contentDescription = null, modifier = Modifier.size(24.dp), tint = colors.onErrorContainer)
            Spacer(Modifier.width(12.dp))
            Column {
                RevealText(
                    if (alerts.size == 1) alerts.first().title else "${alerts.size} limits exceeded",
                    style = MaterialTheme.typography.titleMedium,
                )
                alerts.forEach { alert ->
                    RevealText(
                        "${alert.title} — ${alert.detail}",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onErrorContainer.copy(alpha = 0.85f),
                    )
                }
            }
        }
    }
}

@Composable
fun AlertStrip(alert: AlertKind) {
    val colors = MaterialTheme.colorScheme
    Surface(shape = CircleShape, color = colors.errorContainer, contentColor = colors.onErrorContainer) {
        Row(Modifier.padding(horizontal = 10.dp, vertical = 5.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(painterResource(R.drawable.ic_warning), null, Modifier.size(14.dp))
            Spacer(Modifier.width(5.dp))
            Text(alert.title, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun InfoTag(text: String, icon: Int? = null, container: Color = MaterialTheme.colorScheme.surfaceContainerHighest, content: Color = MaterialTheme.colorScheme.onSurfaceVariant) {
    Surface(shape = CircleShape, color = container, contentColor = content) {
        Row(Modifier.padding(horizontal = 9.dp, vertical = 5.dp), verticalAlignment = Alignment.CenterVertically) {
            if (icon != null) {
                Icon(painterResource(icon), null, Modifier.size(14.dp))
                Spacer(Modifier.width(4.dp))
            }
            Text(text, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.SemiBold, maxLines = 1, softWrap = false)
        }
    }
}

/**
 * A section heading: optional glyph + title on one line, optional trailing
 * verdict (BLOO SectionHeading, condensed to drawable icons and titleLarge).
 * Carries heading() semantics so assistive tech can navigate by section.
 */
@Composable
fun SectionHeading(
    title: String,
    icon: Int? = null,
    modifier: Modifier = Modifier,
    trailing: String? = null,
) {
    val colors = MaterialTheme.colorScheme
    Row(
        modifier.fillMaxWidth().semantics { heading() },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) {
            Icon(
                painterResource(icon), null,
                Modifier.size(20.dp),
                tint = colors.onSurfaceVariant,
            )
            Spacer(Modifier.width(8.dp))
        }
        Text(
            title,
            style = MaterialTheme.typography.titleLarge,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        if (trailing != null) {
            Text(
                trailing,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                color = colors.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/**
 * A name and, under it, what it is (BLOO TitleSubtitle, condensed): the two
 * lines of a card header, both through RevealText. Null subtitle = title only.
 */
@Composable
fun TitleSubtitle(
    title: String,
    subtitle: String?,
    modifier: Modifier = Modifier,
    titleColor: Color = Color.Unspecified,
    subtitleColor: Color = Color.Unspecified,
    maxLines: Int = 2,
) {
    Column(modifier) {
        RevealText(
            title,
            style = MaterialTheme.typography.titleLarge,
            color = titleColor,
            maxLines = maxLines,
            overflow = TextOverflow.Ellipsis,
        )
        if (subtitle != null) {
            RevealText(
                subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = if (subtitleColor == Color.Unspecified) MaterialTheme.colorScheme.onSurfaceVariant else subtitleColor,
                maxLines = maxLines,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
fun EmptyState(
    @DrawableRes icon: Int,
    title: String,
    message: String,
    modifier: Modifier = Modifier,
    action: (@Composable () -> Unit)? = null,
) {
    val colors = MaterialTheme.colorScheme
    Column(
        modifier = modifier.fillMaxWidth().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier.size(96.dp).clip(MaterialShapes.Cookie9Sided.toShape()).background(colors.primaryContainer),
            contentAlignment = Alignment.Center,
        ) {
            Icon(painterResource(icon), null, Modifier.size(42.dp), tint = colors.onPrimaryContainer)
        }
        Spacer(Modifier.height(18.dp))
        RevealText(title, style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center)
        Spacer(Modifier.height(6.dp))
        RevealText(message, style = MaterialTheme.typography.bodyMedium, color = colors.onSurfaceVariant, textAlign = TextAlign.Center)
        if (action != null) {
            Spacer(Modifier.height(18.dp))
            action()
        }
    }
}

@Composable
fun SettingSwitchRow(
    @DrawableRes icon: Int,
    title: String,
    subtitle: String?,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val colors = MaterialTheme.colorScheme
    val interaction = androidx.compose.runtime.remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
    val focused by interaction.collectIsFocusedAsState()
    Row(
        // BLOO ToggleRow pattern: the row itself is the toggleable (single
        // Role.Switch node for TalkBack); the Switch thumb clears semantics.
        modifier = modifier.fillMaxWidth().pointerHoverIcon(PointerIcon.Hand)
            .toggleable(value = checked, enabled = enabled, role = androidx.compose.ui.semantics.Role.Switch, interactionSource = interaction, onValueChange = onCheckedChange)
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .focusRing(focused, androidx.compose.foundation.shape.RoundedCornerShape(12.dp), enabled),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(painterResource(icon), null, Modifier.size(22.dp), tint = if (enabled) colors.onSurfaceVariant else colors.onSurfaceVariant.copy(alpha = 0.4f))
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = if (enabled) colors.onSurface else colors.onSurface.copy(alpha = 0.45f))
            if (!subtitle.isNullOrBlank()) {
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant.copy(alpha = if (enabled) 1f else 0.5f))
            }
        }
        androidx.compose.foundation.layout.Box(Modifier.clearAndSetSemantics {}) {
            Switch(checked = checked, onCheckedChange = null, enabled = enabled)
        }
    }
}

@Composable
fun IconBadge(
    @DrawableRes icon: Int,
    modifier: Modifier = Modifier,
    container: Color = MaterialTheme.colorScheme.primaryContainer,
    content: Color = MaterialTheme.colorScheme.onPrimaryContainer,
    size: Dp = 42.dp,
) {
    // BLOO IconBadge: the Cookie4Sided squircle is the one badge shape language.
    Box(
        modifier = modifier.size(size).clip(MaterialShapes.Cookie4Sided.toShape()).background(container),
        contentAlignment = Alignment.Center,
    ) {
        Icon(painterResource(icon), null, Modifier.size(size * 0.5f), tint = content)
    }
}
