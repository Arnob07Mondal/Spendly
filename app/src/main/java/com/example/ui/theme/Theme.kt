package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val SpendlyColorScheme = darkColorScheme(
    primary = PrimaryBlue,
    onPrimary = TextPrimary,
    primaryContainer = PrimaryBlue.copy(alpha = 0.3f),
    onPrimaryContainer = TextPrimary,
    secondary = AccentPurple,
    onSecondary = TextPrimary,
    secondaryContainer = AccentPurple.copy(alpha = 0.3f),
    onSecondaryContainer = TextPrimary,
    tertiary = AccentCyan,
    onTertiary = TextPrimary,
    background = DarkBgPrimary,
    onBackground = TextPrimary,
    surface = SurfaceContainer,
    onSurface = TextPrimary,
    surfaceVariant = DarkBgSecondary,
    onSurfaceVariant = TextSecondary,
    outline = GlassWhite12,
    error = ExpenseCoral,
    onError = TextPrimary
)

@Composable
fun SpendlyTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = SpendlyColorScheme,
        typography = Typography,
        content = content
    )
}
