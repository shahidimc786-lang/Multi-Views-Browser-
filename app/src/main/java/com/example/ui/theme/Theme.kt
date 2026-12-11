package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

private val AbidDarkColorScheme =
  darkColorScheme(
    primary = ElectricBlue,
    onPrimary = TextPrimary,
    primaryContainer = Color(0xFF142B5E),
    onPrimaryContainer = Color(0xFFD6E4FF),
    secondary = NeonPurple,
    onSecondary = TextPrimary,
    secondaryContainer = Color(0xFF2E164D),
    onSecondaryContainer = PurpleSoft,
    tertiary = CyanGlow,
    onTertiary = ObsidianBlack,
    tertiaryContainer = Color(0xFF0A2E3D),
    onTertiaryContainer = Color(0xFFB3F0FF),
    background = ObsidianBlack,
    onBackground = TextPrimary,
    surface = CarbonSurface,
    onSurface = TextPrimary,
    surfaceVariant = CarbonElevated,
    onSurfaceVariant = TextSecondary,
    surfaceContainerLow = CarbonSurface,
    surfaceContainer = CarbonElevated,
    surfaceContainerHigh = CarbonCard,
    outline = CarbonStroke,
    outlineVariant = Color(0xFF1C2336),
    error = CrimsonAlert,
    onError = TextPrimary,
  )

val AbidShapes =
  Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
  )

@Composable
fun AbidMultiViewTheme(content: @Composable () -> Unit) {
  val view = LocalView.current
  if (!view.isInEditMode) {
    SideEffect {
      val window = (view.context as? Activity)?.window
      if (window != null) {
        WindowCompat.getInsetsController(window, view).apply {
          isAppearanceLightStatusBars = false
          isAppearanceLightNavigationBars = false
        }
      }
    }
  }

  MaterialTheme(
    colorScheme = AbidDarkColorScheme,
    typography = AppTypography,
    shapes = AbidShapes,
    content = content,
  )
}
