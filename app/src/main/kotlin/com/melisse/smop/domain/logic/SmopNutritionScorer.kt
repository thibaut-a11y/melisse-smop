package com.melisse.smop.domain.logic

import com.melisse.smop.domain.model.ReasonImpact
import com.melisse.smop.domain.model.ScannedProduct
import com.melisse.smop.domain.model.ScoreReason
import com.melisse.smop.domain.model.SmopVerdict
import java.util.Locale
import kotlin.math.roundToInt

data class RawProductInput(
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
  val additivesTags: List<String>,
  val categoriesTags: List<String>
)

object SmopNutritionScorer {

  private val hiddenSugarTerms = listOf(
    "sirop de glucose",
    "sirop de fructose",
    "glucose-fructose",
    "fructose-glucose",
    "dextrose",
    "maltodextrine",
    "sucre inverti",
    "saccharose",
    "corn syrup",
    "invert sugar",
    "sirop de mais",
    "sirop de riz",
    "jus concentre"
  )

  private val wholeGrainQualifiers = listOf(
    "complete",
    "completes",
    "complet",
    "integrale",
    "integral",
    "t110",
    "t130",
    "t150",
    "whole",
    "sarrasin",
    "epautre",
    "seigle",
    "avoine",
    "pois chiche"
  )

  private val beverageCategoryHints = listOf(
    "beverage",
    "boisson",
    "juice",
    "jus",
    "soda",
    "nectar",
    "smoothie",
    "tea",
    "the",
    "lait",
    "milk",
    "drink"
  )

