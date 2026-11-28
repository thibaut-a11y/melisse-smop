package com.melisse.smop.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.melisse.smop.data.MelisseRepository
import com.melisse.smop.domain.logic.CycleAnalyzer
import com.melisse.smop.domain.logic.SummaryExporter
import com.melisse.smop.domain.model.AppSettings
import com.melisse.smop.domain.model.AppThemePalette
import com.melisse.smop.domain.model.CycleEntry
import com.melisse.smop.domain.model.CycleSummary
import com.melisse.smop.domain.model.DailyCheckIn
import com.melisse.smop.domain.model.FlowIntensity
import com.melisse.smop.domain.model.FoodItem
import com.melisse.smop.domain.model.MealType
import com.melisse.smop.domain.model.OffSearchHit
import com.melisse.smop.domain.model.RecipeItem
import com.melisse.smop.domain.model.ScannedProduct
import com.melisse.smop.domain.model.SymptomCategory
import com.melisse.smop.domain.model.SymptomDefinition
import com.melisse.smop.domain.model.ThemeModePreference
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.util.UUID

enum class MelisseTab(val label: String) {
  CYCLE("Cycle"),
  JOURNAL("Journal"),
  SCANNER("Scanner"),
  ALIMENTS("Aliments"),
  PLATS("Plats")
}

data class ScannerUiState(
  val isLoading: Boolean = false,
  val activeProduct: ScannedProduct? = null,
  val errorMessage: String? = null,
  val manualBarcode: String = ""
)

data class OffSearchUiState(
  val isSearching: Boolean = false,
  val lastQuery: String = "",
  val hits: List<OffSearchHit> = emptyList(),
  val errorMessage: String? = null
)

class MelisseViewModel(application: Application) : AndroidViewModel(application) {
  private val repository = MelisseRepository(application)

  val settings: StateFlow<AppSettings> = repository.settings

