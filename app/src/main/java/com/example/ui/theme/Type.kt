package com.example.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.R

val DisplayFontFamily = FontFamily(Font(R.font.space_grotesk, FontWeight.Normal))
val BodyFontFamily = FontFamily(Font(R.font.plus_jakarta_sans, FontWeight.Normal))
val MonoFontFamily = FontFamily(Font(R.font.jetbrains_mono, FontWeight.Normal))

fun buildAppTypography(scale: Float = 1.0f): Typography =
  Typography(
    displaySmall = TextStyle(
      fontFamily = DisplayFontFamily,
      fontWeight = FontWeight.Bold,
      fontSize = (32f * scale).sp,
      lineHeight = (38f * scale).sp,
      letterSpacing = (-0.5f).sp,
    ),
    headlineMedium = TextStyle(
      fontFamily = DisplayFontFamily,
      fontWeight = FontWeight.SemiBold,
      fontSize = (24f * scale).sp,
      lineHeight = (30f * scale).sp,
    ),
    headlineSmall = TextStyle(
      fontFamily = DisplayFontFamily,
      fontWeight = FontWeight.SemiBold,
      fontSize = (20f * scale).sp,
      lineHeight = (26f * scale).sp,
    ),
    titleLarge = TextStyle(
      fontFamily = DisplayFontFamily,
      fontWeight = FontWeight.SemiBold,
      fontSize = (18f * scale).sp,
      lineHeight = (24f * scale).sp,
    ),
    titleMedium = TextStyle(
      fontFamily = BodyFontFamily,
      fontWeight = FontWeight.SemiBold,
      fontSize = (16f * scale).sp,
      lineHeight = (22f * scale).sp,
    ),
    bodyLarge = TextStyle(
      fontFamily = BodyFontFamily,
      fontWeight = FontWeight.Normal,
      fontSize = (15f * scale).sp,
      lineHeight = (22f * scale).sp,
    ),
    bodyMedium = TextStyle(
      fontFamily = BodyFontFamily,
      fontWeight = FontWeight.Normal,
      fontSize = (13.5f * scale).sp,
      lineHeight = (19f * scale).sp,
    ),
    bodySmall = TextStyle(
      fontFamily = BodyFontFamily,
      fontWeight = FontWeight.Normal,
      fontSize = (12f * scale).sp,
      lineHeight = (16f * scale).sp,
    ),
    labelLarge = TextStyle(
      fontFamily = BodyFontFamily,
      fontWeight = FontWeight.SemiBold,
      fontSize = (13.5f * scale).sp,
      lineHeight = (18f * scale).sp,
    ),
    labelMedium = TextStyle(
      fontFamily = BodyFontFamily,
      fontWeight = FontWeight.Medium,
      fontSize = (11.5f * scale).sp,
      lineHeight = (15f * scale).sp,
    ),
    labelSmall = TextStyle(
      fontFamily = MonoFontFamily,
      fontWeight = FontWeight.Medium,
      fontSize = (10.5f * scale).sp,
      lineHeight = (14f * scale).sp,
    ),
  )
