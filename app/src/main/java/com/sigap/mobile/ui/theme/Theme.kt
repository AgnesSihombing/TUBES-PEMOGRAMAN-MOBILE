package com.sigap.mobile.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = SigapTeal,
    onPrimary = Color.White,
    primaryContainer = SigapTealLight,
    background = SigapBackground,
    surface = Color.White,
    outline = SigapBorder,
    error = StatusDitolakFg,
    surfaceTint = Color.Transparent,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color.White,
    surfaceContainer = Color.White,
    surfaceContainerHigh = Color.White,
    surfaceContainerHighest = Color(0xFFEFF4F4),
    surfaceVariant = Color(0xFFEFF4F4),
    secondaryContainer = SigapTealLight,
    onSurface = Color(0xFF1F2937),
    onSurfaceVariant = Color(0xFF6B7280)
)

@Composable
fun SIGAPTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightColors,
        typography = Typography,
        content = content
    )
}