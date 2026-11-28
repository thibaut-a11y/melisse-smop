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
import com.melisse.smop.domain.model.AppSettings
import com.melisse.smop.domain.model.AppThemePalette
import com.melisse.smop.domain.model.CycleEntry
import com.melisse.smop.domain.model.DailyCheckIn
import com.melisse.smop.domain.model.FlowIntensity
import com.melisse.smop.domain.model.FoodItem
import com.melisse.smop.domain.model.MealType
import com.melisse.smop.domain.model.PredefinedSymptoms
import com.melisse.smop.domain.model.RecipeItem
import com.melisse.smop.domain.model.SmopVerdict
import com.melisse.smop.domain.model.ThemeModePreference
import com.melisse.smop.ui.OffSearchUiState
import com.melisse.smop.ui.ScannerUiState
import com.melisse.smop.ui.screens.CycleScreen
import com.melisse.smop.ui.screens.FoodLibraryScreen
import com.melisse.smop.ui.screens.JournalScreen
import com.melisse.smop.ui.screens.JournalViewMode
import com.melisse.smop.ui.screens.MealsScreen
import com.melisse.smop.ui.screens.ProductAnalysisContent
import com.melisse.smop.ui.screens.ScannerScreen
import com.melisse.smop.ui.screens.SettingsScreen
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
  ),
  DailyCheckIn(
    date = sampleToday.minusDays(4),
    stress = 2,
    mood = 5,
    energy = 4,
    sleep = 5,
    symptoms = emptyMap(),
    note = "Bonne récupération"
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
    category = "Féculents",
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
    category = "Féculents",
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
  ),
  RecipeItem(
    id = "custom_1",
    title = "Bowl saumon avocat et quinoa",
    mealType = MealType.DINER,
    prepMinutes = 15,
    kcalApprox = 450,
    proteinG = 28,
    fiberG = 8,
    carbsG = 24,
    glycemicLabel = "IG très bas",
    smopScore = 92,
    tags = listOf("Perso"),
    whySmop = "Plat personnel équilibré.",
    plateOrderTip = "Commencer par l'avocat et les légumes.",
    ingredients = listOf("130 g saumon", "90 g quinoa", "1/2 avocat"),
    steps = listOf("Assembler dans un bol."),
    isCustom = true
  )
)

@Preview(name = "Cycle Light", showBackground = true, widthDp = 390, heightDp = 844)
@Composable
fun CycleScreenLightPreview() {
  MelisseTheme(palette = AppThemePalette.BOTANIQUE, darkTheme = false) {
    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
      CycleScreen(
        summary = CycleAnalyzer.analyze(sampleCycles, sampleToday),
        journalDates = sampleCheckIns.keys,
        minNormalDays = 21,
        maxNormalDays = 35,
        onSaveCycle = { _, _, _, _, _ -> },
        onDeleteCycle = {},
        onExportSummary = {},
        onOpenSettings = {},
        today = sampleToday
      )
    }
  }
}

@Preview(name = "Cycle Corail", showBackground = true, widthDp = 390, heightDp = 844)
@Composable
fun CycleScreenCoralPreview() {
  MelisseTheme(palette = AppThemePalette.CORAIL_SAUGE, darkTheme = false) {
    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
      CycleScreen(
        summary = CycleAnalyzer.analyze(sampleCycles, sampleToday),
        journalDates = sampleCheckIns.keys,
        minNormalDays = 21,
        maxNormalDays = 35,
        onSaveCycle = { _, _, _, _, _ -> },
        onDeleteCycle = {},
        onExportSummary = {},
        onOpenSettings = {},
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
  MelisseTheme(palette = AppThemePalette.BOTANIQUE, darkTheme = true) {
    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
      CycleScreen(
        summary = CycleAnalyzer.analyze(sampleCycles, sampleToday),
        journalDates = sampleCheckIns.keys,
        minNormalDays = 21,
        maxNormalDays = 35,
        onSaveCycle = { _, _, _, _, _ -> },
        onDeleteCycle = {},
        onExportSummary = {},
        onOpenSettings = {},
        today = sampleToday
      )
    }
  }
}

@Preview(name = "Journal Saisie", showBackground = true, widthDp = 390, heightDp = 844)
@Composable
fun JournalCheckInPreview() {
  MelisseTheme(palette = AppThemePalette.BOTANIQUE, darkTheme = false) {
    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
      JournalScreen(
        checkInsByDate = sampleCheckIns,
        symptomsCatalog = PredefinedSymptoms.all,
        onSaveCheckIn = {},
        onAddCustomSymptom = { _, _ -> },
        onOpenSettings = {},
        today = sampleToday,
        initialMode = JournalViewMode.SAISIE
      )
    }
  }
}

