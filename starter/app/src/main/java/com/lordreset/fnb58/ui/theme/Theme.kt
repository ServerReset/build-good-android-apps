package com.lordreset.fnb58.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import com.lordreset.fnb58.ui.components.LakeHour
import com.lordreset.fnb58.ui.components.PaletteSource
import com.lordreset.fnb58.ui.components.lakeScheme
import com.lordreset.fnb58.ui.components.seededScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import com.lordreset.fnb58.core.R
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lordreset.fnb58.data.AppSettings
import com.lordreset.fnb58.data.ThemeMode

val HeroShape = RoundedCornerShape(topStart = StudioShape.Hero, topEnd = StudioShape.Hero, bottomStart = StudioShape.Hero, bottomEnd = StudioShape.Small)
// Concentric corner tokens (BLOO BlooShape): outer cards 24dp, inner tiles
// one padding step down at 16dp; accent scoop keeps the 10dp bottom-end.
val TileShape = RoundedCornerShape(StudioShape.Large)
val TileAccentShape = RoundedCornerShape(topStart = StudioShape.Large, topEnd = StudioShape.Large, bottomStart = StudioShape.Large, bottomEnd = StudioShape.Scoop)
val SmallTileShape = RoundedCornerShape(StudioShape.Standard)
val ChipShape = RoundedCornerShape(StudioShape.Pill)

val StudioShapes = Shapes(
    extraSmall = RoundedCornerShape(StudioShape.Tiny),
    small = RoundedCornerShape(StudioShape.SmallPlus),
    medium = RoundedCornerShape(StudioShape.Medium),
    large = RoundedCornerShape(StudioShape.Dialog),
    extraLarge = RoundedCornerShape(StudioShape.Hero),
    largeIncreased = RoundedCornerShape(StudioShape.Big),
    extraLargeIncreased = RoundedCornerShape(StudioShape.Huge),
    extraExtraLarge = RoundedCornerShape(StudioShape.Max),
)

private val StudioLightColors: ColorScheme = lightColorScheme(
    primary = Color(0xFF9C4100),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFFFDBC8),
    onPrimaryContainer = Color(0xFF341100),
    secondary = Color(0xFF74584A),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFFFDCCB),
    onSecondaryContainer = Color(0xFF2A170C),
    tertiary = Color(0xFF006A6A),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFF9CF2F1),
    onTertiaryContainer = Color(0xFF002020),
    error = Color(0xFFBA1A1A),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF410002),
    background = Color(0xFFFFF8F5),
    onBackground = Color(0xFF221A15),
    surface = Color(0xFFFFF8F5),
    onSurface = Color(0xFF221A15),
    surfaceVariant = Color(0xFFF4DED3),
    onSurfaceVariant = Color(0xFF52443C),
    outline = Color(0xFF85736B),
    outlineVariant = Color(0xFFD7C2B8),
    scrim = Color(0xFF000000),
    inverseSurface = Color(0xFF382E29),
    inverseOnSurface = Color(0xFFF1DFD5),
    inversePrimary = Color(0xFFFFB68C),
    surfaceDim = Color(0xFFE7D7CE),
    surfaceBright = Color(0xFFFFF8F5),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFFFF1E9),
    surfaceContainer = Color(0xFFFCEAE0),
    surfaceContainerHigh = Color(0xFFF6E4DA),
    surfaceContainerHighest = Color(0xFFF0DED4),
    surfaceTint = Color(0xFF9C4100),
)

