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
import com.lordreset.fnb58.core.R
import com.lordreset.fnb58.data.AlertKind
import com.lordreset.fnb58.data.ConnectionPhase
import com.lordreset.fnb58.data.MeterUiState
import com.lordreset.fnb58.data.Source
import com.lordreset.fnb58.ui.theme.StudioShape
import com.lordreset.fnb58.ui.theme.TileShape

@Composable
fun BrandMark(modifier: Modifier = Modifier, size: Dp = Space.Airy, container: Color = MaterialTheme.colorScheme.primary, content: Color = MaterialTheme.colorScheme.onPrimary) = BrandMarkBackend(modifier = modifier, size = size, container = container, content = content)

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
/** Marks a status line a screen reader should announce politely when it changes, without taking focus (BLOO announcesChanges). */
fun Modifier.announcesChanges(): Modifier = semantics { liveRegion = LiveRegionMode.Polite }

@Composable
fun StatusPill(ui: MeterUiState, onClick: () -> Unit, modifier: Modifier = Modifier) = StatusPillBackend(ui = ui, onClick = onClick, modifier = modifier)

@Composable
fun PulsingDot(color: Color, pulsing: Boolean, size: Dp = Space.Small) = PulsingDotBackend(color = color, pulsing = pulsing, size = size)

@Composable
fun PageHeader(eyebrow: String, title: String, subtitle: String?, ui: MeterUiState, onStatusClick: () -> Unit, onSettingsClick: () -> Unit, modifier: Modifier = Modifier) = PageHeaderBackend(eyebrow = eyebrow, title = title, subtitle = subtitle, ui = ui, onStatusClick = onStatusClick, onSettingsClick = onSettingsClick, modifier = modifier)

@Composable
fun SectionTitle(title: String, subtitle: String? = null, modifier: Modifier = Modifier, trailing: (@Composable () -> Unit)? = null) = SectionTitleBackend(title = title, subtitle = subtitle, modifier = modifier, trailing = trailing)

@Composable
fun AlertBanner(alerts: Set<AlertKind>, modifier: Modifier = Modifier) = AlertBannerBackend(alerts = alerts, modifier = modifier)

@Composable
fun AlertStrip(alert: AlertKind) = AlertStripBackend(alert = alert)

@Composable
fun InfoTag(text: String, icon: Int? = null, container: Color = MaterialTheme.colorScheme.surfaceContainerHighest, content: Color = MaterialTheme.colorScheme.onSurfaceVariant) = InfoTagBackend(text = text, icon = icon, container = container, content = content)

/**
 * A section heading: optional glyph + title on one line, optional trailing
 * verdict (BLOO SectionHeading, condensed to drawable icons and titleLarge).
 * Carries heading() semantics so assistive tech can navigate by section.
 */
@Composable
fun SectionHeading(title: String, icon: Int? = null, modifier: Modifier = Modifier, trailing: String? = null) = SectionHeadingBackend(title = title, icon = icon, modifier = modifier, trailing = trailing)

/**
 * A name and, under it, what it is (BLOO TitleSubtitle, condensed): the two
 * lines of a card header, both through RevealText. Null subtitle = title only.
 */
@Composable
fun TitleSubtitle(title: String, subtitle: String?, modifier: Modifier = Modifier, titleColor: Color = Color.Unspecified, subtitleColor: Color = Color.Unspecified, maxLines: Int = 2) = TitleSubtitleBackend(title = title, subtitle = subtitle, modifier = modifier, titleColor = titleColor, subtitleColor = subtitleColor, maxLines = maxLines)

@Composable
fun EmptyState(@DrawableRes icon: Int, title: String, message: String, modifier: Modifier = Modifier, action: (@Composable () -> Unit)? = null,) = EmptyStateBackend(icon = icon, title = title, message = message, modifier = modifier, action = action)

