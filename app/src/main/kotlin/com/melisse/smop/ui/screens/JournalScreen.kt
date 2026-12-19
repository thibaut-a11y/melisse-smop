package com.melisse.smop.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.ChevronLeft
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.melisse.smop.domain.model.DailyCheckIn
import com.melisse.smop.domain.model.DailyFlowEntry
import com.melisse.smop.domain.model.FlowIntensity
import com.melisse.smop.domain.model.SymptomCategory
import com.melisse.smop.domain.model.SymptomDefinition
import com.melisse.smop.ui.components.DailyFlowSelectorCard
import com.melisse.smop.ui.components.EmptyStateCard
import com.melisse.smop.ui.components.MelisseCard
import com.melisse.smop.ui.components.MetricTile
import com.melisse.smop.ui.components.SectionHeader
import com.melisse.smop.ui.components.SymptomVectorGlyph
import com.melisse.smop.ui.components.WellnessAxisGlyph
import com.melisse.smop.ui.components.WellnessTrendChart
import com.melisse.smop.ui.theme.LocalSmopColors
import com.melisse.smop.ui.theme.wellnessLevelColors
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.TemporalAdjusters
import java.util.Locale

enum class JournalViewMode(val label: String) {
  SAISIE("Saisie du jour"),
  TABLEAU("Tableau")
}

