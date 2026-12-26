package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val SensifyDarkColorScheme = darkColorScheme(
    primary = NeonGreen,
    onPrimary = NeonOnPrimary,
    primaryContainer = NeonContainer,
    onPrimaryContainer = NeonGreenBright,
    secondary = NeonMint,
    onSecondary = NeonOnPrimary,
    secondaryContainer = SurfaceElevated,
    onSecondaryContainer = TextPrimary,
    tertiary = NeonLime,
    onTertiary = NeonOnPrimary,
    background = VoidBlack,
    onBackground = TextPrimary,
    surface = SurfaceLowest,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceCard,
    onSurfaceVariant = TextSecondary,
    surfaceContainerLowest = VoidBlack,
    surfaceContainerLow = SurfaceLowest,
    surfaceContainer = SurfaceCard,
    surfaceContainerHigh = SurfaceElevated,
    surfaceContainerHighest = SurfaceHighest,
    outline = HairlineBorder,
    outlineVariant = ActiveBorder,
    error = SignalRed,
    onError = VoidBlack
)

val SensifyShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(26.dp)
)

@Composable
fun SensifyTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = SensifyDarkColorScheme,
        typography = SensifyTypography,
        shapes = SensifyShapes,
        content = content
    )
}
