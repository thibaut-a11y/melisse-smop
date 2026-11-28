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
  val cyclePeriod: Color,
  val wellnessGood: Color,
  val wellnessMedium: Color,
  val wellnessAlert: Color,
  // Gamme Ressenti à 5 nuances calmes sans rouge : Vert clair -> Vert pâle -> Jaune -> Orange clair -> Orange foncé
  val wellnessL1Bg: Color,
  val wellnessL1Accent: Color,
  val wellnessL1Fg: Color,
  val wellnessL2Bg: Color,
  val wellnessL2Accent: Color,
  val wellnessL2Fg: Color,
  val wellnessL3Bg: Color,
  val wellnessL3Accent: Color,
  val wellnessL3Fg: Color,
  val wellnessL4Bg: Color,
  val wellnessL4Accent: Color,
  val wellnessL4Fg: Color,
  val wellnessL5Bg: Color,
  val wellnessL5Accent: Color,
  val wellnessL5Fg: Color,
  // Atmosphère hero et nuances de cartes pastel variées
  val heroTop: Color,
  val heroBottom: Color,
  val heroBlobA: Color,
  val heroBlobB: Color,
  val cardTintRose: Color,
  val onCardTintRose: Color,
  val cardTintSage: Color,
  val onCardTintSage: Color,
  val cardTintSky: Color,
  val onCardTintSky: Color,
  val cardTintLilac: Color,
  val onCardTintLilac: Color,
  val cardTintApricot: Color,
  val onCardTintApricot: Color
)

@Immutable
data class PaletteSwatches(
  val hero: Color,
  val primary: Color,
  val secondary: Color,
  val surface: Color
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
  limit = Color(0xFFB5561C),
  limitContainer = Color(0xFFF9DFCA),
  onLimitContainer = Color(0xFF5A2506),
  cycleNormal = Color(0xFF1F5E4B),
  cycleShort = Color(0xFFB36B14),
  cycleLong = Color(0xFF6B4E71),
  cyclePeriod = Color(0xFFA84266),
  wellnessGood = Color(0xFF248250),
  wellnessMedium = Color(0xFF2B5D7C),
  wellnessAlert = Color(0xFFB55312),
  wellnessL1Bg = Color(0xFFC9EED9),
  wellnessL1Accent = Color(0xFF248250),
  wellnessL1Fg = Color(0xFF0C4225),
  wellnessL2Bg = Color(0xFFE3F5D4),
  wellnessL2Accent = Color(0xFF59913B),
  wellnessL2Fg = Color(0xFF254A14),
  wellnessL3Bg = Color(0xFFFBF0C2),
  wellnessL3Accent = Color(0xFFBD8D12),
  wellnessL3Fg = Color(0xFF543C03),
  wellnessL4Bg = Color(0xFFFDE1C2),
  wellnessL4Accent = Color(0xFFCF7321),
  wellnessL4Fg = Color(0xFF612F05),
  wellnessL5Bg = Color(0xFFF6C8A0),
  wellnessL5Accent = Color(0xFFB55312),
  wellnessL5Fg = Color(0xFF542003),
  heroTop = Color(0xFFFCE2EC),
  heroBottom = Color(0xFFFDF5F7),
  heroBlobA = Color(0xFFF7BDD1),
  heroBlobB = Color(0xFFDDF0E7),
  cardTintRose = Color(0xFFFBE9EE),
  onCardTintRose = Color(0xFF542131),
  cardTintSage = Color(0xFFE7F3EC),
  onCardTintSage = Color(0xFF15402E),
  cardTintSky = Color(0xFFE6F1F8),
  onCardTintSky = Color(0xFF163D57),
  cardTintLilac = Color(0xFFF0EAF8),
  onCardTintLilac = Color(0xFF392756),
  cardTintApricot = Color(0xFFFCF0E3),
  onCardTintApricot = Color(0xFF593212)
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
  limit = Color(0xFFEC9B67),
  limitContainer = Color(0xFF562E14),
  onLimitContainer = Color(0xFFFCDEC9),
  cycleNormal = Color(0xFF7DCFB6),
  cycleShort = Color(0xFFF0B363),
  cycleLong = Color(0xFFCFAEE0),
  cyclePeriod = Color(0xFFF2A2BE),
  wellnessGood = Color(0xFF6AD498),
  wellnessMedium = Color(0xFF8AC1E4),
  wellnessAlert = Color(0xFFE68542),
  wellnessL1Bg = Color(0xFF17452C),
  wellnessL1Accent = Color(0xFF6AD498),
  wellnessL1Fg = Color(0xFFD4F6E2),
  wellnessL2Bg = Color(0xFF24451E),
  wellnessL2Accent = Color(0xFF99D479),
  wellnessL2Fg = Color(0xFFE4F7D8),
  wellnessL3Bg = Color(0xFF4D3D10),
  wellnessL3Accent = Color(0xFFE8C456),
  wellnessL3Fg = Color(0xFFFCF2CC),
  wellnessL4Bg = Color(0xFF573313),
  wellnessL4Accent = Color(0xFFF2A75E),
  wellnessL4Fg = Color(0xFFFDE5CC),
  wellnessL5Bg = Color(0xFF5C2B0E),
  wellnessL5Accent = Color(0xFFE68542),
  wellnessL5Fg = Color(0xFFFADAC0),
  heroTop = Color(0xFF2E1A22),
  heroBottom = Color(0xFF1F161A),
  heroBlobA = Color(0xFF4D2535),
  heroBlobB = Color(0xFF1F382E),
  cardTintRose = Color(0xFF361F27),
  onCardTintRose = Color(0xFFF8DCE4),
  cardTintSage = Color(0xFF1A3127),
  onCardTintSage = Color(0xFFD6EFE3),
  cardTintSky = Color(0xFF1A2D3C),
  onCardTintSky = Color(0xFFD8ECF8),
  cardTintLilac = Color(0xFF2B233D),
  onCardTintLilac = Color(0xFFEBE2F9),
  cardTintApricot = Color(0xFF38271B),
  onCardTintApricot = Color(0xFFFBE5D2)
)

