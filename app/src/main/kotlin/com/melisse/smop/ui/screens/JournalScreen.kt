package com.melisse.smop.ui.screens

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
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.melisse.smop.domain.model.DailyCheckIn
import com.melisse.smop.domain.model.SymptomCategory
import com.melisse.smop.domain.model.SymptomDefinition
import com.melisse.smop.domain.model.SymptomIntensity
import com.melisse.smop.ui.components.EmptyStateCard
import com.melisse.smop.ui.components.MelisseCard
import com.melisse.smop.ui.components.MetricTile
import com.melisse.smop.ui.components.SectionHeader
import com.melisse.smop.ui.theme.LocalSmopColors
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

enum class JournalViewMode(val label: String) {
  SAISIE("Saisie du jour"),
  TABLEAU("Tableau")
}

private val frHeaderDate = DateTimeFormatter.ofPattern("EEEE d MMMM", Locale.FRANCE)
private val frCompactDate = DateTimeFormatter.ofPattern("dd/MM", Locale.FRANCE)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun JournalScreen(
  checkInsByDate: Map<LocalDate, DailyCheckIn>,
  symptomsCatalog: List<SymptomDefinition>,
  onSaveCheckIn: (DailyCheckIn) -> Unit,
  onAddCustomSymptom: (String, SymptomCategory) -> Unit,
  modifier: Modifier = Modifier,
  today: LocalDate = LocalDate.now(),
  initialMode: JournalViewMode = JournalViewMode.SAISIE
) {
  var viewMode by remember { mutableStateOf(initialMode) }
  var selectedDate by remember { mutableStateOf(today) }
  var periodDays by remember { mutableIntStateOf(14) }
  var showAddSymptomDialog by remember { mutableStateOf(false) }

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
    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp)
  ) {
    item {
      Column {
        Text(
          text = "Bien-être et symptômes",
          style = MaterialTheme.typography.headlineMedium,
          color = MaterialTheme.colorScheme.onBackground
        )
        Text(
          text = "Votre tableau quotidien pour relier stress, fatigue et signes SMOP",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant
        )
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
        MelisseCard(modifier = Modifier.fillMaxWidth()) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 10.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            IconButton(
              onClick = { selectedDate = selectedDate.minusDays(1) },
              modifier = Modifier.size(48.dp)
            ) {
              Icon(Icons.Outlined.ChevronLeft, contentDescription = "Jour précédent")
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
              val formatted = selectedDate.format(frHeaderDate).replaceFirstChar {
                if (it.isLowerCase()) it.titlecase(Locale.FRANCE) else it.toString()
              }
              Text(
                text = if (selectedDate == today) "Aujourd'hui · $formatted" else formatted,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
              )
              Text(
                text = if (existing != null) "Journée enregistrée" else "Pas encore saisie",
                style = MaterialTheme.typography.labelSmall,
                color = if (existing != null) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
              )
            }
            IconButton(
              onClick = {
                if (selectedDate.isBefore(today)) selectedDate = selectedDate.plusDays(1)
              },
              enabled = selectedDate.isBefore(today),
              modifier = Modifier.size(48.dp)
            ) {
              Icon(Icons.Outlined.ChevronRight, contentDescription = "Jour suivant")
            }
          }
        }
      }

      item {
        MelisseCard(modifier = Modifier.fillMaxWidth()) {
          Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
          ) {
            SectionHeader(
              title = "Tableau bien-être",
              subtitle = "Notez de 1 à 5 votre ressenti du jour"
            )
            RatingFiveRow(
              label = "Niveau de stress",
              lowLabel = "Calme",
              highLabel = "Très stressée",
              value = stress,
              invertColors = true,
              onSelect = { stress = it }
            )
            RatingFiveRow(
              label = "Humeur générale",
              lowLabel = "Difficile",
              highLabel = "Sereine",
              value = mood,
              invertColors = false,
              onSelect = { mood = it }
            )
            RatingFiveRow(
              label = "Énergie",
              lowLabel = "Épuisée",
              highLabel = "En forme",
              value = energy,
              invertColors = false,
              onSelect = { energy = it }
            )
            RatingFiveRow(
              label = "Qualité du sommeil",
              lowLabel = "Agité",
              highLabel = "Réparateur",
              value = sleep,
              invertColors = false,
              onSelect = { sleep = it }
            )
          }
        }
      }

      item {
        MelisseCard(modifier = Modifier.fillMaxWidth()) {
          Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
          ) {
            SectionHeader(
              title = "Symptômes ressentis",
              subtitle = "Appuyez pour choisir : Léger (1) · Modéré (2) · Fort (3)",
              action = {
                OutlinedButton(
                  onClick = { showAddSymptomDialog = true },
                  modifier = Modifier.height(48.dp)
                ) {
                  Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                  Spacer(Modifier.width(4.dp))
                  Text("Autre")
                }
              }
            )

            val grouped = symptomsCatalog.groupBy { it.category }
            SymptomCategory.entries.forEach { category ->
              val items = grouped[category].orEmpty()
              if (items.isNotEmpty()) {
                Text(
                  text = category.label,
                  style = MaterialTheme.typography.labelLarge,
                  color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                FlowRow(
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                  verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                  items.forEach { def ->
                    val level = symptomLevels[def.name] ?: 0
                    SymptomChip(
                      name = def.name,
                      level = level,
                      onClick = {
                        val next = (level + 1) % 4
                        if (next == 0) symptomLevels.remove(def.name) else symptomLevels[def.name] = next
                      }
                    )
                  }
                }
              }
            }
          }
        }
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
              placeholder = { Text("Ex. charge de travail, repas particulier, sport...") },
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
          listOf(7, 14, 30).forEach { days ->
            FilterChip(
              selected = periodDays == days,
              onClick = { periodDays = days },
              label = { Text("$days jours") },
              colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
              ),
              modifier = Modifier.height(48.dp)
            )
          }
        }
      }

      val cutoff = today.minusDays((periodDays - 1).toLong())
      val filteredLogs = checkInsByDate.values
        .filter { !it.date.isBefore(cutoff) && !it.date.isAfter(today) }
        .sortedByDescending { it.date }

      if (filteredLogs.isEmpty()) {
        item {
          EmptyStateCard(
            icon = Icons.Outlined.EditNote,
            title = "Aucune entrée sur cette période",
            description = "Complétez la fiche du jour pour voir apparaître votre tableau comparatif de stress, humeur, énergie, sommeil et symptômes.",
            actionLabel = "Remplir aujourd'hui",
            onAction = {
              selectedDate = today
              viewMode = JournalViewMode.SAISIE
            }
          )
        }
      } else {
        item {
          WellnessSummaryMetricsCard(logs = filteredLogs)
        }
        item {
          WellnessMatrixTableCard(
            logs = filteredLogs,
            onRowClick = { date ->
              selectedDate = date
              viewMode = JournalViewMode.SAISIE
            }
          )
        }
        item {
          FrequentSymptomsCard(logs = filteredLogs)
        }
      }
    }
  }

  if (showAddSymptomDialog) {
    AddCustomSymptomDialog(
      onDismiss = { showAddSymptomDialog = false },
      onAdd = { name, cat ->
        onAddCustomSymptom(name, cat)
        symptomLevels[name] = 1
        showAddSymptomDialog = false
      }
    )
  }
}