private val frFullDate = DateTimeFormatter.ofPattern("EEEE d MMMM", Locale.FRANCE)
private val frCompactDate = DateTimeFormatter.ofPattern("dd/MM", Locale.FRANCE)
private val frDayLetter = listOf("L", "M", "M", "J", "V", "S", "D")

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun JournalScreen(
  checkInsByDate: Map<LocalDate, DailyCheckIn>,
  symptomsCatalog: List<SymptomDefinition>,
  onSaveCheckIn: (DailyCheckIn) -> Unit,
  onAddCustomSymptom: (String, SymptomCategory) -> Unit,
  onOpenSettings: () -> Unit,
  modifier: Modifier = Modifier,
  dailyFlowsByDate: Map<LocalDate, DailyFlowEntry> = emptyMap(),
  onSetDailyFlow: (LocalDate, FlowIntensity?, String?) -> Unit = { _, _, _ -> },
  today: LocalDate = LocalDate.now(),
  initialMode: JournalViewMode = JournalViewMode.SAISIE
) {
  var viewMode by remember { mutableStateOf(initialMode) }
  var selectedDate by remember { mutableStateOf(today) }
  var periodDays by remember { mutableIntStateOf(14) }
  var activeSymptomCategory by remember { mutableStateOf(SymptomCategory.CYCLE_DOULEURS) }
  var showAddSymptomDialog by remember { mutableStateOf(false) }

  var showStressLine by remember { mutableStateOf(true) }
  var showMoodLine by remember { mutableStateOf(true) }
  var showEnergyLine by remember { mutableStateOf(true) }
  var showSleepLine by remember { mutableStateOf(false) }
  var inspectedTableDate by remember { mutableStateOf<LocalDate?>(null) }

  val existing = checkInsByDate[selectedDate]
  var stress by remember(selectedDate, existing) { mutableIntStateOf(existing?.stress ?: 2) }
  var mood by remember(selectedDate, existing) { mutableIntStateOf(existing?.mood ?: 3) }
  var energy by remember(selectedDate, existing) { mutableIntStateOf(existing?.energy ?: 3) }
  var sleep by remember(selectedDate, existing) { mutableIntStateOf(existing?.sleep ?: 3) }
  var note by remember(selectedDate, existing) { mutableStateOf(existing?.note ?: "") }
  val symptomLevels = remember(selectedDate, existing) {
    mutableStateMapOf<String, Int>().apply {
      existing?.symptoms?.let { putAll(it) }
    }
  }

  LaunchedEffect(existing) {
    if (existing != null) {
      stress = existing.stress
      mood = existing.mood
      energy = existing.energy
      sleep = existing.sleep
      note = existing.note
      symptomLevels.clear()
      symptomLevels.putAll(existing.symptoms)
    }
  }

  LazyColumn(
    modifier = modifier.fillMaxSize(),
    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp)
  ) {
    item {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Text(
          text = "Journal",
          style = MaterialTheme.typography.headlineMedium,
          color = MaterialTheme.colorScheme.onBackground,
          modifier = Modifier.weight(1f)
        )
        IconButton(onClick = onOpenSettings, modifier = Modifier.size(48.dp)) {
          Icon(Icons.Outlined.Settings, contentDescription = "Paramètres")
        }
      }
    }

    item {
      SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
        JournalViewMode.entries.forEachIndexed { index, mode ->
          SegmentedButton(
            selected = viewMode == mode,
            onClick = { viewMode = mode },
            shape = SegmentedButtonDefaults.itemShape(index = index, count = JournalViewMode.entries.size),
            colors = SegmentedButtonDefaults.colors(
              activeContainerColor = MaterialTheme.colorScheme.primaryContainer,
              activeContentColor = MaterialTheme.colorScheme.onPrimaryContainer
            ),
            modifier = Modifier.height(48.dp)
          ) {
            Text(mode.label)
          }
        }
      }
    }

    if (viewMode == JournalViewMode.SAISIE) {
      item {
        WeekDayStripCard(
          selectedDate = selectedDate,
          today = today,
          savedDates = checkInsByDate.keys,
          flowDates = dailyFlowsByDate.keys,
          onSelectDate = { selectedDate = it }
        )
      }

      item {
        val dayFlow = dailyFlowsByDate[selectedDate]?.flow
        DailyFlowSelectorCard(
          title = "Flux des règles",
          subtitle = if (dayFlow != null) {
            "Règles notées · ${dayFlow.label}"
          } else {
            "Laissez sur Aucun si vous n'avez pas vos règles"
          },
          selectedFlow = dayFlow,
          onSelectFlow = { flow -> onSetDailyFlow(selectedDate, flow, null) }
        )
      }

      item {
        MelisseCard(modifier = Modifier.fillMaxWidth()) {
          Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
          ) {
            Text(
              text = "Ressenti du jour",
              style = MaterialTheme.typography.titleMedium,
              color = MaterialTheme.colorScheme.onSurface
            )
            InteractiveWellnessMeter(
              axisKey = "stress",
              label = "Stress",
              value = stress,
              labels = listOf("Très calme", "Calme", "Modéré", "Élevé", "Intense"),
              invertColors = true,
              onSelect = { stress = it }
            )
            InteractiveWellnessMeter(
              axisKey = "mood",
              label = "Humeur",
              value = mood,
              labels = listOf("Difficile", "Maussade", "Neutre", "Positive", "Sereine"),
              invertColors = false,
              onSelect = { mood = it }
            )
            InteractiveWellnessMeter(
              axisKey = "energy",
              label = "Énergie",
              value = energy,
              labels = listOf("Épuisée", "Basse", "Moyenne", "Bonne", "En forme"),
              invertColors = false,
              onSelect = { energy = it }
            )
            InteractiveWellnessMeter(
              axisKey = "sleep",
              label = "Sommeil",
              value = sleep,
              labels = listOf("Très agité", "Léger", "Correct", "Bon", "Réparateur"),
              invertColors = false,
              onSelect = { sleep = it }
            )
          }
        }
      }

      item {
        SymptomsVisualCard(
          symptomsCatalog = symptomsCatalog,
          symptomLevels = symptomLevels,
          activeCategory = activeSymptomCategory,
          onSelectCategory = { activeSymptomCategory = it },
          onToggleSymptom = { name ->
            val current = symptomLevels[name] ?: 0
            val next = (current + 1) % 4
            if (next == 0) symptomLevels.remove(name) else symptomLevels[name] = next
          },
          onAddCustomClick = { showAddSymptomDialog = true }
        )
      }

      item {
        MelisseCard(modifier = Modifier.fillMaxWidth()) {
          Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
          ) {
            OutlinedTextField(
              value = note,
              onValueChange = { note = it },
              label = { Text("Note de la journée (optionnel)") },
              placeholder = { Text("Repas, activité, contexte...") },
              shape = RoundedCornerShape(16.dp),
              modifier = Modifier.fillMaxWidth(),
              maxLines = 4
            )
            Button(
              onClick = {
                onSaveCheckIn(
                  DailyCheckIn(
                    date = selectedDate,
                    stress = stress,
                    mood = mood,
                    energy = energy,
                    sleep = sleep,
                    symptoms = symptomLevels.toMap(),
                    note = note.trim()
                  )
                )
              },
              shape = RoundedCornerShape(999.dp),
              modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
            ) {
              Icon(Icons.Outlined.Check, contentDescription = null, modifier = Modifier.size(18.dp))
              Spacer(Modifier.width(8.dp))
              Text("Enregistrer la journée")
            }
          }
        }
      }
    } else {
      item {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          val chipColors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
          )
          listOf(7, 14, 30).forEach { days ->
            FilterChip(
              selected = periodDays == days,
              onClick = { periodDays = days },
              label = { Text("$days jours") },
              colors = chipColors,
              modifier = Modifier.height(44.dp)
            )
          }
        }
      }

      val cutoff = today.minusDays((periodDays - 1).toLong())
      val filteredLogsDesc = checkInsByDate.values
        .filter { !it.date.isBefore(cutoff) && !it.date.isAfter(today) }
        .sortedByDescending { it.date }

      if (filteredLogsDesc.isEmpty()) {
        item {
          EmptyStateCard(
            icon = Icons.Outlined.EditNote,
            title = "Aucune entrée sur cette période",
            description = "Enregistrez votre première journée pour activer les courbes et le tableau de suivi.",
            actionLabel = "Remplir aujourd'hui",
            onAction = {
              selectedDate = today
              viewMode = JournalViewMode.SAISIE
            }
          )
        }
      } else {
        val activeInspected = inspectedTableDate?.takeIf { d -> filteredLogsDesc.any { it.date == d } }
          ?: filteredLogsDesc.first().date

        item {
          WellnessSummaryMetricsCard(logs = filteredLogsDesc)
        }

        item {
          InteractiveWellnessChartCard(
            logsAsc = filteredLogsDesc.reversed(),
            selectedDate = activeInspected,
            showStress = showStressLine,
            showMood = showMoodLine,
            showEnergy = showEnergyLine,
            showSleep = showSleepLine,
            onToggleStress = { showStressLine = !showStressLine },
            onToggleMood = { showMoodLine = !showMoodLine },
            onToggleEnergy = { showEnergyLine = !showEnergyLine },
            onToggleSleep = { showSleepLine = !showSleepLine },
            onSelectDate = { inspectedTableDate = it }
          )
        }

        val inspectedDay = filteredLogsDesc.firstOrNull { it.date == activeInspected }
        if (inspectedDay != null) {
          item {
            AnimatedVisibility(
              visible = true,
              enter = fadeIn() + expandVertically(),
              exit = fadeOut() + shrinkVertically()
            ) {
              InspectedDayCard(
                day = inspectedDay,
                onEditDay = {
                  selectedDate = inspectedDay.date
                  viewMode = JournalViewMode.SAISIE
                }
              )
            }
          }
        }

        item {
          WellnessMatrixTableCard(
            logs = filteredLogsDesc,
            highlightedDate = activeInspected,
            onRowClick = { date -> inspectedTableDate = date }
          )
        }

        item {
          FrequentSymptomsCard(logs = filteredLogsDesc)
        }
      }
    }
  }

  if (showAddSymptomDialog) {
    AddCustomSymptomDialog(
      onDismiss = { showAddSymptomDialog = false },
      onAdd = { name, cat ->
        onAddCustomSymptom(name, cat)
        activeSymptomCategory = cat
        symptomLevels[name] = 1
        showAddSymptomDialog = false
      }
    )
  }
}