@Preview(name = "Journal Tableau", showBackground = true, widthDp = 390, heightDp = 844)
@Composable
fun JournalTablePreview() {
  MelisseTheme(palette = AppThemePalette.BOTANIQUE, darkTheme = false) {
    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
      JournalScreen(
        checkInsByDate = sampleCheckIns,
        symptomsCatalog = PredefinedSymptoms.all,
        onSaveCheckIn = {},
        onAddCustomSymptom = { _, _ -> },
        onOpenSettings = {},
        today = sampleToday,
        initialMode = JournalViewMode.TABLEAU
      )
    }
  }
}

@Preview(name = "Scanner Repos", showBackground = true, widthDp = 390, heightDp = 844)
@Composable
fun ScannerIdlePreview() {
  MelisseTheme(palette = AppThemePalette.BOTANIQUE, darkTheme = false) {
    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
      ScannerScreen(
        scannerState = ScannerUiState(),
        scanHistory = listOf(
          SmopNutritionScorer.score(
            RawProductInput(
              barcode = "3168930010265",
              name = "Flocons d'avoine bio",
              brand = "Markal",
              imageUrl = null,
              nutriscoreGrade = "a",
              novaGroup = 1,
              kcal = 370.0,
              carbs = 58.0,
              sugars = 1.2,
              fiber = 10.6,
              protein = 13.5,
              fat = 7.0,
              saturatedFat = 1.2,
              salt = 0.01,
              ingredientsText = "Flocons d'avoine complets.",
              additivesTags = emptyList(),
              categoriesTags = emptyList()
            )
          )
        ),
        foodsCatalog = sampleFoods,
        onManualBarcodeChange = {},
        onBarcodeLookup = {},
        onOpenHistoryProduct = {},
        onDeleteHistoryProduct = {},
        onDismissProduct = {},
        onSelectAlternativeFood = {},
        onOpenSettings = {},
        showLiveCamera = false
      )
    }
  }
}

@Preview(name = "Aliments", showBackground = true, widthDp = 390, heightDp = 844)
@Composable
fun FoodLibraryScreenPreview() {
  MelisseTheme(palette = AppThemePalette.BOTANIQUE, darkTheme = false) {
    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
      FoodLibraryScreen(
        foods = sampleFoods,
        offSearchState = OffSearchUiState(),
        selectedFood = null,
        onSelectFood = {},
        onSearchOnlineOff = {},
        onClearOnlineOff = {},
        onOpenOnlineHitBarcode = {},
        onOpenSettings = {}
      )
    }
  }
}

@Preview(name = "Plats", showBackground = true, widthDp = 390, heightDp = 844)
@Composable
fun MealsScreenPreview() {
  MelisseTheme(palette = AppThemePalette.BOTANIQUE, darkTheme = false) {
    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
      MealsScreen(
        recipes = sampleRecipes,
        favoriteIds = setOf("rec_2"),
        todayCheckIn = sampleCheckIns[sampleToday],
        onToggleFavorite = {},
        onSaveCustomRecipe = { _, _, _, _, _, _, _, _, _, _, _, _, _, _, _ -> },
        onDeleteCustomRecipe = {},
        onOpenSettings = {},
        currentHour = 12
      )
    }
  }
}

@Preview(name = "Paramètres", showBackground = true, widthDp = 390, heightDp = 844)
@Composable
fun SettingsScreenPreview() {
  MelisseTheme(palette = AppThemePalette.BOTANIQUE, darkTheme = false) {
    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
      SettingsScreen(
        settings = AppSettings(
          palette = AppThemePalette.BOTANIQUE,
          themeMode = ThemeModePreference.SYSTEME,
          minNormalCycleDays = 21,
          maxNormalCycleDays = 35
        ),
        cyclesCount = 4,
        checkInsCount = 12,
        scansCount = 5,
        customRecipesCount = 1,
        onSelectPalette = {},
        onSelectThemeMode = {},
        onUpdateCycleBounds = { _, _ -> },
        onShareMedicalSummary = {},
        onBack = {}
      )
    }
  }
}
