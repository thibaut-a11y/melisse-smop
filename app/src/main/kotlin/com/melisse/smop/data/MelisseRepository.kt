package com.melisse.smop.data

import android.content.Context
import com.melisse.smop.data.local.AssetCatalogLoader
import com.melisse.smop.data.local.MelisseDatabaseHelper
import com.melisse.smop.data.local.MelissePreferences
import com.melisse.smop.data.remote.OpenFoodFactsClient
import com.melisse.smop.domain.model.AppSettings
import com.melisse.smop.domain.model.AppThemePalette
import com.melisse.smop.domain.model.DailyCheckIn
import com.melisse.smop.domain.model.DailyFlowEntry
import com.melisse.smop.domain.model.FlowIntensity
import com.melisse.smop.domain.model.FoodItem
import com.melisse.smop.domain.model.OffSearchHit
import com.melisse.smop.domain.model.PredefinedSymptoms
import com.melisse.smop.domain.model.RecipeItem
import com.melisse.smop.domain.model.ScannedProduct
import com.melisse.smop.domain.model.SymptomCategory
import com.melisse.smop.domain.model.SymptomDefinition
import com.melisse.smop.domain.model.ThemeModePreference
import com.melisse.smop.notifications.DailyReminderScheduler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDate

class MelisseRepository(context: Context) {
  private val appContext = context.applicationContext
  private val db = MelisseDatabaseHelper(appContext)
  private val preferences = MelissePreferences(appContext)
  private val offClient = OpenFoodFactsClient()
  private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

  private var embeddedRecipes: List<RecipeItem> = emptyList()

  private val _settings = MutableStateFlow(preferences.load())
  val settings: StateFlow<AppSettings> = _settings.asStateFlow()

  private val _dailyFlows = MutableStateFlow<List<DailyFlowEntry>>(emptyList())
  val dailyFlows: StateFlow<List<DailyFlowEntry>> = _dailyFlows.asStateFlow()

  private val _excludedCycleStarts = MutableStateFlow<Set<LocalDate>>(emptySet())
  val excludedCycleStarts: StateFlow<Set<LocalDate>> = _excludedCycleStarts.asStateFlow()

  private val _checkIns = MutableStateFlow<List<DailyCheckIn>>(emptyList())
  val checkIns: StateFlow<List<DailyCheckIn>> = _checkIns.asStateFlow()

  private val _symptomsCatalog = MutableStateFlow(PredefinedSymptoms.all)
  val symptomsCatalog: StateFlow<List<SymptomDefinition>> = _symptomsCatalog.asStateFlow()

  private val _scanHistory = MutableStateFlow<List<ScannedProduct>>(emptyList())
  val scanHistory: StateFlow<List<ScannedProduct>> = _scanHistory.asStateFlow()

  private val _favoriteRecipeIds = MutableStateFlow<Set<String>>(emptySet())
  val favoriteRecipeIds: StateFlow<Set<String>> = _favoriteRecipeIds.asStateFlow()

  private val _foods = MutableStateFlow<List<FoodItem>>(emptyList())
  val foods: StateFlow<List<FoodItem>> = _foods.asStateFlow()

  private val _recipes = MutableStateFlow<List<RecipeItem>>(emptyList())
  val recipes: StateFlow<List<RecipeItem>> = _recipes.asStateFlow()

  init {
    DailyReminderScheduler.ensureNotificationChannel(appContext)
    DailyReminderScheduler.syncSchedule(appContext, _settings.value)
    scope.launch {
      _foods.value = AssetCatalogLoader.loadFoods(appContext)
      embeddedRecipes = AssetCatalogLoader.loadRecipes(appContext)
      reloadUserState()
    }
  }

  private fun reloadUserState() {
    _dailyFlows.value = db.getAllDailyFlows()
    _excludedCycleStarts.value = db.getExcludedCycleStartDates()
    _checkIns.value = db.getAllCheckIns()
    _scanHistory.value = db.getScanHistory()
    _favoriteRecipeIds.value = db.getFavoriteRecipeIds()
    val custom = db.getCustomSymptoms()
    _symptomsCatalog.value = (PredefinedSymptoms.all + custom).distinctBy { it.name.lowercase() }
    refreshRecipesFlow()
  }

  private fun refreshRecipesFlow() {
    val customRecipes = db.getCustomRecipes()
    _recipes.value = customRecipes + embeddedRecipes
  }

  fun updatePalette(palette: AppThemePalette) {
    val updated = _settings.value.copy(palette = palette)
    _settings.value = updated
    preferences.save(updated)
  }

  fun updateCustomSeedColor(argb: Int) {
    val updated = _settings.value.copy(
      customSeedArgb = argb,
      palette = AppThemePalette.PERSONNALISEE
    )
    _settings.value = updated
    preferences.save(updated)
  }