@Composable
private fun WeekDayStripCard(
  selectedDate: LocalDate,
  today: LocalDate,
  savedDates: Set<LocalDate>,
  flowDates: Set<LocalDate>,
  onSelectDate: (LocalDate) -> Unit
) {
  val smop = LocalSmopColors.current
  val weekStart = selectedDate.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
  val formattedDate = selectedDate.format(frFullDate).replaceFirstChar {
    if (it.isLowerCase()) it.titlecase(Locale.FRANCE) else it.toString()
  }

  MelisseCard(modifier = Modifier.fillMaxWidth()) {
    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        IconButton(
          onClick = { onSelectDate(selectedDate.minusWeeks(1)) },
          modifier = Modifier.size(44.dp)
        ) {
          Icon(Icons.Outlined.ChevronLeft, contentDescription = "Semaine précédente")
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
          Text(
            text = if (selectedDate == today) "Aujourd'hui · $formattedDate" else formattedDate,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface
          )
          if (selectedDate != today) {
            Text(
              text = "Revenir à aujourd'hui",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.primary,
              modifier = Modifier
                .clickable { onSelectDate(today) }
                .padding(top = 2.dp)
            )
          }
        }
        IconButton(
          onClick = {
            val next = selectedDate.plusWeeks(1)
            onSelectDate(if (next.isAfter(today)) today else next)
          },
          enabled = weekStart.plusDays(6).isBefore(today),
          modifier = Modifier.size(44.dp)
        ) {
          Icon(Icons.Outlined.ChevronRight, contentDescription = "Semaine suivante")
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
      ) {
        for (offset in 0..6) {
          val day = weekStart.plusDays(offset.toLong())
          val isFuture = day.isAfter(today)
          val isSelected = day == selectedDate
          val hasEntry = savedDates.contains(day)
          val hasFlow = flowDates.contains(day)

          val bg by animateColorAsState(
            targetValue = when {
              isSelected -> MaterialTheme.colorScheme.primary
              day == today -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
              else -> MaterialTheme.colorScheme.surfaceContainerLow
            },
            animationSpec = tween(200),
            label = "dayBg_$offset"
          )
          val fg = when {
            isSelected -> MaterialTheme.colorScheme.onPrimary
            isFuture -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f)
            else -> MaterialTheme.colorScheme.onSurface
          }

          Surface(
            onClick = { if (!isFuture) onSelectDate(day) },
            enabled = !isFuture,
            shape = RoundedCornerShape(14.dp),
            color = bg,
            modifier = Modifier
              .weight(1f)
              .height(58.dp)
          ) {
            Column(
              modifier = Modifier.padding(vertical = 6.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.SpaceBetween
            ) {
              Text(
                text = frDayLetter[offset],
                style = MaterialTheme.typography.labelSmall,
                color = if (isSelected) MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f)
                else MaterialTheme.colorScheme.onSurfaceVariant
              )
              Text(
                text = day.dayOfMonth.toString(),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = if (isSelected || day == today) FontWeight.Bold else FontWeight.Medium,
                color = fg
              )
              Row(
                horizontalArrangement = Arrangement.spacedBy(3.dp),
                verticalAlignment = Alignment.CenterVertically
              ) {
                Box(
                  modifier = Modifier
                    .size(5.dp)
                    .clip(CircleShape)
                    .background(
                      when {
                        hasEntry && isSelected -> MaterialTheme.colorScheme.onPrimary
                        hasEntry -> MaterialTheme.colorScheme.primary
                        else -> Color.Transparent
                      }
                    )
                )
                if (hasFlow) {
                  Box(
                    modifier = Modifier
                      .size(5.dp)
                      .clip(CircleShape)
                      .background(
                        if (isSelected) MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f)
                        else smop.cyclePeriod
                      )
                  )
                }
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun InteractiveWellnessMeter(
  axisKey: String,
  label: String,
  value: Int,
  labels: List<String>,
  invertColors: Boolean,
  onSelect: (Int) -> Unit
) {
  val smop = LocalSmopColors.current
  val (chosenBg, chosenAccent, chosenFg) = wellnessLevelColors(smop, value, invertColors)
  val animatedAccent by animateColorAsState(
    targetValue = chosenAccent,
    animationSpec = tween(240),
    label = "axisAccent_$axisKey"
  )

  Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically
    ) {
      Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        WellnessAxisGlyph(axisKey = axisKey, tint = animatedAccent)
        Text(
          text = label,
          style = MaterialTheme.typography.titleSmall,
          color = MaterialTheme.colorScheme.onSurface
        )
      }
      AnimatedContent(
        targetState = labels[(value - 1).coerceIn(0, 4)],
        transitionSpec = { fadeIn(tween(150)) togetherWith fadeOut(tween(150)) },
        label = "axisStateLabel_$axisKey"
      ) { stateLabel ->
        Text(
          text = "$stateLabel · $value/5",
          style = MaterialTheme.typography.labelLarge,
          color = animatedAccent
        )
      }
    }

    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(7.dp)
    ) {
      for (step in 1..5) {
        val filled = step <= value
        val selected = step == value

        val targetBg = if (filled) chosenBg else MaterialTheme.colorScheme.surfaceContainerLow
        val animBg by animateColorAsState(
          targetValue = targetBg,
          animationSpec = tween(durationMillis = 280, easing = FastOutSlowInEasing),
          label = "meterStepBg_${axisKey}_$step"
        )
        val targetBorder = when {
          selected -> chosenAccent
          filled -> chosenAccent.copy(alpha = 0.30f)
          else -> MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)
        }
        val animBorder by animateColorAsState(
          targetValue = targetBorder,
          animationSpec = tween(durationMillis = 240),
          label = "meterStepBorder_${axisKey}_$step"
        )
        val animScale by animateFloatAsState(
          targetValue = if (selected) 1.07f else 1f,
          animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
          ),
          label = "meterStepScale_${axisKey}_$step"
        )

        Surface(
          onClick = { onSelect(step) },
          modifier = Modifier
            .weight(1f)
            .height(46.dp)
            .graphicsLayer {
              scaleX = animScale
              scaleY = animScale
            },
          shape = RoundedCornerShape(13.dp),
          color = animBg,
          border = BorderStroke(if (selected) 2.dp else 1.dp, animBorder)
        ) {
          Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
          ) {
            Text(
              text = step.toString(),
              style = MaterialTheme.typography.labelLarge,
              fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
              color = if (filled) chosenFg else MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (selected) {
              Spacer(Modifier.height(2.dp))
              Box(
                modifier = Modifier
                  .size(width = 14.dp, height = 3.dp)
                  .clip(RoundedCornerShape(999.dp))
                  .background(chosenAccent)
              )
            }
          }
        }
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SymptomsVisualCard(
  symptomsCatalog: List<SymptomDefinition>,
  symptomLevels: Map<String, Int>,
  activeCategory: SymptomCategory,
  onSelectCategory: (SymptomCategory) -> Unit,
  onToggleSymptom: (String) -> Unit,
  onAddCustomClick: () -> Unit
) {
  val smop = LocalSmopColors.current
  val grouped = remember(symptomsCatalog) { symptomsCatalog.groupBy { it.category } }
  val activeItems = remember(symptomLevels, symptomsCatalog) {
    symptomLevels.entries.sortedByDescending { it.value }
  }

  MelisseCard(modifier = Modifier.fillMaxWidth()) {
    Column(
      modifier = Modifier.padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
      SectionHeader(
        title = "Symptômes ressentis",
        action = {
          FilledTonalButton(
            onClick = onAddCustomClick,
            modifier = Modifier.height(40.dp),
            contentPadding = PaddingValues(horizontal = 12.dp)
          ) {
            Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(4.dp))
            Text("Autre")
          }
        }
      )

      // Résumé compact des symptômes sélectionnés aujourd'hui
      AnimatedVisibility(
        visible = activeItems.isNotEmpty(),
        enter = fadeIn() + expandVertically(),
        exit = fadeOut() + shrinkVertically()
      ) {
        Surface(
          shape = RoundedCornerShape(16.dp),
          color = smop.heroBottom,
          modifier = Modifier.fillMaxWidth()
        ) {
          Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
          ) {
            Text(
              text = "Actifs aujourd'hui (${activeItems.size})",
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            FlowRow(
              horizontalArrangement = Arrangement.spacedBy(6.dp),
              verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
              activeItems.forEach { (name, level) ->
                val (pillBg, pillAccent, pillFg) = symptomLevelStyle(smop, level)
                Surface(
                  shape = RoundedCornerShape(999.dp),
                  color = pillBg,
                  modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .clickable { onToggleSymptom(name) }
                ) {
                  Row(
                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                  ) {
                    Text(
                      text = name,
                      style = MaterialTheme.typography.labelSmall,
                      fontWeight = FontWeight.SemiBold,
                      color = pillFg
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                      repeat(level) {
                        Box(
                          modifier = Modifier
                            .size(5.dp)
                            .clip(CircleShape)
                            .background(pillAccent)
                        )
                      }
                    }
                  }
                }
              }
            }
          }
        }
      }

      // Onglets catégories compacts colorés
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        SymptomCategory.entries.forEach { cat ->
          val selected = activeCategory == cat
          val catCount = grouped[cat].orEmpty().count { (symptomLevels[it.name] ?: 0) > 0 }
          val (catBg, catFg) = when (cat) {
            SymptomCategory.CYCLE_DOULEURS -> smop.cardTintRose to smop.onCardTintRose
            SymptomCategory.METABOLIQUE_DIGESTION -> smop.cardTintSage to smop.onCardTintSage
            SymptomCategory.PEAU_HORMONAL -> smop.cardTintLilac to smop.onCardTintLilac
          }
          val pillColor by animateColorAsState(
            targetValue = if (selected) catBg else MaterialTheme.colorScheme.surfaceContainerLow,
            animationSpec = tween(200),
            label = "symCatBg_${cat.name}"
          )
          Surface(
            onClick = { onSelectCategory(cat) },
            modifier = Modifier.weight(1f),
            shape = RoundedCornerShape(14.dp),
            color = pillColor,
            border = if (selected) BorderStroke(1.5.dp, catFg.copy(alpha = 0.45f)) else null
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 9.dp),
              horizontalArrangement = Arrangement.Center,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Text(
                text = cat.shortLabel,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = if (selected) catFg else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
              )
              if (catCount > 0) {
                Spacer(Modifier.width(4.dp))
                Box(
                  modifier = Modifier
                    .size(16.dp)
                    .clip(CircleShape)
                    .background(if (selected) catFg else MaterialTheme.colorScheme.primary),
                  contentAlignment = Alignment.Center
                ) {
                  Text(
                    text = catCount.toString(),
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White
                  )
                }
              }
            }
          }
        }
      }

      // Grille visuelle 3 colonnes de tuiles illustrées
      AnimatedContent(
        targetState = activeCategory,
        transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(140)) },
        label = "symptomCategoryGrid"
      ) { category ->
        val catItems = grouped[category].orEmpty()
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          catItems.chunked(3).forEach { rowItems ->
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
              rowItems.forEach { def ->
                val level = symptomLevels[def.name] ?: 0
                SymptomGridTile(
                  name = def.name,
                  level = level,
                  onClick = { onToggleSymptom(def.name) },
                  modifier = Modifier.weight(1f)
                )
              }
              repeat(3 - rowItems.size) {
                Spacer(modifier = Modifier.weight(1f))
              }
            }
          }
        }
      }
    }
  }
}

