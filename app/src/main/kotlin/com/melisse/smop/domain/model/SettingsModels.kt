package com.melisse.smop.domain.model

enum class AppThemePalette(
  val title: String,
  val subtitle: String
) {
  BOTANIQUE("Botanique", "Eucalyptus et prune minérale"),
  CORAIL_SAUGE("Corail et Sauge", "Corail doux et sauge fraîche"),
  LAVANDE("Brume Lavande", "Lavande profonde et sarcelle"),
  OCEAN("Océan Minéral", "Bleu pétrole et framboise douce")
}

enum class ThemeModePreference(val label: String) {
  SYSTEME("Système"),
  CLAIR("Clair"),
  SOMBRE("Sombre")
}

data class AppSettings(
  val palette: AppThemePalette = AppThemePalette.BOTANIQUE,
  val themeMode: ThemeModePreference = ThemeModePreference.SYSTEME,
  val minNormalCycleDays: Int = 21,
  val maxNormalCycleDays: Int = 35
)
