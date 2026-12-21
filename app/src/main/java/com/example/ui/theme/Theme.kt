package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val LifeDropLightScheme =
  lightColorScheme(
    primary = CrimsonPrimary,
    onPrimary = PureWhite,
    primaryContainer = CrimsonContainer,
    onPrimaryContainer = OnCrimsonContainer,
    secondary = CrimsonLight,
    onSecondary = PureWhite,
    secondaryContainer = ColorTokens.BlushTint,
    onSecondaryContainer = CrimsonDark,
    tertiary = AvailableGreen,
    onTertiary = PureWhite,
    tertiaryContainer = AvailableGreenContainer,
    onTertiaryContainer = AvailableGreen,
    background = SoftLightGrey,
    onBackground = SlateInk,
    surface = PureWhite,
    onSurface = SlateInk,
    surfaceVariant = SurfaceMuted,
    onSurfaceVariant = SlateSecondary,
    surfaceContainerLowest = PureWhite,
    surfaceContainerLow = PureWhite,
    surfaceContainer = SoftLightGrey,
    surfaceContainerHigh = SurfaceMuted,
    surfaceContainerHighest = BorderSubtle,
    outline = BorderSubtle,
    outlineVariant = SurfaceMuted,
    error = CrimsonDark,
    onError = PureWhite,
    errorContainer = CrimsonContainer,
    onErrorContainer = OnCrimsonContainer,
  )

private val LifeDropDarkScheme =
  darkColorScheme(
    primary = DarkCrimsonPrimary,
    onPrimary = DarkOnCrimsonPrimary,
    primaryContainer = DarkCrimsonContainer,
    onPrimaryContainer = CrimsonContainer,
    secondary = CrimsonLight,
    onSecondary = PureWhite,
    secondaryContainer = DarkCrimsonContainer,
    onSecondaryContainer = CrimsonContainer,
    tertiary = AvailableGreen,
    onTertiary = PureWhite,
    background = DarkBackground,
    onBackground = DarkOnSurface,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkOnSurfaceVariant,
    surfaceContainerLowest = DarkBackground,
    surfaceContainerLow = DarkSurface,
    surfaceContainer = DarkSurface,
    surfaceContainerHigh = DarkSurfaceVariant,
    surfaceContainerHighest = DarkOutline,
    outline = DarkOutline,
    outlineVariant = DarkSurfaceVariant,
  )

private object ColorTokens {
  val BlushTint = androidx.compose.ui.graphics.Color(0xFFFFF1F0)
}

val LifeDropShapes =
  Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
  )

@Composable
fun LifeDropTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) LifeDropDarkScheme else LifeDropLightScheme
  MaterialTheme(
    colorScheme = colorScheme,
    typography = LifeDropTypography,
    shapes = LifeDropShapes,
    content = content,
  )
}
