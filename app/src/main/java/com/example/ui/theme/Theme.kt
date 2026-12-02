package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

val LocalIsDarkTheme = compositionLocalOf { true }

private val BirajStudioDarkColorScheme = darkColorScheme(
  primary = StudioGold,
  onPrimary = StudioBlack,
  primaryContainer = StudioGoldMuted.copy(alpha = 0.24f),
  onPrimaryContainer = StudioGoldBright,
  secondary = StudioOrange,
  onSecondary = StudioBlack,
  secondaryContainer = StudioOrange.copy(alpha = 0.22f),
  onSecondaryContainer = StudioOrangeGlow,
  tertiary = StudioGoldBright,
  onTertiary = StudioBlack,
  background = StudioBlack,
  onBackground = StudioTextPrimary,
  surface = StudioSurface,
  onSurface = StudioTextPrimary,
  surfaceVariant = StudioSurfaceElevated,
  onSurfaceVariant = StudioTextSecondary,
  outline = StudioCardBorder,
  outlineVariant = StudioSurfaceHighlight,
  error = StudioDanger,
  onError = StudioTextPrimary,
)

private val BirajStudioLightColorScheme = lightColorScheme(
  primary = Color(0xFFB37B00),
  onPrimary = Color.White,
  primaryContainer = Color(0xFFFFF0CC),
  onPrimaryContainer = Color(0xFF3E2800),
  secondary = Color(0xFF7C3AED),
  onSecondary = Color.White,
  secondaryContainer = Color(0xFFEDE9FE),
  onSecondaryContainer = Color(0xFF2E1065),
  tertiary = StudioOrange,
  onTertiary = Color.White,
  background = Color(0xFFF6F5FA),
  onBackground = Color(0xFF14131A),
  surface = Color(0xFFFFFFFF),
  onSurface = Color(0xFF14131A),
  surfaceVariant = Color(0xFFECEAEF),
  onSurfaceVariant = Color(0xFF5A5866),
  outline = Color(0xFFD8D4E2),
  outlineVariant = Color(0xFFE9E6F0),
  error = Color(0xFFD92D20),
  onError = Color.White,
)

private val StudioShapes = Shapes(
  small = RoundedCornerShape(12.dp),
  medium = RoundedCornerShape(18.dp),
  large = RoundedCornerShape(24.dp),
  extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun BirajAiStudioTheme(
  darkTheme: Boolean = true,
  content: @Composable () -> Unit,
) {
  CompositionLocalProvider(LocalIsDarkTheme provides darkTheme) {
    MaterialTheme(
      colorScheme = if (darkTheme) BirajStudioDarkColorScheme else BirajStudioLightColorScheme,
      typography = StudioTypography,
      shapes = StudioShapes,
      content = content,
    )
  }
}
