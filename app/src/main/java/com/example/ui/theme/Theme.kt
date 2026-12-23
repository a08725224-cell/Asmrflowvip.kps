package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LightColors = lightColorScheme(
  primary = ForestSage,
  onPrimary = OffWhiteMist,
  primaryContainer = SoftEucalyptus,
  onPrimaryContainer = DeepPineInk,
  secondary = TerracottaClay,
  onSecondary = Color.White,
  secondaryContainer = SoftClayContainer,
  onSecondaryContainer = DeepClayInk,
  tertiary = SlateMist,
  onTertiary = Color.White,
  tertiaryContainer = SoftMistContainer,
  onTertiaryContainer = DeepMistInk,
  background = WarmIvoryBackground,
  onBackground = CharcoalLeaf,
  surface = SoftParchmentSurface,
  onSurface = CharcoalLeaf,
  surfaceVariant = WarmSandContainer,
  onSurfaceVariant = MutedMoss,
  surfaceContainerLowest = Color.White,
  surfaceContainerLow = SoftParchmentSurface,
  surfaceContainer = WarmSandContainer,
  surfaceContainerHigh = WarmSandHigh,
  outline = LinenOutline,
  outlineVariant = LinenOutlineVariant,
  error = ErrorLight,
)

private val DarkColors = darkColorScheme(
  primary = EucalyptusGlow,
  onPrimary = DeepForestOnPrimary,
  primaryContainer = PineContainerDark,
  onPrimaryContainer = LightMintInk,
  secondary = WarmEmber,
  onSecondary = DeepEmberOnSecondary,
  secondaryContainer = EmberContainerDark,
  onSecondaryContainer = PeachMistInk,
  tertiary = MoonlitMist,
  onTertiary = DeepSlateOnTertiary,
  tertiaryContainer = SlateContainerDark,
  onTertiaryContainer = PaleMistInk,
  background = NightForestBackground,
  onBackground = FrostLeaf,
  surface = NightSurface,
  onSurface = FrostLeaf,
  surfaceVariant = NightSurfaceContainer,
  onSurfaceVariant = SilverSage,
  surfaceContainerLowest = NightForestBackground,
  surfaceContainerLow = NightSurface,
  surfaceContainer = NightSurfaceContainer,
  surfaceContainerHigh = NightSurfaceHigh,
  outline = NightOutline,
  outlineVariant = NightOutlineVariant,
  error = ErrorDark,
)

val CadenceShapes = Shapes(
  small = RoundedCornerShape(10.dp),
  medium = RoundedCornerShape(18.dp),
  large = RoundedCornerShape(26.dp),
  extraLarge = RoundedCornerShape(32.dp),
)

@Composable
fun CadenceTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) DarkColors else LightColors
  MaterialTheme(
    colorScheme = colorScheme,
    typography = CadenceTypography,
    shapes = CadenceShapes,
    content = content,
  )
}
