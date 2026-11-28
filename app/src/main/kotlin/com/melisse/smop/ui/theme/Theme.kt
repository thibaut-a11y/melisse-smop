package com.melisse.smop.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import com.melisse.smop.domain.model.AppThemePalette
import com.melisse.smop.domain.model.ThemeModePreference

internal data class HeroAtmosphere(
  val top: Color,
  val bottom: Color,
  val blobA: Color,
  val blobB: Color
)

private val RosePoudreLight = lightColorScheme(
  primary = Color(0xFFA84266),
  onPrimary = Color(0xFFFFFFFF),
  primaryContainer = Color(0xFFFBDCE6),
  onPrimaryContainer = Color(0xFF4F1328),
  secondary = Color(0xFF2D6A54),
  onSecondary = Color(0xFFFFFFFF),
  secondaryContainer = Color(0xFFD9EFE5),
  onSecondaryContainer = Color(0xFF0E3929),
  tertiary = Color(0xFF6A5388),
  onTertiary = Color(0xFFFFFFFF),
  tertiaryContainer = Color(0xFFEDE4F8),
  onTertiaryContainer = Color(0xFF31204C),
  background = Color(0xFFFDF8FA),
  onBackground = Color(0xFF23191D),
  surface = Color(0xFFFFFFFF),
  onSurface = Color(0xFF23191D),
  surfaceVariant = Color(0xFFF4EAEF),
  onSurfaceVariant = Color(0xFF5D4C53),
  surfaceContainerLow = Color(0xFFF9F1F4),
  surfaceContainer = Color(0xFFF3E9ED),
  surfaceContainerHigh = Color(0xFFEBDFE4),
  outline = Color(0xFF88747C),
  outlineVariant = Color(0xFFE0D2D8),
  error = Color(0xFFAE3D4E),
  onError = Color(0xFFFFFFFF),
  errorContainer = Color(0xFFFBE7EA),
  onErrorContainer = Color(0xFF5A1522)
)

private val RosePoudreDark = darkColorScheme(
  primary = Color(0xFFF2A2BE),
  onPrimary = Color(0xFF4E1429),
  primaryContainer = Color(0xFF6E2440),
  onPrimaryContainer = Color(0xFFFBDCE6),
  secondary = Color(0xFF8BD1B7),
  onSecondary = Color(0xFF0B3828),
  secondaryContainer = Color(0xFF1D4F3D),
  onSecondaryContainer = Color(0xFFD9EFE5),
  tertiary = Color(0xFFCBB8E8),
  onTertiary = Color(0xFF32214D),
  tertiaryContainer = Color(0xFF483566),
  onTertiaryContainer = Color(0xFFEDE4F8),
  background = Color(0xFF171114),
  onBackground = Color(0xFFF0E5E9),
  surface = Color(0xFF20181B),
  onSurface = Color(0xFFF0E5E9),
  surfaceVariant = Color(0xFF2F2328),
  onSurfaceVariant = Color(0xFFC0AEB6),
  surfaceContainerLow = Color(0xFF1B1417),
  surfaceContainer = Color(0xFF251C20),
  surfaceContainerHigh = Color(0xFF30252A),
  outline = Color(0xFF816D75),
  outlineVariant = Color(0xFF3E3036),
  error = Color(0xFFF098A4),
  onError = Color(0xFF4D101B),
  errorContainer = Color(0xFF5E202B),
  onErrorContainer = Color(0xFFFBE7EA)
)

private val BotaniqueLight = lightColorScheme(
  primary = Color(0xFF1F5E4B),
  onPrimary = Color(0xFFFFFFFF),
  primaryContainer = Color(0xFFCFE8DE),
  onPrimaryContainer = Color(0xFF0B382B),
  secondary = Color(0xFF6B4E71),
  onSecondary = Color(0xFFFFFFFF),
  secondaryContainer = Color(0xFFEFE4F1),
  onSecondaryContainer = Color(0xFF3D2343),
  tertiary = Color(0xFF2B5D7C),
  onTertiary = Color(0xFFFFFFFF),
  tertiaryContainer = Color(0xFFDCEBF5),
  onTertiaryContainer = Color(0xFF12364D),
  background = Color(0xFFF5F7F5),
  onBackground = Color(0xFF16201C),
  surface = Color(0xFFFFFFFF),
  onSurface = Color(0xFF16201C),
  surfaceVariant = Color(0xFFEAF0EC),
  onSurfaceVariant = Color(0xFF495852),
  surfaceContainerLow = Color(0xFFEFF3F0),
  surfaceContainer = Color(0xFFE7EDE9),
  surfaceContainerHigh = Color(0xFFDDE6E0),
  outline = Color(0xFF72837C),
  outlineVariant = Color(0xFFCED8D3),
  error = Color(0xFFB33A3A),
  onError = Color(0xFFFFFFFF),
  errorContainer = Color(0xFFFBE8E8),
  onErrorContainer = Color(0xFF5E1616)
)