  fun updateThemeMode(mode: ThemeModePreference) {
    val updated = _settings.value.copy(themeMode = mode)
    _settings.value = updated
    preferences.save(updated)
  }

  fun updateCycleBounds(minDays: Int, maxDays: Int) {
    val safeMin = minDays.coerceIn(14, 28)
    val safeMax = maxDays.coerceIn(safeMin + 3, 60)
    val updated = _settings.value.copy(minNormalCycleDays = safeMin, maxNormalCycleDays = safeMax)
    _settings.value = updated
    preferences.save(updated)
  }

  fun updateDailyReminder(enabled: Boolean, hour: Int, minute: Int) {
    val updated = _settings.value.copy(
      dailyReminderEnabled = enabled,
      dailyReminderHour = hour.coerceIn(0, 23),
      dailyReminderMinute = minute.coerceIn(0, 59)
    )
    _settings.value = updated
    preferences.save(updated)
    DailyReminderScheduler.syncSchedule(appContext, updated)
  }

  fun hasPromptedNotificationPermission(): Boolean = preferences.hasPromptedNotificationPermission()

  fun markNotificationPermissionPrompted() {
    preferences.markNotificationPermissionPrompted()
  }

  suspend fun setDailyFlow(date: LocalDate, flow: FlowIntensity?, note: String? = null) = withContext(Dispatchers.IO) {
    if (flow == null) {
      db.deleteDailyFlow(date)
    } else {
      val existingNote = _dailyFlows.value.firstOrNull { it.date == date }?.note.orEmpty()
      val finalNote = note?.trim() ?: existingNote
      db.upsertDailyFlow(DailyFlowEntry(date = date, flow = flow, note = finalNote))
    }
    _dailyFlows.value = db.getAllDailyFlows()
  }

  suspend fun deleteCycleRange(startDate: LocalDate, endDate: LocalDate) = withContext(Dispatchers.IO) {
    db.deleteDailyFlowsInRange(startDate, endDate)
    db.setCycleExcluded(startDate, false)
    _dailyFlows.value = db.getAllDailyFlows()
    _excludedCycleStarts.value = db.getExcludedCycleStartDates()
  }

  suspend fun setCycleExcluded(startDate: LocalDate, excluded: Boolean) = withContext(Dispatchers.IO) {
    db.setCycleExcluded(startDate, excluded)
    _excludedCycleStarts.value = db.getExcludedCycleStartDates()
  }

  suspend fun saveCheckIn(checkIn: DailyCheckIn) = withContext(Dispatchers.IO) {
    db.upsertCheckIn(checkIn)
    _checkIns.value = db.getAllCheckIns()
  }

  suspend fun addCustomSymptom(name: String, category: SymptomCategory) = withContext(Dispatchers.IO) {
    val trimmed = name.trim()
    if (trimmed.isNotEmpty()) {
      db.addCustomSymptom(SymptomDefinition(trimmed, category))
      val custom = db.getCustomSymptoms()
      _symptomsCatalog.value = (PredefinedSymptoms.all + custom).distinctBy { it.name.lowercase() }
    }
  }

  suspend fun toggleRecipeFavorite(recipeId: String) = withContext(Dispatchers.IO) {
    val currentlyFav = _favoriteRecipeIds.value.contains(recipeId)
    db.setRecipeFavorite(recipeId, !currentlyFav)
    _favoriteRecipeIds.value = db.getFavoriteRecipeIds()
  }

  suspend fun saveCustomRecipe(recipe: RecipeItem) = withContext(Dispatchers.IO) {
    db.upsertCustomRecipe(recipe.copy(isCustom = true))
    refreshRecipesFlow()
  }

  suspend fun deleteCustomRecipe(recipeId: String) = withContext(Dispatchers.IO) {
    db.deleteCustomRecipe(recipeId)
    _favoriteRecipeIds.value = db.getFavoriteRecipeIds()
    refreshRecipesFlow()
  }

  suspend fun fetchAndStoreBarcode(barcode: String): Result<ScannedProduct?> {
    val result = offClient.fetchProductByBarcode(barcode)
    val product = result.getOrNull()
    if (product != null) {
      withContext(Dispatchers.IO) {
        db.upsertScannedProduct(product)
        _scanHistory.value = db.getScanHistory()
      }
    }
    return result
  }

  suspend fun deleteScanHistory(barcode: String) = withContext(Dispatchers.IO) {
    db.deleteScanHistoryItem(barcode)
    _scanHistory.value = db.getScanHistory()
  }

  suspend fun searchOpenFoodFacts(query: String): Result<List<OffSearchHit>> =
    offClient.searchProducts(query)
}
