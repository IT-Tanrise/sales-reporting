package com.example.reporting_sales.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val TanriseLightColorScheme = lightColorScheme(
    primary = TealPrimary,
    onPrimary = Color.White,
    primaryContainer = TealMintSurface,
    onPrimaryContainer = TealDeep,
    secondary = TealBright,
    onSecondary = Color.White,
    secondaryContainer = TanriseColors.SubSurface,
    onSecondaryContainer = TanriseColors.TextPrimary,
    tertiary = TealSoft,
    background = TanriseColors.Background,
    onBackground = TanriseColors.TextPrimary,
    surface = TanriseColors.CardSurface,
    onSurface = TanriseColors.TextPrimary,
    surfaceVariant = TanriseColors.SubSurface,
    onSurfaceVariant = TanriseColors.TextSecondary,
    outline = TanriseColors.Border
)

@Composable
fun Reporting_salesTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = TanriseLightColorScheme,
        typography = Typography,
        content = content
    )
}