private val StudioDarkColors: ColorScheme = darkColorScheme(
    primary = Color(0xFFFFB68C),
    onPrimary = Color(0xFF532200),
    primaryContainer = Color(0xFF7A3300),
    onPrimaryContainer = Color(0xFFFFDBC8),
    secondary = Color(0xFFE5BEAB),
    onSecondary = Color(0xFF422B1E),
    secondaryContainer = Color(0xFF5B4133),
    onSecondaryContainer = Color(0xFFFFDCCB),
    tertiary = Color(0xFF80D5D4),
    onTertiary = Color(0xFF003737),
    tertiaryContainer = Color(0xFF004F4F),
    onTertiaryContainer = Color(0xFF9CF2F1),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6),
    background = Color(0xFF1A120D),
    onBackground = Color(0xFFF0DED4),
    surface = Color(0xFF1A120D),
    onSurface = Color(0xFFF0DED4),
    surfaceVariant = Color(0xFF52443C),
    onSurfaceVariant = Color(0xFFD7C2B8),
    outline = Color(0xFF9F8D84),
    outlineVariant = Color(0xFF52443C),
    scrim = Color(0xFF000000),
    inverseSurface = Color(0xFFF0DED4),
    inverseOnSurface = Color(0xFF382E29),
    inversePrimary = Color(0xFF9C4100),
    surfaceDim = Color(0xFF1A120D),
    surfaceBright = Color(0xFF413731),
    surfaceContainerLowest = Color(0xFF140C08),
    surfaceContainerLow = Color(0xFF231A15),
    surfaceContainer = Color(0xFF271E19),
    surfaceContainerHigh = Color(0xFF322823),
    surfaceContainerHighest = Color(0xFF3D322C),
    surfaceTint = Color(0xFFFFB68C),
)

/**
 * Atkinson Hyperlegible (Braille Institute, OFL — see
 * assets/fonts/atkinsonhyperlegible-OFL.txt), bundled so the app renders the
 * same highly legible type on every device. Sp-based styles still scale with
 * the system font-size setting; display/headline sizes additionally scale
 * with window width in [Fnb58Theme] so tablets and large displays fill nicely.
 */
val AtkinsonHyperlegible = FontFamily(
    Font(R.font.atkinson_hyperlegible_regular, FontWeight.Normal, FontStyle.Normal),
    Font(R.font.atkinson_hyperlegible_bold, FontWeight.Bold, FontStyle.Normal),
    Font(R.font.atkinson_hyperlegible_italic, FontWeight.Normal, FontStyle.Italic),
    Font(R.font.atkinson_hyperlegible_bolditalic, FontWeight.Bold, FontStyle.Italic),
)

/**
 * Builds the full type scale in [Sans]; called with the system family by
 * default, or Atkinson when the user picks it in Settings. Derived the
 * BLOO way (`blooTypography` in ServerReset/Bloo): every body/label/title
 * step is a notch bigger than Material's and at least Medium weight, and
 * every style takes its paragraph direction from its own text
 * ([androidx.compose.ui.text.style.TextDirection.Content]) so RTL layouts
 * never reorder numbers. Display sizes stay ours (hero digits override
 * size at runtime anyway); display styles keep tabular figures.
 * Note: bundled Atkinson is static Regular/Bold only, so intermediate
 * weights (Medium/SemiBold) resolve to the nearest available face.
 */
fun buildStudioTypography(Sans: FontFamily): Typography {
    val base = Typography()
    fun TextStyle.bigger(scale: Float, weight: FontWeight? = null): TextStyle = copy(
        fontFamily = Sans,
        fontWeight = weight ?: fontWeight,
        fontSize = fontSize * scale,
        lineHeight = lineHeight * scale,
    )
    fun TextStyle.finished(): TextStyle = copy(
        textDirection = androidx.compose.ui.text.style.TextDirection.Content,
    )
    return base.copy(
        displayLarge = TextStyle(
            fontFamily = Sans, fontWeight = FontWeight.Black, fontSize = 64.sp,
            lineHeight = 66.sp, letterSpacing = (-2.5).sp, fontFeatureSettings = "tnum",
        ).finished(),
        displayMedium = TextStyle(
            fontFamily = Sans, fontWeight = FontWeight.Black, fontSize = 48.sp,
            lineHeight = 52.sp, letterSpacing = (-1.6).sp, fontFeatureSettings = "tnum",
        ).finished(),
        displaySmall = base.displaySmall.bigger(1.0f, FontWeight.ExtraBold)
            .copy(fontFeatureSettings = "tnum").finished(),
        headlineLarge = base.headlineLarge.bigger(1.0f, FontWeight.ExtraBold).finished(),
        headlineMedium = base.headlineMedium.bigger(1.0f, FontWeight.Bold).finished(),
        headlineSmall = base.headlineSmall.bigger(1.0f, FontWeight.Bold).finished(),
        titleLarge = base.titleLarge.bigger(1.0f, FontWeight.SemiBold).finished(),
        titleMedium = base.titleMedium.bigger(1.06f, FontWeight.SemiBold).finished(),
        titleSmall = base.titleSmall.bigger(1.08f, FontWeight.SemiBold).finished(),
        bodyLarge = base.bodyLarge.bigger(1.06f, FontWeight.Medium).finished(),
        bodyMedium = base.bodyMedium.bigger(1.08f, FontWeight.Medium).finished(),
        bodySmall = base.bodySmall.bigger(1.12f, FontWeight.Medium).finished(),
        labelLarge = base.labelLarge.bigger(1.08f, FontWeight.SemiBold).finished(),
        labelMedium = base.labelMedium.bigger(1.1f, FontWeight.Medium).finished(),
        labelSmall = base.labelSmall.bigger(1.1f, FontWeight.Medium).finished(),
    )
}

