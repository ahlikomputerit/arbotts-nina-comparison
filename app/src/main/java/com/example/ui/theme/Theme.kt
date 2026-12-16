package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val ArboDarkColorScheme = darkColorScheme(
    primary = AcousticCyan,
    onPrimary = TextOnAccent,
    primaryContainer = AcousticCyanContainer,
    onPrimaryContainer = TextPrimary,
    secondary = AcousticEmerald,
    onSecondary = TextOnAccent,
    secondaryContainer = AcousticEmeraldContainer,
    onSecondaryContainer = TextPrimary,
    tertiary = WarmAmber,
    onTertiary = TextOnAccent,
    background = ObsidianBg,
    onBackground = TextPrimary,
    surface = StudioSurface,
    onSurface = TextPrimary,
    surfaceVariant = StudioSurfaceHigh,
    onSurfaceVariant = TextSecondary,
    surfaceContainerLow = StudioSurface,
    surfaceContainer = StudioSurfaceHigh,
    surfaceContainerHigh = StudioSurfaceHighest,
    outline = StudioBorder,
    outlineVariant = StudioBorder,
    error = SignalRed,
    onError = TextPrimary,
    errorContainer = SignalRedContainer,
    onErrorContainer = TextPrimary,
)

private val ArboShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(24.dp),
)

@Composable
fun ArboTtsTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = ArboDarkColorScheme,
        typography = ArboTypography,
        shapes = ArboShapes,
        content = content,
    )
}
