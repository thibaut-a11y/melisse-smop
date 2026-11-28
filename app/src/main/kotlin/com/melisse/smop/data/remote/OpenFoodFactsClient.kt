package com.melisse.smop.data.remote

import com.melisse.smop.domain.logic.RawProductInput
import com.melisse.smop.domain.logic.SmopNutritionScorer
import com.melisse.smop.domain.model.OffSearchHit
import com.melisse.smop.domain.model.ScannedProduct
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.doubleOrNull
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonObject
import okhttp3.OkHttpClient
import okhttp3.Request
import java.net.URLEncoder
import java.nio.charset.StandardCharsets
import java.util.Locale
import java.util.concurrent.TimeUnit

class OpenFoodFactsClient {
  private val client = OkHttpClient.Builder()
    .connectTimeout(12, TimeUnit.SECONDS)
    .readTimeout(12, TimeUnit.SECONDS)
    .build()

  private val json = Json { ignoreUnknownKeys = true }

  suspend fun fetchProductByBarcode(rawBarcode: String): Result<ScannedProduct?> = withContext(Dispatchers.IO) {
    val barcode = rawBarcode.trim().filter { it.isDigit() }
    if (barcode.isEmpty()) {
      return@withContext Result.failure(IllegalArgumentException("Code-barres invalide."))
    }

    val fields = listOf(
      "code",
      "product_name",
      "product_name_fr",
      "brands",
      "image_front_small_url",
      "nutriscore_grade",
      "nova_group",
      "ingredients_text_fr",
      "ingredients_text",
      "additives_tags",
      "nutriments",
      "categories_tags"
    ).joinToString(",")

    val hosts = listOf("fr.openfoodfacts.org", "world.openfoodfacts.org")
    var lastError: Throwable? = null

    for (host in hosts) {
      val url = "https://$host/api/v2/product/$barcode.json?fields=$fields"
      val attempt = runCatching { executeGet(url) }
      if (attempt.isFailure) {
        lastError = attempt.exceptionOrNull()
        continue
      }
      val body = attempt.getOrThrow() ?: continue
      val root = json.parseToJsonElement(body).jsonObject
      val status = root["status"]?.asPrimitive()?.intOrNull ?: 0
      val productObj = root["product"] as? JsonObject ?: continue
      if (status != 1 && productObj.isEmpty()) continue

      val parsed = parseProductJson(barcode, productObj)
      return@withContext Result.success(parsed)
    }

    if (lastError != null) {
      Result.failure(lastError)
    } else {
      Result.success(null)
    }
  }

  suspend fun searchProducts(query: String): Result<List<OffSearchHit>> = withContext(Dispatchers.IO) {
    val cleanQuery = query.trim()
    if (cleanQuery.length < 2) return@withContext Result.success(emptyList())

    runCatching {
      val encoded = URLEncoder.encode(cleanQuery, StandardCharsets.UTF_8.name())
      val url = "https://search.openfoodfacts.org/search?q=$encoded&page_size=14&langs=fr&fields=code,product_name,brands,nutriscore_grade,nova_group"
      val body = executeGet(url) ?: return@runCatching emptyList()
      val root = json.parseToJsonElement(body).jsonObject
      val hits = root["hits"] as? JsonArray ?: return@runCatching emptyList()

      hits.mapNotNull { elem ->
        val obj = elem as? JsonObject ?: return@mapNotNull null
        val code = obj["code"]?.asStringOrNull()?.takeIf { it.isNotBlank() } ?: return@mapNotNull null
        val name = extractSearchProductName(obj["product_name"]) ?: "Produit $code"
        val brand = extractBrandsText(obj["brands"])
        val nutriscore = obj["nutriscore_grade"]?.asStringOrNull()
          ?.lowercase(Locale.ROOT)
          ?.takeIf { it in listOf("a", "b", "c", "d", "e") }
        val nova = obj["nova_group"]?.asPrimitive()?.intOrNull?.takeIf { it in 1..4 }
        OffSearchHit(
          code = code,
          name = name,
          brand = brand,
          nutriscoreGrade = nutriscore,
          novaGroup = nova
        )
      }
    }
  }

  private fun executeGet(url: String): String? {
    val request = Request.Builder()
      .url(url)
      .header("User-Agent", USER_AGENT)
      .get()
      .build()

    client.newCall(request).execute().use { response ->
      if (response.code == 404) return null
      if (!response.isSuccessful) {
        throw IllegalStateException("Erreur serveur Open Food Facts (${response.code})")
      }
      return response.body?.string()
    }
  }