private fun symptomLevelStyle(
  smop: com.melisse.smop.ui.theme.SmopSemanticColors,
  level: Int
): Triple<Color, Color, Color> = when (level) {
  1 -> Triple(smop.wellnessL2Bg, smop.wellnessL2Accent, smop.wellnessL2Fg)
  2 -> Triple(smop.wellnessL3Bg, smop.wellnessL3Accent, smop.wellnessL3Fg)
  else -> Triple(smop.wellnessL5Bg, smop.wellnessL5Accent, smop.wellnessL5Fg)
}

@Composable
private fun SymptomGridTile(
  name: String,
  level: Int,
  onClick: () -> Unit,
  modifier: Modifier = Modifier
) {
  val smop = LocalSmopColors.current
  val isSelected = level > 0
  val (targetBg, accent, fg) = if (isSelected) {
    symptomLevelStyle(smop, level)
  } else {
    Triple(
      MaterialTheme.colorScheme.surfaceContainerLow,
      MaterialTheme.colorScheme.onSurfaceVariant,
      MaterialTheme.colorScheme.onSurface
    )
  }
  val bg by animateColorAsState(
    targetValue = targetBg,
    animationSpec = tween(220),
    label = "symTileBg_$name"
  )
  val scale by animateFloatAsState(
    targetValue = if (isSelected) 1.03f else 1f,
    animationSpec = spring(
      dampingRatio = Spring.DampingRatioMediumBouncy,
      stiffness = Spring.StiffnessMediumLow
    ),
    label = "symTileScale_$name"
  )

  Surface(
    onClick = onClick,
    modifier = modifier
      .height(94.dp)
      .graphicsLayer {
        scaleX = scale
        scaleY = scale
      },
    shape = RoundedCornerShape(18.dp),
    color = bg,
    border = if (isSelected) BorderStroke(1.5.dp, accent.copy(alpha = 0.72f)) else null
  ) {
    Box(
      modifier = Modifier
        .fillMaxSize()
        .padding(8.dp)
    ) {
      if (isSelected) {
        Row(
          modifier = Modifier.align(Alignment.TopEnd),
          horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
          repeat(level) {
            Box(
              modifier = Modifier
                .size(5.dp)
                .clip(CircleShape)
                .background(accent)
            )
          }
        }
      }

      Column(
        modifier = Modifier.align(Alignment.Center),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
      ) {
        Surface(
          shape = CircleShape,
          color = if (isSelected) MaterialTheme.colorScheme.surface.copy(alpha = 0.85f)
          else MaterialTheme.colorScheme.surface,
          modifier = Modifier.size(36.dp)
        ) {
          Box(contentAlignment = Alignment.Center) {
            SymptomVectorGlyph(
              symptomName = name,
              tint = if (isSelected) accent else MaterialTheme.colorScheme.onSurfaceVariant
            )
          }
        }
        Text(
          text = name,
          style = MaterialTheme.typography.labelSmall,
          fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
          color = fg,
          textAlign = TextAlign.Center,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis
        )
      }
    }
  }
}