private val BotaniqueDark = darkColorScheme(
  primary = Color(0xFF7DCFB6),
  onPrimary = Color(0xFF083729),
  primaryContainer = Color(0xFF154A3A),
  onPrimaryContainer = Color(0xFFCFE8DE),
  secondary = Color(0xFFCFAEE0),
  onSecondary = Color(0xFF392044),
  secondaryContainer = Color(0xFF4E3356),
  onSecondaryContainer = Color(0xFFF1E3F6),
  tertiary = Color(0xFF8AC1E4),
  onTertiary = Color(0xFF0B334B),
  tertiaryContainer = Color(0xFF1D4660),
  onTertiaryContainer = Color(0xFFDCEBF5),
  background = Color(0xFF101614),
  onBackground = Color(0xFFE6ECE9),
  surface = Color(0xFF161E1B),
  onSurface = Color(0xFFE6ECE9),
  surfaceVariant = Color(0xFF222D28),
  onSurfaceVariant = Color(0xFFA8B7B0),
  surfaceContainerLow = Color(0xFF141B18),
  surfaceContainer = Color(0xFF1B2420),
  surfaceContainerHigh = Color(0xFF232E29),
  outline = Color(0xFF6F7E77),
  outlineVariant = Color(0xFF2C3833),
  error = Color(0xFFF08A8A),
  onError = Color(0xFF4D1010),
  errorContainer = Color(0xFF5A1E1E),
  onErrorContainer = Color(0xFFFBE8E8)
)

private val CorailSaugeLight = lightColorScheme(
  primary = Color(0xFF346956),
  onPrimary = Color(0xFFFFFFFF),
  primaryContainer = Color(0xFFD6EDE3),
  onPrimaryContainer = Color(0xFF10382B),
  secondary = Color(0xFFB55852),
  onSecondary = Color(0xFFFFFFFF),
  secondaryContainer = Color(0xFFF9E2DF),
  onSecondaryContainer = Color(0xFF531D1B),
  tertiary = Color(0xFF3E6278),
  onTertiary = Color(0xFFFFFFFF),
  tertiaryContainer = Color(0xFFDFECF4),
  onTertiaryContainer = Color(0xFF173649),
  background = Color(0xFFF8F5F4),
  onBackground = Color(0xFF211C1B),
  surface = Color(0xFFFFFFFF),
  onSurface = Color(0xFF211C1B),
  surfaceVariant = Color(0xFFF1EAE7),
  onSurfaceVariant = Color(0xFF594E4A),
  surfaceContainerLow = Color(0xFFF4EFED),
  surfaceContainer = Color(0xFFECE5E2),
  surfaceContainerHigh = Color(0xFFE3DAD6),
  outline = Color(0xFF837570),
  outlineVariant = Color(0xFFDBD0CC),
  error = Color(0xFFB33A3A),
  onError = Color(0xFFFFFFFF),
  errorContainer = Color(0xFFFBE8E8),
  onErrorContainer = Color(0xFF5E1616)
)

private val CorailSaugeDark = darkColorScheme(
  primary = Color(0xFF8ED3B8),
  onPrimary = Color(0xFF0A3828),
  primaryContainer = Color(0xFF1D4F3E),
  onPrimaryContainer = Color(0xFFD6EDE3),
  secondary = Color(0xFFF0A29C),
  onSecondary = Color(0xFF4F1B19),
  secondaryContainer = Color(0xFF6E2E2B),
  onSecondaryContainer = Color(0xFFF9E2DF),
  tertiary = Color(0xFF96C1DC),
  onTertiary = Color(0xFF0F3246),
  tertiaryContainer = Color(0xFF24495E),
  onTertiaryContainer = Color(0xFFDFECF4),
  background = Color(0xFF171312),
  onBackground = Color(0xFFEDE6E4),
  surface = Color(0xFF1F1A18),
  onSurface = Color(0xFFEDE6E4),
  surfaceVariant = Color(0xFF2C2523),
  onSurfaceVariant = Color(0xFFBBAEAA),
  surfaceContainerLow = Color(0xFF1B1615),
  surfaceContainer = Color(0xFF241E1C),
  surfaceContainerHigh = Color(0xFF2F2725),
  outline = Color(0xFF7D6F6B),
  outlineVariant = Color(0xFF3A302D),
  error = Color(0xFFF08A8A),
  onError = Color(0xFF4D1010),
  errorContainer = Color(0xFF5A1E1E),
  onErrorContainer = Color(0xFFFBE8E8)
)