@Composable
private fun RatingFiveRow(
  label: String,
  lowLabel: String,
  highLabel: String,
  value: Int,
  invertColors: Boolean,
  onSelect: (Int) -> Unit
) {
  val smop = LocalSmopColors.current
  Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween
    ) {
      Text(
        text = label,
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.onSurface
      )
      Text(
        text = "$value / 5",
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.primary
      )
    }
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
      for (step in 1..5) {
        val selected = value == step
        val (bg, fg) = if (selected) {
          val good = if (invertColors) step <= 2 else step >= 4
          val mid = step == 3
          when {
            good -> smop.excellentContainer to smop.onExcellentContainer
            mid -> MaterialTheme.colorScheme.tertiaryContainer to MaterialTheme.colorScheme.onTertiaryContainer
            else -> smop.moderateContainer to smop.onModerateContainer
          }
        } else {
          MaterialTheme.colorScheme.surfaceContainerLow to MaterialTheme.colorScheme.onSurfaceVariant
        }
        Surface(
          onClick = { onSelect(step) },
          modifier = Modifier
            .weight(1f)
            .height(48.dp),
          shape = RoundedCornerShape(10.dp),
          color = bg,
          border = if (selected) BorderStroke(1.5.dp, fg.copy(alpha = 0.4f))
          else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
          Box(contentAlignment = Alignment.Center) {
            Text(
              text = step.toString(),
              style = MaterialTheme.typography.titleSmall,
              fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
              color = fg
            )
          }
        }
      }
    }
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween
    ) {
      Text(lowLabel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
      Text(highLabel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
  }
}

@Composable
private fun SymptomChip(
  name: String,
  level: Int,
  onClick: () -> Unit
) {
  val smop = LocalSmopColors.current
  val (bg, fg, border) = when (level) {
    1 -> Triple(smop.goodContainer, smop.onGoodContainer, smop.good.copy(alpha = 0.5f))
    2 -> Triple(smop.moderateContainer, smop.onModerateContainer, smop.moderate.copy(alpha = 0.6f))
    3 -> Triple(smop.limitContainer, smop.onLimitContainer, smop.limit.copy(alpha = 0.7f))
    else -> Triple(
      MaterialTheme.colorScheme.surfaceContainerLow,
      MaterialTheme.colorScheme.onSurface,
      MaterialTheme.colorScheme.outlineVariant
    )
  }
  val suffix = SymptomIntensity.fromLevel(level)?.let { " · ${it.level}" } ?: ""

  Surface(
    onClick = onClick,
    shape = RoundedCornerShape(999.dp),
    color = bg,
    border = BorderStroke(1.dp, border)
  ) {
    Text(
      text = "$name$suffix",
      style = MaterialTheme.typography.labelMedium,
      color = fg,
      modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
    )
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
        text = "Moyennes sur ${logs.size} jour(s) saisi(s)",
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
          modifier = Modifier.weight(1f),
          valueColor = if (avgStress >= 3.5) smop.moderate else smop.excellent
        )
        MetricTile(
          label = "Humeur",
          value = String.format(Locale.FRANCE, "%.1f/5", avgMood),
          modifier = Modifier.weight(1f)
        )
        MetricTile(
          label = "Énergie",
          value = String.format(Locale.FRANCE, "%.1f/5", avgEnergy),
          modifier = Modifier.weight(1f)
        )
        MetricTile(
          label = "Sommeil",
          value = String.format(Locale.FRANCE, "%.1f/5", avgSleep),
          modifier = Modifier.weight(1f)
        )
      }
    }
  }
}

