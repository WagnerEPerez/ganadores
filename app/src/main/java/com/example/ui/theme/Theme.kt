package com.example.ui.theme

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
data class StatusColors(
    val winnerContainer: Color,
    val winnerBorder: Color,
    val winnerOnContainer: Color,
    val winnerAccent: Color,
    val duplicateContainer: Color,
    val duplicateBorder: Color,
    val duplicateOnContainer: Color,
    val duplicateAccent: Color
)

val LocalStatusColors = staticCompositionLocalOf {
    StatusColors(
        winnerContainer = WinnerEmeraldContainerLight,
        winnerBorder = WinnerEmeraldBorderLight,
        winnerOnContainer = WinnerEmeraldTextLight,
        winnerAccent = WinnerEmeraldAccentLight,
        duplicateContainer = DuplicateAmberContainerLight,
        duplicateBorder = DuplicateAmberBorderLight,
        duplicateOnContainer = DuplicateAmberTextLight,
        duplicateAccent = DuplicateAmberAccentLight
    )
}

private val LightColorScheme = lightColorScheme(
    primary = CobaltPrimary,
    onPrimary = Color.White,
    primaryContainer = CobaltContainerLight,
    onPrimaryContainer = OnCobaltContainerLight,
    secondary = InkNavy,
    onSecondary = Color.White,
    secondaryContainer = SoftIceSurfaceVariant,
    onSecondaryContainer = InkNavy,
    tertiary = WinnerEmeraldAccentLight,
    onTertiary = Color.White,
    tertiaryContainer = WinnerEmeraldContainerLight,
    onTertiaryContainer = WinnerEmeraldTextLight,
    background = PorcelainBackground,
    onBackground = InkNavy,
    surface = PureWhiteSurface,
    onSurface = InkNavy,
    surfaceContainerLowest = PureWhiteSurface,
    surfaceContainerLow = PorcelainBackground,
    surfaceContainer = PureWhiteSurface,
    surfaceContainerHigh = SoftIceSurfaceVariant,
    surfaceContainerHighest = Color(0xFFEAF1FB),
    surfaceVariant = SoftIceSurfaceVariant,
    onSurfaceVariant = SlateText,
    outline = CrispOutline,
    outlineVariant = SubtleOutlineVariant,
    error = DangerRed,
    onError = Color.White,
    errorContainer = DangerRedContainerLight,
    onErrorContainer = Color(0xFF991B1B)
)

private val DarkColorScheme = darkColorScheme(
    primary = CobaltLight,
    onPrimary = Color(0xFF0A1D4D),
    primaryContainer = CobaltContainerDark,
    onPrimaryContainer = OnCobaltContainerDark,
    secondary = Color(0xFF94A3B8),
    onSecondary = InkNavy,
    secondaryContainer = ElevatedSlateSurface,
    onSecondaryContainer = DarkTextPrimary,
    tertiary = WinnerEmeraldAccentDark,
    onTertiary = WinnerEmeraldContainerDark,
    tertiaryContainer = WinnerEmeraldContainerDark,
    onTertiaryContainer = WinnerEmeraldTextDark,
    background = DeepNavyBackground,
    onBackground = DarkTextPrimary,
    surface = DeepSlateSurface,
    onSurface = DarkTextPrimary,
    surfaceVariant = ElevatedSlateSurface,
    onSurfaceVariant = DarkTextSecondary,
    outline = DarkOutline,
    outlineVariant = Color(0xFF1E293B),
    error = DangerRedDark,
    onError = DangerRedContainerDark,
    errorContainer = DangerRedContainerDark,
    onErrorContainer = Color(0xFFFEE2E2)
)

private val GanadoresShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun GanadoresTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val statusColors = if (darkTheme) {
        StatusColors(
            winnerContainer = WinnerEmeraldContainerDark,
            winnerBorder = WinnerEmeraldBorderDark,
            winnerOnContainer = WinnerEmeraldTextDark,
            winnerAccent = WinnerEmeraldAccentDark,
            duplicateContainer = DuplicateAmberContainerDark,
            duplicateBorder = DuplicateAmberBorderDark,
            duplicateOnContainer = DuplicateAmberTextDark,
            duplicateAccent = DuplicateAmberAccentDark
        )
    } else {
        StatusColors(
            winnerContainer = WinnerEmeraldContainerLight,
            winnerBorder = WinnerEmeraldBorderLight,
            winnerOnContainer = WinnerEmeraldTextLight,
            winnerAccent = WinnerEmeraldAccentLight,
            duplicateContainer = DuplicateAmberContainerLight,
            duplicateBorder = DuplicateAmberBorderLight,
            duplicateOnContainer = DuplicateAmberTextLight,
            duplicateAccent = DuplicateAmberAccentLight
        )
    }

    CompositionLocalProvider(LocalStatusColors provides statusColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = GanadoresTypography,
            shapes = GanadoresShapes,
            content = content
        )
    }
}

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    GanadoresTheme(darkTheme = darkTheme, content = content)
}
