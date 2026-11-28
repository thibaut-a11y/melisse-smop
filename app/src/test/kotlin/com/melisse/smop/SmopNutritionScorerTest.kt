package com.melisse.smop

import com.melisse.smop.domain.logic.RawProductInput
import com.melisse.smop.domain.logic.SmopNutritionScorer
import com.melisse.smop.domain.model.SmopVerdict
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SmopNutritionScorerTest {

  @Test
  fun `ultra processed sugary spread scores low with flagged ingredients`() {
    val input = RawProductInput(
      barcode = "3017624010701",
      name = "Pâte à tartiner noisettes",
      brand = "TestBrand",
      imageUrl = null,
      nutriscoreGrade = "e",
      novaGroup = 4,
      kcal = 539.0,
      carbs = 57.5,
      sugars = 56.3,
      fiber = 1.5,
      protein = 6.3,
      fat = 30.9,
      saturatedFat = 10.6,
      salt = 0.1,
      ingredientsText = "Sucre, huile de palme, noisettes 13%, lait écrémé en poudre, cacao maigre, émulsifiant lécithine, vanilline",
      additivesTags = listOf("en:e322"),
      categoriesTags = listOf("en:sweet-spreads")
    )

    val result = SmopNutritionScorer.score(input)
    assertTrue("Expected score < 35, got ${result.smopScore}", result.smopScore < 35)
    assertEquals(SmopVerdict.A_LIMITER, result.verdict)
    assertTrue(result.flaggedIngredients.any { it.contains("palme", ignoreCase = true) })
    assertTrue(result.additives.contains("E322"))
  }

  @Test
  fun `plain whole oats score high for SMOP`() {
    val input = RawProductInput(
      barcode = "3564706624467",
      name = "Flocons d'avoine complets",
      brand = "Marque Repère",
      imageUrl = null,
      nutriscoreGrade = "a",
      novaGroup = 1,
      kcal = 370.0,
      carbs = 58.7,
      sugars = 1.2,
      fiber = 10.6,
      protein = 13.5,
      fat = 7.0,
      saturatedFat = 1.2,
      salt = 0.01,
      ingredientsText = "Flocons d'avoine complets 100%",
      additivesTags = emptyList(),
      categoriesTags = listOf("en:oat-flakes")
    )

    val result = SmopNutritionScorer.score(input)
    assertTrue("Expected score >= 85, got ${result.smopScore}", result.smopScore >= 85)
    assertEquals(SmopVerdict.TRES_ADAPTE, result.verdict)
  }

  @Test
  fun `sweetened beverage applies stricter sugar penalty`() {
    val input = RawProductInput(
      barcode = "5449000000996",
      name = "Soda cola",
      brand = "TestCola",
      imageUrl = null,
      nutriscoreGrade = "e",
      novaGroup = 4,
      kcal = 42.0,
      carbs = 10.6,
      sugars = 10.6,
      fiber = 0.0,
      protein = 0.0,
      fat = 0.0,
      saturatedFat = 0.0,
      salt = 0.0,
      ingredientsText = "Eau gazéifiée, sucre, sirop de glucose-fructose, colorant E150d, acide phosphorique",
      additivesTags = listOf("en:e150d", "en:e338"),
      categoriesTags = listOf("en:beverages", "en:sodas")
    )

    val result = SmopNutritionScorer.score(input)
    assertTrue("Expected low beverage score, got ${result.smopScore}", result.smopScore <= 30)
    assertEquals(SmopVerdict.A_LIMITER, result.verdict)
  }

  @Test
  fun `missing fields handled gracefully without crash`() {
    val input = RawProductInput(
      barcode = "12345678",
      name = "",
      brand = "",
      imageUrl = null,
      nutriscoreGrade = null,
      novaGroup = null,
      kcal = null,
      carbs = null,
      sugars = null,
      fiber = null,
      protein = null,
      fat = null,
      saturatedFat = null,
      salt = null,
      ingredientsText = null,
      additivesTags = emptyList(),
      categoriesTags = emptyList()
    )

    val result = SmopNutritionScorer.score(input)
    assertTrue(result.smopScore in 0..100)
    assertTrue(result.name.contains("12345678"))
  }
}
