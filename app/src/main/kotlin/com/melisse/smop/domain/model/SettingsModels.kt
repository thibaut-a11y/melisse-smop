package com.melisse.smop.domain.model

enum class AppThemePalette(
  val title: String,
  val subtitle: String
) {
  ROSE_POUDRE("Rose Poudré", "Pétale doux et sauge fraîche"),
  BOTANIQUE("Botanique", "Eucalyptus et prune minérale"),
  CORAIL_SAUGE("Corail et Sauge", "Terracotta douce et sauge"),
  LAVANDE("Brume Lavande", "Lavande velours et sarcelle"),
  OCEAN("Océan Minéral", "Bleu pétrole et framboise"),
  PECHE_MIEL("Pêche et Miel", "Abricot doux et feuille d'olive"),
  CERISE_LIN("Cerise et Lin", "Bordeaux doux et lin chaud"),
  FORET_NORDIQUE("Forêt Nordique", "Pin profond et cuivre doux")
}

enum class ThemeModePreference(val label: String) {
  SYSTEME("Système"),
  CLAIR("Clair"),
  SOMBRE("Sombre")
}

data class AppSettings(
  val palette: AppThemePalette = AppThemePalette.ROSE_POUDRE,
  val themeMode: ThemeModePreference = ThemeModePreference.SYSTEME,
  val minNormalCycleDays: Int = 21,
  val maxNormalCycleDays: Int = 35
)
