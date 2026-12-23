package dev.japt.framedate.ui.theme

import android.os.Build
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.japt.framedate.R

/**
 * DESIGN.md — JAPT. Personal Brand & UI System tokens for Android Jetpack Compose.
 * Swiss industrial minimalism: Carbon Matte surfaces, 1dp #27272A borders,
 * monochromatic high-contrast primary actions, and surgical #DC2626 crimson accent (<=5-10%).
 */
object JaptTokens {
    // Dark (Carbon Matte — Primary, design-system v1.4.1)
    val TrueAmoled = Color(0xFF000000)
    val BgCanvas = Color(0xFF0C0C0E)
    val BgSurface1 = Color(0xFF141417)
    val BgSurface2 = Color(0xFF1C1C20)
    val BorderGrid = Color(0xFF27272A)
    val ControlBorder = Color(0xFF71717A) // WCAG 1.4.11 (3.51:1 Dark / 3.81:1 Light)
    val TextPrimary = Color(0xFFF4F4F5)
    val TextSecondary = Color(0xFFA1A1AA)
    val TextMuted = Color(0xFF71717A)
    val DangerTextDark = Color(0xFFEF4444) // WCAG AA 5.19:1 on Canvas / 4.51:1 on Surface 2
    val SkeletonBaseDark = Color(0xFF141417)
    val SkeletonHighlightDark = Color(0xFF1C1C20)

    // Light
    val BgLightCanvas = Color(0xFFF4F4F5)
    val BgLightSurface = Color(0xFFFFFFFF)
    val BgLightSurface2 = Color(0xFFE4E4E7)
    val BorderLight = Color(0xFFD4D4D8)
    val TextLightPrimary = Color(0xFF0C0C0E)
    val TextLightSecondary = Color(0xFF52525B)
    val DangerTextLight = Color(0xFFB91C1C) // WCAG AA 5.89:1 on Light Canvas
    val SkeletonBaseLight = Color(0xFFE4E4E7)
    val SkeletonHighlightLight = Color(0xFFF4F4F5)

    // Surgical Brand Accent (never used as primary CTA button fill)
    val Crimson = Color(0xFFDC2626)
    val TextOnDanger = Color(0xFFFFFFFF) // WCAG AA 4.83:1 on #DC2626
    val CrimsonContainerDark = Color(0xFF2B1113)
    val CrimsonContainerLight = Color(0xFFFEE2E2)

    // Swiss Geometry
    val CardRadius = 4.dp
    val ControlRadius = 4.dp
    val BadgeRadius = 2.dp
    val BorderWidth = 1.dp

    // Mechanical Motion (zero spring/bounce)
    val MechanicalEasing = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)
    const val DurationInstantMs = 100
    const val DurationFastMs = 150
    const val DurationNormalMs = 250
    const val DurationSlowMs = 400
    const val DurationSkeletonMs = 1400
    const val DurationSignatureMs = 1650
}

@OptIn(ExperimentalTextApi::class)
val SpaceGroteskFamily = FontFamily(
    Font(
        resId = R.font.space_grotesk_bold,
        weight = FontWeight.SemiBold,
        variationSettings = FontVariation.Settings(FontVariation.weight(600))
    ),
    Font(
        resId = R.font.space_grotesk_bold,
        weight = FontWeight.Bold,
        variationSettings = FontVariation.Settings(FontVariation.weight(700))
    ),
    Font(
        resId = R.font.space_grotesk_bold,
        weight = FontWeight.ExtraBold,
        variationSettings = FontVariation.Settings(FontVariation.weight(700))
    )
)

@OptIn(ExperimentalTextApi::class)
val InterFamily = FontFamily(
    Font(
        resId = R.font.inter_regular,
        weight = FontWeight.Normal,
        variationSettings = FontVariation.Settings(FontVariation.weight(400))
    ),
    Font(
        resId = R.font.inter_regular,
        weight = FontWeight.Medium,
        variationSettings = FontVariation.Settings(FontVariation.weight(500))
    ),
    Font(
        resId = R.font.inter_regular,
        weight = FontWeight.SemiBold,
        variationSettings = FontVariation.Settings(FontVariation.weight(600))
    )
)

