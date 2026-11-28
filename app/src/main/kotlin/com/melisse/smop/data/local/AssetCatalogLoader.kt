package com.melisse.smop.data.local

import android.content.Context
import com.melisse.smop.domain.model.FoodItem
import com.melisse.smop.domain.model.RecipeItem
import kotlinx.serialization.json.Json

object AssetCatalogLoader {
  private val json = Json { ignoreUnknownKeys = true }

  fun loadFoods(context: Context): List<FoodItem> =
    context.assets.open("foods_smop_fr.json").bufferedReader().use { reader ->
      json.decodeFromString<List<FoodItem>>(reader.readText())
    }

  fun loadRecipes(context: Context): List<RecipeItem> =
    context.assets.open("recipes_smop_fr.json").bufferedReader().use { reader ->
      json.decodeFromString<List<RecipeItem>>(reader.readText())
    }
}
