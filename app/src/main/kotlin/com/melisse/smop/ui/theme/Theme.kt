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

private fun resolveColorScheme(palette: AppThemePalette, darkTheme: Boolean): ColorScheme = when (palette) {
  AppThemePalette.BOTANIQUE -> if (darkTheme) BotaniqueDark else BotaniqueLight
  AppThemePalette.CORAIL_SAUGE -> if (darkTheme) CorailSaugeDark else CorailSaugeLight
  AppThemePalette.LAVANDE -> if (darkTheme) LavandeDark else LavandeLight
  AppThemePalette.OCEAN -> if (darkTheme) OceanDark else OceanLight
}

@Composable
fun MelisseTheme(
  palette: AppThemePalette = AppThemePalette.BOTANIQUE,
  themeMode: ThemeModePreference = ThemeModePreference.SYSTEME,
  darkTheme: Boolean? = null,
  content: @Composable () -> Unit
) {
  val isDark = darkTheme ?: when (themeMode) {
    ThemeModePreference.SYSTEME -> isSystemInDarkTheme()
    ThemeModePreference.CLAIR -> false
    ThemeModePreference.SOMBRE -> true
  }
  val colorScheme = resolveColorScheme(palette, isDark)
  val baseSemantic = if (isDark) DarkSmopSemanticColors else LightSmopSemanticColors
  val semanticColors = baseSemantic.copy(
    cycleNormal = colorScheme.primary,
    cycleLong = colorScheme.secondary,
    wellnessGood = colorScheme.primary,
    wellnessMedium = colorScheme.tertiary
  )

  CompositionLocalProvider(LocalSmopColors provides semanticColors) {
    MaterialTheme(
      colorScheme = colorScheme,
      typography = MelisseTypography,
      content = content
    )
  }
}