private val LavandeLight = lightColorScheme(
  primary = Color(0xFF2F6E7A),
  onPrimary = Color(0xFFFFFFFF),
  primaryContainer = Color(0xFFD5ECEF),
  onPrimaryContainer = Color(0xFF0E3840),
  secondary = Color(0xFF5D4B8A),
  onSecondary = Color(0xFFFFFFFF),
  secondaryContainer = Color(0xFFEAE3F7),
  onSecondaryContainer = Color(0xFF2B1D52),
  tertiary = Color(0xFF4A5D82),
  onTertiary = Color(0xFFFFFFFF),
  tertiaryContainer = Color(0xFFE1E8F7),
  onTertiaryContainer = Color(0xFF1A2A47),
  background = Color(0xFFF6F5FA),
  onBackground = Color(0xFF1B1924),
  surface = Color(0xFFFFFFFF),
  onSurface = Color(0xFF1B1924),
  surfaceVariant = Color(0xFFECE9F3),
  onSurfaceVariant = Color(0xFF504B5E),
  surfaceContainerLow = Color(0xFFF1EFF7),
  surfaceContainer = Color(0xFFEAE6F2),
  surfaceContainerHigh = Color(0xFFE0DBE9),
  outline = Color(0xFF7A738A),
  outlineVariant = Color(0xFFD3CDE0),
  error = Color(0xFFB33A3A),
  onError = Color(0xFFFFFFFF),
  errorContainer = Color(0xFFFBE8E8),
  onErrorContainer = Color(0xFF5E1616)
)

private val LavandeDark = darkColorScheme(
  primary = Color(0xFF8BD0DC),
  onPrimary = Color(0xFF09363E),
  primaryContainer = Color(0xFF1C4F59),
  onPrimaryContainer = Color(0xFFD5ECEF),
  secondary = Color(0xFFC5B6EE),
  onSecondary = Color(0xFF2C1E54),
  secondaryContainer = Color(0xFF43336E),
  onSecondaryContainer = Color(0xFFEAE3F7),
  tertiary = Color(0xFFA7BDE6),
  onTertiary = Color(0xFF182A4A),
  tertiaryContainer = Color(0xFF2D4063),
  onTertiaryContainer = Color(0xFFE1E8F7),
  background = Color(0xFF13111A),
  onBackground = Color(0xFFE8E5F0),
  surface = Color(0xFF1A1823),
  onSurface = Color(0xFFE8E5F0),
  surfaceVariant = Color(0xFF262333),
  onSurfaceVariant = Color(0xFFB0AABF),
  surfaceContainerLow = Color(0xFF16141F),
  surfaceContainer = Color(0xFF1F1C2A),
  surfaceContainerHigh = Color(0xFF292536),
  outline = Color(0xFF777088),
  outlineVariant = Color(0xFF332E42),
  error = Color(0xFFF08A8A),
  onError = Color(0xFF4D1010),
  errorContainer = Color(0xFF5A1E1E),
  onErrorContainer = Color(0xFFFBE8E8)
)

private val OceanLight = lightColorScheme(
  primary = Color(0xFF1D5F7A),
  onPrimary = Color(0xFFFFFFFF),
  primaryContainer = Color(0xFFD3EAF4),
  onPrimaryContainer = Color(0xFF0A3345),
  secondary = Color(0xFFA64B63),
  onSecondary = Color(0xFFFFFFFF),
  secondaryContainer = Color(0xFFF6E1E7),
  onSecondaryContainer = Color(0xFF4E1727),
  tertiary = Color(0xFF2C6B5E),
  onTertiary = Color(0xFFFFFFFF),
  tertiaryContainer = Color(0xFFD7EEE8),
  onTertiaryContainer = Color(0xFF0F3B32),
  background = Color(0xFFF4F7F9),
  onBackground = Color(0xFF161E24),
  surface = Color(0xFFFFFFFF),
  onSurface = Color(0xFF161E24),
  surfaceVariant = Color(0xFFE8EEF2),
  onSurfaceVariant = Color(0xFF495761),
  surfaceContainerLow = Color(0xFFEEF3F6),
  surfaceContainer = Color(0xFFE5ECF0),
  surfaceContainerHigh = Color(0xFFDBE4E9),
  outline = Color(0xFF72828D),
  outlineVariant = Color(0xFFCCD7DE),
  error = Color(0xFFB33A3A),
  onError = Color(0xFFFFFFFF),
  errorContainer = Color(0xFFFBE8E8),
  onErrorContainer = Color(0xFF5E1616)
)

private val OceanDark = darkColorScheme(
  primary = Color(0xFF88CBE6),
  onPrimary = Color(0xFF073447),
  primaryContainer = Color(0xFF154960),
  onPrimaryContainer = Color(0xFFD3EAF4),
  secondary = Color(0xFFEA9FB2),
  onSecondary = Color(0xFF4D1626),
  secondaryContainer = Color(0xFF6B283A),
  onSecondaryContainer = Color(0xFFF6E1E7),
  tertiary = Color(0xFF83D0C0),
  onTertiary = Color(0xFF0A382F),
  tertiaryContainer = Color(0xFF1A4F44),
  onTertiaryContainer = Color(0xFFD7EEE8),
  background = Color(0xFF101519),
  onBackground = Color(0xFFE4EBEF),
  surface = Color(0xFF161D22),
  onSurface = Color(0xFFE4EBEF),
  surfaceVariant = Color(0xFF222B32),
  onSurfaceVariant = Color(0xFFA7B5BF),
  surfaceContainerLow = Color(0xFF131A1F),
  surfaceContainer = Color(0xFF1B2329),
  surfaceContainerHigh = Color(0xFF242E36),
  outline = Color(0xFF6E7D87),
  outlineVariant = Color(0xFF2C3740),
  error = Color(0xFFF08A8A),
  onError = Color(0xFF4D1010),
  errorContainer = Color(0xFF5A1E1E),
  onErrorContainer = Color(0xFFFBE8E8)
)