  private fun parseProductJson(barcode: String, obj: JsonObject): ScannedProduct {
    val name = obj["product_name_fr"]?.asStringOrNull()?.takeIf { it.isNotBlank() }
      ?: obj["product_name"]?.asStringOrNull()?.takeIf { it.isNotBlank() }
      ?: "Produit $barcode"
    val brand = obj["brands"]?.asStringOrNull()?.takeIf { it.isNotBlank() } ?: "Marque non renseignée"
    val imageUrl = obj["image_front_small_url"]?.asStringOrNull()?.takeIf { it.isNotBlank() }
    val nutriscore = obj["nutriscore_grade"]?.asStringOrNull()?.takeIf { it.isNotBlank() }
    val nova = obj["nova_group"]?.asPrimitive()?.intOrNull
    val ingredients = obj["ingredients_text_fr"]?.asStringOrNull()?.takeIf { it.isNotBlank() }
      ?: obj["ingredients_text"]?.asStringOrNull()?.takeIf { it.isNotBlank() }

    val additives = (obj["additives_tags"] as? JsonArray)
      ?.mapNotNull { it.asStringOrNull() }
      ?: emptyList()

    val categories = (obj["categories_tags"] as? JsonArray)
      ?.mapNotNull { it.asStringOrNull() }
      ?: emptyList()

    val nutriments = obj["nutriments"] as? JsonObject

    fun nutriment(vararg keys: String): Double? {
      if (nutriments == null) return null
      for (k in keys) {
        val v = nutriments[k]?.asDoubleFlexible()
        if (v != null) return v
      }
      return null
    }

    val raw = RawProductInput(
      barcode = barcode,
      name = name,
      brand = brand,
      imageUrl = imageUrl,
      nutriscoreGrade = nutriscore,
      novaGroup = nova,
      kcal = nutriment("energy-kcal_100g", "energy-kcal_value", "energy-kcal"),
      carbs = nutriment("carbohydrates_100g", "carbohydrates_value", "carbohydrates"),
      sugars = nutriment("sugars_100g", "sugars_value", "sugars"),
      fiber = nutriment("fiber_100g", "fiber_value", "fiber"),
      protein = nutriment("proteins_100g", "proteins_value", "proteins"),
      fat = nutriment("fat_100g", "fat_value", "fat"),
      saturatedFat = nutriment("saturated-fat_100g", "saturated-fat_value", "saturated-fat"),
      salt = nutriment("salt_100g", "salt_value", "salt"),
      ingredientsText = ingredients,
      additivesTags = additives,
      categoriesTags = categories
    )
    return SmopNutritionScorer.score(raw)
  }

  private fun extractSearchProductName(elem: JsonElement?): String? = when (elem) {
    is JsonPrimitive -> elem.contentOrNull?.takeIf { it.isNotBlank() }
    is JsonObject -> elem["fr"]?.asStringOrNull() ?: elem.values.firstOrNull()?.asStringOrNull()
    else -> null
  }

  private fun extractBrandsText(elem: JsonElement?): String {
    val rawList = when (elem) {
      is JsonPrimitive -> listOfNotNull(elem.contentOrNull)
      is JsonArray -> elem.mapNotNull { it.asStringOrNull() }
      else -> emptyList()
    }
    val cleaned = rawList
      .map { tag ->
        tag.substringAfter(':')
          .replace('-', ' ')
          .trim()
          .replaceFirstChar { ch -> if (ch.isLowerCase()) ch.titlecase(Locale.FRANCE) else ch.toString() }
      }
      .filter { it.isNotBlank() }
    return if (cleaned.isEmpty()) "Marque inconnue" else cleaned.joinToString(", ")
  }

  private fun JsonElement.asPrimitive(): JsonPrimitive? = this as? JsonPrimitive

  private fun JsonElement.asStringOrNull(): String? = (this as? JsonPrimitive)?.contentOrNull

  private fun JsonElement.asDoubleFlexible(): Double? {
    val p = this as? JsonPrimitive ?: return null
    return p.doubleOrNull ?: p.contentOrNull?.toDoubleOrNull()
  }

  companion object {
    private const val USER_AGENT = "MelisseSMOP/1.0 (Android; https://github.com/thibaut-a11y/melisse-smop)"
  }
}
