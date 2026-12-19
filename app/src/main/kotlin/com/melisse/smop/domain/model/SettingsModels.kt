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
  PECHE_MIEL("Pêche et Miel", "Pétale champagne et feuille d'olive"),
  CERISE_LIN("Cerise et Lin", "Bordeaux doux et lin chaud"),
  FORET_NORDIQUE("Forêt Nordique", "Pin profond et sarcelle douce"),
  PERSONNALISEE("Ma palette", "Créée depuis votre couleur")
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
  val maxNormalCycleDays: Int = 35,
  val customSeedArgb: Int = 0xFF9B4F78.toInt(),
  val dailyReminderEnabled: Boolean = true,
  val dailyReminderHour: Int = 20,
  val dailyReminderMinute: Int = 0
)