// Raffiné en pétale champagne & sauge douce (sans marron lourd)
private val PecheMielLight = lightColorScheme(
  primary = Color(0xFF9E5A5E),
  onPrimary = Color(0xFFFFFFFF),
  primaryContainer = Color(0xFFF8E4DF),
  onPrimaryContainer = Color(0xFF492225),
  secondary = Color(0xFF3C6E58),
  onSecondary = Color(0xFFFFFFFF),
  secondaryContainer = Color(0xFFDBF0E5),
  onSecondaryContainer = Color(0xFF103A29),
  tertiary = Color(0xFF3E6278),
  onTertiary = Color(0xFFFFFFFF),
  tertiaryContainer = Color(0xFFDFECF4),
  onTertiaryContainer = Color(0xFF173649),
  background = Color(0xFFFBF8F5),
  onBackground = Color(0xFF231C1A),
  surface = Color(0xFFFFFFFF),
  onSurface = Color(0xFF231C1A),
  surfaceVariant = Color(0xFFF4EDE8),
  onSurfaceVariant = Color(0xFF5C504C),
  surfaceContainerLow = Color(0xFFF7F2EE),
  surfaceContainer = Color(0xFFEFE7E2),
  surfaceContainerHigh = Color(0xFFE7DDD7),
  outline = Color(0xFF857672),
  outlineVariant = Color(0xFFDDD2CC),
  error = Color(0xFFB33A3A),
  onError = Color(0xFFFFFFFF),
  errorContainer = Color(0xFFFBE8E8),
  onErrorContainer = Color(0xFF5E1616)
)

private val PecheMielDark = darkColorScheme(
  primary = Color(0xFFECAAB0),
  onPrimary = Color(0xFF492025),
  primaryContainer = Color(0xFF663338),
  onPrimaryContainer = Color(0xFFF8E4DF),
  secondary = Color(0xFF8FD1B4),
  onSecondary = Color(0xFF0E3827),
  secondaryContainer = Color(0xFF1F4E3B),
  onSecondaryContainer = Color(0xFFDBF0E5),
  tertiary = Color(0xFF96C1DC),
  onTertiary = Color(0xFF0F3246),
  tertiaryContainer = Color(0xFF24495E),
  onTertiaryContainer = Color(0xFFDFECF4),
  background = Color(0xFF171312),
  onBackground = Color(0xFFF0E8E5),
  surface = Color(0xFF201A19),
  onSurface = Color(0xFFF0E8E5),
  surfaceVariant = Color(0xFF2E2625),
  onSurfaceVariant = Color(0xFFBEB0AC),
  surfaceContainerLow = Color(0xFF1B1615),
  surfaceContainer = Color(0xFF251E1D),
  surfaceContainerHigh = Color(0xFF302826),
  outline = Color(0xFF7F706D),
  outlineVariant = Color(0xFF3D3331),
  error = Color(0xFFF08A8A),
  onError = Color(0xFF4D1010),
  errorContainer = Color(0xFF5A1E1E),
  onErrorContainer = Color(0xFFFBE8E8)
)

private val CeriseLinLight = lightColorScheme(
  primary = Color(0xFF8C334B),
  onPrimary = Color(0xFFFFFFFF),
  primaryContainer = Color(0xFFF6DDE3),
  onPrimaryContainer = Color(0xFF481020),
  secondary = Color(0xFF426A5C),
  onSecondary = Color(0xFFFFFFFF),
  secondaryContainer = Color(0xFFDCEEE7),
  onSecondaryContainer = Color(0xFF11382C),
  tertiary = Color(0xFF5B5578),
  onTertiary = Color(0xFFFFFFFF),
  tertiaryContainer = Color(0xFFEAE7F5),
  onTertiaryContainer = Color(0xFF27223D),
  background = Color(0xFFFAF6F5),
  onBackground = Color(0xFF231A1C),
  surface = Color(0xFFFFFFFF),
  onSurface = Color(0xFF231A1C),
  surfaceVariant = Color(0xFFF2EAE9),
  onSurfaceVariant = Color(0xFF5C4D4F),
  surfaceContainerLow = Color(0xFFF6F0EF),
  surfaceContainer = Color(0xFFEDE5E4),
  surfaceContainerHigh = Color(0xFFE4DAD8),
  outline = Color(0xFF847375),
  outlineVariant = Color(0xFFDBD0CE),
  error = Color(0xFFB33A3A),
  onError = Color(0xFFFFFFFF),
  errorContainer = Color(0xFFFBE8E8),
  onErrorContainer = Color(0xFF5E1616)
)