@OptIn(ExperimentalTextApi::class)
val JetBrainsMonoFamily = FontFamily(
    Font(
        resId = R.font.jetbrains_mono_medium,
        weight = FontWeight.Normal,
        variationSettings = FontVariation.Settings(FontVariation.weight(400))
    ),
    Font(
        resId = R.font.jetbrains_mono_medium,
        weight = FontWeight.Medium,
        variationSettings = FontVariation.Settings(FontVariation.weight(500))
    ),
    Font(
        resId = R.font.jetbrains_mono_medium,
        weight = FontWeight.SemiBold,
        variationSettings = FontVariation.Settings(FontVariation.weight(600))
    ),
    Font(
        resId = R.font.jetbrains_mono_medium,
        weight = FontWeight.Bold,
        variationSettings = FontVariation.Settings(FontVariation.weight(700))
    )
)

private val JaptDarkColors = darkColorScheme(
    primary = JaptTokens.TextPrimary,
    onPrimary = JaptTokens.BgCanvas,
    primaryContainer = JaptTokens.BgSurface2,
    onPrimaryContainer = JaptTokens.TextPrimary,
    secondary = JaptTokens.TextSecondary,
    onSecondary = JaptTokens.BgCanvas,
    secondaryContainer = JaptTokens.BgSurface2,
    onSecondaryContainer = JaptTokens.TextPrimary,
    tertiary = JaptTokens.Crimson,
    onTertiary = JaptTokens.TextPrimary,
    tertiaryContainer = JaptTokens.CrimsonContainerDark,
    onTertiaryContainer = JaptTokens.TextPrimary,
    background = JaptTokens.BgCanvas,
    onBackground = JaptTokens.TextPrimary,
    surface = JaptTokens.BgCanvas,
    onSurface = JaptTokens.TextPrimary,
    surfaceVariant = JaptTokens.BgSurface2,
    onSurfaceVariant = JaptTokens.TextSecondary,
    surfaceContainerLowest = JaptTokens.BgCanvas,
    surfaceContainerLow = JaptTokens.BgSurface1,
    surfaceContainer = JaptTokens.BgSurface1,
    surfaceContainerHigh = JaptTokens.BgSurface2,
    surfaceContainerHighest = Color(0xFF242429),
    outline = JaptTokens.BorderGrid,
    outlineVariant = JaptTokens.BorderGrid,
    error = JaptTokens.Crimson,
    onError = JaptTokens.TextOnDanger,
    errorContainer = JaptTokens.CrimsonContainerDark,
    onErrorContainer = JaptTokens.TextPrimary
)

private val JaptLightColors = lightColorScheme(
    primary = JaptTokens.TextLightPrimary,
    onPrimary = JaptTokens.BgLightSurface,
    primaryContainer = JaptTokens.BgLightSurface2,
    onPrimaryContainer = JaptTokens.TextLightPrimary,
    secondary = JaptTokens.TextLightSecondary,
    onSecondary = JaptTokens.BgLightSurface,
    secondaryContainer = JaptTokens.BgLightSurface2,
    onSecondaryContainer = JaptTokens.TextLightPrimary,
    tertiary = JaptTokens.Crimson,
    onTertiary = JaptTokens.BgLightSurface,
    tertiaryContainer = JaptTokens.CrimsonContainerLight,
    onTertiaryContainer = Color(0xFF7F1D1D),
    background = JaptTokens.BgLightCanvas,
    onBackground = JaptTokens.TextLightPrimary,
    surface = JaptTokens.BgLightCanvas,
    onSurface = JaptTokens.TextLightPrimary,
    surfaceVariant = JaptTokens.BgLightSurface2,
    onSurfaceVariant = JaptTokens.TextLightSecondary,
    surfaceContainerLowest = JaptTokens.BgLightSurface,
    surfaceContainerLow = JaptTokens.BgLightSurface,
    surfaceContainer = JaptTokens.BgLightSurface,
    surfaceContainerHigh = JaptTokens.BgLightSurface2,
    surfaceContainerHighest = Color(0xFFE4E4E7),
    outline = JaptTokens.BorderLight,
    outlineVariant = JaptTokens.BorderLight,
    error = JaptTokens.Crimson,
    onError = JaptTokens.TextOnDanger,
    errorContainer = JaptTokens.CrimsonContainerLight,
    onErrorContainer = Color(0xFF7F1D1D)
)