  val cycleSummary: StateFlow<CycleSummary> = combine(repository.cycles, repository.settings) { entries, prefs ->
    CycleAnalyzer.analyze(
      entries = entries,
      minNormalDays = prefs.minNormalCycleDays,
      maxNormalDays = prefs.maxNormalCycleDays
    )
  }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), CycleAnalyzer.analyze(emptyList()))

  val checkIns: StateFlow<List<DailyCheckIn>> = repository.checkIns
  val checkInsByDate: StateFlow<Map<LocalDate, DailyCheckIn>> = repository.checkIns
    .map { list -> list.associateBy { it.date } }
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

  val symptomsCatalog: StateFlow<List<SymptomDefinition>> = repository.symptomsCatalog
  val scanHistory: StateFlow<List<ScannedProduct>> = repository.scanHistory
  val favoriteRecipeIds: StateFlow<Set<String>> = repository.favoriteRecipeIds
  val foods: StateFlow<List<FoodItem>> = repository.foods
  val recipes: StateFlow<List<RecipeItem>> = repository.recipes

  private val _scannerState = MutableStateFlow(ScannerUiState())
  val scannerState: StateFlow<ScannerUiState> = _scannerState.asStateFlow()

  private val _offSearchState = MutableStateFlow(OffSearchUiState())
  val offSearchState: StateFlow<OffSearchUiState> = _offSearchState.asStateFlow()

  private val _snackbarMessage = MutableStateFlow<String?>(null)
  val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

  val exportText: StateFlow<String> = combine(cycleSummary, checkIns, settings) { summary, logs, prefs ->
    SummaryExporter.buildMedicalSummary(
      cycleSummary = summary,
      checkIns = logs,
      minNormalDays = prefs.minNormalCycleDays,
      maxNormalDays = prefs.maxNormalCycleDays
    )
  }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "")

  fun consumeSnackbar() {
    _snackbarMessage.value = null
  }

  fun updatePalette(palette: AppThemePalette) {
    repository.updatePalette(palette)
  }

  fun updateCustomSeedColor(argb: Int) {
    repository.updateCustomSeedColor(argb)
  }

  fun updateThemeMode(mode: ThemeModePreference) {
    repository.updateThemeMode(mode)
  }

  fun updateCycleBounds(minDays: Int, maxDays: Int) {
    repository.updateCycleBounds(minDays, maxDays)
    _snackbarMessage.value = "Repères de cycle mis à jour."
  }

  fun saveCycle(
    existingId: Long = 0L,
    startDate: LocalDate,
    endDate: LocalDate?,
    flow: FlowIntensity,
    note: String,
    excludeFromStats: Boolean = false
  ) {
    viewModelScope.launch {
      val cleanEnd = if (endDate != null && endDate.isBefore(startDate)) startDate else endDate
      repository.saveCycle(
        CycleEntry(
          id = existingId,
          startDate = startDate,
          endDate = cleanEnd,
          flow = flow,
          note = note.trim(),
          excludeFromStats = excludeFromStats
        )
      )
      _snackbarMessage.value = if (existingId == 0L) "Cycle enregistré." else "Cycle mis à jour."
    }
  }

  fun deleteCycle(id: Long) {
    viewModelScope.launch {
      repository.deleteCycle(id)
      _snackbarMessage.value = "Entrée supprimée."
    }
  }

  fun saveCheckIn(checkIn: DailyCheckIn) {
    viewModelScope.launch {
      repository.saveCheckIn(checkIn)
      _snackbarMessage.value = "Journée enregistrée."
    }
  }

  fun addCustomSymptom(name: String, category: SymptomCategory) {
    viewModelScope.launch {
      repository.addCustomSymptom(name, category)
      _snackbarMessage.value = "Symptôme ajouté."
    }
  }

  fun saveCustomRecipe(
    existingId: String?,
    title: String,
    mealType: MealType,
    prepMinutes: Int,
    kcalApprox: Int,
    proteinG: Int,
    fiberG: Int,
    carbsG: Int,
    glycemicLabel: String,
    smopScore: Int,
    tags: List<String>,
    whySmop: String,
    plateOrderTip: String,
    ingredients: List<String>,
    steps: List<String>
  ) {
    viewModelScope.launch {
      val id = existingId ?: "custom_${UUID.randomUUID()}"
      repository.saveCustomRecipe(
        RecipeItem(
          id = id,
          title = title.trim(),
          mealType = mealType,
          prepMinutes = prepMinutes.coerceIn(1, 240),
          kcalApprox = kcalApprox.coerceIn(50, 2000),
          proteinG = proteinG.coerceIn(0, 150),
          fiberG = fiberG.coerceIn(0, 80),
          carbsG = carbsG.coerceIn(0, 200),
          glycemicLabel = glycemicLabel.trim().ifBlank { "IG bas" },
          smopScore = smopScore.coerceIn(0, 100),
          tags = tags.ifEmpty { listOf("Perso") },
          whySmop = whySmop.trim().ifBlank { "Plat personnel adapté à vos préférences." },
          plateOrderTip = plateOrderTip.trim().ifBlank { "Commencer de préférence par des légumes ou protéines." },
          ingredients = ingredients,
          steps = steps,
          isCustom = true
        )
      )
      _snackbarMessage.value = if (existingId == null) "Plat personnel ajouté." else "Plat mis à jour."
    }
  }

  fun deleteCustomRecipe(recipeId: String) {
    viewModelScope.launch {
      repository.deleteCustomRecipe(recipeId)
      _snackbarMessage.value = "Plat personnel supprimé."
    }
  }

  fun updateManualBarcode(value: String) {
    _scannerState.value = _scannerState.value.copy(
      manualBarcode = value.filter { it.isDigit() }.take(18),
      errorMessage = null
    )
  }

  fun scanBarcode(barcode: String) {
    val clean = barcode.trim().filter { it.isDigit() }
    if (clean.length < 4) {
      _scannerState.value = _scannerState.value.copy(
        errorMessage = "Saisissez un code-barres valide (au moins 4 chiffres)."
      )
      return
    }
    if (_scannerState.value.isLoading) return

    viewModelScope.launch {
      _scannerState.value = _scannerState.value.copy(
        isLoading = true,
        errorMessage = null,
        manualBarcode = clean
      )
      val result = repository.fetchAndStoreBarcode(clean)
      result.fold(
        onSuccess = { product ->
          if (product != null) {
            _scannerState.value = _scannerState.value.copy(
              isLoading = false,
              activeProduct = product,
              errorMessage = null
            )
          } else {
            _scannerState.value = _scannerState.value.copy(
              isLoading = false,
              errorMessage = "Produit introuvable sur Open Food Facts ($clean)."
            )
          }
        },
        onFailure = { err ->
          _scannerState.value = _scannerState.value.copy(
            isLoading = false,
            errorMessage = "Impossible de joindre Open Food Facts : ${err.localizedMessage ?: "vérifiez votre connexion"}."
          )
        }
      )
    }
  }

  fun openScannedProduct(product: ScannedProduct) {
    _scannerState.value = _scannerState.value.copy(activeProduct = product, errorMessage = null)
  }

  fun closeScannedProduct() {
    _scannerState.value = _scannerState.value.copy(activeProduct = null)
  }

  fun deleteScannedProduct(barcode: String) {
    viewModelScope.launch {
      repository.deleteScanHistory(barcode)
    }
  }

  fun searchOnlineOpenFoodFacts(query: String) {
    val clean = query.trim()
    if (clean.length < 2) {
      _offSearchState.value = OffSearchUiState(
        errorMessage = "Tapez au moins 2 caractères pour rechercher sur Open Food Facts."
      )
      return
    }
    viewModelScope.launch {
      _offSearchState.value = OffSearchUiState(isSearching = true, lastQuery = clean)
      val res = repository.searchOpenFoodFacts(clean)
      res.fold(
        onSuccess = { hits ->
          _offSearchState.value = OffSearchUiState(
            isSearching = false,
            lastQuery = clean,
            hits = hits
          )
        },
        onFailure = { err ->
          _offSearchState.value = OffSearchUiState(
            isSearching = false,
            lastQuery = clean,
            errorMessage = "Recherche en ligne impossible : ${err.localizedMessage ?: "erreur réseau"}."
          )
        }
      )
    }
  }

  fun clearOnlineSearch() {
    _offSearchState.value = OffSearchUiState()
  }

  fun toggleRecipeFavorite(recipeId: String) {
    viewModelScope.launch {
      repository.toggleRecipeFavorite(recipeId)
    }
  }
}