private val CeriseLinDark = darkColorScheme(
  primary = Color(0xFFEB9CB1),
  onPrimary = Color(0xFF481020),
  primaryContainer = Color(0xFF682034),
  onPrimaryContainer = Color(0xFFF6DDE3),
  secondary = Color(0xFF93CEB9),
  onSecondary = Color(0xFF0E382C),
  secondaryContainer = Color(0xFF1F4E3F),
  onSecondaryContainer = Color(0xFFDCEEE7),
  tertiary = Color(0xFFC4BDE3),
  onTertiary = Color(0xFF26213D),
  tertiaryContainer = Color(0xFF3C3658),
  onTertiaryContainer = Color(0xFFEAE7F5),
  background = Color(0xFF161112),
  onBackground = Color(0xFFEEE5E6),
  surface = Color(0xFF1E181A),
  onSurface = Color(0xFFEEE5E6),
  surfaceVariant = Color(0xFF2D2326),
  onSurfaceVariant = Color(0xFFBDAEB0),
  surfaceContainerLow = Color(0xFF1A1415),
  surfaceContainer = Color(0xFF231C1E),
  surfaceContainerHigh = Color(0xFF2F2628),
  outline = Color(0xFF7E6D6F),
  outlineVariant = Color(0xFF3C3032),
  error = Color(0xFFF08A8A),
  onError = Color(0xFF4D1010),
  errorContainer = Color(0xFF5A1E1E),
  onErrorContainer = Color(0xFFFBE8E8)
)

private val ForetNordiqueLight = lightColorScheme(
  primary = Color(0xFF174A43),
  onPrimary = Color(0xFFFFFFFF),
  primaryContainer = Color(0xFFCCE7E1),
  onPrimaryContainer = Color(0xFF08312B),
  secondary = Color(0xFF35637A),
  onSecondary = Color(0xFFFFFFFF),
  secondaryContainer = Color(0xFFDCEBF4),
  onSecondaryContainer = Color(0xFF123447),
  tertiary = Color(0xFF6B5372),
  onTertiary = Color(0xFFFFFFFF),
  tertiaryContainer = Color(0xFFEEE4F2),
  onTertiaryContainer = Color(0xFF36223C),
  background = Color(0xFFF4F7F6),
  onBackground = Color(0xFF151E1D),
  surface = Color(0xFFFFFFFF),
  onSurface = Color(0xFF151E1D),
  surfaceVariant = Color(0xFFE7EEEC),
  onSurfaceVariant = Color(0xFF475654),
  surfaceContainerLow = Color(0xFFEEF3F2),
  surfaceContainer = Color(0xFFE4ECEA),
  surfaceContainerHigh = Color(0xFFD9E4E1),
  outline = Color(0xFF70807D),
  outlineVariant = Color(0xFFCAD6D3),
  error = Color(0xFFB33A3A),
  onError = Color(0xFFFFFFFF),
  errorContainer = Color(0xFFFBE8E8),
  onErrorContainer = Color(0xFF5E1616)
)

private val ForetNordiqueDark = darkColorScheme(
  primary = Color(0xFF7CD1C4),
  onPrimary = Color(0xFF07342E),
  primaryContainer = Color(0xFF144841),
  onPrimaryContainer = Color(0xFFCCE7E1),
  secondary = Color(0xFF93C1DC),
  onSecondary = Color(0xFF0E3245),
  secondaryContainer = Color(0xFF21465D),
  onSecondaryContainer = Color(0xFFDCEBF4),
  tertiary = Color(0xFFD1B6DA),
  onTertiary = Color(0xFF35203C),
  tertiaryContainer = Color(0xFF4D3554),
  onTertiaryContainer = Color(0xFFEEE4F2),
  background = Color(0xFF0F1514),
  onBackground = Color(0xFFE4ECEB),
  surface = Color(0xFF151D1C),
  onSurface = Color(0xFFE4ECEB),
  surfaceVariant = Color(0xFF212B2A),
  onSurfaceVariant = Color(0xFFA6B6B3),
  surfaceContainerLow = Color(0xFF131A19),
  surfaceContainer = Color(0xFF1A2322),
  surfaceContainerHigh = Color(0xFF232E2D),
  outline = Color(0xFF6D7C79),
  outlineVariant = Color(0xFF2B3735),
  error = Color(0xFFF08A8A),
  onError = Color(0xFF4D1010),
  errorContainer = Color(0xFF5A1E1E),
  onErrorContainer = Color(0xFFFBE8E8)
)

