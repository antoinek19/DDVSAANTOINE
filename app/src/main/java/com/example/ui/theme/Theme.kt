package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val IndustrialDarkColorScheme = darkColorScheme(
    primary = SignalCyan,
    onPrimary = ObsidianBg,
    primaryContainer = SignalCyanDark,
    onPrimaryContainer = SignalCyan,
    secondary = LeanGreen,
    onSecondary = ObsidianBg,
    tertiary = LeanOrange,
    onTertiary = ObsidianBg,
    error = LeanRed,
    onError = CrispWhite,
    background = ObsidianBg,
    onBackground = CrispWhite,
    surface = SlateSurface,
    onSurface = CrispWhite,
    surfaceVariant = CardSurface,
    onSurfaceVariant = MutedSteel,
    surfaceContainer = CardSurface,
    surfaceContainerHigh = CardElevated,
    outline = GridOutline,
    outlineVariant = SubtleOutline
)

@Composable
fun ChronoDdvsaTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = IndustrialDarkColorScheme,
        typography = Typography,
        content = content
    )
}
