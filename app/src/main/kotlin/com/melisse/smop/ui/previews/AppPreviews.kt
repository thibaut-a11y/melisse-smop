package com.melisse.smop.ui.previews

import android.content.res.Configuration
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.melisse.smop.domain.logic.CycleAnalyzer
import com.melisse.smop.domain.logic.RawProductInput
import com.melisse.smop.domain.logic.SmopNutritionScorer
import com.melisse.smop.domain.model.CycleEntry
import com.melisse.smop.domain.model.DailyCheckIn
import com.melisse.smop.domain.model.FlowIntensity
import com.melisse.smop.domain.model.FoodItem
import com.melisse.smop.domain.model.MealType
import com.melisse.smop.domain.model.PredefinedSymptoms
import com.melisse.smop.domain.model.RecipeItem
import com.melisse.smop.domain.model.SmopVerdict
import com.melisse.smop.ui.OffSearchUiState
import com.melisse.smop.ui.ScannerUiState
import com.melisse.smop.ui.screens.CycleScreen
import com.melisse.smop.ui.screens.FoodLibraryScreen
import com.melisse.smop.ui.screens.JournalScreen
import com.melisse.smop.ui.screens.JournalViewMode
import com.melisse.smop.ui.screens.MealsScreen
import com.melisse.smop.ui.screens.ProductAnalysisContent
import com.melisse.smop.ui.theme.MelisseTheme
import java.time.LocalDate

private val sampleToday = LocalDate.of(2026, 11, 28)

private val sampleCycles = listOf(
  CycleEntry(1L, sampleToday.minusDays(116), sampleToday.minusDays(112), FlowIntensity.MODERE, ""),
  CycleEntry(2L, sampleToday.minusDays(97), sampleToday.minusDays(93), FlowIntensity.LEGER, ""),
  CycleEntry(3L, sampleToday.minusDays(68), sampleToday.minusDays(63), FlowIntensity.ABONDANT, "Fatigue importante"),
  CycleEntry(4L, sampleToday.minusDays(25), sampleToday.minusDays(21), FlowIntensity.MODERE, "")
)

private val sampleCheckIns = listOf(
  DailyCheckIn(
    date = sampleToday,
    stress = 4,
    mood = 3,
    energy = 2,
    sleep = 3,
    symptoms = mapOf("Fatigue intense" to 2, "Fringales sucrées" to 2, "Ballonnements" to 1),
    note = "Journée chargée"
  ),
  DailyCheckIn(
    date = sampleToday.minusDays(1),
    stress = 2,
    mood = 4,
    energy = 4,
    sleep = 4,
    symptoms = mapOf("Acné / poussée" to 1),
    note = ""
  ),
  DailyCheckIn(
    date = sampleToday.minusDays(2),
    stress = 3,
    mood = 4,
    energy = 3,
    sleep = 4,
    symptoms = emptyMap(),
    note = ""
  )
).associateBy { it.date }

private val sampleFoods = listOf(
  FoodItem(
    id = "lentilles_vertes",
    name = "Lentilles vertes cuites",
    category = "Légumineuses",
    servingLabel = "150 g cuites",
    kcal = 116.0,
    carbs = 16.5,
    sugars = 1.2,
    fiber = 7.9,
    protein = 9.0,
    fat = 0.4,
    glycemicIndex = 28,
    glycemicLoad = 3.6,
    smopScore = 95,
    verdict = SmopVerdict.TRES_ADAPTE,
    antiInflammatory = true,
    smopExplanation = "IG très bas, grande richesse en fibres et protéines végétales.",
    pairingTip = "En salade tiède avec huile de colza et poisson ou œuf."
  ),
  FoodItem(
    id = "flocons_avoine",
    name = "Flocons d'avoine complets",
    category = "Féculents & Céréales",
    servingLabel = "40 g secs",
    kcal = 370.0,
    carbs = 58.7,
    sugars = 1.2,
    fiber = 10.6,
    protein = 13.5,
    fat = 7.0,
    glycemicIndex = 50,
    glycemicLoad = 10.0,
    smopScore = 84,
    verdict = SmopVerdict.TRES_ADAPTE,
    antiInflammatory = true,
    smopExplanation = "Riches en fibres solubles qui lissent la glycémie.",
    pairingTip = "Avec boisson soja sans sucre, purée d'amande et framboises."
  ),
  FoodItem(
    id = "pain_mie_blanc",
    name = "Pain de mie blanc industriel",
    category = "Féculents & Céréales",
    servingLabel = "50 g (2 tranches)",
    kcal = 268.0,
    carbs = 49.0,
    sugars = 5.5,
    fiber = 2.5,
    protein = 7.8,
    fat = 3.8,
    glycemicIndex = 75,
    glycemicLoad = 17.4,
    smopScore = 24,
    verdict = SmopVerdict.A_LIMITER,
    antiInflammatory = false,
    smopExplanation = "Farine raffinée et sucres ajoutés fréquents.",
    pairingTip = "À remplacer par du pain complet au levain ou du pain de seigle.",
    betterAlternativeIds = listOf("flocons_avoine")
  )
)

