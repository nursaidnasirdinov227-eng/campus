package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val CampusLightColorScheme = lightColorScheme(
    primary = DeepNavy,
    onPrimary = SurfaceWhite,
    primaryContainer = RoyalBlueSoft,
    onPrimaryContainer = DeepNavy,
    secondary = RoyalBlue,
    onSecondary = SurfaceWhite,
    secondaryContainer = LightSurfaceBg,
    onSecondaryContainer = TextDarkNavy,
    tertiary = CyanAccent,
    onTertiary = SurfaceWhite,
    tertiaryContainer = CyanSoft,
    onTertiaryContainer = DeepNavy,
    background = SurfaceWhite,
    onBackground = TextDarkNavy,
    surface = SurfaceWhite,
    onSurface = TextDarkNavy,
    surfaceVariant = LightSurfaceBg,
    onSurfaceVariant = TextSlate,
    surfaceContainerLowest = SurfaceWhite,
    surfaceContainerLow = LightSurfaceBg,
    surfaceContainer = SurfaceMuted,
    outline = OutlineSubtle,
    outlineVariant = SurfaceMuted,
    error = ErrorCrimson,
    onError = SurfaceWhite,
    errorContainer = ErrorSoft,
    onErrorContainer = ErrorCrimson
)

val CampusShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun CampusITTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = CampusLightColorScheme,
        typography = CampusTypography,
        shapes = CampusShapes,
        content = content
    )
}
