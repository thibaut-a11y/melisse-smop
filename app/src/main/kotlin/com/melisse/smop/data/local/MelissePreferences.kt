package com.melisse.smop.data.local

import android.content.Context
import com.melisse.smop.domain.model.AppSettings
import com.melisse.smop.domain.model.AppThemePalette
import com.melisse.smop.domain.model.ThemeModePreference

class MelissePreferences(context: Context) {
  private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

  fun load(): AppSettings {
    val paletteName = prefs.getString(KEY_PALETTE, AppThemePalette.ROSE_POUDRE.name)
    val modeName = prefs.getString(KEY_THEME_MODE, ThemeModePreference.SYSTEME.name)
    val palette = runCatching { AppThemePalette.valueOf(paletteName ?: "") }
      .getOrDefault(AppThemePalette.ROSE_POUDRE)
    val mode = runCatching { ThemeModePreference.valueOf(modeName ?: "") }
      .getOrDefault(ThemeModePreference.SYSTEME)
    val minDays = prefs.getInt(KEY_MIN_CYCLE_DAYS, 21).coerceIn(14, 28)
    val maxDays = prefs.getInt(KEY_MAX_CYCLE_DAYS, 35).coerceIn(minDays + 3, 60)
    val customSeedArgb = prefs.getInt(KEY_CUSTOM_SEED_ARGB, 0xFF9B4F78.toInt())
    return AppSettings(
      palette = palette,
      themeMode = mode,
      minNormalCycleDays = minDays,
      maxNormalCycleDays = maxDays,
      customSeedArgb = customSeedArgb
    )
  }

  fun save(settings: AppSettings) {
    prefs.edit()
      .putString(KEY_PALETTE, settings.palette.name)
      .putString(KEY_THEME_MODE, settings.themeMode.name)
      .putInt(KEY_MIN_CYCLE_DAYS, settings.minNormalCycleDays)
      .putInt(KEY_MAX_CYCLE_DAYS, settings.maxNormalCycleDays)
      .putInt(KEY_CUSTOM_SEED_ARGB, settings.customSeedArgb)
      .apply()
  }

  companion object {
    private const val PREFS_NAME = "melisse_prefs"
    private const val KEY_PALETTE = "palette"
    private const val KEY_THEME_MODE = "theme_mode"
    private const val KEY_MIN_CYCLE_DAYS = "min_cycle_days"
    private const val KEY_MAX_CYCLE_DAYS = "max_cycle_days"
    private const val KEY_CUSTOM_SEED_ARGB = "custom_seed_argb"
  }
}
