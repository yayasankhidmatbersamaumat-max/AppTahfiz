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

private val TahfizLightColorScheme =
  lightColorScheme(
    primary = EmeraldPrimary,
    onPrimary = Color.White,
    primaryContainer = MintContainer,
    onPrimaryContainer = EmeraldDark,
    secondary = AmberGold,
    onSecondary = Color.White,
    secondaryContainer = ButtercreamContainer,
    onSecondaryContainer = AmberGoldDark,
    tertiary = SkyTeal,
    onTertiary = Color.White,
    tertiaryContainer = SkySoftContainer,
    onTertiaryContainer = SkyDark,
    background = WarmCreamBackground,
    onBackground = DeepInk,
    surface = CrispCardSurface,
    onSurface = DeepInk,
    surfaceVariant = SoftParchmentSurface,
    onSurfaceVariant = SageMuted,
    outline = SoftBorder,
    error = CoralError,
    onError = Color.White,
    errorContainer = CoralErrorContainer,
    onErrorContainer = CoralError,
  )

private val TahfizDarkColorScheme =
  darkColorScheme(
    primary = DarkMintPrimary,
    onPrimary = DarkMintOnPrimary,
    primaryContainer = DarkMintContainer,
    onPrimaryContainer = DarkInk,
    secondary = DarkAmberSecondary,
    onSecondary = DarkAmberContainer,
    secondaryContainer = DarkAmberContainer,
    onSecondaryContainer = DarkInk,
    tertiary = SkySoftContainer,
    onTertiary = SkyDark,
    background = DarkBackground,
    onBackground = DarkInk,
    surface = DarkSurface,
    onSurface = DarkInk,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkMuted,
    outline = DarkSurfaceVariant,
    error = CoralError,
    onError = Color.White,
  )

val TahfizShapes =
  Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
  )

@Composable
fun TahfizCilikTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) TahfizDarkColorScheme else TahfizLightColorScheme

  MaterialTheme(
    colorScheme = colorScheme,
    typography = TahfizTypography,
    shapes = TahfizShapes,
    content = content,
  )
}