private val sampleRecipes = listOf(
  RecipeItem(
    id = "rec_1",
    title = "Porridge d'avoine, graines de chia, purée d'amande et framboises",
    mealType = MealType.PETIT_DEJEUNER,
    prepMinutes = 8,
    kcalApprox = 390,
    proteinG = 14,
    fiberG = 11,
    carbsG = 34,
    glycemicLabel = "IG bas",
    smopScore = 91,
    tags = listOf("Express", "Anti-fringales"),
    whySmop = "Les bêta-glucanes de l'avoine et les graines de chia freinent le pic glycémique du matin.",
    plateOrderTip = "Ne pas trop cuire les flocons pour préserver la mâche.",
    ingredients = listOf("35 g flocons d'avoine", "200 ml lait de soja sans sucre", "1 c. à s. graines de chia"),
    steps = listOf("Cuire 4 minutes à feu doux.", "Ajouter purée d'amande et framboises.")
  ),
  RecipeItem(
    id = "rec_2",
    title = "Salade tiède de lentilles vertes, maquereau et poireaux",
    mealType = MealType.DEJEUNER,
    prepMinutes = 20,
    kcalApprox = 490,
    proteinG = 29,
    fiberG = 12,
    carbsG = 26,
    glycemicLabel = "IG très bas",
    smopScore = 96,
    tags = listOf("Anti-inflammatoire", "Riche en oméga-3"),
    whySmop = "Oméga-3 du maquereau et fibres prébiotiques des lentilles.",
    plateOrderTip = "Assaisonner à l'huile de colza et vinaigre de cidre.",
    ingredients = listOf("150 g lentilles vertes cuites", "120 g maquereau", "1 poireau"),
    steps = listOf("Tiédir lentilles et poireaux.", "Ajouter le maquereau.")
  )
)

@Preview(name = "Cycle Light", showBackground = true, widthDp = 390, heightDp = 844)
@Composable
fun CycleScreenLightPreview() {
  MelisseTheme(darkTheme = false) {
    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
      CycleScreen(
        summary = CycleAnalyzer.analyze(sampleCycles, sampleToday),
        journalDates = sampleCheckIns.keys,
        onSaveCycle = { _, _, _, _, _ -> },
        onDeleteCycle = {},
        onExportSummary = {},
        today = sampleToday
      )
    }
  }
}

@Preview(
  name = "Cycle Dark",
  showBackground = true,
  widthDp = 390,
  heightDp = 844,
  uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Composable
fun CycleScreenDarkPreview() {
  MelisseTheme(darkTheme = true) {
    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
      CycleScreen(
        summary = CycleAnalyzer.analyze(sampleCycles, sampleToday),
        journalDates = sampleCheckIns.keys,
        onSaveCycle = { _, _, _, _, _ -> },
        onDeleteCycle = {},
        onExportSummary = {},
        today = sampleToday
      )
    }
  }
}

@Preview(name = "Journal Saisie", showBackground = true, widthDp = 390, heightDp = 844)
@Composable
fun JournalCheckInPreview() {
  MelisseTheme(darkTheme = false) {
    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
      JournalScreen(
        checkInsByDate = sampleCheckIns,
        symptomsCatalog = PredefinedSymptoms.all,
        onSaveCheckIn = {},
        onAddCustomSymptom = { _, _ -> },
        today = sampleToday,
        initialMode = JournalViewMode.SAISIE
      )
    }
  }
}

@Preview(name = "Journal Tableau", showBackground = true, widthDp = 390, heightDp = 844)
@Composable
fun JournalTablePreview() {
  MelisseTheme(darkTheme = false) {
    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
      JournalScreen(
        checkInsByDate = sampleCheckIns,
        symptomsCatalog = PredefinedSymptoms.all,
        onSaveCheckIn = {},
        onAddCustomSymptom = { _, _ -> },
        today = sampleToday,
        initialMode = JournalViewMode.TABLEAU
      )
    }
  }
}

@Preview(name = "Scanner Fiche Yuka SMOP", showBackground = true, widthDp = 390, heightDp = 844)
@Composable
fun ScannerSheetPreview() {
  val sampleProduct = SmopNutritionScorer.score(
    RawProductInput(
      barcode = "3168930010265",
      name = "Muesli croustillant chocolat noir",
      brand = "Marque Exemple",
      imageUrl = null,
      nutriscoreGrade = "c",
      novaGroup = 4,
      kcal = 445.0,
      carbs = 61.0,
      sugars = 22.0,
      fiber = 7.2,
      protein = 9.0,
      fat = 16.0,
      saturatedFat = 6.2,
      salt = 0.2,
      ingredientsText = "Flocons d'avoine, sucre, huile de palme, sirop de glucose, farine de blé, cacao.",
      additivesTags = listOf("en:e322", "en:e471"),
      categoriesTags = listOf("en:breakfast-cereals")
    )
  )
  MelisseTheme(darkTheme = false) {
    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.surface) {
      ProductAnalysisContent(
        product = sampleProduct,
        alternativeFoods = sampleFoods.take(2),
        onClose = {},
        onSelectAlternativeFood = {}
      )
    }
  }
}

@Preview(name = "Aliments", showBackground = true, widthDp = 390, heightDp = 844)
@Composable
fun FoodLibraryScreenPreview() {
  MelisseTheme(darkTheme = false) {
    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
      FoodLibraryScreen(
        foods = sampleFoods,
        offSearchState = OffSearchUiState(),
        selectedFood = null,
        onSelectFood = {},
        onSearchOnlineOff = {},
        onClearOnlineOff = {},
        onOpenOnlineHitBarcode = {}
      )
    }
  }
}

@Preview(name = "Plats", showBackground = true, widthDp = 390, heightDp = 844)
@Composable
fun MealsScreenPreview() {
  MelisseTheme(darkTheme = false) {
    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
      MealsScreen(
        recipes = sampleRecipes,
        favoriteIds = setOf("rec_2"),
        todayCheckIn = sampleCheckIns[sampleToday],
        onToggleFavorite = {},
        currentHour = 12
      )
    }
  }
}
