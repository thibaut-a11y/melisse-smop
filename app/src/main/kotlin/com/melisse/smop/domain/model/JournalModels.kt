package com.melisse.smop.domain.model

import java.time.LocalDate

enum class SymptomCategory(val label: String, val shortLabel: String) {
  CYCLE_DOULEURS("Cycle et douleurs", "Cycle"),
  METABOLIQUE_DIGESTION("Énergie et digestion", "Digestion"),
  PEAU_HORMONAL("Peau et équilibre hormonal", "Peau & moral")
}

enum class SymptomIntensity(val level: Int, val label: String) {
  LEGER(1, "Léger"),
  MODERE(2, "Modéré"),
  FORT(3, "Fort");

  companion object {
    fun fromLevel(level: Int): SymptomIntensity? = entries.firstOrNull { it.level == level }
  }
}

data class SymptomDefinition(
  val name: String,
  val category: SymptomCategory
)

object PredefinedSymptoms {
  val all: List<SymptomDefinition> = listOf(
    SymptomDefinition("Crampes pelviennes", SymptomCategory.CYCLE_DOULEURS),
    SymptomDefinition("Douleurs lombaires", SymptomCategory.CYCLE_DOULEURS),
    SymptomDefinition("Seins sensibles", SymptomCategory.CYCLE_DOULEURS),
    SymptomDefinition("Spotting", SymptomCategory.CYCLE_DOULEURS),
    SymptomDefinition("Maux de tête", SymptomCategory.CYCLE_DOULEURS),
    SymptomDefinition("Fatigue intense", SymptomCategory.METABOLIQUE_DIGESTION),
    SymptomDefinition("Coup de barre après repas", SymptomCategory.METABOLIQUE_DIGESTION),
    SymptomDefinition("Fringales sucrées", SymptomCategory.METABOLIQUE_DIGESTION),
    SymptomDefinition("Ballonnements", SymptomCategory.METABOLIQUE_DIGESTION),
    SymptomDefinition("Troubles digestifs", SymptomCategory.METABOLIQUE_DIGESTION),
    SymptomDefinition("Acné / poussée", SymptomCategory.PEAU_HORMONAL),
    SymptomDefinition("Peau ou cheveux gras", SymptomCategory.PEAU_HORMONAL),
    SymptomDefinition("Chute de cheveux", SymptomCategory.PEAU_HORMONAL),
    SymptomDefinition("Pilosité accrue", SymptomCategory.PEAU_HORMONAL),
    SymptomDefinition("Anxiété / irritabilité", SymptomCategory.PEAU_HORMONAL),
    SymptomDefinition("Brouillard mental", SymptomCategory.PEAU_HORMONAL),
    SymptomDefinition("Réveils nocturnes", SymptomCategory.PEAU_HORMONAL)
  )
}

data class DailyCheckIn(
  val date: LocalDate,
  val stress: Int = 3,
  val mood: Int = 3,
  val energy: Int = 3,
  val sleep: Int = 3,
  val symptoms: Map<String, Int> = emptyMap(),
  val note: String = ""
)
