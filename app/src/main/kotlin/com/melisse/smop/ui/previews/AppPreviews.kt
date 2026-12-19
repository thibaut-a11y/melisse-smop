package com.melisse.smop.ui.previews

import android.content.res.Configuration
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.melisse.smop.domain.logic.CycleAnalyzer
import com.melisse.smop.domain.logic.RawProductInput
import com.melisse.smop.domain.logic.SmopNutritionScorer
import com.melisse.smop.domain.model.AppSettings
import com.melisse.smop.domain.model.AppThemePalette
import com.melisse.smop.domain.model.DailyCheckIn
import com.melisse.smop.domain.model.DailyFlowEntry
import com.melisse.smop.domain.model.FlowIntensity
import com.melisse.smop.domain.model.FoodItem
import com.melisse.smop.domain.model.MealType
import com.melisse.smop.domain.model.PredefinedSymptoms
import com.melisse.smop.domain.model.RecipeItem
import com.melisse.smop.domain.model.SmopVerdict
import com.melisse.smop.domain.model.SymptomCategory
import com.melisse.smop.domain.model.ThemeModePreference
import com.melisse.smop.ui.OffSearchUiState
import com.melisse.smop.ui.ScannerUiState
import com.melisse.smop.ui.screens.CycleScreen
import com.melisse.smop.ui.screens.FoodLibraryScreen
import com.melisse.smop.ui.screens.JournalScreen
import com.melisse.smop.ui.screens.JournalViewMode
import com.melisse.smop.ui.screens.MealsScreen
import com.melisse.smop.ui.screens.ScannerScreen
import com.melisse.smop.ui.screens.SettingsScreen
import com.melisse.smop.ui.screens.SymptomsVisualCard
import com.melisse.smop.ui.theme.MelisseTheme
import java.time.LocalDate

private val sampleToday = LocalDate.of(2026, 11, 28)

// Historique réaliste : flux quotidiens regroupés en 3 cycles valides (31 j, 29 j, 33 j) + cycle courant en cours
private val sampleDailyFlows = listOf(
  DailyFlowEntry(sampleToday.minusDays(118), FlowIntensity.NORMAL),
  DailyFlowEntry(sampleToday.minusDays(117), FlowIntensity.ABONDANT),
  DailyFlowEntry(sampleToday.minusDays(116), FlowIntensity.NORMAL),
  DailyFlowEntry(sampleToday.minusDays(115), FlowIntensity.LEGER),
  DailyFlowEntry(sampleToday.minusDays(87), FlowIntensity.LEGER),
  DailyFlowEntry(sampleToday.minusDays(86), FlowIntensity.NORMAL),
  DailyFlowEntry(sampleToday.minusDays(85), FlowIntensity.NORMAL),
  DailyFlowEntry(sampleToday.minusDays(84), FlowIntensity.LEGER),
  DailyFlowEntry(sampleToday.minusDays(58), FlowIntensity.ABONDANT, "Fatigue importante"),
  DailyFlowEntry(sampleToday.minusDays(57), FlowIntensity.TRES_ABONDANT),
  DailyFlowEntry(sampleToday.minusDays(56), FlowIntensity.ABONDANT),
  DailyFlowEntry(sampleToday.minusDays(55), FlowIntensity.NORMAL),
  DailyFlowEntry(sampleToday.minusDays(54), FlowIntensity.LEGER),
  DailyFlowEntry(sampleToday.minusDays(25), FlowIntensity.NORMAL),
  DailyFlowEntry(sampleToday.minusDays(24), FlowIntensity.ABONDANT),
  DailyFlowEntry(sampleToday.minusDays(23), FlowIntensity.NORMAL),
  DailyFlowEntry(sampleToday.minusDays(22), FlowIntensity.LEGER),
  DailyFlowEntry(sampleToday, FlowIntensity.LEGER)
)

private val sampleDailyFlowsByDate = sampleDailyFlows.associateBy { it.date }

