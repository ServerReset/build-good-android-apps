package com.lordreset.fnb58.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.toShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.lordreset.fnb58.core.R
import com.lordreset.fnb58.ui.theme.StudioShape
import java.util.Locale

/** A speed in Mbps, formatted with one decimal ("92.4"). Pure, tested. */
fun formatMbps(mbps: Float): String = String.format(Locale.US, "%.1f", mbps.coerceAtLeast(0f))

/** A network speed-test result: the big number, then download / upload / ping rows. */
@Composable
fun SpeedTestCard(
    downloadMbps: Float,
    uploadMbps: Float,
    pingMs: Int,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    Surface(shape = MaterialTheme.shapes.largeIncreased, color = colors.surfaceContainerLow, modifier = modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Text("Speed test", style = MaterialTheme.typography.labelMedium, color = colors.onSurfaceVariant)
            Row(verticalAlignment = Alignment.Bottom) {
                Text(formatMbps(downloadMbps), style = MaterialTheme.typography.displaySmall.copy(fontFeatureSettings = "tnum"))
                Spacer(Modifier.width(6.dp))
                Text("Mbps down", style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant, modifier = Modifier.padding(bottom = 10.dp))
            }
            Spacer(Modifier.height(8.dp))
            HorizontalDivider()
            listOf(
                R.drawable.ic_download to "Upload / download",
                R.drawable.ic_arrow_forward to "Ping",
            ).forEachIndexed { index, (icon, label) ->
                Row(Modifier.padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(painterResource(icon), null, Modifier.size(16.dp), tint = colors.primary)
                    Spacer(Modifier.width(8.dp))
                    Text(label, Modifier.weight(1f), style = MaterialTheme.typography.bodySmall)
                    Text(
                        if (index == 0) formatMbps(uploadMbps) + " Mbps" else "$pingMs ms",
                        style = MaterialTheme.typography.labelLarge.copy(fontFeatureSettings = "tnum"),
                    )
                }
            }
        }
    }
}

/** A launch view: app mark, name and a calm breathing dot row. */
@Composable
fun SplashView(appName: String, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    val reduce = LocalReduceMotion.current
    val phase = if (!reduce) {
        rememberInfiniteTransition(label = "splash").animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(Timing.SWAY, easing = LinearEasing)),
            label = "splashPhase",
        )
    } else {
        null
    }
    Box(modifier.fillMaxSize().background(colors.surface), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                Modifier.size(84.dp).background(colors.primary, androidx.compose.material3.MaterialShapes.Cookie9Sided.toShape()),
                contentAlignment = Alignment.Center,
            ) {
                Icon(painterResource(R.drawable.ic_bolt), null, Modifier.size(38.dp), tint = colors.onPrimary)
            }
            Spacer(Modifier.height(14.dp))
            Text(appName, style = MaterialTheme.typography.headlineSmall)
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                repeat(3) { index ->
                    val alpha = if (phase == null) 0.5f else {
                        val v = (kotlin.math.sin((phase.value + index * 0.3f) * 2 * Math.PI).toFloat())
                        (v * 0.5f + 0.5f)
                    }
                    Box(Modifier.size(8.dp).graphicsLayer { this.alpha = 0.3f + 0.7f * alpha }.background(colors.primary, CircleShape))
                }
            }
        }
    }
}

/** A reserved ad slot, clearly labelled - the strip a free app shows. */
@Composable
fun AdBanner(modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    Box(
        modifier
            .fillMaxWidth()
            .height(56.dp)
            .background(colors.surfaceContainerHigh, RoundedCornerShape(StudioShape.Small))
            .border(1.dp, colors.outlineVariant, RoundedCornerShape(StudioShape.Small)),
        contentAlignment = Alignment.Center,
    ) {
        Text("Ad", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
    }
}

/** A coin count pill, for credits or points. */
@Composable
fun CreditsChip(amount: Int, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    Row(
        modifier
            .background(colors.tertiaryContainer, CircleShape)
            .padding(horizontal = 10.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(14.dp).background(colors.tertiary, CircleShape))
        Spacer(Modifier.width(6.dp))
        Text(
            "$amount",
            style = MaterialTheme.typography.labelLarge.copy(fontFeatureSettings = "tnum"),
            color = colors.onTertiaryContainer,
        )
    }
}