@Composable
private fun WellnessMatrixTableCard(
  logs: List<DailyCheckIn>,
  onRowClick: (LocalDate) -> Unit
) {
  MelisseCard(modifier = Modifier.fillMaxWidth()) {
    Column(modifier = Modifier.padding(16.dp)) {
      Text(
        text = "Tableau journalier",
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onSurface
      )
      Spacer(Modifier.height(2.dp))
      Text(
        text = "Touchez une ligne pour modifier la journée ou lire la note",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant
      )
      Spacer(Modifier.height(12.dp))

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
        Text("Sympt.", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.End, modifier = Modifier.width(56.dp))
      }
      HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

      logs.forEach { day ->
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .clickable { onRowClick(day.date) }
            .padding(vertical = 8.dp),
          verticalAlignment = Alignment.CenterVertically
        ) {
          Text(
            text = day.date.format(frCompactDate),
            style = MaterialTheme.typography.labelMedium,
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
            modifier = Modifier.width(56.dp)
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
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
      }
    }
  }
}

@Composable
private fun ScoreDotCell(score: Int, invert: Boolean, modifier: Modifier = Modifier) {
  val smop = LocalSmopColors.current
  val (bg, fg) = when {
    (if (invert) score <= 2 else score >= 4) -> smop.excellentContainer to smop.onExcellentContainer
    score == 3 -> MaterialTheme.colorScheme.tertiaryContainer to MaterialTheme.colorScheme.onTertiaryContainer
    else -> smop.moderateContainer to smop.onModerateContainer
  }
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
            progress = { (count / totalDays).coerceIn(0f, 1f) },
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