private val sampleCheckIns = listOf(
  DailyCheckIn(
    date = sampleToday,
    stress = 4,
    mood = 3,
    energy = 2,
    sleep = 5,
    symptoms = mapOf("Crampes pelviennes" to 2, "Maux de tête" to 1, "Fatigue intense" to 3),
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
    stress = 1,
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
    id = "framboises",
    name = "Framboises fraîches",
    category = "Fruits",
    servingLabel = "125 g",
    kcal = 49.0,
    carbs = 5.4,
    sugars = 4.4,
    fiber = 6.5,
    protein = 1.2,
    fat = 0.3,
    glycemicIndex = 25,
    glycemicLoad = 1.4,
    smopScore = 96,
    verdict = SmopVerdict.TRES_ADAPTE,
    antiInflammatory = true,
    smopExplanation = "Très riches en fibres et antioxydants pour un IG très bas.",
    pairingTip = "Avec yaourt grec ou fromage blanc de brebis."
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
    title = "Porridge d'avoine, graines de chia et framboises",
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
    id = "rec_3",
    title = "Poignée d'amandes, chocolat 85 % et poire",
    mealType = MealType.COLLATION,
    prepMinutes = 2,
    kcalApprox = 210,
    proteinG = 6,
    fiberG = 6,
    carbsG = 14,
    glycemicLabel = "IG bas",
    smopScore = 88,
    tags = listOf("Express", "Anti-fringales"),
    whySmop = "Bons lipides et polyphénols qui calment les envies sucrées de 16 h.",
    plateOrderTip = "Commencer par les amandes.",
    ingredients = listOf("20 g amandes", "10 g chocolat noir 85 %", "1 petite poire"),
    steps = listOf("Déguster calmement.")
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

@Preview(name = "Cycle Rose Poudre", showBackground = true, widthDp = 390, heightDp = 920)
@Composable
fun CycleScreenRosePreview() {
  MelisseTheme(palette = AppThemePalette.ROSE_POUDRE, darkTheme = false) {
    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
      CycleScreen(
        summary = CycleAnalyzer.analyzeDailyFlows(sampleDailyFlows, today = sampleToday),
        dailyFlowsByDate = sampleDailyFlowsByDate,
        journalDates = sampleCheckIns.keys,
        minNormalDays = 21,
        maxNormalDays = 35,
        onSetDailyFlow = { _, _, _ -> },
        onDeleteCyclePeriod = { _, _ -> },
        onToggleCycleExcluded = { _, _ -> },
        onExportSummary = {},
        onOpenSettings = {},
        today = sampleToday
      )
    }
  }
}

@Preview(name = "Cycle Palette Perso", showBackground = true, widthDp = 390, heightDp = 920)
@Composable
fun CycleScreenCustomPalettePreview() {
  MelisseTheme(
    palette = AppThemePalette.PERSONNALISEE,
    customSeedArgb = 0xFF286E78.toInt(),
    darkTheme = false
  ) {
    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
      CycleScreen(
        summary = CycleAnalyzer.analyzeDailyFlows(sampleDailyFlows, today = sampleToday),
        dailyFlowsByDate = sampleDailyFlowsByDate,
        journalDates = sampleCheckIns.keys,
        minNormalDays = 21,
        maxNormalDays = 35,
        onSetDailyFlow = { _, _, _ -> },
        onDeleteCyclePeriod = { _, _ -> },
        onToggleCycleExcluded = { _, _ -> },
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
  heightDp = 920,
  uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Composable
fun CycleScreenDarkPreview() {
  MelisseTheme(palette = AppThemePalette.ROSE_POUDRE, darkTheme = true) {
    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
      CycleScreen(
        summary = CycleAnalyzer.analyzeDailyFlows(sampleDailyFlows, today = sampleToday),
        dailyFlowsByDate = sampleDailyFlowsByDate,
        journalDates = sampleCheckIns.keys,
        minNormalDays = 21,
        maxNormalDays = 35,
        onSetDailyFlow = { _, _, _ -> },
        onDeleteCyclePeriod = { _, _ -> },
        onToggleCycleExcluded = { _, _ -> },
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
  MelisseTheme(palette = AppThemePalette.ROSE_POUDRE, darkTheme = false) {
    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
      JournalScreen(
        checkInsByDate = sampleCheckIns,
        dailyFlowsByDate = sampleDailyFlowsByDate,
        symptomsCatalog = PredefinedSymptoms.all,
        onSaveCheckIn = {},
        onSetDailyFlow = { _, _, _ -> },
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
  MelisseTheme(palette = AppThemePalette.ROSE_POUDRE, darkTheme = false) {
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
  MelisseTheme(palette = AppThemePalette.ROSE_POUDRE, darkTheme = false) {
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
  MelisseTheme(palette = AppThemePalette.ROSE_POUDRE, darkTheme = false) {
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
  MelisseTheme(palette = AppThemePalette.ROSE_POUDRE, darkTheme = false) {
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

@Preview(name = "Parametres", showBackground = true, widthDp = 390, heightDp = 1140)
@Composable
fun SettingsScreenPreview() {
  MelisseTheme(palette = AppThemePalette.ROSE_POUDRE, darkTheme = false) {
    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
      SettingsScreen(
        settings = AppSettings(
          palette = AppThemePalette.PERSONNALISEE,
          themeMode = ThemeModePreference.SYSTEME,
          minNormalCycleDays = 21,
          maxNormalCycleDays = 35,
          customSeedArgb = 0xFFB85A7A.toInt(),
          dailyReminderEnabled = true,
          dailyReminderHour = 20,
          dailyReminderMinute = 0
        ),
        cyclesCount = 4,
        checkInsCount = 12,
        scansCount = 5,
        customRecipesCount = 1,
        hasNotificationPermission = true,
        onSelectPalette = {},
        onSelectThemeMode = {},
        onUpdateCycleBounds = { _, _ -> },
        onUpdateDailyReminder = { _, _, _ -> },
        onRequestNotificationPermission = {},
        onSendTestNotification = {},
        onShareMedicalSummary = {},
        onBack = {},
        onSelectCustomSeedColor = {}
      )
    }
  }
}

@Preview(name = "Symptomes Grille", showBackground = true, widthDp = 390, heightDp = 560)
@Composable
fun JournalSymptomsGridPreview() {
  MelisseTheme(palette = AppThemePalette.ROSE_POUDRE, darkTheme = false) {
    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
      Box(modifier = Modifier.padding(16.dp)) {
        SymptomsVisualCard(
          symptomsCatalog = PredefinedSymptoms.all,
          symptomLevels = mapOf("Crampes pelviennes" to 2, "Maux de tête" to 1, "Fatigue intense" to 3),
          activeCategory = SymptomCategory.CYCLE_DOULEURS,
          onSelectCategory = {},
          onToggleSymptom = {},
          onAddCustomClick = {}
        )
      }
    }
  }
}
