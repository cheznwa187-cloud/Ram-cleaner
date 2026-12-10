package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val A32TurboColorScheme = darkColorScheme(
    primary = TurboBlue,
    onPrimary = TurboWhite,
    primaryContainer = TurboBlueDark,
    onPrimaryContainer = TurboWhite,
    secondary = TurboPurple,
    onSecondary = TurboWhite,
    secondaryContainer = TurboPurpleDark,
    onSecondaryContainer = TurboWhite,
    background = TurboBackground,
    onBackground = TurboWhite,
    surface = TurboPanel,
    onSurface = TurboWhite,
    surfaceVariant = TurboPanelElevated,
    onSurfaceVariant = TurboMuted,
    outline = TurboBorder,
    error = TurboWarning,
    onError = TurboBackground
)

val A32TurboShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp)
)

@Composable
fun A32TurboTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = A32TurboColorScheme,
        typography = A32TurboTypography,
        shapes = A32TurboShapes,
        content = content
    )
}
