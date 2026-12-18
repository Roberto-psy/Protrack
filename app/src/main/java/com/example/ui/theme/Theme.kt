package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.shape.RoundedCornerShape

private val ProTrackLightColors = lightColorScheme(
    primary = ProBlue,
    onPrimary = Color.White,
    primaryContainer = ProBlueLight,
    onPrimaryContainer = ProBlueDark,
    secondary = ProGreen,
    onSecondary = Color.White,
    secondaryContainer = ProGreenLight,
    onSecondaryContainer = ProGreenDark,
    tertiary = ProAmber,
    onTertiary = Color.White,
    tertiaryContainer = ProAmberLight,
    onTertiaryContainer = ProAmberDark,
    error = ProRed,
    onError = Color.White,
    errorContainer = ProRedLight,
    onErrorContainer = ProRed,
    background = ProSkyBg,
    onBackground = ProNavyText,
    surface = ProCardWhite,
    onSurface = ProNavyText,
    surfaceVariant = Color(0xFFE2E8F0),
    onSurfaceVariant = ProSlateText,
    outline = ProBorder
)

val ProTrackShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun ProTrackTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = ProTrackLightColors,
        typography = ProTrackTypography,
        shapes = ProTrackShapes,
        content = content
    )
}