/**
 * Retourne Triple(background, accent, foreground) pour une note de 1 à 5 :
 * Vert clair -> Vert pâle -> Jaune -> Orange clair -> Orange foncé (sans rouge).
 */
fun wellnessLevelColors(
  smop: SmopSemanticColors,
  step: Int,
  invertColors: Boolean
): Triple<Color, Color, Color> {
  val rank = if (invertColors) step.coerceIn(1, 5) else (6 - step.coerceIn(1, 5))
  return when (rank) {
    1 -> Triple(smop.wellnessL1Bg, smop.wellnessL1Accent, smop.wellnessL1Fg)
    2 -> Triple(smop.wellnessL2Bg, smop.wellnessL2Accent, smop.wellnessL2Fg)
    3 -> Triple(smop.wellnessL3Bg, smop.wellnessL3Accent, smop.wellnessL3Fg)
    4 -> Triple(smop.wellnessL4Bg, smop.wellnessL4Accent, smop.wellnessL4Fg)
    else -> Triple(smop.wellnessL5Bg, smop.wellnessL5Accent, smop.wellnessL5Fg)
  }
}

fun palettePreviewSwatches(palette: AppThemePalette): PaletteSwatches = when (palette) {
  AppThemePalette.ROSE_POUDRE -> PaletteSwatches(
    hero = Color(0xFFFCE2EC),
    primary = Color(0xFFA84266),
    secondary = Color(0xFF2D6A54),
    surface = Color(0xFFFDF8FA)
  )
  AppThemePalette.BOTANIQUE -> PaletteSwatches(
    hero = Color(0xFFDDF0E7),
    primary = Color(0xFF1F5E4B),
    secondary = Color(0xFF6B4E71),
    surface = Color(0xFFF5F7F5)
  )
  AppThemePalette.CORAIL_SAUGE -> PaletteSwatches(
    hero = Color(0xFFFAE2DD),
    primary = Color(0xFF346956),
    secondary = Color(0xFFB55852),
    surface = Color(0xFFF8F5F4)
  )
  AppThemePalette.LAVANDE -> PaletteSwatches(
    hero = Color(0xFFEBE4F7),
    primary = Color(0xFF5D4B8A),
    secondary = Color(0xFF2F6E7A),
    surface = Color(0xFFF6F5FA)
  )
  AppThemePalette.OCEAN -> PaletteSwatches(
    hero = Color(0xFFDCEEF7),
    primary = Color(0xFF1D5F7A),
    secondary = Color(0xFFA64B63),
    surface = Color(0xFFF4F7F9)
  )
  AppThemePalette.PECHE_MIEL -> PaletteSwatches(
    hero = Color(0xFFFCE9D9),
    primary = Color(0xFF9F5328),
    secondary = Color(0xFF496B3D),
    surface = Color(0xFFFBF7F3)
  )
  AppThemePalette.CERISE_LIN -> PaletteSwatches(
    hero = Color(0xFFF6DFE3),
    primary = Color(0xFF8C334B),
    secondary = Color(0xFF6B5B45),
    surface = Color(0xFFFAF6F5)
  )
  AppThemePalette.FORET_NORDIQUE -> PaletteSwatches(
    hero = Color(0xFFDCEAE4),
    primary = Color(0xFF174A43),
    secondary = Color(0xFF9F603B),
    surface = Color(0xFFF4F7F6)
  )
}

val LocalSmopColors = staticCompositionLocalOf { LightSmopSemanticColors }