internal fun buildCustomColorScheme(seedArgb: Int, darkTheme: Boolean): ColorScheme {
  val hsl = argbToHsl(seedArgb)
  val h1 = hsl.h
  val h2 = (hsl.h + 150f) % 360f
  val h3 = (hsl.h + 38f) % 360f
  val sat1 = hsl.s.coerceIn(0.32f, 0.64f)
  val sat2 = (sat1 * 0.85f).coerceIn(0.28f, 0.56f)
  val sat3 = (sat1 * 0.80f).coerceIn(0.26f, 0.52f)

  if (darkTheme) {
    val bg = hslToColor(h1, (sat1 * 0.24f).coerceIn(0.08f, 0.22f), 0.08f)
    val surface = hslToColor(h1, (sat1 * 0.22f).coerceIn(0.08f, 0.20f), 0.12f)
    val onSurf = ensureMinContrast(hslToColor(h1, 0.14f, 0.92f), surface, preferDark = false, 10.0)
    val onSurfVar = ensureMinContrast(hslToColor(h1, 0.12f, 0.74f), surface, preferDark = false, 5.2)

    val prim = ensureMinContrast(hslToColor(h1, (sat1 * 0.90f).coerceIn(0.34f, 0.68f), 0.74f), surface, preferDark = false, 4.8)
    val onPrim = ensureMinContrast(hslToColor(h1, sat1, 0.16f), prim, preferDark = true, 5.2)
    val primCont = hslToColor(h1, (sat1 * 0.55f).coerceIn(0.22f, 0.52f), 0.24f)
    val onPrimCont = ensureMinContrast(hslToColor(h1, sat1 * 0.65f, 0.90f), primCont, preferDark = false, 5.2)

    val sec = ensureMinContrast(hslToColor(h2, sat2, 0.74f), surface, preferDark = false, 4.8)
    val onSec = ensureMinContrast(hslToColor(h2, sat2, 0.16f), sec, preferDark = true, 5.2)
    val secCont = hslToColor(h2, (sat2 * 0.55f).coerceIn(0.20f, 0.48f), 0.24f)
    val onSecCont = ensureMinContrast(hslToColor(h2, sat2 * 0.65f, 0.90f), secCont, preferDark = false, 5.2)

    val ter = ensureMinContrast(hslToColor(h3, sat3, 0.74f), surface, preferDark = false, 4.8)
    val onTer = ensureMinContrast(hslToColor(h3, sat3, 0.16f), ter, preferDark = true, 5.2)
    val terCont = hslToColor(h3, (sat3 * 0.55f).coerceIn(0.20f, 0.48f), 0.24f)
    val onTerCont = ensureMinContrast(hslToColor(h3, sat3 * 0.65f, 0.90f), terCont, preferDark = false, 5.2)

    return darkColorScheme(
      primary = prim,
      onPrimary = onPrim,
      primaryContainer = primCont,
      onPrimaryContainer = onPrimCont,
      secondary = sec,
      onSecondary = onSec,
      secondaryContainer = secCont,
      onSecondaryContainer = onSecCont,
      tertiary = ter,
      onTertiary = onTer,
      tertiaryContainer = terCont,
      onTertiaryContainer = onTerCont,
      background = bg,
      onBackground = onSurf,
      surface = surface,
      onSurface = onSurf,
      surfaceVariant = hslToColor(h1, 0.18f, 0.18f),
      onSurfaceVariant = onSurfVar,
      surfaceContainerLow = hslToColor(h1, 0.18f, 0.11f),
      surfaceContainer = hslToColor(h1, 0.18f, 0.15f),
      surfaceContainerHigh = hslToColor(h1, 0.18f, 0.20f),
      outline = hslToColor(h1, 0.12f, 0.48f),
      outlineVariant = hslToColor(h1, 0.16f, 0.24f),
      error = Color(0xFFF08A8A),
      onError = Color(0xFF4D1010),
      errorContainer = Color(0xFF5A1E1E),
      onErrorContainer = Color(0xFFFBE8E8)
    )
  }

  val bg = hslToColor(h1, minOf(sat1, 0.24f), 0.975f)
  val surface = Color.White
  val onSurf = ensureMinContrast(hslToColor(h1, 0.18f, 0.13f), surface, preferDark = true, 12.0)
  val onSurfVar = ensureMinContrast(hslToColor(h1, 0.14f, 0.36f), bg, preferDark = true, 5.0)

  val prim = ensureMinContrast(hslToColor(h1, sat1, 0.40f), surface, preferDark = true, 4.8)
  val primCont = hslToColor(h1, (sat1 * 0.72f).coerceIn(0.28f, 0.62f), 0.91f)
  val onPrimCont = ensureMinContrast(hslToColor(h1, sat1, 0.20f), primCont, preferDark = true, 5.2)

  val sec = ensureMinContrast(hslToColor(h2, sat2, 0.40f), surface, preferDark = true, 4.8)
  val secCont = hslToColor(h2, (sat2 * 0.72f).coerceIn(0.26f, 0.58f), 0.91f)
  val onSecCont = ensureMinContrast(hslToColor(h2, sat2, 0.20f), secCont, preferDark = true, 5.2)

  val ter = ensureMinContrast(hslToColor(h3, sat3, 0.40f), surface, preferDark = true, 4.8)
  val terCont = hslToColor(h3, (sat3 * 0.72f).coerceIn(0.24f, 0.54f), 0.91f)
  val onTerCont = ensureMinContrast(hslToColor(h3, sat3, 0.20f), terCont, preferDark = true, 5.2)

  return lightColorScheme(
    primary = prim,
    onPrimary = Color.White,
    primaryContainer = primCont,
    onPrimaryContainer = onPrimCont,
    secondary = sec,
    onSecondary = Color.White,
    secondaryContainer = secCont,
    onSecondaryContainer = onSecCont,
    tertiary = ter,
    onTertiary = Color.White,
    tertiaryContainer = terCont,
    onTertiaryContainer = onTerCont,
    background = bg,
    onBackground = onSurf,
    surface = surface,
    onSurface = onSurf,
    surfaceVariant = hslToColor(h1, 0.20f, 0.92f),
    onSurfaceVariant = onSurfVar,
    surfaceContainerLow = hslToColor(h1, 0.22f, 0.95f),
    surfaceContainer = hslToColor(h1, 0.20f, 0.93f),
    surfaceContainerHigh = hslToColor(h1, 0.20f, 0.90f),
    outline = hslToColor(h1, 0.14f, 0.50f),
    outlineVariant = hslToColor(h1, 0.18f, 0.85f),
    error = Color(0xFFB33A3A),
    onError = Color.White,
    errorContainer = Color(0xFFFBE8E8),
    onErrorContainer = Color(0xFF5E1616)
  )
}

