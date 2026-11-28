package com.melisse.smop.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import com.melisse.smop.domain.model.AppThemePalette
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow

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
  // Atmosphère hero et nuances de cartes pastel harmonieuses (zéro marron/orange dur)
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

@Immutable
data class HslColor(
  val h: Float,
  val s: Float,
  val l: Float
)

val CuratedSeedColors: List<Pair<String, Int>> = listOf(
  "Rose pétale" to 0xFFB85A7A.toInt(),
  "Framboise" to 0xFFA33E64.toInt(),
  "Corail doux" to 0xFFC26D62.toInt(),
  "Pêche" to 0xFFC77F5D.toInt(),
  "Miel doré" to 0xFFB5863A.toInt(),
  "Sauge" to 0xFF3E755B.toInt(),
  "Eucalyptus" to 0xFF1F634F.toInt(),
  "Sarcelle" to 0xFF286E78.toInt(),
  "Bleu glacier" to 0xFF3B6E94.toInt(),
  "Pervenche" to 0xFF535D9B.toInt(),
  "Lavande" to 0xFF6B5394.toInt(),
  "Prune velours" to 0xFF7D4972.toInt()
)

fun argbToHsl(argb: Int): HslColor {
  val r = ((argb ushr 16) and 0xFF) / 255f
  val g = ((argb ushr 8) and 0xFF) / 255f
  val b = (argb and 0xFF) / 255f
  val maxC = max(r, max(g, b))
  val minC = min(r, min(g, b))
  val delta = maxC - minC
  val l = (maxC + minC) / 2f
  val s = if (delta < 1e-5f) 0f else delta / (1f - abs(2f * l - 1f)).coerceAtLeast(1e-5f)
  var h = if (delta < 1e-5f) {
    0f
  } else {
    when (maxC) {
      r -> 60f * (((g - b) / delta) % 6f)
      g -> 60f * (((b - r) / delta) + 2f)
      else -> 60f * (((r - g) / delta) + 4f)
    }
  }
  if (h < 0f) h += 360f
  return HslColor(h = h % 360f, s = s.coerceIn(0f, 1f), l = l.coerceIn(0f, 1f))
}

fun hslToColor(h: Float, s: Float, l: Float): Color {
  val hue = ((h % 360f) + 360f) % 360f
  val sat = s.coerceIn(0f, 1f)
  val lig = l.coerceIn(0f, 1f)
  val c = (1f - abs(2f * lig - 1f)) * sat
  val x = c * (1f - abs(((hue / 60f) % 2f) - 1f))
  val m = lig - c / 2f
  val (r1, g1, b1) = when {
    hue < 60f -> Triple(c, x, 0f)
    hue < 120f -> Triple(x, c, 0f)
    hue < 180f -> Triple(0f, c, x)
    hue < 240f -> Triple(0f, x, c)
    hue < 300f -> Triple(x, 0f, c)
    else -> Triple(c, 0f, x)
  }
  return Color(
    red = (r1 + m).coerceIn(0f, 1f),
    green = (g1 + m).coerceIn(0f, 1f),
    blue = (b1 + m).coerceIn(0f, 1f),
    alpha = 1f
  )
}

fun colorToArgbInt(color: Color): Int {
  val a = (color.alpha * 255f + 0.5f).toInt().coerceIn(0, 255)
  val r = (color.red * 255f + 0.5f).toInt().coerceIn(0, 255)
  val g = (color.green * 255f + 0.5f).toInt().coerceIn(0, 255)
  val b = (color.blue * 255f + 0.5f).toInt().coerceIn(0, 255)
  return (a shl 24) or (r shl 16) or (g shl 8) or b
}

fun relativeLuminance(color: Color): Double {
  fun linearize(channel: Float): Double {
    val c = channel.toDouble().coerceIn(0.0, 1.0)
    return if (c <= 0.03928) c / 12.92 else ((c + 0.055) / 1.055).pow(2.4)
  }
  return 0.2126 * linearize(color.red) +
    0.7152 * linearize(color.green) +
    0.0722 * linearize(color.blue)
}

fun contrastRatio(foreground: Color, background: Color): Double {
  val l1 = relativeLuminance(foreground)
  val l2 = relativeLuminance(background)
  val bright = max(l1, l2)
  val dark = min(l1, l2)
  return (bright + 0.05) / (dark + 0.05)
}

fun ensureMinContrast(
  candidate: Color,
  background: Color,
  preferDark: Boolean,
  minRatio: Double = 4.6
): Color {
  if (contrastRatio(candidate, background) >= minRatio) return candidate
  val hsl = argbToHsl(colorToArgbInt(candidate))
  var l = hsl.l
  for (step in 0..45) {
    l = if (preferDark) (l - 0.02f).coerceAtLeast(0.05f) else (l + 0.02f).coerceAtMost(0.98f)
    val adjusted = hslToColor(hsl.h, hsl.s, l)
    if (contrastRatio(adjusted, background) >= minRatio) return adjusted
    if ((preferDark && l <= 0.05f) || (!preferDark && l >= 0.98f)) break
  }
  return if (preferDark) Color(0xFF141414) else Color(0xFFFFFFFF)
}