private val JaptTypography = Typography(
    headlineLarge = TextStyle(
        fontFamily = SpaceGroteskFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 30.sp,
        lineHeight = 36.sp,
        letterSpacing = (-0.6).sp
    ),
    headlineSmall = TextStyle(
        fontFamily = SpaceGroteskFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 22.sp,
        lineHeight = 28.sp,
        letterSpacing = (-0.3).sp
    ),
    titleLarge = TextStyle(
        fontFamily = SpaceGroteskFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 20.sp,
        lineHeight = 26.sp,
        letterSpacing = (-0.2).sp
    ),
    titleMedium = TextStyle(
        fontFamily = SpaceGroteskFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp,
        lineHeight = 20.sp
    ),
    titleSmall = TextStyle(
        fontFamily = SpaceGroteskFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 18.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = InterFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 22.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = InterFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    bodySmall = TextStyle(
        fontFamily = InterFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 17.sp
    ),
    labelLarge = TextStyle(
        fontFamily = InterFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 13.sp,
        lineHeight = 18.sp,
        letterSpacing = 0.2.sp
    ),
    labelMedium = TextStyle(
        fontFamily = JetBrainsMonoFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        fontFeatureSettings = "tnum"
    ),
    labelSmall = TextStyle(
        fontFamily = JetBrainsMonoFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 15.sp,
        fontFeatureSettings = "tnum"
    )
)

private val JaptShapes = Shapes(
    extraSmall = RoundedCornerShape(JaptTokens.BadgeRadius),
    small = RoundedCornerShape(JaptTokens.ControlRadius),
    medium = RoundedCornerShape(JaptTokens.CardRadius),
    large = RoundedCornerShape(JaptTokens.CardRadius),
    extraLarge = RoundedCornerShape(JaptTokens.CardRadius)
)

@Composable
fun japtGridBorder(): BorderStroke = BorderStroke(
    width = JaptTokens.BorderWidth,
    color = MaterialTheme.colorScheme.outlineVariant
)

@Composable
fun japtControlBorder(): BorderStroke = BorderStroke(
    width = JaptTokens.BorderWidth,
    color = JaptTokens.ControlBorder
)

@Composable
fun japtDangerBorder(): BorderStroke = BorderStroke(
    width = JaptTokens.BorderWidth,
    color = JaptTokens.Crimson
)

/**
 * WCAG AA small error/alert text color (design-system v1.4.1):
 * #EF4444 on Dark (5.19:1) and #B91C1C on Light (5.89:1).
 */
@Composable
fun japtDangerTextColor(): Color {
    val isDarkSurface = MaterialTheme.colorScheme.background.red < 0.5f
    return if (isDarkSurface) JaptTokens.DangerTextDark else JaptTokens.DangerTextLight
}

/**
 * JAPT Swiss Industrial UI System by default (Carbon Matte #0C0C0E, 1dp #27272A borders,
 * monochromatic primary CTAs, surgical #DC2626 accent, Space Grotesk + Inter + JetBrains Mono),
 * with optional Material You dynamic color override configurable in Settings.
 */
@Composable
fun FrameDateTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    amoledBlack: Boolean = false,
    content: @Composable () -> Unit
) {
    val scheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            val dyn = if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
            if (darkTheme) {
                dyn.copy(
                    background = if (amoledBlack) Color(0xFF000000) else JaptTokens.BgCanvas,
                    surface = if (amoledBlack) Color(0xFF000000) else JaptTokens.BgCanvas,
                    surfaceContainerLow = JaptTokens.BgSurface1,
                    surfaceContainer = JaptTokens.BgSurface1,
                    surfaceContainerHigh = JaptTokens.BgSurface2,
                    outlineVariant = JaptTokens.BorderGrid
                )
            } else {
                dyn.copy(
                    background = JaptTokens.BgLightCanvas,
                    surface = JaptTokens.BgLightCanvas,
                    surfaceContainerLow = JaptTokens.BgLightSurface,
                    surfaceContainerHigh = JaptTokens.BgLightSurface2,
                    outlineVariant = JaptTokens.BorderLight
                )
            }
        }
        darkTheme -> {
            if (amoledBlack) {
                JaptDarkColors.copy(
                    background = Color(0xFF000000),
                    surface = Color(0xFF000000),
                    surfaceContainerLowest = Color(0xFF000000)
                )
            } else {
                JaptDarkColors
            }
        }
        else -> JaptLightColors
    }

    MaterialTheme(
        colorScheme = scheme,
        typography = JaptTypography,
        shapes = JaptShapes,
        content = content
    )
}