internal fun buildCustomHeroAtmosphere(seedArgb: Int, darkTheme: Boolean): HeroAtmosphere {
  val hsl = argbToHsl(seedArgb)
  val h1 = hsl.h
  val h2 = (hsl.h + 150f) % 360f
  val sat = hsl.s.coerceIn(0.28f, 0.62f)
  return if (darkTheme) {
    HeroAtmosphere(
      top = hslToColor(h1, (sat * 0.48f).coerceIn(0.18f, 0.36f), 0.16f),
      bottom = hslToColor(h1, (sat * 0.30f).coerceIn(0.10f, 0.22f), 0.11f),
      blobA = hslToColor(h1, (sat * 0.55f).coerceIn(0.22f, 0.42f), 0.25f),
      blobB = hslToColor(h2, (sat * 0.45f).coerceIn(0.18f, 0.36f), 0.20f)
    )
  } else {
    HeroAtmosphere(
      top = hslToColor(h1, (sat * 0.78f).coerceIn(0.28f, 0.64f), 0.92f),
      bottom = hslToColor(h1, (sat * 0.42f).coerceIn(0.16f, 0.38f), 0.97f),
      blobA = hslToColor(h1, (sat * 0.78f).coerceIn(0.28f, 0.64f), 0.86f),
      blobB = hslToColor(h2, (sat * 0.65f).coerceIn(0.24f, 0.56f), 0.90f)
    )
  }
}

internal fun resolveColorScheme(
  palette: AppThemePalette,
  darkTheme: Boolean,
  customSeedArgb: Int = 0xFF9B4F78.toInt()
): ColorScheme = when (palette) {
  AppThemePalette.ROSE_POUDRE -> if (darkTheme) RosePoudreDark else RosePoudreLight
  AppThemePalette.BOTANIQUE -> if (darkTheme) BotaniqueDark else BotaniqueLight
  AppThemePalette.CORAIL_SAUGE -> if (darkTheme) CorailSaugeDark else CorailSaugeLight
  AppThemePalette.LAVANDE -> if (darkTheme) LavandeDark else LavandeLight
  AppThemePalette.OCEAN -> if (darkTheme) OceanDark else OceanLight
  AppThemePalette.PECHE_MIEL -> if (darkTheme) PecheMielDark else PecheMielLight
  AppThemePalette.CERISE_LIN -> if (darkTheme) CeriseLinDark else CeriseLinLight
  AppThemePalette.FORET_NORDIQUE -> if (darkTheme) ForetNordiqueDark else ForetNordiqueLight
  AppThemePalette.PERSONNALISEE -> buildCustomColorScheme(customSeedArgb, darkTheme)
}

