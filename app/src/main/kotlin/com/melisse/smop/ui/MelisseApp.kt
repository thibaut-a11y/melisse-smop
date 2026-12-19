package com.melisse.smop.ui

import android.Manifest
import android.content.Intent
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.LocalFlorist
import androidx.compose.material.icons.outlined.QrCodeScanner
import androidx.compose.material.icons.outlined.RestaurantMenu
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.melisse.smop.domain.model.FoodItem
import com.melisse.smop.notifications.DailyReminderScheduler
import com.melisse.smop.ui.screens.CycleScreen
import com.melisse.smop.ui.screens.FoodLibraryScreen
import com.melisse.smop.ui.screens.JournalScreen
import com.melisse.smop.ui.screens.MealsScreen
import com.melisse.smop.ui.screens.ScannerScreen
import com.melisse.smop.ui.screens.SettingsScreen
import java.time.LocalDate

@Composable
fun MelisseApp(
  viewModel: MelisseViewModel,
  requestedTab: MelisseTab? = null,
  onConsumeRequestedTab: () -> Unit = {}
) {
  val context = LocalContext.current
  val settings by viewModel.settings.collectAsStateWithLifecycle()
  val cycleSummary by viewModel.cycleSummary.collectAsStateWithLifecycle()
  val dailyFlowsByDate by viewModel.dailyFlowsByDate.collectAsStateWithLifecycle()
  val checkInsByDate by viewModel.checkInsByDate.collectAsStateWithLifecycle()
  val symptomsCatalog by viewModel.symptomsCatalog.collectAsStateWithLifecycle()
  val scanHistory by viewModel.scanHistory.collectAsStateWithLifecycle()
  val favoriteRecipeIds by viewModel.favoriteRecipeIds.collectAsStateWithLifecycle()
  val foods by viewModel.foods.collectAsStateWithLifecycle()
  val recipes by viewModel.recipes.collectAsStateWithLifecycle()
  val scannerState by viewModel.scannerState.collectAsStateWithLifecycle()
  val offSearchState by viewModel.offSearchState.collectAsStateWithLifecycle()
  val snackbarMessage by viewModel.snackbarMessage.collectAsStateWithLifecycle()
  val exportText by viewModel.exportText.collectAsStateWithLifecycle()

  var currentTab by rememberSaveable { mutableStateOf(MelisseTab.CYCLE) }
  var showSettings by rememberSaveable { mutableStateOf(false) }
  var selectedFood by remember { mutableStateOf<FoodItem?>(null) }
  var hasNotifPermission by remember {
    mutableStateOf(DailyReminderScheduler.hasNotificationPermission(context))
  }

  val notifPermissionLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.RequestPermission()
  ) { granted ->
    hasNotifPermission = granted || DailyReminderScheduler.hasNotificationPermission(context)
    if (hasNotifPermission) {
      DailyReminderScheduler.syncSchedule(context, settings)
    }
  }

  val snackbarHostState = remember { SnackbarHostState() }

  LaunchedEffect(requestedTab) {
    if (requestedTab != null) {
      showSettings = false
      currentTab = requestedTab
      onConsumeRequestedTab()
    }
  }

  LaunchedEffect(settings.dailyReminderEnabled) {
    hasNotifPermission = DailyReminderScheduler.hasNotificationPermission(context)
    if (
      Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
      settings.dailyReminderEnabled &&
      !hasNotifPermission &&
      !viewModel.hasPromptedNotificationPermission()
    ) {
      viewModel.markNotificationPermissionPrompted()
      notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
    }
  }

  LaunchedEffect(snackbarMessage) {
    val msg = snackbarMessage
    if (!msg.isNullOrBlank()) {
      snackbarHostState.showSnackbar(msg)
      viewModel.consumeSnackbar()
    }
  }

  BackHandler(enabled = showSettings || selectedFood != null || scannerState.activeProduct != null || currentTab != MelisseTab.CYCLE) {
    when {
      showSettings -> showSettings = false
      scannerState.activeProduct != null -> viewModel.closeScannedProduct()
      selectedFood != null -> selectedFood = null
      currentTab != MelisseTab.CYCLE -> currentTab = MelisseTab.CYCLE
    }
  }

  val shareSummary = {
    val sendIntent = Intent(Intent.ACTION_SEND).apply {
      type = "text/plain"
      putExtra(Intent.EXTRA_SUBJECT, "Suivi SMOP - Mélisse")
      putExtra(Intent.EXTRA_TEXT, exportText)
    }
    context.startActivity(Intent.createChooser(sendIntent, "Partager le récapitulatif"))
  }

  BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
    val useNavigationRail = maxWidth >= 600.dp

    Scaffold(
      contentWindowInsets = WindowInsets.safeDrawing,
      snackbarHost = { SnackbarHost(snackbarHostState) },
      containerColor = MaterialTheme.colorScheme.background,
      bottomBar = {
        if (!useNavigationRail && !showSettings) {
          androidx.compose.foundation.layout.Column {
            HorizontalDivider(
              thickness = 1.dp,
              color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
            )
            NavigationBar(
              containerColor = MaterialTheme.colorScheme.surface,
              tonalElevation = 2.dp
            ) {
              val navColors = NavigationBarItemDefaults.colors(
                selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                selectedTextColor = MaterialTheme.colorScheme.primary,
                indicatorColor = MaterialTheme.colorScheme.primaryContainer
              )
              MelisseTab.entries.forEach { tab ->
                NavigationBarItem(
                  selected = currentTab == tab,
                  onClick = { currentTab = tab },
                  colors = navColors,
                  icon = {
                    Icon(
                      imageVector = tabIcon(tab),
                      contentDescription = tab.label
                    )
                  },
                  label = {
                    Text(
                      text = tab.label,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis
                    )
                  }
                )
              }
            }
          }
        }
      }
    ) { innerPadding ->
      Row(
        modifier = Modifier
          .fillMaxSize()
          .padding(innerPadding)
      ) {
        if (useNavigationRail && !showSettings) {
          val railColors = NavigationRailItemDefaults.colors(
            selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
            selectedTextColor = MaterialTheme.colorScheme.primary,
            indicatorColor = MaterialTheme.colorScheme.primaryContainer
          )
          NavigationRail(containerColor = MaterialTheme.colorScheme.surface) {
            MelisseTab.entries.forEach { tab ->
              NavigationRailItem(
                selected = currentTab == tab,
                onClick = { currentTab = tab },
                colors = railColors,
                icon = { Icon(tabIcon(tab), contentDescription = tab.label) },
                label = { Text(tab.label, maxLines = 1) }
              )
            }
          }
        }

        if (showSettings) {
          SettingsScreen(
            settings = settings,
            cyclesCount = cycleSummary.computedCycles.size,
            checkInsCount = checkInsByDate.size,
            scansCount = scanHistory.size,
            customRecipesCount = recipes.count { it.isCustom },
            hasNotificationPermission = hasNotifPermission,
            onSelectPalette = viewModel::updatePalette,
            onSelectThemeMode = viewModel::updateThemeMode,
            onUpdateCycleBounds = viewModel::updateCycleBounds,
            onUpdateDailyReminder = { enabled, hour, minute ->
              viewModel.updateDailyReminder(enabled, hour, minute)
              if (enabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                !DailyReminderScheduler.hasNotificationPermission(context)
              ) {
                notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
              }
            },
            onRequestNotificationPermission = {
              if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
              }
            },
            onSendTestNotification = {
              if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                !DailyReminderScheduler.hasNotificationPermission(context)
              ) {
                notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
              } else {
                viewModel.sendTestNotification()
              }
            },
            onShareMedicalSummary = shareSummary,
            onBack = { showSettings = false },
            modifier = Modifier.weight(1f),
            onSelectCustomSeedColor = viewModel::updateCustomSeedColor
          )
        } else {
          AnimatedContent(
            targetState = currentTab,
            transitionSpec = {
              fadeIn(tween(180)) togetherWith fadeOut(tween(140))
            },
            label = "tabTransition",
            modifier = Modifier.weight(1f)
          ) { activeTab ->
            when (activeTab) {
              MelisseTab.CYCLE -> CycleScreen(
                summary = cycleSummary,
                dailyFlowsByDate = dailyFlowsByDate,
                journalDates = checkInsByDate.keys,
                minNormalDays = settings.minNormalCycleDays,
                maxNormalDays = settings.maxNormalCycleDays,
                onSetDailyFlow = { date, flow, note ->
                  viewModel.setDailyFlow(date, flow, note)
                },
                onDeleteCyclePeriod = { start, end ->
                  viewModel.deleteCyclePeriod(start, end)
                },
                onToggleCycleExcluded = { start, excluded ->
                  viewModel.toggleCycleExcluded(start, excluded)
                },
                onExportSummary = shareSummary,
                onOpenSettings = { showSettings = true },
                onOpenJournal = { currentTab = MelisseTab.JOURNAL }
              )

              MelisseTab.JOURNAL -> JournalScreen(
                checkInsByDate = checkInsByDate,
                dailyFlowsByDate = dailyFlowsByDate,
                symptomsCatalog = symptomsCatalog,
                onSaveCheckIn = viewModel::saveCheckIn,
                onSetDailyFlow = { date, flow, note ->
                  viewModel.setDailyFlow(date, flow, note)
                },
                onAddCustomSymptom = viewModel::addCustomSymptom,
                onOpenSettings = { showSettings = true }
              )

              MelisseTab.SCANNER -> ScannerScreen(
                scannerState = scannerState,
                scanHistory = scanHistory,
                foodsCatalog = foods,
                onManualBarcodeChange = viewModel::updateManualBarcode,
                onBarcodeLookup = viewModel::scanBarcode,
                onOpenHistoryProduct = viewModel::openScannedProduct,
                onDeleteHistoryProduct = viewModel::deleteScannedProduct,
                onDismissProduct = viewModel::closeScannedProduct,
                onSelectAlternativeFood = { food ->
                  selectedFood = food
                  currentTab = MelisseTab.ALIMENTS
                },
                onOpenSettings = { showSettings = true }
              )

              MelisseTab.ALIMENTS -> FoodLibraryScreen(
                foods = foods,
                offSearchState = offSearchState,
                selectedFood = selectedFood,
                onSelectFood = { selectedFood = it },
                onSearchOnlineOff = viewModel::searchOnlineOpenFoodFacts,
                onClearOnlineOff = viewModel::clearOnlineSearch,
                onOpenOnlineHitBarcode = { barcode ->
                  currentTab = MelisseTab.SCANNER
                  viewModel.scanBarcode(barcode)
                },
                onOpenSettings = { showSettings = true }
              )

              MelisseTab.PLATS -> MealsScreen(
                recipes = recipes,
                favoriteIds = favoriteRecipeIds,
                todayCheckIn = checkInsByDate[LocalDate.now()],
                onToggleFavorite = viewModel::toggleRecipeFavorite,
                onSaveCustomRecipe = viewModel::saveCustomRecipe,
                onDeleteCustomRecipe = viewModel::deleteCustomRecipe,
                onOpenSettings = { showSettings = true }
              )
            }
          }
        }
      }
    }
  }
}

private fun tabIcon(tab: MelisseTab): ImageVector = when (tab) {
  MelisseTab.CYCLE -> Icons.Outlined.CalendarMonth
  MelisseTab.JOURNAL -> Icons.Outlined.EditNote
  MelisseTab.SCANNER -> Icons.Outlined.QrCodeScanner
  MelisseTab.ALIMENTS -> Icons.Outlined.LocalFlorist
  MelisseTab.PLATS -> Icons.Outlined.RestaurantMenu
}
