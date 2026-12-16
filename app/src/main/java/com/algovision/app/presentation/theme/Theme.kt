package com.algovision.app.presentation.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val AlgoVisionDarkColorScheme = darkColorScheme(
    primary = AccentPurple,
    onPrimary = TextPrimary,
    primaryContainer = AccentPurpleDim,
    onPrimaryContainer = TextPrimary,
    secondary = AccentCyan,
    onSecondary = BgPrimary,
    secondaryContainer = AccentCyanDim,
    onSecondaryContainer = TextPrimary,
    background = BgPrimary,
    onBackground = TextPrimary,
    surface = BgSecondary,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceCard,
    onSurfaceVariant = TextSecondary,
    outline = BorderSubtle,
    outlineVariant = BorderFocus,
    error = StatusError,
    onError = TextPrimary,
    errorContainer = StatusErrorDim,
    onErrorContainer = TextPrimary
)

@Composable
fun AlgoVisionTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = AlgoVisionDarkColorScheme,
        typography = AlgoVisionTypography,
        content = content
    )
}
