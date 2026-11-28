package com.melisse.smop.domain.model

import kotlinx.serialization.Serializable

@Serializable
enum class MealType(val label: String, val shortLabel: String) {
  PETIT_DEJEUNER("Petit-déjeuner", "Petit-déj"),
  DEJEUNER("Déjeuner", "Déjeuner"),
  COLLATION("Collation", "Collation"),
  DINER("Dîner", "Dîner")
}

@Serializable
data class RecipeItem(
  val id: String,
  val title: String,
  val mealType: MealType,
  val prepMinutes: Int,
  val kcalApprox: Int,
  val proteinG: Int,
  val fiberG: Int,
  val carbsG: Int,
  val glycemicLabel: String,
  val smopScore: Int,
  val tags: List<String>,
  val whySmop: String,
  val plateOrderTip: String,
  val ingredients: List<String>,
  val steps: List<String>,
  val isCustom: Boolean = false
)
