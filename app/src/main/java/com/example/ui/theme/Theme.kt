package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val JayaLightColors = lightColorScheme(
  primary = EmeraldPrimary,
  onPrimary = EmeraldOnPrimary,
  primaryContainer = EmeraldContainer,
  onPrimaryContainer = EmeraldOnContainer,
  secondary = MarigoldSecondary,
  onSecondary = MarigoldOnSecondary,
  secondaryContainer = MarigoldContainer,
  onSecondaryContainer = MarigoldOnContainer,
  tertiary = WhatsAppGreen,
  onTertiary = OnWhatsAppGreen,
  tertiaryContainer = WhatsAppGreenLight,
  onTertiaryContainer = EmeraldOnContainer,
  background = AlabasterBackground,
  onBackground = CharcoalText,
  surface = PureSurface,
  onSurface = CharcoalText,
  surfaceVariant = WarmSurfaceVariant,
  onSurfaceVariant = MutedForestText,
  outline = OutlineStone,
  outlineVariant = OutlineSubtle,
  error = ErrorRed,
  errorContainer = ErrorContainer,
)

private val JayaDarkColors = darkColorScheme(
  primary = EmeraldPrimaryDark,
  onPrimary = EmeraldOnPrimaryDark,
  primaryContainer = EmeraldContainerDark,
  onPrimaryContainer = EmeraldOnContainerDark,
  secondary = MarigoldSecondaryDark,
  onSecondary = MarigoldOnSecondaryDark,
  secondaryContainer = MarigoldContainerDark,
  onSecondaryContainer = MarigoldOnContainerDark,
  tertiary = WhatsAppGreen,
  onTertiary = OnWhatsAppGreen,
  tertiaryContainer = EmeraldContainerDark,
  onTertiaryContainer = EmeraldOnContainerDark,
  background = DarkBackground,
  onBackground = DarkText,
  surface = DarkSurface,
  onSurface = DarkText,
  surfaceVariant = DarkSurfaceVariant,
  onSurfaceVariant = DarkMutedText,
  outline = DarkOutline,
  outlineVariant = DarkSurfaceVariant,
  error = ErrorContainer,
)

private val JayaShapes = Shapes(
  extraSmall = RoundedCornerShape(8.dp),
  small = RoundedCornerShape(12.dp),
  medium = RoundedCornerShape(16.dp),
  large = RoundedCornerShape(22.dp),
  extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun JayaHubTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  isMarathi: Boolean = true,
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) JayaDarkColors else JayaLightColors
  MaterialTheme(
    colorScheme = colorScheme,
    typography = buildJayaTypography(isMarathi = isMarathi),
    shapes = JayaShapes,
    content = content,
  )
}