@Composable
private fun WellnessSummaryMetricsCard(logs: List<DailyCheckIn>) {
  val smop = LocalSmopColors.current
  val avgStress = logs.map { it.stress }.average()
  val avgMood = logs.map { it.mood }.average()
  val avgEnergy = logs.map { it.energy }.average()
  val avgSleep = logs.map { it.sleep }.average()

  MelisseCard(modifier = Modifier.fillMaxWidth()) {
    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
      Text(
        text = "Moyennes sur ${logs.size} jour(s)",
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onSurface
      )
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        MetricTile(
          label = "Stress",
          value = String.format(Locale.FRANCE, "%.1f/5", avgStress),
          containerColor = smop.cardTintApricot,
          labelColor = smop.onCardTintApricot.copy(alpha = 0.85f),
          valueColor = if (avgStress >= 3.5) smop.wellnessAlert else smop.wellnessL1Fg,
          modifier = Modifier.weight(1f)
        )
        MetricTile(
          label = "Humeur",
          value = String.format(Locale.FRANCE, "%.1f/5", avgMood),
          containerColor = smop.cardTintRose,
          labelColor = smop.onCardTintRose.copy(alpha = 0.85f),
          valueColor = smop.onCardTintRose,
          modifier = Modifier.weight(1f)
        )
        MetricTile(
          label = "Énergie",
          value = String.format(Locale.FRANCE, "%.1f/5", avgEnergy),
          containerColor = smop.cardTintSky,
          labelColor = smop.onCardTintSky.copy(alpha = 0.85f),
          valueColor = smop.onCardTintSky,
          modifier = Modifier.weight(1f)
        )
        MetricTile(
          label = "Sommeil",
          value = String.format(Locale.FRANCE, "%.1f/5", avgSleep),
          containerColor = smop.cardTintLilac,
          labelColor = smop.onCardTintLilac.copy(alpha = 0.85f),
          valueColor = smop.onCardTintLilac,
          modifier = Modifier.weight(1f)
        )
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun InteractiveWellnessChartCard(
  logsAsc: List<DailyCheckIn>,
  selectedDate: LocalDate?,
  showStress: Boolean,
  showMood: Boolean,
  showEnergy: Boolean,
  showSleep: Boolean,
  onToggleStress: () -> Unit,
  onToggleMood: () -> Unit,
  onToggleEnergy: () -> Unit,
  onToggleSleep: () -> Unit,
  onSelectDate: (LocalDate) -> Unit
) {
  val smop = LocalSmopColors.current
  MelisseCard(modifier = Modifier.fillMaxWidth()) {
    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
      Text(
        text = "Évolution interactive",
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onSurface
      )
      FlowRow(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
      ) {
        ChartSeriesChip("Stress", showStress, smop.wellnessAlert, onToggleStress)
        ChartSeriesChip("Humeur", showMood, MaterialTheme.colorScheme.primary, onToggleMood)
        ChartSeriesChip("Énergie", showEnergy, MaterialTheme.colorScheme.tertiary, onToggleEnergy)
        ChartSeriesChip("Sommeil", showSleep, MaterialTheme.colorScheme.secondary, onToggleSleep)
      }
      WellnessTrendChart(
        logsAsc = logsAsc,
        selectedDate = selectedDate,
        showStress = showStress,
        showMood = showMood,
        showEnergy = showEnergy,
        showSleep = showSleep,
        onSelectDate = onSelectDate
      )
    }
  }
}

@Composable
private fun ChartSeriesChip(
  label: String,
  enabled: Boolean,
  dotColor: Color,
  onClick: () -> Unit
) {
  Surface(
    onClick = onClick,
    shape = RoundedCornerShape(999.dp),
    color = if (enabled) dotColor.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surfaceContainerLow,
    border = BorderStroke(1.dp, if (enabled) dotColor else MaterialTheme.colorScheme.outlineVariant)
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
      Box(
        modifier = Modifier
          .size(8.dp)
          .clip(CircleShape)
          .background(if (enabled) dotColor else MaterialTheme.colorScheme.outline)
      )
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        fontWeight = if (enabled) FontWeight.SemiBold else FontWeight.Normal,
        color = if (enabled) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
      )
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun InspectedDayCard(
  day: DailyCheckIn,
  onEditDay: () -> Unit
) {
  val dateStr = day.date.format(frFullDate).replaceFirstChar {
    if (it.isLowerCase()) it.titlecase(Locale.FRANCE) else it.toString()
  }
  MelisseCard(
    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f),
    modifier = Modifier.fillMaxWidth()
  ) {
    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Text(
          text = dateStr,
          style = MaterialTheme.typography.titleSmall,
          color = MaterialTheme.colorScheme.onSurface
        )
        TextButton(onClick = onEditDay) {
          Icon(Icons.Outlined.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
          Spacer(Modifier.width(4.dp))
          Text("Modifier")
        }
      }
      Text(
        text = "Stress ${day.stress}/5 · Humeur ${day.mood}/5 · Énergie ${day.energy}/5 · Sommeil ${day.sleep}/5",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurface
      )
      if (day.symptoms.isNotEmpty()) {
        FlowRow(
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
          day.symptoms.entries.forEach { (k, v) ->
            Surface(
              shape = RoundedCornerShape(999.dp),
              color = MaterialTheme.colorScheme.surface
            ) {
              Text(
                text = "$k ($v/3)",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
              )
            }
          }
        }
      }
      if (day.note.isNotBlank()) {
        Text(
          text = day.note,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant
        )
      }
    }
  }
}

