package com.melisse.smop.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

// Light palette - Carnet Botanique & Clinique
val LightBackground = Color(0xFFF5F7F5)
val LightSurface = Color(0xFFFFFFFF)
val LightSurfaceVariant = Color(0xFFEAF0EC)
val LightSurfaceContainerLow = Color(0xFFEFF3F0)
val LightSurfaceContainer = Color(0xFFE7EDE9)
val LightSurfaceContainerHigh = Color(0xFFDDE6E0)

val LightPrimary = Color(0xFF1F5E4B)
val LightOnPrimary = Color(0xFFFFFFFF)
val LightPrimaryContainer = Color(0xFFCFE8DE)
val LightOnPrimaryContainer = Color(0xFF0B382B)

val LightSecondary = Color(0xFF6B4E71)
val LightOnSecondary = Color(0xFFFFFFFF)
val LightSecondaryContainer = Color(0xFFEFE4F1)
val LightOnSecondaryContainer = Color(0xFF3D2343)

val LightTertiary = Color(0xFF2B5D7C)
val LightOnTertiary = Color(0xFFFFFFFF)
val LightTertiaryContainer = Color(0xFFDCEBF5)
val LightOnTertiaryContainer = Color(0xFF12364D)

val LightOnSurface = Color(0xFF16201C)
val LightOnSurfaceVariant = Color(0xFF495852)
val LightOutline = Color(0xFF72837C)
val LightOutlineVariant = Color(0xFFCED8D3)
val LightError = Color(0xFFB33A3A)
val LightOnError = Color(0xFFFFFFFF)
val LightErrorContainer = Color(0xFFFBE8E8)
val LightOnErrorContainer = Color(0xFF5E1616)

// Dark palette - Botanical Obsidian
val DarkBackground = Color(0xFF101614)
val DarkSurface = Color(0xFF161E1B)
val DarkSurfaceVariant = Color(0xFF222D28)
val DarkSurfaceContainerLow = Color(0xFF141B18)
val DarkSurfaceContainer = Color(0xFF1B2420)
val DarkSurfaceContainerHigh = Color(0xFF232E29)

val DarkPrimary = Color(0xFF7DCFB6)
val DarkOnPrimary = Color(0xFF083729)
val DarkPrimaryContainer = Color(0xFF154A3A)
val DarkOnPrimaryContainer = Color(0xFFCFE8DE)

val DarkSecondary = Color(0xFFCFAEE0)
val DarkOnSecondary = Color(0xFF392044)
val DarkSecondaryContainer = Color(0xFF4E3356)
val DarkOnSecondaryContainer = Color(0xFFF1E3F6)

val DarkTertiary = Color(0xFF8AC1E4)
val DarkOnTertiary = Color(0xFF0B334B)
val DarkTertiaryContainer = Color(0xFF1D4660)
val DarkOnTertiaryContainer = Color(0xFFDCEBF5)

val DarkOnSurface = Color(0xFFE6ECE9)
val DarkOnSurfaceVariant = Color(0xFFA8B7B0)
val DarkOutline = Color(0xFF6F7E77)
val DarkOutlineVariant = Color(0xFF2C3833)
val DarkError = Color(0xFFF08A8A)
val DarkOnError = Color(0xFF4D1010)
val DarkErrorContainer = Color(0xFF5A1E1E)
val DarkOnErrorContainer = Color(0xFFFBE8E8)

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

val LocalSmopColors = staticCompositionLocalOf { LightSmopSemanticColors }
