package com.example.ui.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val GamingColorScheme =
  darkColorScheme(
    primary = FireOrange,
    onPrimary = TextWhite,
    primaryContainer = FireOrangeGlow,
    onPrimaryContainer = TextWhite,
    secondary = CyberCyan,
    onSecondary = GamingBgDark,
    secondaryContainer = GamingSurfaceVariant,
    onSecondaryContainer = CyberCyan,
    tertiary = NeonGreen,
    onTertiary = GamingBgDark,
    background = GamingBgDark,
    onBackground = TextWhite,
    surface = GamingSurface,
    onSurface = TextWhite,
    surfaceVariant = GamingSurfaceVariant,
    onSurfaceVariant = TextGray,
    error = DangerRed,
    onError = TextWhite,
  )

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = true,
  dynamicColor: Boolean = false,
  content: @Composable () -> Unit,
) {
  val view = LocalView.current
  if (!view.isInEditMode) {
    SideEffect {
      val window = (view.context as? Activity)?.window
      window?.statusBarColor = GamingBgDark.toArgb()
      window?.navigationBarColor = GamingBgDark.toArgb()
      if (window != null) {
        WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = false
        WindowCompat.getInsetsController(window, view).isAppearanceLightNavigationBars = false
      }
    }
  }

  MaterialTheme(
    colorScheme = GamingColorScheme,
    typography = Typography,
    content = content
  )
}

