package com.khafidzamrdn.dompetku.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.khafidzamrdn.dompetku.data.settings.ThemeMode

private val Ink = Color(0xFF111111)
private val Paper = Color(0xFFFFFFFF)

private val LightColors = lightColorScheme(
    primary = Ink,
    onPrimary = Paper,
    primaryContainer = Color(0xFFEDEDED),
    onPrimaryContainer = Ink,
    inversePrimary = Color(0xFFE5E5E5),
    secondary = Color(0xFF4A4A4A),
    onSecondary = Paper,
    secondaryContainer = Color(0xFFF0F0F0),
    onSecondaryContainer = Ink,
    tertiary = Ink,
    onTertiary = Paper,
    tertiaryContainer = Color(0xFFEDEDED),
    onTertiaryContainer = Ink,
    background = Paper,
    onBackground = Ink,
    surface = Paper,
    onSurface = Ink,
    surfaceVariant = Color(0xFFF4F4F4),
    onSurfaceVariant = Color(0xFF666666),
    surfaceTint = Color(0xFFFFFFFF),
    inverseSurface = Ink,
    inverseOnSurface = Color(0xFFFAFAFA),
    error = Ink,
    onError = Paper,
    errorContainer = Color(0xFFF0F0F0),
    onErrorContainer = Ink,
    outline = Color(0xFFBFBFBF),
    outlineVariant = Color(0xFFE5E5E5),
    scrim = Color(0xFF000000),
    surfaceBright = Paper,
    surfaceContainerLowest = Paper,
    surfaceContainerLow = Color(0xFFFAFAFA),
    surfaceContainer = Color(0xFFF7F7F7),
    surfaceContainerHigh = Color(0xFFF2F2F2),
    surfaceContainerHighest = Color(0xFFEDEDED),
    surfaceDim = Color(0xFFEDEDED),
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFFF2F2F2),
    onPrimary = Ink,
    primaryContainer = Color(0xFF262626),
    onPrimaryContainer = Color(0xFFF2F2F2),
    inversePrimary = Ink,
    secondary = Color(0xFFB8B8B8),
    onSecondary = Ink,
    secondaryContainer = Color(0xFF1F1F1F),
    onSecondaryContainer = Color(0xFFEDEDED),
    tertiary = Color(0xFFF2F2F2),
    onTertiary = Ink,
    tertiaryContainer = Color(0xFF262626),
    onTertiaryContainer = Color(0xFFF2F2F2),
    background = Color(0xFF0E0E0E),
    onBackground = Color(0xFFF2F2F2),
    surface = Color(0xFF121212),
    onSurface = Color(0xFFF2F2F2),
    surfaceVariant = Color(0xFF1C1C1C),
    onSurfaceVariant = Color(0xFFA0A0A0),
    surfaceTint = Color(0xFF121212),
    inverseSurface = Color(0xFFF2F2F2),
    inverseOnSurface = Ink,
    error = Color(0xFFF2F2F2),
    onError = Ink,
    errorContainer = Color(0xFF2A2A2A),
    onErrorContainer = Color(0xFFF2F2F2),
    outline = Color(0xFF3D3D3D),
    outlineVariant = Color(0xFF262626),
    scrim = Color(0xFF000000),
    surfaceBright = Color(0xFF242424),
    surfaceContainerLowest = Color(0xFF0A0A0A),
    surfaceContainerLow = Color(0xFF161616),
    surfaceContainer = Color(0xFF181818),
    surfaceContainerHigh = Color(0xFF1E1E1E),
    surfaceContainerHighest = Color(0xFF242424),
    surfaceDim = Color(0xFF0A0A0A),
)

private fun ledgerStyle(
    size: Int,
    lineHeight: Int,
    weight: FontWeight,
    letterSpacing: Double = 0.0,
): TextStyle = TextStyle(
    fontFamily = FontFamily.SansSerif,
    fontWeight = weight,
    fontSize = size.sp,
    lineHeight = lineHeight.sp,
    letterSpacing = letterSpacing.sp,
    // Angka tabular supaya kolom nominal selalu sejajar.
    fontFeatureSettings = "tnum",
)

private val AppTypography = Typography(
    displayLarge = ledgerStyle(44, 50, FontWeight.Bold, -0.5),
    displayMedium = ledgerStyle(38, 44, FontWeight.Bold, -0.5),
    displaySmall = ledgerStyle(32, 38, FontWeight.Bold, -0.3),
    headlineLarge = ledgerStyle(28, 34, FontWeight.SemiBold, -0.2),
    headlineMedium = ledgerStyle(24, 30, FontWeight.SemiBold, -0.2),
    headlineSmall = ledgerStyle(20, 26, FontWeight.Bold, -0.1),
    titleLarge = ledgerStyle(20, 26, FontWeight.SemiBold),
    titleMedium = ledgerStyle(16, 22, FontWeight.SemiBold),
    titleSmall = ledgerStyle(14, 20, FontWeight.SemiBold),
    bodyLarge = ledgerStyle(15, 22, FontWeight.Normal),
    bodyMedium = ledgerStyle(14, 20, FontWeight.Normal),
    bodySmall = ledgerStyle(12, 17, FontWeight.Normal),
    labelLarge = ledgerStyle(14, 20, FontWeight.SemiBold),
    labelMedium = ledgerStyle(13, 18, FontWeight.Medium),
    labelSmall = ledgerStyle(11, 15, FontWeight.Medium),
)

@Composable
fun DompetkuTheme(
    themeMode: ThemeMode,
    content: @Composable () -> Unit,
) {
    val darkTheme = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = AppTypography,
        content = content,
    )
}
