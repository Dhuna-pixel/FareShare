package com.fareshare.app.ui.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

enum class ThemePreference(val badgeLabel: String) {
  PASTEL_LIGHT("Light"),
  STARRY_DARK("Dark"),
}

private val DarkScheme = darkColorScheme(
  primary = primaryDark, onPrimary = onPrimaryDark,
  primaryContainer = primaryContainerDark, onPrimaryContainer = onPrimaryContainerDark,
  secondary = secondaryDark, onSecondary = onSecondaryDark,
  secondaryContainer = secondaryContainerDark, onSecondaryContainer = onSecondaryContainerDark,
  tertiary = tertiaryDark, onTertiary = onTertiaryDark,
  tertiaryContainer = tertiaryContainerDark, onTertiaryContainer = onTertiaryContainerDark,
  background = backgroundDark, onBackground = onBackgroundDark,
  surface = surfaceDark, onSurface = onSurfaceDark,
  surfaceVariant = surfaceVariantDark, onSurfaceVariant = onSurfaceVariantDark,
  surfaceContainer = surfaceDark, surfaceContainerLow = surfaceDark,
  surfaceContainerHigh = surfaceVariantDark,
  outline = outlineDark, outlineVariant = outlineVariantDark,
  error = errorDark, errorContainer = errorContainerDark, onErrorContainer = onErrorContainerDark,
)

private val LightScheme = lightColorScheme(
  primary = primaryLight, onPrimary = onPrimaryLight,
  primaryContainer = primaryContainerLight, onPrimaryContainer = onPrimaryContainerLight,
  secondary = secondaryLight, onSecondary = onSecondaryLight,
  secondaryContainer = secondaryContainerLight, onSecondaryContainer = onSecondaryContainerLight,
  tertiary = tertiaryLight, onTertiary = onTertiaryLight,
  tertiaryContainer = tertiaryContainerLight, onTertiaryContainer = onTertiaryContainerLight,
  background = backgroundLight, onBackground = onBackgroundLight,
  surface = surfaceLight, onSurface = onSurfaceLight,
  surfaceVariant = surfaceVariantLight, onSurfaceVariant = onSurfaceVariantLight,
  surfaceContainer = surfaceLight, surfaceContainerLow = surfaceLight,
  surfaceContainerHigh = Color(0xFFEDF4F7),
  outline = outlineLight, outlineVariant = outlineVariantLight,
  error = errorLight, errorContainer = errorContainerLight, onErrorContainer = onErrorContainerLight,
)

@Composable
fun FareShareTheme(
  themePreference: ThemePreference = ThemePreference.PASTEL_LIGHT,
  content: @Composable () -> Unit,
) {
  val useDark = themePreference == ThemePreference.STARRY_DARK
  val view = LocalView.current
  if (!view.isInEditMode) {
    SideEffect {
      val window = (view.context as? Activity)?.window ?: return@SideEffect
      val controller = WindowCompat.getInsetsController(window, view)
      controller.isAppearanceLightStatusBars = !useDark
      controller.isAppearanceLightNavigationBars = !useDark
    }
  }
  CompositionLocalProvider(LocalAccentColors provides if (useDark) DarkAccentColors else LightAccentColors) {
    MaterialTheme(
      colorScheme = if (useDark) DarkScheme else LightScheme,
      typography = Typography,
      content = content,
    )
  }
}