internal fun resolveHeroAtmosphere(
  palette: AppThemePalette,
  darkTheme: Boolean,
  customSeedArgb: Int = 0xFF9B4F78.toInt()
): HeroAtmosphere {
  if (palette == AppThemePalette.PERSONNALISEE) {
    return buildCustomHeroAtmosphere(customSeedArgb, darkTheme)
  }
  if (darkTheme) {
    return when (palette) {
      AppThemePalette.ROSE_POUDRE -> HeroAtmosphere(Color(0xFF2E1A23), Color(0xFF20181C), Color(0xFF4E2637), Color(0xFF1E392E))
      AppThemePalette.BOTANIQUE -> HeroAtmosphere(Color(0xFF172C24), Color(0xFF151E1B), Color(0xFF204839), Color(0xFF37283D))
      AppThemePalette.CORAIL_SAUGE -> HeroAtmosphere(Color(0xFF2D1E1B), Color(0xFF1E1917), Color(0xFF4B2B26), Color(0xFF1E3A30))
      AppThemePalette.LAVANDE -> HeroAtmosphere(Color(0xFF231D34), Color(0xFF191722), Color(0xFF392D57), Color(0xFF1D3B42))
      AppThemePalette.OCEAN -> HeroAtmosphere(Color(0xFF152731), Color(0xFF151C21), Color(0xFF1D3F52), Color(0xFF452430))
      AppThemePalette.PECHE_MIEL -> HeroAtmosphere(Color(0xFF2D1E20), Color(0xFF1E1818), Color(0xFF4A2B2F), Color(0xFF1D392E))
      AppThemePalette.CERISE_LIN -> HeroAtmosphere(Color(0xFF2C191E), Color(0xFF1D1719), Color(0xFF4B232E), Color(0xFF1E382F))
      AppThemePalette.FORET_NORDIQUE -> HeroAtmosphere(Color(0xFF152926), Color(0xFF141C1B), Color(0xFF1D433D), Color(0xFF213D4D))
      AppThemePalette.PERSONNALISEE -> buildCustomHeroAtmosphere(customSeedArgb, true)
    }
  }
  return when (palette) {
    AppThemePalette.ROSE_POUDRE -> HeroAtmosphere(Color(0xFFFCE0EB), Color(0xFFFDF3F6), Color(0xFFF6BDD1), Color(0xFFDDF0E7))
    AppThemePalette.BOTANIQUE -> HeroAtmosphere(Color(0xFFD8EDE3), Color(0xFFF2F7F4), Color(0xFFBEE0D1), Color(0xFFEADDF0))
    AppThemePalette.CORAIL_SAUGE -> HeroAtmosphere(Color(0xFFFAE2DC), Color(0xFFFBF3F1), Color(0xFFF3C3BA), Color(0xFFD6EDE3))
    AppThemePalette.LAVANDE -> HeroAtmosphere(Color(0xFFEAE2F8), Color(0xFFF5F3FA), Color(0xFFD4C4F0), Color(0xFFD4ECEF))
    AppThemePalette.OCEAN -> HeroAtmosphere(Color(0xFFD7ECF6), Color(0xFFF1F7FA), Color(0xFFB7DCF0), Color(0xFFF5DDE3))
    AppThemePalette.PECHE_MIEL -> HeroAtmosphere(Color(0xFFF8E6E0), Color(0xFFFDF7F4), Color(0xFFF2CFC6), Color(0xFFDCEEE4))
    AppThemePalette.CERISE_LIN -> HeroAtmosphere(Color(0xFFF6DDE2), Color(0xFFFAF3F4), Color(0xFFECBFC9), Color(0xFFDDECE5))
    AppThemePalette.FORET_NORDIQUE -> HeroAtmosphere(Color(0xFFD7EAE4), Color(0xFFF1F7F5), Color(0xFFBADAD1), Color(0xFFDDECF4))
    AppThemePalette.PERSONNALISEE -> buildCustomHeroAtmosphere(customSeedArgb, false)
  }
}

@Composable
fun MelisseTheme(
  palette: AppThemePalette = AppThemePalette.ROSE_POUDRE,
  themeMode: ThemeModePreference = ThemeModePreference.SYSTEME,
  customSeedArgb: Int = 0xFF9B4F78.toInt(),
  darkTheme: Boolean? = null,
  content: @Composable () -> Unit
) {
  val isDark = darkTheme ?: when (themeMode) {
    ThemeModePreference.SYSTEME -> isSystemInDarkTheme()
    ThemeModePreference.CLAIR -> false
    ThemeModePreference.SOMBRE -> true
  }
  val colorScheme = resolveColorScheme(palette, isDark, customSeedArgb)
  val baseSemantic = if (isDark) DarkSmopSemanticColors else LightSmopSemanticColors
  val hero = resolveHeroAtmosphere(palette, isDark, customSeedArgb)
  val cyclePeriodColor = when (palette) {
    AppThemePalette.ROSE_POUDRE,
    AppThemePalette.PECHE_MIEL,
    AppThemePalette.CERISE_LIN,
    AppThemePalette.PERSONNALISEE -> colorScheme.primary
    else -> colorScheme.secondary
  }
  val cycleNormalColor = when (palette) {
    AppThemePalette.ROSE_POUDRE,
    AppThemePalette.PECHE_MIEL,
    AppThemePalette.CERISE_LIN,
    AppThemePalette.PERSONNALISEE -> colorScheme.secondary
    else -> colorScheme.primary
  }
  val semanticColors = baseSemantic.copy(
    cycleNormal = cycleNormalColor,
    cyclePeriod = cyclePeriodColor,
    cycleLong = when (palette) {
      AppThemePalette.BOTANIQUE,
      AppThemePalette.CORAIL_SAUGE,
      AppThemePalette.LAVANDE,
      AppThemePalette.OCEAN,
      AppThemePalette.FORET_NORDIQUE -> colorScheme.tertiary
      else -> colorScheme.tertiary
    },
    wellnessMedium = colorScheme.tertiary,
    heroTop = hero.top,
    heroBottom = hero.bottom,
    heroBlobA = hero.blobA,
    heroBlobB = hero.blobB
  )

  CompositionLocalProvider(LocalSmopColors provides semanticColors) {
    MaterialTheme(
      colorScheme = colorScheme,
      typography = MelisseTypography,
      content = content
    )
  }
}
