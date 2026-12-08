package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.example.data.local.AccentChoice
import com.example.data.local.AppThemePreset
import com.example.data.local.FontSizeChoice

@Composable
fun MyInnerSpaceTheme(
  themePreset: AppThemePreset = AppThemePreset.NAVY_DARK,
  accentChoice: AccentChoice = AccentChoice.CYAN,
  fontSizeChoice: FontSizeChoice = FontSizeChoice.STANDARD,
  content: @Composable () -> Unit,
) {
  val isDark = themePreset.isDark
  val primaryColor =
    when (accentChoice) {
      AccentChoice.CYAN -> if (isDark) AccentCyan else AccentCyanDark
      AccentChoice.EMERALD -> if (isDark) AccentEmerald else AccentEmeraldDark
      AccentChoice.AMBER -> if (isDark) AccentAmber else AccentAmberDark
      AccentChoice.CORAL -> if (isDark) AccentCoral else AccentCoralDark
      AccentChoice.VIOLET -> if (isDark) AccentViolet else AccentVioletDark
    }

  val secondaryColor =
    when (accentChoice) {
      AccentChoice.CYAN -> if (isDark) AccentEmerald else AccentEmeraldDark
      AccentChoice.EMERALD -> if (isDark) AccentCyan else AccentCyanDark
      AccentChoice.AMBER -> if (isDark) AccentCoral else AccentCoralDark
      AccentChoice.CORAL -> if (isDark) AccentAmber else AccentAmberDark
      AccentChoice.VIOLET -> if (isDark) AccentCyan else AccentCyanDark
    }

  val colorScheme =
    if (isDark) {
      val (bg, surface, variant) =
        when (themePreset) {
          AppThemePreset.FOREST_DARK -> Triple(ForestBg, ForestSurface, ForestSurfaceVariant)
          AppThemePreset.SLATE_INDIGO -> Triple(IndigoBg, IndigoSurface, IndigoSurfaceVariant)
          else -> Triple(NavyBg, NavySurface, NavySurfaceVariant)
        }
      darkColorScheme(
        primary = primaryColor,
        onPrimary = Color(0xFF041322),
        primaryContainer = primaryColor.copy(alpha = 0.18f),
        onPrimaryContainer = primaryColor,
        secondary = secondaryColor,
        onSecondary = Color(0xFF041322),
        secondaryContainer = secondaryColor.copy(alpha = 0.16f),
        onSecondaryContainer = secondaryColor,
        tertiary = AccentAmber,
        background = bg,
        onBackground = NavyText,
        surface = surface,
        onSurface = NavyText,
        surfaceVariant = variant,
        onSurfaceVariant = NavyTextMuted,
        outline = NavyOutline,
        error = Color(0xFFF87171),
      )
    } else {
      lightColorScheme(
        primary = primaryColor,
        onPrimary = Color.White,
        primaryContainer = primaryColor.copy(alpha = 0.14f),
        onPrimaryContainer = primaryColor,
        secondary = secondaryColor,
        onSecondary = Color.White,
        secondaryContainer = secondaryColor.copy(alpha = 0.12f),
        onSecondaryContainer = secondaryColor,
        tertiary = AccentAmberDark,
        background = PearlBg,
        onBackground = PearlText,
        surface = PearlSurface,
        onSurface = PearlText,
        surfaceVariant = PearlSurfaceVariant,
        onSurfaceVariant = PearlTextMuted,
        outline = PearlOutline,
        error = Color(0xFFDC2626),
      )
    }

  MaterialTheme(
    colorScheme = colorScheme,
    typography = buildAppTypography(fontSizeChoice.multiplier),
    content = content,
  )
}
