package com.melisse.smop.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import com.melisse.smop.domain.model.AppThemePalette

@Immutable
data class SmopSemanticColors(
  val excellent: Color,
  val excellentContainer: Color,
  val onExcellentContainer: Color,
  val good: Color,
  val goodContainer: Color,
  val onGoodContainer: Color,
  val moderate: Color,
  val moderateContainer: Color,
  val onModerateContainer: Color,
  val limit: Color,
  val limitContainer: Color,
  val onLimitContainer: Color,
  val cycleNormal: Color,
  val cycleShort: Color,
  val cycleLong: Color,
  val wellnessGood: Color,
  val wellnessMedium: Color,
  val wellnessAlert: Color
)

val LightSmopSemanticColors = SmopSemanticColors(
  excellent = Color(0xFF1A6B49),
  excellentContainer = Color(0xFFD9F0E5),
  onExcellentContainer = Color(0xFF0D3B27),
  good = Color(0xFF3B7A47),
  goodContainer = Color(0xFFE3F2DE),
  onGoodContainer = Color(0xFF1D4425),
  moderate = Color(0xFFB36B14),
  moderateContainer = Color(0xFFFBECD5),
  onModerateContainer = Color(0xFF5C3504),
  limit = Color(0xFFB33A3A),
  limitContainer = Color(0xFFFBE6E6),
  onLimitContainer = Color(0xFF631818),
  cycleNormal = Color(0xFF1F5E4B),
  cycleShort = Color(0xFFB36B14),
  cycleLong = Color(0xFF6B4E71),
  wellnessGood = Color(0xFF1F5E4B),
  wellnessMedium = Color(0xFF2B5D7C),
  wellnessAlert = Color(0xFFB36B14)
)

val DarkSmopSemanticColors = SmopSemanticColors(
  excellent = Color(0xFF6ED4A6),
  excellentContainer = Color(0xFF154732),
  onExcellentContainer = Color(0xFFD4F3E5),
  good = Color(0xFF8CD192),
  goodContainer = Color(0xFF204726),
  onGoodContainer = Color(0xFFDDF4DE),
  moderate = Color(0xFFF0B363),
  moderateContainer = Color(0xFF54350C),
  onModerateContainer = Color(0xFFFCEDDA),
  limit = Color(0xFFF08A8A),
  limitContainer = Color(0xFF592020),
  onLimitContainer = Color(0xFFFDE8E8),
  cycleNormal = Color(0xFF7DCFB6),
  cycleShort = Color(0xFFF0B363),
  cycleLong = Color(0xFFCFAEE0),
  wellnessGood = Color(0xFF7DCFB6),
  wellnessMedium = Color(0xFF8AC1E4),
  wellnessAlert = Color(0xFFF0B363)
)

fun palettePreviewSwatches(palette: AppThemePalette): Triple<Color, Color, Color> = when (palette) {
  AppThemePalette.BOTANIQUE -> Triple(Color(0xFF1F5E4B), Color(0xFF6B4E71), Color(0xFFF5F7F5))
  AppThemePalette.CORAIL_SAUGE -> Triple(Color(0xFFB55852), Color(0xFF346956), Color(0xFFF8F5F4))
  AppThemePalette.LAVANDE -> Triple(Color(0xFF5D4B8A), Color(0xFF2F6E7A), Color(0xFFF6F5FA))
  AppThemePalette.OCEAN -> Triple(Color(0xFF1D5F7A), Color(0xFFA64B63), Color(0xFFF4F7F9))
}

val LocalSmopColors = staticCompositionLocalOf { LightSmopSemanticColors }
