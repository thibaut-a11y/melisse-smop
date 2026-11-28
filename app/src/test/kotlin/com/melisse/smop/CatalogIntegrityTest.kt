package com.melisse.smop

import com.melisse.smop.domain.logic.FrenchTextSearch
import com.melisse.smop.domain.model.FoodItem
import com.melisse.smop.domain.model.RecipeItem
import kotlinx.serialization.json.Json
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class CatalogIntegrityTest {
  private val json = Json { ignoreUnknownKeys = true }

  private fun assetFile(name: String): File {
    val candidates = listOf(
      File("src/main/assets/$name"),
      File("app/src/main/assets/$name")
    )
    return candidates.firstOrNull { it.exists() }
      ?: error("Asset $name not found in working dir ${File(".").absolutePath}")
  }

  @Test
  fun `embedded food and recipe catalogs are valid and cross-linked`() {
    val foodsText = assetFile("foods_smop_fr.json").readText(Charsets.UTF_8)
    val recipesText = assetFile("recipes_smop_fr.json").readText(Charsets.UTF_8)

    val foods = json.decodeFromString<List<FoodItem>>(foodsText)
    val recipes = json.decodeFromString<List<RecipeItem>>(recipesText)

    assertTrue("Expected at least 90 foods, got ${foods.size}", foods.size >= 90)
    assertTrue("Expected at least 20 recipes, got ${recipes.size}", recipes.size >= 20)

    val foodIds = foods.map { it.id }.toSet()
    assertEqualsSize(foods.size, foodIds.size)

    foods.forEach { food ->
      assertTrue(food.smopScore in 0..100)
      assertTrue(food.glycemicIndex in 0..110)
      food.betterAlternativeIds.forEach { altId ->
        assertTrue("Missing alternative id $altId in ${food.id}", foodIds.contains(altId))
      }
    }

    val emojiRegex = Regex("[\\u2600-\\u27BF]|\\uD83C[\\uDF00-\\uDFFF]|\\uD83D[\\uDC00-\\uDE4F\\uDE80-\\uDEFF]|\\uD83E[\\uDD00-\\uDDFF]")
    assertFalse("Foods JSON must contain no emojis", emojiRegex.containsMatchIn(foodsText))
    assertFalse("Recipes JSON must contain no emojis", emojiRegex.containsMatchIn(recipesText))

    // Accent-insensitive French search check
    assertTrue(FrenchTextSearch.matches("Œuf entier cuit", "oeuf"))
    assertTrue(FrenchTextSearch.matches("Épinards frais ou poêlés", "epinards"))
  }

  private fun assertEqualsSize(expected: Int, actual: Int) {
    assertTrue("Duplicate IDs found ($actual unique out of $expected)", expected == actual)
  }
}
