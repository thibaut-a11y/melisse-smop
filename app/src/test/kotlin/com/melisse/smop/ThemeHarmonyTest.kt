package com.melisse.smop

import androidx.compose.ui.graphics.Color
import com.melisse.smop.domain.model.AppThemePalette
import com.melisse.smop.ui.theme.CuratedSeedColors
import com.melisse.smop.ui.theme.buildCustomColorScheme
import com.melisse.smop.ui.theme.contrastRatio
import com.melisse.smop.ui.theme.palettePreviewSwatches
import org.junit.Assert.assertTrue
import org.junit.Test

class ThemeHarmonyTest {

  @Test
  fun `custom palette maintains WCAG AA contrast across all curated colors and light-dark modes`() {
    val testSeeds = CuratedSeedColors.map { it.second } + listOf(
      0xFFFFFF00.toInt(), // jaune vif extrême
      0xFF00FFFF.toInt(), // cyan vif extrême
      0xFF101010.toInt() // neutre sombre
    )

    testSeeds.forEach { seed ->
      listOf(false, true).forEach { isDark ->
        val scheme = buildCustomColorScheme(seed, darkTheme = isDark)
        val primaryOnSurface = contrastRatio(scheme.primary, scheme.surface)
        val onPrimaryContrast = contrastRatio(scheme.onPrimary, scheme.primary)
        val containerContrast = contrastRatio(scheme.onPrimaryContainer, scheme.primaryContainer)
        val textContrast = contrastRatio(scheme.onSurface, scheme.surface)
        val secondaryContrast = contrastRatio(scheme.onSecondaryContainer, scheme.secondaryContainer)

        assertTrue("primary on surface failed for seed=$seed dark=$isDark ($primaryOnSurface)", primaryOnSurface >= 4.5)
        assertTrue("onPrimary on primary failed for seed=$seed dark=$isDark ($onPrimaryContrast)", onPrimaryContrast >= 4.5)
        assertTrue("onPrimaryContainer failed for seed=$seed dark=$isDark ($containerContrast)", containerContrast >= 4.5)
        assertTrue("onSurface failed for seed=$seed dark=$isDark ($textContrast)", textContrast >= 7.0)
        assertTrue("secondaryContainer failed for seed=$seed dark=$isDark ($secondaryContrast)", secondaryContrast >= 4.5)
      }
    }
  }

  @Test
  fun `palette swatches work for every enum palette including custom`() {
    AppThemePalette.entries.forEach { palette ->
      val swatches = palettePreviewSwatches(palette, 0xFF3E755B.toInt())
      assertTrue(swatches.primary != Color.Unspecified)
      assertTrue(swatches.hero != Color.Unspecified)
    }
  }
}