@Composable
fun SettingSwitchRow(@DrawableRes icon: Int, title: String, subtitle: String?, checked: Boolean, onCheckedChange: (Boolean) -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true,) = SettingSwitchRowBackend(icon = icon, title = title, subtitle = subtitle, checked = checked, onCheckedChange = onCheckedChange, modifier = modifier, enabled = enabled)

@Composable
fun IconBadge(@DrawableRes icon: Int, modifier: Modifier = Modifier, container: Color = MaterialTheme.colorScheme.primaryContainer, content: Color = MaterialTheme.colorScheme.onPrimaryContainer, size: Dp = 42.dp,) = IconBadgeBackend(icon = icon, modifier = modifier, container = container, content = content, size = size)

// Backends: the bodies behind the one-line presets above.

@Composable
fun BrandMarkBackend(modifier: Modifier, size: Dp, container: Color, content: Color) {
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

@Composable
fun StatusPillBackend(ui: MeterUiState, onClick: () -> Unit, modifier: Modifier) {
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
    val pillContent: @Composable () -> Unit = {
        Row(
            modifier = Modifier.padding(horizontal = Space.Medium, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(7.dp),
        ) {
            if (busy) {
                LoadingIndicator(modifier = Modifier.size(Space.Roomy), color = content)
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
    // Material always (owner direction): liquid glass touches only the FAB.
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = container,
        contentColor = content,
        modifier = modifier
            .defaultMinSize(minHeight = Space.Broad)
            .pointerHoverIcon(PointerIcon.Hand),
    ) {
        pillContent()
    }
}

@Composable
fun PulsingDotBackend(color: Color, pulsing: Boolean, size: Dp) {
    if (!pulsing || LocalPowerTier.current == PowerTier.FLAT || LocalReduceMotion.current) {
        Box(Modifier.size(size).clip(CircleShape).background(color))
        return
    }
    val transition = rememberInfiniteTransition(label = "liveDot")
    val alpha by transition.animateFloat(
        initialValue = 1f,
        targetValue = 0.35f,
        animationSpec = infiniteRepeatable(tween(Timing.GLIDE), RepeatMode.Reverse),
        label = "dotAlpha",
    )
    Box(Modifier.size(size).alpha(alpha).clip(CircleShape).background(color))
}

@Composable
fun PageHeaderBackend(eyebrow: String, title: String, subtitle: String?, ui: MeterUiState, onStatusClick: () -> Unit, onSettingsClick: () -> Unit, modifier: Modifier) {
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
            Spacer(Modifier.width(Space.Tiny))
            MorphIconButton(onClick = onSettingsClick, description = "Settings", modifier = Modifier.size(Space.Broad)) {
                Icon(painterResource(R.drawable.ic_settings), null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        Spacer(Modifier.height(Space.Medium))
        Text(title, style = MaterialTheme.typography.headlineLarge, color = MaterialTheme.colorScheme.onSurface)
        if (!subtitle.isNullOrBlank()) {
            Spacer(Modifier.height(3.dp))
            Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
fun SectionTitleBackend(title: String, subtitle: String?, modifier: Modifier, trailing: (@Composable () -> Unit)?) {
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
fun AlertBannerBackend(alerts: Set<AlertKind>, modifier: Modifier) {
    if (alerts.isEmpty()) return
    val colors = MaterialTheme.colorScheme
    Surface(shape = TileShape, color = colors.errorContainer, contentColor = colors.onErrorContainer, modifier = modifier.fillMaxWidth()) {
        Row(Modifier.padding(Space.Roomy), verticalAlignment = Alignment.Top) {
            Icon(painterResource(R.drawable.ic_warning), contentDescription = null, modifier = Modifier.size(Space.Loose), tint = colors.onErrorContainer)
            Spacer(Modifier.width(Space.Medium))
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
fun AlertStripBackend(alert: AlertKind) {
    val colors = MaterialTheme.colorScheme
    Surface(shape = CircleShape, color = colors.errorContainer, contentColor = colors.onErrorContainer) {
        Row(Modifier.padding(horizontal = Space.Compact, vertical = 5.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(painterResource(R.drawable.ic_warning), null, Modifier.size(Space.Trim))
            Spacer(Modifier.width(5.dp))
            Text(alert.title, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun InfoTagBackend(text: String, icon: Int?, container: Color, content: Color) {
    Surface(shape = CircleShape, color = container, contentColor = content) {
        Row(Modifier.padding(horizontal = 9.dp, vertical = 5.dp), verticalAlignment = Alignment.CenterVertically) {
            if (icon != null) {
                Icon(painterResource(icon), null, Modifier.size(Space.Trim))
                Spacer(Modifier.width(Space.Snug))
            }
            Text(text, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.SemiBold, maxLines = 1, softWrap = false)
        }
    }
}

@Composable
fun SectionHeadingBackend(title: String, icon: Int?, modifier: Modifier, trailing: String?) {
    val colors = MaterialTheme.colorScheme
    Row(
        modifier.fillMaxWidth().semantics { heading() },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) {
            Icon(
                painterResource(icon), null,
                Modifier.size(Space.Wide),
                tint = colors.onSurfaceVariant,
            )
            Spacer(Modifier.width(Space.Small))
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

@Composable
fun TitleSubtitleBackend(title: String, subtitle: String?, modifier: Modifier, titleColor: Color, subtitleColor: Color, maxLines: Int) {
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

// Backends: the bodies behind the one-line presets above.

@Composable
fun EmptyStateBackend(icon: Int, title: String, message: String, modifier: Modifier, action: (@Composable () -> Unit)?) {
    val colors = MaterialTheme.colorScheme
    Column(
        modifier = modifier.fillMaxWidth().padding(Space.Loose),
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
        Spacer(Modifier.height(Space.Cozy))
        RevealText(message, style = MaterialTheme.typography.bodyMedium, color = colors.onSurfaceVariant, textAlign = TextAlign.Center)
        if (action != null) {
            Spacer(Modifier.height(18.dp))
            action()
        }
    }
}

@Composable
fun SettingSwitchRowBackend(icon: Int, title: String, subtitle: String?, checked: Boolean, onCheckedChange: (Boolean) -> Unit, modifier: Modifier, enabled: Boolean) {
    val colors = MaterialTheme.colorScheme
    val touch = rememberTouch()
    val interaction = androidx.compose.runtime.remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
    val focused by interaction.collectIsFocusedAsState()
    Row(
        // BLOO ToggleRow pattern: the row itself is the toggleable (single
        // Role.Switch node for TalkBack); the Switch thumb clears semantics.
        modifier = modifier.fillMaxWidth().pointerHoverIcon(PointerIcon.Hand)
            .toggleable(value = checked, enabled = enabled, role = androidx.compose.ui.semantics.Role.Switch, interactionSource = interaction, onValueChange = { touch(if (it) Touch.ON else Touch.OFF); onCheckedChange(it) })
            .padding(horizontal = Space.Roomy, vertical = Space.Medium)
            .focusRing(focused, androidx.compose.foundation.shape.RoundedCornerShape(StudioShape.Small), enabled),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(painterResource(icon), null, Modifier.size(22.dp), tint = if (enabled) colors.onSurfaceVariant else colors.onSurfaceVariant.copy(alpha = 0.4f))
        Spacer(Modifier.width(Space.Trim))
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
fun IconBadgeBackend(icon: Int, modifier: Modifier, container: Color, content: Color, size: Dp) {
    // BLOO IconBadge: the Cookie4Sided squircle is the one badge shape language.
    Box(
        modifier = modifier.size(size).clip(MaterialShapes.Cookie4Sided.toShape()).background(container),
        contentAlignment = Alignment.Center,
    ) {
        Icon(painterResource(icon), null, Modifier.size(size * 0.5f), tint = content)
    }
}