val StudioTypography: Typography = buildStudioTypography(AtkinsonHyperlegible)

/** Scales display/headline/title type for wider windows, bodyLarge at half-rate; labels stay put (system font scale still applies on top of every sp size). */
fun scaledStudioTypography(scale: Float, base: Typography = StudioTypography): Typography {
    if (scale == 1f) return base
    fun TextStyle.scaled(f: Float) = copy(fontSize = fontSize * f, lineHeight = lineHeight * f)
    return base.copy(
        displayLarge = base.displayLarge.scaled(scale),
        displayMedium = base.displayMedium.scaled(scale),
        displaySmall = base.displaySmall.scaled(scale),
        headlineLarge = base.headlineLarge.scaled(scale),
        headlineMedium = base.headlineMedium.scaled(scale),
        headlineSmall = base.headlineSmall.scaled(scale),
        titleLarge = base.titleLarge.scaled(scale),
        titleMedium = base.titleMedium.scaled(scale),
        bodyLarge = base.bodyLarge.scaled(1f + (scale - 1f) * 0.5f),
    )
}

fun typographyScaleForWidth(widthDp: Float): Float = when {
    widthDp >= 1600f -> 1.42f
    widthDp >= 1200f -> 1.28f
    widthDp >= 840f -> 1.18f
    widthDp >= 600f -> 1.08f
    else -> 1f
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun Fnb58Theme(settings: AppSettings, content: @Composable () -> Unit) {
    val systemDark = isSystemInDarkTheme()
    val dark = when (settings.themeMode) {
        ThemeMode.SYSTEM -> systemDark
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
    val context = LocalContext.current
    val colors = when (settings.palette) {
        PaletteSource.PHONE -> if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (dark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        } else if (dark) StudioDarkColors else StudioLightColors
        PaletteSource.STUDIO -> if (dark) StudioDarkColors else StudioLightColors
        PaletteSource.LAKE -> lakeScheme(LakeHour.DUSK, dark)
        PaletteSource.CUSTOM -> seededScheme(settings.customHue, dark)
    }
    val fontFamily = if (settings.font == com.lordreset.fnb58.data.FontChoice.ATKINSON) AtkinsonHyperlegible else FontFamily.SansSerif
    val baseTypography = remember(fontFamily) { buildStudioTypography(fontFamily) }
    val windowWidthDp = LocalWindowInfo.current.containerDpSize.width.value
    val typeScale = typographyScaleForWidth(windowWidthDp)
    val typography = remember(typeScale, baseTypography) { scaledStudioTypography(typeScale, baseTypography) }
    androidx.compose.runtime.CompositionLocalProvider(com.lordreset.fnb58.ui.components.LocalHaptics provides settings.haptics) {
    MaterialExpressiveTheme(
        colorScheme = colors,
        motionScheme = MotionScheme.expressive(),
        shapes = StudioShapes,
        typography = typography,
        content = content,
    )
    }
}

val NumberTextStyle: TextStyle
    @Composable get() = MaterialTheme.typography.bodyLarge.copy(fontFeatureSettings = "tnum")
