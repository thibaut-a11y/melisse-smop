package com.melisse.smop.domain.model

import kotlinx.serialization.Serializable

@Serializable
enum class SmopVerdict(val label: String, val summary: String) {
  TRES_ADAPTE("Très adapté SMOP", "Soutient la stabilité glycémique"),
  ADAPTE("Adapté", "Bon équilibre nutritionnel global"),
  A_EQUILIBRER("À équilibrer", "À associer à des fibres ou protéines"),
  A_LIMITER("À limiter", "Impact glycémique ou transformation élevé")
}

@Serializable
enum class GlycemicCategory(val label: String) {
  NEGLIGEABLE("IG quasi nul"),
  BAS("IG bas (<= 55)"),
  MODERE("IG modéré (56-69)"),
  ELEVE("IG élevé (>= 70)")
}

@Serializable
data class FoodItem(
  val id: String,
  val name: String,
  val category: String,
  val servingLabel: String,
  val kcal: Double,
  val carbs: Double,
  val sugars: Double,
  val fiber: Double,
  val protein: Double,
  val fat: Double,
  val glycemicIndex: Int,
  val glycemicLoad: Double,
  val smopScore: Int,
  val verdict: SmopVerdict,
  val antiInflammatory: Boolean,
  val smopExplanation: String,
  val pairingTip: String,
  val betterAlternativeIds: List<String> = emptyList()
)

enum class ReasonImpact {
  POSITIF,
  NEUTRE,
  VIGILANCE,
  NEGATIF
}

data class ScoreReason(
  val label: String,
  val detail: String,
  val impact: ReasonImpact
)

data class ScannedProduct(
  val barcode: String,
  val name: String,
  val brand: String,
  val imageUrl: String?,
  val nutriscoreGrade: String?,
  val novaGroup: Int?,
  val kcal: Double?,
  val carbs: Double?,
  val sugars: Double?,
  val fiber: Double?,
  val protein: Double?,
  val fat: Double?,
  val saturatedFat: Double?,
  val salt: Double?,
  val ingredientsText: String?,
  val additives: List<String>,
  val flaggedIngredients: List<String>,
  val smopScore: Int,
  val verdict: SmopVerdict,
  val glycemicEstimate: String,
  val reasons: List<ScoreReason>,
  val pairingAdvice: String,
  val scannedAtEpochMs: Long
)

data class OffSearchHit(
  val code: String,
  val name: String,
  val brand: String,
  val nutriscoreGrade: String?,
  val novaGroup: Int?
)
