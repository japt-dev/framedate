package dev.japt.framedate.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

private val FallbackLightColors = lightColorScheme(
    primary = Color(0xFF1A56DB),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDCE6FF),
    onPrimaryContainer = Color(0xFF001945),
    secondary = Color(0xFF475569),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE5E9F0),
    onSecondaryContainer = Color(0xFF0F172A),
    tertiary = Color(0xFF059669),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFD1FAE5),
    onTertiaryContainer = Color(0xFF064E3B)
)

private val FallbackDarkColors = darkColorScheme(
    primary = Color(0xFF8AB4F8),
    onPrimary = Color(0xFF002D6B),
    primaryContainer = Color(0xFF004397),
    onPrimaryContainer = Color(0xFFDCE6FF),
    secondary = Color(0xFFCBD5E1),
    onSecondary = Color(0xFF1E293B),
    secondaryContainer = Color(0xFF282B30),
    onSecondaryContainer = Color(0xFFF1F5F9),
    tertiary = Color(0xFF34D399),
    onTertiary = Color(0xFF003827),
    tertiaryContainer = Color(0xFF00513B),
    onTertiaryContainer = Color(0xFFD1FAE5)
)

private val OneUiTypography = Typography(
    headlineLarge = TextStyle(
        fontWeight = FontWeight.Bold,
        fontSize = 32.sp,
        lineHeight = 38.sp,
        letterSpacing = (-0.5).sp
    ),
    headlineSmall = TextStyle(
        fontWeight = FontWeight.Bold,
        fontSize = 24.sp,
        lineHeight = 30.sp,
        letterSpacing = (-0.25).sp
    ),
    titleLarge = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 20.sp,
        lineHeight = 26.sp
    ),
    titleMedium = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 22.sp
    ),
    bodyMedium = TextStyle(
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    bodySmall = TextStyle(
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 16.sp
    ),
    labelLarge = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 20.sp
    )
)

/**
 * Material You (Dynamic Color from wallpaper) combined with modern Samsung One UI surface hierarchy:
 * - True AMOLED black canvas in dark mode with soft elevated #17171A grouped containers
 * - Soft pearl-gray canvas in light mode with crisp white rounded (26dp) grouped containers
 */
@Composable
fun FrameDateTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = true,
    amoledBlack: Boolean = true,
    content: @Composable () -> Unit
) {
    val baseScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> FallbackDarkColors
        else -> FallbackLightColors
    }

    val oneUiScheme = if (darkTheme) {
        if (amoledBlack) {
            baseScheme.copy(
                background = Color(0xFF000000),
                surface = Color(0xFF000000),
                surfaceContainerLowest = Color(0xFF000000),
                surfaceContainerLow = Color(0xFF17171A),
                surfaceContainer = Color(0xFF1E1E22),
                surfaceContainerHigh = Color(0xFF25252A),
                surfaceContainerHighest = Color(0xFF2E2E34),
                outlineVariant = Color(0xFF2C2C32)
            )
        } else {
            baseScheme.copy(
                background = Color(0xFF111318),
                surface = Color(0xFF111318),
                surfaceContainerLow = Color(0xFF1B1E26),
                surfaceContainer = Color(0xFF222630),
                surfaceContainerHigh = Color(0xFF2A2F3B)
            )
        }
    } else {
        baseScheme.copy(
            background = Color(0xFFF6F6F8),
            surface = Color(0xFFF6F6F8),
            surfaceContainerLowest = Color(0xFFFFFFFF),
            surfaceContainerLow = Color(0xFFFFFFFF),
            surfaceContainer = Color(0xFFF0F1F5),
            surfaceContainerHigh = Color(0xFFE8EAF0),
            surfaceContainerHighest = Color(0xFFE0E3EC),
            outlineVariant = Color(0xFFE4E6EC)
        )
    }

    MaterialTheme(
        colorScheme = oneUiScheme,
        typography = OneUiTypography,
        content = content
    )
}