  fun score(input: RawProductInput, scannedAtEpochMs: Long = System.currentTimeMillis()): ScannedProduct {
    var score = 75
    val reasons = mutableListOf<ScoreReason>()
    val flaggedIngredients = mutableListOf<String>()

    val isBeverage = input.categoriesTags.any { tag ->
      val lower = tag.lowercase(Locale.ROOT)
      beverageCategoryHints.any { hint -> lower.contains(hint) }
    }
    val sugarFactor = if (isBeverage) 0.5 else 1.0

    val sugars = input.sugars
    if (sugars != null) {
      when {
        sugars <= 3.0 * sugarFactor -> {
          score += 10
          reasons += ScoreReason(
            label = "Très pauvre en sucres",
            detail = String.format(Locale.FRANCE, "%.1f g / 100 g : limite les pics d'insuline.", sugars),
            impact = ReasonImpact.POSITIF
          )
        }
        sugars <= 5.0 * sugarFactor -> {
          score += 5
          reasons += ScoreReason(
            label = "Faible teneur en sucres",
            detail = String.format(Locale.FRANCE, "%.1f g / 100 g.", sugars),
            impact = ReasonImpact.POSITIF
          )
        }
        sugars <= 10.0 * sugarFactor -> {
          score -= 5
          reasons += ScoreReason(
            label = "Sucres modérés",
            detail = String.format(Locale.FRANCE, "%.1f g / 100 g : attention aux portions.", sugars),
            impact = ReasonImpact.VIGILANCE
          )
        }
        sugars <= 20.0 * sugarFactor -> {
          score -= 18
          reasons += ScoreReason(
            label = "Teneur en sucres élevée",
            detail = String.format(Locale.FRANCE, "%.1f g / 100 g : favorise un pic glycémique.", sugars),
            impact = ReasonImpact.NEGATIF
          )
        }
        else -> {
          score -= 32
          reasons += ScoreReason(
            label = "Très riche en sucres",
            detail = String.format(Locale.FRANCE, "%.1f g / 100 g : fort impact sur la glycémie.", sugars),
            impact = ReasonImpact.NEGATIF
          )
        }
      }
    }

    val fiber = input.fiber
    val carbs = input.carbs
    if (fiber != null) {
      when {
        fiber >= 6.0 -> {
          score += 12
          reasons += ScoreReason(
            label = "Riche en fibres",
            detail = String.format(Locale.FRANCE, "%.1f g / 100 g : ralentit l'absorption du glucose.", fiber),
            impact = ReasonImpact.POSITIF
          )
        }
        fiber >= 3.0 -> {
          score += 6
          reasons += ScoreReason(
            label = "Source de fibres",
            detail = String.format(Locale.FRANCE, "%.1f g / 100 g.", fiber),
            impact = ReasonImpact.POSITIF
          )
        }
        carbs != null && carbs > 25.0 && fiber < 2.0 -> {
          score -= 10
          reasons += ScoreReason(
            label = "Glucides sans fibres",
            detail = String.format(
              Locale.FRANCE,
              "%.1f g de glucides pour seulement %.1f g de fibres.",
              carbs,
              fiber
            ),
            impact = ReasonImpact.NEGATIF
          )
        }
      }
    } else if (carbs != null && carbs > 35.0 && (sugars == null || sugars < 15.0)) {
      reasons += ScoreReason(
        label = "Glucides importants",
        detail = String.format(Locale.FRANCE, "%.1f g / 100 g (fibres non renseignées).", carbs),
        impact = ReasonImpact.VIGILANCE
      )
    }

    val protein = input.protein
    if (protein != null) {
      when {
        protein >= 12.0 -> {
          score += 10
          reasons += ScoreReason(
            label = "Bon apport en protéines",
            detail = String.format(Locale.FRANCE, "%.1f g / 100 g : favorise la satiété.", protein),
            impact = ReasonImpact.POSITIF
          )
        }
        protein >= 6.0 -> {
          score += 4
          reasons += ScoreReason(
            label = "Apport protéique utile",
            detail = String.format(Locale.FRANCE, "%.1f g / 100 g.", protein),
            impact = ReasonImpact.POSITIF
          )
        }
      }
    }

    when (input.novaGroup) {
      1 -> {
        score += 10
        reasons += ScoreReason(
          label = "NOVA 1 : aliment peu ou pas transformé",
          detail = "Matrice alimentaire préservée.",
          impact = ReasonImpact.POSITIF
        )
      }
      2 -> {
        score += 2
        reasons += ScoreReason(
          label = "NOVA 2 : ingrédient culinaire",
          detail = "Produit simple de base.",
          impact = ReasonImpact.NEUTRE
        )
      }
      3 -> {
        score -= 4
        reasons += ScoreReason(
          label = "NOVA 3 : aliment transformé",
          detail = "Transformation modérée.",
          impact = ReasonImpact.VIGILANCE
        )
      }
      4 -> {
        score -= 16
        reasons += ScoreReason(
          label = "NOVA 4 : produit ultra-transformé",
          detail = "Moins favorable sur le plan inflammatoire et métabolique.",
          impact = ReasonImpact.NEGATIF
        )
      }
    }

    val saturatedFat = input.saturatedFat
    if (saturatedFat != null) {
      when {
        saturatedFat > 10.0 -> {
          score -= 8
          reasons += ScoreReason(
            label = "Graisses saturées élevées",
            detail = String.format(Locale.FRANCE, "%.1f g / 100 g.", saturatedFat),
            impact = ReasonImpact.VIGILANCE
          )
        }
        saturatedFat > 5.0 -> {
          score -= 3
        }
      }
    }

    val normalizedNutriscore = input.nutriscoreGrade?.lowercase(Locale.ROOT)?.trim()
    when (normalizedNutriscore) {
      "a" -> score += 6
      "b" -> score += 2
      "d" -> score -= 5
      "e" -> score -= 10
    }

    val normalizedIngredients = FrenchTextSearch.normalize(input.ingredientsText.orEmpty())
    if (normalizedIngredients.isNotBlank()) {
      val detectedSugars = hiddenSugarTerms.filter { normalizedIngredients.contains(it) }
      if (detectedSugars.isNotEmpty()) {
        score -= 8
        flaggedIngredients += "Sucres ajoutés / sirops : ${detectedSugars.joinToString(", ")}"
        reasons += ScoreReason(
          label = "Sucres cachés dans la liste",
          detail = detectedSugars.joinToString(", "),
          impact = ReasonImpact.NEGATIF
        )
      }

      val hasRefinedWheat = normalizedIngredients.contains("farine de ble") &&
        wholeGrainQualifiers.none { normalizedIngredients.contains("farine de ble $it") || normalizedIngredients.contains("farine $it") }
      val hasModifiedStarch = normalizedIngredients.contains("amidon modifie")
      if (hasRefinedWheat || hasModifiedStarch) {
        score -= 5
        val label = buildList {
          if (hasRefinedWheat) add("farine de blé raffinée")
          if (hasModifiedStarch) add("amidon modifié")
        }.joinToString(", ")
        flaggedIngredients += label
        reasons += ScoreReason(
          label = "Féculents raffinés",
          detail = "Présence de $label (assimilation plus rapide).",
          impact = ReasonImpact.VIGILANCE
        )
      }

      val hasPalmOrHydrogenated = normalizedIngredients.contains("huile de palme") ||
        normalizedIngredients.contains("palm oil") ||
        normalizedIngredients.contains("graisse hydrogenee") ||
        normalizedIngredients.contains("huile hydrogenee")
      if (hasPalmOrHydrogenated) {
        score -= 5
        flaggedIngredients += "Huile de palme ou graisse hydrogénée"
        reasons += ScoreReason(
          label = "Matière grasse à surveiller",
          detail = "Présence d'huile de palme ou graisse hydrogénée.",
          impact = ReasonImpact.VIGILANCE
        )
      }
    }

    val cleanedAdditives = input.additivesTags
      .map { it.substringAfter(':').uppercase(Locale.ROOT) }
      .filter { it.isNotBlank() }
      .distinct()
    when {
      cleanedAdditives.size >= 6 -> {
        score -= 10
        reasons += ScoreReason(
          label = "${cleanedAdditives.size} additifs détectés",
          detail = cleanedAdditives.take(6).joinToString(", "),
          impact = ReasonImpact.NEGATIF
        )
      }
      cleanedAdditives.size in 3..5 -> {
        score -= 6
        reasons += ScoreReason(
          label = "${cleanedAdditives.size} additifs présents",
          detail = cleanedAdditives.joinToString(", "),
          impact = ReasonImpact.VIGILANCE
        )
      }
      cleanedAdditives.isNotEmpty() -> {
        score -= 2
        reasons += ScoreReason(
          label = "${cleanedAdditives.size} additif(s)",
          detail = cleanedAdditives.joinToString(", "),
          impact = ReasonImpact.NEUTRE
        )
      }
    }

    val finalScore = score.coerceIn(0, 100)
    val verdict = when {
      finalScore >= 75 -> SmopVerdict.TRES_ADAPTE
      finalScore >= 55 -> SmopVerdict.ADAPTE
      finalScore >= 35 -> SmopVerdict.A_EQUILIBRER
      else -> SmopVerdict.A_LIMITER
    }

    val glycemicEstimate = estimateGlycemicImpact(sugars, carbs, fiber, protein, flaggedIngredients)
    val pairingAdvice = buildPairingAdvice(verdict, sugars, fiber, protein, isBeverage)

    return ScannedProduct(
      barcode = input.barcode,
      name = input.name.ifBlank { "Produit sans nom (${input.barcode})" },
      brand = input.brand.ifBlank { "Marque non renseignée" },
      imageUrl = input.imageUrl,
      nutriscoreGrade = normalizedNutriscore?.takeIf { it in listOf("a", "b", "c", "d", "e") },
      novaGroup = input.novaGroup?.takeIf { it in 1..4 },
      kcal = input.kcal,
      carbs = carbs,
      sugars = sugars,
      fiber = fiber,
      protein = protein,
      fat = input.fat,
      saturatedFat = saturatedFat,
      salt = input.salt,
      ingredientsText = input.ingredientsText?.takeIf { it.isNotBlank() },
      additives = cleanedAdditives,
      flaggedIngredients = flaggedIngredients,
      smopScore = finalScore,
      verdict = verdict,
      glycemicEstimate = glycemicEstimate,
      reasons = reasons,
      pairingAdvice = pairingAdvice,
      scannedAtEpochMs = scannedAtEpochMs
    )
  }