@Composable
private fun WellnessMatrixTableCard(
  logs: List<DailyCheckIn>,
  highlightedDate: LocalDate?,
  onRowClick: (LocalDate) -> Unit
) {
  MelisseCard(modifier = Modifier.fillMaxWidth()) {
    Column(modifier = Modifier.padding(16.dp)) {
      Text(
        text = "Tableau journalier",
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onSurface
      )
      Spacer(Modifier.height(10.dp))

      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically
      ) {
        Text("Date", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.width(52.dp))
        Text("Str.", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center, modifier = Modifier.weight(1f))
        Text("Hum.", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center, modifier = Modifier.weight(1f))
        Text("Én.", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center, modifier = Modifier.weight(1f))
        Text("Som.", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center, modifier = Modifier.weight(1f))
        Text("Sympt.", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.End, modifier = Modifier.width(52.dp))
      }
      HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

      logs.forEach { day ->
        val isHighlighted = day.date == highlightedDate
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(
              if (isHighlighted) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f)
              else Color.Transparent
            )
            .clickable { onRowClick(day.date) }
            .padding(horizontal = 4.dp)
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            Text(
              text = day.date.format(frCompactDate),
              style = MaterialTheme.typography.labelMedium,
              fontWeight = if (isHighlighted) FontWeight.Bold else FontWeight.Normal,
              color = MaterialTheme.colorScheme.onSurface,
              modifier = Modifier.width(52.dp)
            )
            ScoreDotCell(score = day.stress, invert = true, modifier = Modifier.weight(1f))
            ScoreDotCell(score = day.mood, invert = false, modifier = Modifier.weight(1f))
            ScoreDotCell(score = day.energy, invert = false, modifier = Modifier.weight(1f))
            ScoreDotCell(score = day.sleep, invert = false, modifier = Modifier.weight(1f))
            Text(
              text = if (day.symptoms.isEmpty()) "0" else "${day.symptoms.size}",
              style = MaterialTheme.typography.labelMedium,
              fontWeight = FontWeight.SemiBold,
              color = if (day.symptoms.isEmpty()) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.secondary,
              textAlign = TextAlign.End,
              modifier = Modifier.width(52.dp)
            )
          }
          if (day.symptoms.isNotEmpty()) {
            Text(
              text = day.symptoms.entries.joinToString(" · ") { (k, v) -> "$k ($v/3)" },
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              maxLines = 2,
              overflow = TextOverflow.Ellipsis,
              modifier = Modifier.padding(bottom = 8.dp)
            )
          }
        }
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
      }
    }
  }
}