val LightSmopSemanticColors = SmopSemanticColors(
  excellent = Color(0xFF1E6E4D),
  excellentContainer = Color(0xFFDBF0E6),
  onExcellentContainer = Color(0xFF0E3C29),
  good = Color(0xFF3A784B),
  goodContainer = Color(0xFFE4F2E1),
  onGoodContainer = Color(0xFF1B4227),
  moderate = Color(0xFFA66F1A),
  moderateContainer = Color(0xFFFAEFD8),
  onModerateContainer = Color(0xFF523407),
  limit = Color(0xFFB55D28),
  limitContainer = Color(0xFFFBE7DA),
  onLimitContainer = Color(0xFF5A2A0D),
  cycleNormal = Color(0xFF2D6A54),
  cycleShort = Color(0xFFA66F1A),
  cycleLong = Color(0xFF6A5388),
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
  cardTintRose = Color(0xFFFCEEF3),
  onCardTintRose = Color(0xFF4A2332),
  cardTintSage = Color(0xFFEAF5EF),
  onCardTintSage = Color(0xFF193E30),
  cardTintSky = Color(0xFFEAF3FA),
  onCardTintSky = Color(0xFF183C54),
  cardTintLilac = Color(0xFFF1ECFA),
  onCardTintLilac = Color(0xFF362856),
  cardTintApricot = Color(0xFFF8F2EB),
  onCardTintApricot = Color(0xFF3A312E)
)

val DarkSmopSemanticColors = SmopSemanticColors(
  excellent = Color(0xFF72D4A9),
  excellentContainer = Color(0xFF164734),
  onExcellentContainer = Color(0xFFD7F4E6),
  good = Color(0xFF8CD195),
  goodContainer = Color(0xFF204728),
  onGoodContainer = Color(0xFFDDF4E0),
  moderate = Color(0xFFEDBA6C),
  moderateContainer = Color(0xFF4F3814),
  onModerateContainer = Color(0xFFFCF0DC),
  limit = Color(0xFFEFA172),
  limitContainer = Color(0xFF52301C),
  onLimitContainer = Color(0xFFFCE2D2),
  cycleNormal = Color(0xFF8BD1B7),
  cycleShort = Color(0xFFEDBA6C),
  cycleLong = Color(0xFFCBB8E8),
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
  cardTintRose = Color(0xFF352029),
  onCardTintRose = Color(0xFFF7DDE6),
  cardTintSage = Color(0xFF1A3127),
  onCardTintSage = Color(0xFFD7F0E4),
  cardTintSky = Color(0xFF1A2D3C),
  onCardTintSky = Color(0xFFD8ECF8),
  cardTintLilac = Color(0xFF2B233D),
  onCardTintLilac = Color(0xFFEBE2F9),
  cardTintApricot = Color(0xFF2E2724),
  onCardTintApricot = Color(0xFFF3E9E2)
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

fun palettePreviewSwatches(
  palette: AppThemePalette,
  customSeedArgb: Int = 0xFF9B4F78.toInt()
): PaletteSwatches = when (palette) {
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
    hero = Color(0xFFFAE2DC),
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
    hero = Color(0xFFF9ECE2),
    primary = Color(0xFF9E5A5E),
    secondary = Color(0xFF3C6E58),
    surface = Color(0xFFFBF8F5)
  )
  AppThemePalette.CERISE_LIN -> PaletteSwatches(
    hero = Color(0xFFF6DFE3),
    primary = Color(0xFF8C334B),
    secondary = Color(0xFF426A5C),
    surface = Color(0xFFFAF6F5)
  )
  AppThemePalette.FORET_NORDIQUE -> PaletteSwatches(
    hero = Color(0xFFDCEAE4),
    primary = Color(0xFF174A43),
    secondary = Color(0xFF35637A),
    surface = Color(0xFFF4F7F6)
  )
  AppThemePalette.PERSONNALISEE -> {
    val hsl = argbToHsl(customSeedArgb)
    val sat = hsl.s.coerceIn(0.28f, 0.65f)
    val bg = hslToColor(hsl.h, minOf(sat, 0.25f), 0.975f)
    val prim = ensureMinContrast(hslToColor(hsl.h, sat, 0.39f), bg, preferDark = true, 4.6)
    val secHue = (hsl.h + 150f) % 360f
    val sec = ensureMinContrast(hslToColor(secHue, (sat * 0.85f).coerceIn(0.25f, 0.58f), 0.39f), bg, preferDark = true, 4.6)
    PaletteSwatches(
      hero = hslToColor(hsl.h, (sat * 0.78f).coerceIn(0.28f, 0.62f), 0.92f),
      primary = prim,
      secondary = sec,
      surface = bg
    )
  }
}

val LocalSmopColors = staticCompositionLocalOf { LightSmopSemanticColors }