  private fun estimateGlycemicImpact(
    sugars: Double?,
    carbs: Double?,
    fiber: Double?,
    protein: Double?,
    flaggedIngredients: List<String>
  ): String {
    if (sugars != null && sugars > 15.0) return "Impact glycémique élevé"
    if (carbs != null && carbs < 5.0 && (sugars == null || sugars < 3.0)) return "Impact glycémique très faible"
    if (carbs != null && carbs > 30.0 && (fiber == null || fiber < 3.0)) return "Impact glycémique modéré à élevé"
    if (flaggedIngredients.any { it.startsWith("Sucres ajoutés") }) return "Impact glycémique modéré à élevé"
    if (fiber != null && fiber >= 5.0 && (sugars == null || sugars <= 6.0)) return "Impact glycémique faible"
    if (protein != null && protein >= 10.0 && (sugars == null || sugars <= 5.0)) return "Impact glycémique faible"
    return "Impact glycémique modéré"
  }

  private fun buildPairingAdvice(
    verdict: SmopVerdict,
    sugars: Double?,
    fiber: Double?,
    protein: Double?,
    isBeverage: Boolean
  ): String {
    if (isBeverage && (sugars ?: 0.0) > 4.0) {
      return "Les sucres liquides passent très vite dans le sang. À consommer occasionnellement en fin de repas plutôt qu'à jeun."
    }
    return when (verdict) {
      SmopVerdict.TRES_ADAPTE ->
        "Bon choix de base pour limiter les variations glycémiques. À intégrer simplement dans un repas équilibré."
      SmopVerdict.ADAPTE ->
        if ((fiber ?: 0.0) < 3.0) {
          "Produit globalement correct. Complétez l'assiette avec des légumes ou des graines pour apporter davantage de fibres."
        } else {
          "Profil satisfaisant pour le SMOP. Veillez simplement à garder une part suffisante de protéines au repas."
        }
      SmopVerdict.A_EQUILIBRER ->
        if ((protein ?: 0.0) < 6.0) {
          "À consommer idéalement après des légumes et avec une source de protéines ou d'oléagineux (yaourt grec, œufs, amandes) pour lisser le pic glycémique."
        } else {
          "À associer à des légumes riches en fibres et en évitant de le prendre seul à jeun."
        }
      SmopVerdict.A_LIMITER ->
        "À réserver à un plaisir ponctuel, de préférence juste après un repas complet riche en fibres et protéines (jamais seul le matin ou en collation isolée)."
    }
  }
}