@Composable
private fun ScoreDotCell(score: Int, invert: Boolean, modifier: Modifier = Modifier) {
  val smop = LocalSmopColors.current
  val (bg, _, fg) = wellnessLevelColors(smop, score, invert)
  Box(modifier = modifier, contentAlignment = Alignment.Center) {
    Box(
      modifier = Modifier
        .size(26.dp)
        .clip(CircleShape)
        .background(bg),
      contentAlignment = Alignment.Center
    ) {
      Text(
        text = score.toString(),
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.Bold,
        color = fg
      )
    }
  }
}

@Composable
private fun FrequentSymptomsCard(logs: List<DailyCheckIn>) {
  val counts = remember(logs) {
    val map = mutableMapOf<String, Int>()
    logs.forEach { day ->
      day.symptoms.keys.forEach { key -> map[key] = (map[key] ?: 0) + 1 }
    }
    map.entries.sortedByDescending { it.value }.take(7)
  }
  if (counts.isEmpty()) return

  MelisseCard(modifier = Modifier.fillMaxWidth()) {
    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
      Text(
        text = "Symptômes les plus fréquents",
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onSurface
      )
      val totalDays = logs.size.coerceAtLeast(1).toFloat()
      counts.forEach { (name, count) ->
        val animatedProgress by animateFloatAsState(
          targetValue = (count / totalDays).coerceIn(0f, 1f),
          animationSpec = tween(durationMillis = 420, easing = FastOutSlowInEasing),
          label = "symptomBar_$name"
        )
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
          ) {
            Text(name, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
            Text(
              "$count / ${logs.size} j",
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.secondary
            )
          }
          LinearProgressIndicator(
            progress = { animatedProgress },
            modifier = Modifier
              .fillMaxWidth()
              .height(6.dp)
              .clip(RoundedCornerShape(999.dp)),
            color = MaterialTheme.colorScheme.secondary,
            trackColor = MaterialTheme.colorScheme.surfaceContainerHigh
          )
        }
      }
    }
  }
}

@Composable
private fun AddCustomSymptomDialog(
  onDismiss: () -> Unit,
  onAdd: (String, SymptomCategory) -> Unit
) {
  var name by remember { mutableStateOf("") }
  var category by remember { mutableStateOf(SymptomCategory.PEAU_HORMONAL) }
  val chipColors = FilterChipDefaults.filterChipColors(
    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
  )

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text("Ajouter un symptôme") },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(
          value = name,
          onValueChange = { name = it },
          label = { Text("Nom du symptôme") },
          placeholder = { Text("Ex. bouffées de chaleur, vertiges...") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth()
        )
        Text("Catégorie", style = MaterialTheme.typography.labelMedium)
        SymptomCategory.entries.forEach { cat ->
          FilterChip(
            selected = category == cat,
            onClick = { category = cat },
            label = { Text(cat.label) },
            colors = chipColors,
            modifier = Modifier.fillMaxWidth()
          )
        }
      }
    },
    confirmButton = {
      TextButton(
        onClick = { if (name.trim().isNotEmpty()) onAdd(name.trim(), category) },
        enabled = name.trim().isNotEmpty()
      ) {
        Text("Ajouter")
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) {
        Text("Annuler")
      }
    }
  )
}
