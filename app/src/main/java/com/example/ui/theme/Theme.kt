package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class IosCalendarColors(
    val background: Color,
    val surface: Color,
    val surfaceSecondary: Color,
    val hairline: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textTertiary: Color,
    val accentRed: Color,
    val accentRedSoft: Color,
    val solarCyan: Color,
    val solarCyanSoft: Color,
    val lunarPurple: Color, // Kept property name for minimal churn; holds crisp white lunar color
    val lunarPurpleSoft: Color,
    val goodJade: Color,
    val goodJadeSoft: Color,
    val amber: Color,
    val amberSoft: Color,
    val isDark: Boolean,
)

private val LightIosColors = IosCalendarColors(
    background = IosLightBackground,
    surface = IosLightSurface,
    surfaceSecondary = IosLightSurfaceSecondary,
    hairline = IosLightHairline,
    textPrimary = IosLightTextPrimary,
    textSecondary = IosLightTextSecondary,
    textTertiary = IosLightTextTertiary,
    accentRed = IosLightCrimson,
    accentRedSoft = IosLightCrimsonSoft,
    solarCyan = IosLightSolarCyan,
    solarCyanSoft = IosLightSolarCyanSoft,
    lunarPurple = IosLightLunarText,
    lunarPurpleSoft = IosLightLunarSoft,
    goodJade = IosLightJade,
    goodJadeSoft = IosLightJadeSoft,
    amber = IosLightAmber,
    amberSoft = IosLightAmberSoft,
    isDark = false,
)

private val DarkIosColors = IosCalendarColors(
    background = IosDarkBackground,
    surface = IosDarkSurface,
    surfaceSecondary = IosDarkSurfaceSecondary,
    hairline = IosDarkHairline,
    textPrimary = IosDarkTextPrimary,
    textSecondary = IosDarkTextSecondary,
    textTertiary = IosDarkTextTertiary,
    accentRed = IosDarkCrimson,
    accentRedSoft = IosDarkCrimsonSoft,
    solarCyan = IosDarkSolarCyan,
    solarCyanSoft = IosDarkSolarCyanSoft,
    lunarPurple = IosDarkLunarText,
    lunarPurpleSoft = IosDarkLunarSoft,
    goodJade = IosDarkJade,
    goodJadeSoft = IosDarkJadeSoft,
    amber = IosDarkAmber,
    amberSoft = IosDarkAmberSoft,
    isDark = true,
)

val LocalIosColors = staticCompositionLocalOf { DarkIosColors }

private val LightMaterialColors = lightColorScheme(
    primary = IosLightSolarCyan,
    onPrimary = Color.White,
    primaryContainer = IosLightSolarCyanSoft,
    onPrimaryContainer = IosLightSolarCyan,
    secondary = IosLightLunarText,
    onSecondary = Color.White,
    secondaryContainer = IosLightLunarSoft,
    onSecondaryContainer = IosLightLunarText,
    background = IosLightBackground,
    onBackground = IosLightTextPrimary,
    surface = IosLightSurface,
    onSurface = IosLightTextPrimary,
    surfaceVariant = IosLightSurfaceSecondary,
    onSurfaceVariant = IosLightTextSecondary,
    outline = IosLightHairline,
    outlineVariant = IosLightHairline,
)

private val DarkMaterialColors = darkColorScheme(
    primary = IosDarkSolarCyan,
    onPrimary = Color.Black,
    primaryContainer = IosDarkSolarCyanSoft,
    onPrimaryContainer = IosDarkSolarCyan,
    secondary = IosDarkLunarText,
    onSecondary = Color.Black,
    secondaryContainer = IosDarkLunarSoft,
    onSecondaryContainer = IosDarkLunarText,
    background = IosDarkBackground,
    onBackground = IosDarkTextPrimary,
    surface = IosDarkSurface,
    onSurface = IosDarkTextPrimary,
    surfaceVariant = IosDarkSurfaceSecondary,
    onSurfaceVariant = IosDarkTextSecondary,
    outline = IosDarkHairline,
    outlineVariant = IosDarkHairline,
)

private val AppShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
)

@Composable
fun AmLichTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val iosColors = if (darkTheme) DarkIosColors else LightIosColors
    val materialColors = if (darkTheme) DarkMaterialColors else LightMaterialColors

    CompositionLocalProvider(LocalIosColors provides iosColors) {
        MaterialTheme(
            colorScheme = materialColors,
            typography = Typography,
            shapes = AppShapes,
            content = content,
        )
    }
}

object AmLichThemeTokens {
    val colors: IosCalendarColors
        @Composable
        get() = LocalIosColors.current
}
