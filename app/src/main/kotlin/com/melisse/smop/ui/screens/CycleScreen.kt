package com.melisse.smop.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.ChevronLeft
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.melisse.smop.domain.logic.CycleAnalyzer
import com.melisse.smop.domain.model.ComputedCycle
import com.melisse.smop.domain.model.CycleEntry
import com.melisse.smop.domain.model.CycleStatus
import com.melisse.smop.domain.model.CycleSummary
import com.melisse.smop.domain.model.FlowIntensity
import com.melisse.smop.ui.components.EmptyStateCard
import com.melisse.smop.ui.components.MelisseCard
import com.melisse.smop.ui.components.MetricTile
import com.melisse.smop.ui.components.SectionHeader
import com.melisse.smop.ui.theme.LocalSmopColors
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.roundToInt

private val frShortDate = DateTimeFormatter.ofPattern("d MMM yyyy", Locale.FRANCE)
private val frMonthYear = DateTimeFormatter.ofPattern("MMMM yyyy", Locale.FRANCE)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CycleScreen(
  summary: CycleSummary,
  journalDates: Set<LocalDate>,
  onSaveCycle: (Long, LocalDate, LocalDate?, FlowIntensity, String) -> Unit,
  onDeleteCycle: (Long) -> Unit,
  onExportSummary: () -> Unit,
  modifier: Modifier = Modifier,
  today: LocalDate = LocalDate.now()
) {
  var editingEntry by remember { mutableStateOf<CycleEntry?>(null) }
  var showLogSheet by remember { mutableStateOf(false) }
  var prefillStartDate by remember { mutableStateOf(today) }
  var visibleMonth by remember { mutableStateOf(YearMonth.from(today)) }
  var cyclePendingDelete by remember { mutableStateOf<CycleEntry?>(null) }

  val smopColors = LocalSmopColors.current
  val periodDates = remember(summary.computedCycles, today) {
    buildPeriodDaysSet(summary.computedCycles.map { it.entry }, today)
  }

  LazyColumn(
    modifier = modifier.fillMaxSize(),
    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp)
  ) {
    item {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = "Suivi du cycle",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground
          )
          Text(
            text = "Observation adaptée aux cycles irréguliers",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
        }
        OutlinedButton(
          onClick = onExportSummary,
          modifier = Modifier.height(48.dp)
        ) {
          Icon(
            imageVector = Icons.Outlined.Share,
            contentDescription = "Exporter le récapitulatif",
            modifier = Modifier.size(18.dp)
          )
          Spacer(Modifier.width(6.dp))
          Text("Exporter")
        }
      }
    }

    item {
      if (summary.computedCycles.isEmpty()) {
        EmptyStateCard(
          icon = Icons.Outlined.CalendarMonth,
          title = "Commencer votre historique de cycles",
          description = "Enregistrez la date de début de vos dernières règles. Mélisse calculera la durée de chaque cycle et vous signalera s'il est plus court (< 21 j) ou plus long (> 35 j).",
          actionLabel = "Enregistrer mes règles",
          onAction = {
            editingEntry = null
            prefillStartDate = today
            showLogSheet = true
          }
        )
      } else {
        CurrentCycleOverviewCard(
          summary = summary,
          onLogNew = {
            editingEntry = null
            prefillStartDate = today
            showLogSheet = true
          }
        )
      }
    }

    if (summary.computedCycles.any { it.lengthDays != null }) {
      item {
        CycleLengthComparisonCard(cycles = summary.computedCycles)
      }
    }

    item {
      CycleMonthCalendarCard(
        month = visibleMonth,
        today = today,
        periodDates = periodDates,
        journalDates = journalDates,
        onPrevMonth = { visibleMonth = visibleMonth.minusMonths(1) },
        onNextMonth = { visibleMonth = visibleMonth.plusMonths(1) },
        onDayClick = { clickedDate ->
          val existing = summary.computedCycles.firstOrNull { c ->
            val end = c.entry.endDate ?: c.entry.startDate
            !clickedDate.isBefore(c.entry.startDate) && !clickedDate.isAfter(end)
          }?.entry
          if (existing != null) {
            editingEntry = existing
            prefillStartDate = existing.startDate
          } else {
            editingEntry = null
            prefillStartDate = clickedDate
          }
          showLogSheet = true
        }
      )
    }

    if (summary.computedCycles.isNotEmpty()) {
      item {
        SectionHeader(
          title = "Historique des cycles",
          subtitle = "Repère clinique habituel : 21 à 35 jours"
        )
      }

      items(summary.computedCycles, key = { it.entry.id }) { computed ->
        CycleHistoryRow(
          computed = computed,
          today = today,
          cycleNormalColor = smopColors.cycleNormal,
          cycleShortColor = smopColors.cycleShort,
          cycleLongColor = smopColors.cycleLong,
          onEdit = {
            editingEntry = computed.entry
            prefillStartDate = computed.entry.startDate
            showLogSheet = true
          },
          onDelete = { cyclePendingDelete = computed.entry }
        )
      }
    }

    item {
      Text(
        text = "Outil personnel d'observation : avec un SMOP, des cycles irréguliers ou longs sont fréquents. Cette application ne constitue ni un diagnostic médical ni un moyen de contraception.",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(top = 4.dp, bottom = 12.dp)
      )
    }
  }

  if (showLogSheet) {
    LogCycleSheet(
      initialEntry = editingEntry,
      defaultStartDate = prefillStartDate,
      today = today,
      onDismiss = { showLogSheet = false },
      onSave = { start, end, flow, note ->
        onSaveCycle(editingEntry?.id ?: 0L, start, end, flow, note)
        showLogSheet = false
      }
    )
  }

  cyclePendingDelete?.let { entry ->
    AlertDialog(
      onDismissRequest = { cyclePendingDelete = null },
      title = { Text("Supprimer ce cycle ?") },
      text = { Text("Le cycle débuté le ${entry.startDate.format(frShortDate)} sera retiré de votre historique local.") },
      confirmButton = {
        TextButton(
          onClick = {
            onDeleteCycle(entry.id)
            cyclePendingDelete = null
          }
        ) {
          Text("Supprimer", color = MaterialTheme.colorScheme.error)
        }
      },
      dismissButton = {
        TextButton(onClick = { cyclePendingDelete = null }) {
          Text("Annuler")
        }
      }
    )
  }
}

@Composable
private fun CurrentCycleOverviewCard(
  summary: CycleSummary,
  onLogNew: () -> Unit
) {
  val smop = LocalSmopColors.current
  val currentStatus = summary.currentStatus ?: CycleStatus.EN_COURS
  val statusBg = when (currentStatus) {
    CycleStatus.TROP_COURT -> smop.moderateContainer
    CycleStatus.TROP_LONG -> MaterialTheme.colorScheme.secondaryContainer
    CycleStatus.NORMAL -> smop.excellentContainer
    CycleStatus.EN_COURS -> MaterialTheme.colorScheme.secondaryContainer
  }
  val statusFg = when (currentStatus) {
    CycleStatus.TROP_COURT -> smop.onModerateContainer
    CycleStatus.TROP_LONG -> MaterialTheme.colorScheme.onSecondaryContainer
    CycleStatus.NORMAL -> smop.onExcellentContainer
    CycleStatus.EN_COURS -> MaterialTheme.colorScheme.onSecondaryContainer
  }

  MelisseCard(modifier = Modifier.fillMaxWidth()) {
    Column(modifier = Modifier.padding(16.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Column {
          Text(
            text = "Cycle actuel",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
          Spacer(Modifier.height(2.dp))
          Text(
            text = "Jour ${summary.currentCycleDay ?: 1}",
            style = MaterialTheme.typography.displaySmall,
            color = MaterialTheme.colorScheme.onSurface
          )
        }
        Surface(
          shape = RoundedCornerShape(999.dp),
          color = statusBg
        ) {
          Text(
            text = if (currentStatus == CycleStatus.TROP_LONG) "Cycle long (> 35 j)" else "En cours",
            style = MaterialTheme.typography.labelMedium,
            color = statusFg,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
          )
        }
      }

      Spacer(Modifier.height(12.dp))

      val diagnosticMessage = when {
        currentStatus == CycleStatus.TROP_LONG ->
          "Votre cycle en cours dépasse 35 jours (fréquent avec un SMOP). Continuez à noter vos symptômes pour votre suivi."
        summary.isIrregular ->
          "Vos derniers cycles montrent des écarts de durée notables ou hors plage 21-35 jours. Mélisse évite donc les prédictions rigides."
        summary.averageLength != null ->
          "Vos cycles enregistrés restent globalement dans la plage habituelle de 21 à 35 jours."
        else ->
          "Enregistrez au moins un autre début de règles pour calculer la durée de votre premier cycle complet."
      }

      Text(
        text = diagnosticMessage,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant
      )

      Spacer(Modifier.height(14.dp))

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        MetricTile(
          label = "Moyenne",
          value = summary.averageLength?.let { "${it.roundToInt()} j" } ?: "--",
          modifier = Modifier.weight(1f)
        )
        MetricTile(
          label = "Min / Max",
          value = if (summary.minLength != null && summary.maxLength != null) {
            "${summary.minLength}-${summary.maxLength} j"
          } else "--",
          modifier = Modifier.weight(1f)
        )
        MetricTile(
          label = "Écart",
          value = summary.variabilityDays?.let { "$it j" } ?: "--",
          modifier = Modifier.weight(1f),
          valueColor = if (summary.isIrregular) smop.moderate else MaterialTheme.colorScheme.onSurface
        )
      }

      Spacer(Modifier.height(14.dp))

      Button(
        onClick = onLogNew,
        modifier = Modifier
          .fillMaxWidth()
          .height(48.dp),
        colors = ButtonDefaults.buttonColors(
          containerColor = MaterialTheme.colorScheme.secondary,
          contentColor = MaterialTheme.colorScheme.onSecondary
        )
      ) {
        Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(8.dp))
        Text("Enregistrer un début de règles")
      }
    }
  }
}

@Composable
private fun CycleLengthComparisonCard(cycles: List<ComputedCycle>) {
  val completed = remember(cycles) {
    cycles.filter { it.lengthDays != null }.take(8).reversed()
  }
  if (completed.isEmpty()) return

  val smop = LocalSmopColors.current
  val maxChartDays = remember(completed) {
    maxOf(45, (completed.maxOfOrNull { it.lengthDays ?: 35 } ?: 35) + 5)
  }
  val bandFill = smop.excellentContainer.copy(alpha = 0.55f)
  val guideColor = MaterialTheme.colorScheme.outline
  val trackColor = MaterialTheme.colorScheme.surfaceContainerLow

  MelisseCard(modifier = Modifier.fillMaxWidth()) {
    Column(modifier = Modifier.padding(16.dp)) {
      Text(
        text = "Comparaison de durée des cycles",
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onSurface
      )
      Spacer(Modifier.height(2.dp))
      Text(
        text = "Zone verte : plage habituelle 21 à 35 jours",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant
      )
      Spacer(Modifier.height(10.dp))

      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(bottom = 2.dp),
        verticalAlignment = Alignment.CenterVertically
      ) {
        Spacer(Modifier.width(46.dp))
        Box(modifier = Modifier.weight(1f)) {
          Row(modifier = Modifier.fillMaxWidth()) {
            Spacer(Modifier.weight(CycleAnalyzer.MIN_NORMAL_DAYS.toFloat()))
            Text(
              text = "21 j",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.weight((CycleAnalyzer.MAX_NORMAL_DAYS - CycleAnalyzer.MIN_NORMAL_DAYS).toFloat()))
            Text(
              text = "35 j",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.weight((maxChartDays - CycleAnalyzer.MAX_NORMAL_DAYS).coerceAtLeast(1).toFloat()))
          }
        }
        Spacer(Modifier.width(92.dp))
      }

      completed.forEach { cycle ->
        val days = cycle.lengthDays ?: return@forEach
        val barColor = when (cycle.status) {
          CycleStatus.TROP_COURT -> smop.cycleShort
          CycleStatus.NORMAL -> smop.cycleNormal
          CycleStatus.TROP_LONG -> smop.cycleLong
          CycleStatus.EN_COURS -> MaterialTheme.colorScheme.outline
        }
        val statusText = when (cycle.status) {
          CycleStatus.TROP_COURT -> "Court"
          CycleStatus.NORMAL -> "Normal"
          CycleStatus.TROP_LONG -> "Long"
          CycleStatus.EN_COURS -> "En cours"
        }

        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp),
          verticalAlignment = Alignment.CenterVertically
        ) {
          Text(
            text = cycle.entry.startDate.format(DateTimeFormatter.ofPattern("dd/MM", Locale.FRANCE)),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.width(46.dp)
          )
          Box(
            modifier = Modifier
              .weight(1f)
              .height(22.dp)
          ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
              val x21 = size.width * (CycleAnalyzer.MIN_NORMAL_DAYS.toFloat() / maxChartDays)
              val x35 = size.width * (CycleAnalyzer.MAX_NORMAL_DAYS.toFloat() / maxChartDays)
              val barTop = 3.dp.toPx()
              val barHeight = size.height - 6.dp.toPx()

              drawRoundRect(
                color = trackColor,
                topLeft = Offset(0f, barTop),
                size = Size(size.width, barHeight),
                cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
              )
              drawRect(
                color = bandFill,
                topLeft = Offset(x21, 0f),
                size = Size(x35 - x21, size.height)
              )
              val fillWidth = (size.width * (days.toFloat() / maxChartDays)).coerceAtLeast(8.dp.toPx())
              drawRoundRect(
                color = barColor,
                topLeft = Offset(0f, barTop),
                size = Size(fillWidth, barHeight),
                cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
              )
              val dash = PathEffect.dashPathEffect(floatArrayOf(6f, 6f))
              drawLine(guideColor, Offset(x21, 0f), Offset(x21, size.height), strokeWidth = 1.dp.toPx(), pathEffect = dash)
              drawLine(guideColor, Offset(x35, 0f), Offset(x35, size.height), strokeWidth = 1.dp.toPx(), pathEffect = dash)
            }
          }
          Spacer(Modifier.width(8.dp))
          Text(
            text = "$days j · $statusText",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = barColor,
            textAlign = TextAlign.End,
            modifier = Modifier.width(84.dp)
          )
        }
      }
    }
  }
}

@Composable
private fun CycleMonthCalendarCard(
  month: YearMonth,
  today: LocalDate,
  periodDates: Set<LocalDate>,
  journalDates: Set<LocalDate>,
  onPrevMonth: () -> Unit,
  onNextMonth: () -> Unit,
  onDayClick: (LocalDate) -> Unit
) {
  val firstDay = month.atDay(1)
  val daysInMonth = month.lengthOfMonth()
  val leadingEmpty = (firstDay.dayOfWeek.value - 1) // Monday = 0
  val monthTitle = month.atDay(1).format(frMonthYear).replaceFirstChar {
    if (it.isLowerCase()) it.titlecase(Locale.FRANCE) else it.toString()
  }

  MelisseCard(modifier = Modifier.fillMaxWidth()) {
    Column(modifier = Modifier.padding(16.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        IconButton(onClick = onPrevMonth, modifier = Modifier.size(48.dp)) {
          Icon(Icons.Outlined.ChevronLeft, contentDescription = "Mois précédent")
        }
        Text(
          text = monthTitle,
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onSurface
        )
        IconButton(onClick = onNextMonth, modifier = Modifier.size(48.dp)) {
          Icon(Icons.Outlined.ChevronRight, contentDescription = "Mois suivant")
        }
      }

      Spacer(Modifier.height(6.dp))

      Row(modifier = Modifier.fillMaxWidth()) {
        listOf("L", "M", "M", "J", "V", "S", "D").forEach { dayLabel ->
          Text(
            text = dayLabel,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.weight(1f)
          )
        }
      }

      Spacer(Modifier.height(6.dp))

      val totalCells = leadingEmpty + daysInMonth
      val rows = (totalCells + 6) / 7
      for (row in 0 until rows) {
        Row(modifier = Modifier.fillMaxWidth()) {
          for (col in 0 until 7) {
            val cellIndex = row * 7 + col
            val dayNum = cellIndex - leadingEmpty + 1
            if (dayNum in 1..daysInMonth) {
              val date = month.atDay(dayNum)
              val isPeriod = periodDates.contains(date)
              val isJournaled = journalDates.contains(date)
              val isToday = date == today

              Box(
                modifier = Modifier
                  .weight(1f)
                  .aspectRatio(1f)
                  .padding(2.dp)
                  .clip(CircleShape)
                  .background(
                    when {
                      isPeriod -> MaterialTheme.colorScheme.secondaryContainer
                      isToday -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
                      else -> Color.Transparent
                    }
                  )
                  .clickable { onDayClick(date) },
                contentAlignment = Alignment.Center
              ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                  Text(
                    text = dayNum.toString(),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = if (isToday || isPeriod) FontWeight.Bold else FontWeight.Normal,
                    color = when {
                      isPeriod -> MaterialTheme.colorScheme.onSecondaryContainer
                      isToday -> MaterialTheme.colorScheme.onPrimaryContainer
                      else -> MaterialTheme.colorScheme.onSurface
                    }
                  )
                  if (isJournaled) {
                    Spacer(Modifier.height(2.dp))
                    Box(
                      modifier = Modifier
                        .size(4.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.tertiary)
                    )
                  }
                }
              }
            } else {
              Spacer(
                modifier = Modifier
                  .weight(1f)
                  .aspectRatio(1f)
              )
            }
          }
        }
      }

      Spacer(Modifier.height(10.dp))
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically
      ) {
        CalendarLegendDot(MaterialTheme.colorScheme.secondaryContainer, "Règles")
        CalendarLegendDot(MaterialTheme.colorScheme.tertiary, "Journal rempli")
        Text(
          text = "Appuyez sur une date pour ajouter",
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant
        )
      }
    }
  }
}

@Composable
private fun CalendarLegendDot(color: Color, label: String) {
  Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
    Box(
      modifier = Modifier
        .size(9.dp)
        .clip(CircleShape)
        .background(color)
    )
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant
    )
  }
}

@Composable
private fun CycleHistoryRow(
  computed: ComputedCycle,
  today: LocalDate,
  cycleNormalColor: Color,
  cycleShortColor: Color,
  cycleLongColor: Color,
  onEdit: () -> Unit,
  onDelete: () -> Unit
) {
  val entry = computed.entry
  val badgeColor = when (computed.status) {
    CycleStatus.NORMAL -> cycleNormalColor
    CycleStatus.TROP_COURT -> cycleShortColor
    CycleStatus.TROP_LONG -> cycleLongColor
    CycleStatus.EN_COURS -> MaterialTheme.colorScheme.tertiary
  }
  val periodDurationText = entry.endDate?.let { end ->
    val d = (java.time.temporal.ChronoUnit.DAYS.between(entry.startDate, end).toInt() + 1).coerceAtLeast(1)
    "$d j de règles"
  } ?: "Fin non précisée"

  MelisseCard(modifier = Modifier.fillMaxWidth()) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(start = 16.dp, end = 6.dp, top = 12.dp, bottom = 12.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = "Début le ${entry.startDate.format(frShortDate)}",
          style = MaterialTheme.typography.titleSmall,
          color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(Modifier.height(2.dp))
        Text(
          text = "$periodDurationText · Flux ${entry.flow.label.lowercase(Locale.FRANCE)}",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        if (entry.note.isNotBlank()) {
          Spacer(Modifier.height(4.dp))
          Text(
            text = entry.note,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface
          )
        }
        Spacer(Modifier.height(6.dp))
        val lengthStr = computed.lengthDays?.let { "$it jours · ${computed.status.label}" }
          ?: "Cycle en cours (J${(java.time.temporal.ChronoUnit.DAYS.between(entry.startDate, today).toInt() + 1).coerceAtLeast(1)})"
        Text(
          text = lengthStr,
          style = MaterialTheme.typography.labelMedium,
          color = badgeColor
        )
      }
      IconButton(onClick = onEdit, modifier = Modifier.size(48.dp)) {
        Icon(Icons.Outlined.Edit, contentDescription = "Modifier ce cycle")
      }
      IconButton(onClick = onDelete, modifier = Modifier.size(48.dp)) {
        Icon(
          Icons.Outlined.DeleteOutline,
          contentDescription = "Supprimer ce cycle",
          tint = MaterialTheme.colorScheme.error
        )
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun LogCycleSheet(
  initialEntry: CycleEntry?,
  defaultStartDate: LocalDate,
  today: LocalDate,
  onDismiss: () -> Unit,
  onSave: (LocalDate, LocalDate?, FlowIntensity, String) -> Unit
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  var startDate by remember { mutableStateOf(initialEntry?.startDate ?: defaultStartDate) }
  var hasEndDate by remember { mutableStateOf(initialEntry?.endDate != null) }
  var endDate by remember { mutableStateOf(initialEntry?.endDate ?: defaultStartDate.plusDays(4)) }
  var flow by remember { mutableStateOf(initialEntry?.flow ?: FlowIntensity.MODERE) }
  var note by remember { mutableStateOf(initialEntry?.note ?: "") }

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = MaterialTheme.colorScheme.surface
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 20.dp)
        .padding(bottom = 24.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
      Text(
        text = if (initialEntry == null) "Enregistrer un cycle" else "Modifier ce cycle",
        style = MaterialTheme.typography.headlineSmall,
        color = MaterialTheme.colorScheme.onSurface
      )

      DateStepperRow(
        label = "Premier jour des règles",
        date = startDate,
        maxDate = today,
        onDateChange = { updated ->
          startDate = updated
          if (endDate.isBefore(updated)) endDate = updated
        }
      )

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Text(
          text = "Préciser la date de fin des règles",
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurface
        )
        FilterChip(
          selected = hasEndDate,
          onClick = { hasEndDate = !hasEndDate },
          label = { Text(if (hasEndDate) "Oui" else "Plus tard") }
        )
      }

      if (hasEndDate) {
        DateStepperRow(
          label = "Dernier jour des règles",
          date = endDate,
          minDate = startDate,
          maxDate = today.plusDays(15),
          onDateChange = { endDate = it }
        )
      }

      Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
          text = "Intensité du flux",
          style = MaterialTheme.typography.labelLarge,
          color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          FlowIntensity.entries.forEach { option ->
            FilterChip(
              selected = flow == option,
              onClick = { flow = option },
              label = { Text(option.label) },
              modifier = Modifier.weight(1f)
            )
          }
        }
      }

      OutlinedTextField(
        value = note,
        onValueChange = { note = it },
        label = { Text("Note libre (optionnel)") },
        placeholder = { Text("Ex. douleurs au réveil, retard inhabituel") },
        modifier = Modifier.fillMaxWidth(),
        maxLines = 3
      )

      HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
      ) {
        OutlinedButton(
          onClick = onDismiss,
          modifier = Modifier
            .weight(1f)
            .height(48.dp)
        ) {
          Text("Annuler")
        }
        Button(
          onClick = {
            onSave(startDate, if (hasEndDate) endDate else null, flow, note)
          },
          modifier = Modifier
            .weight(1f)
            .height(48.dp)
        ) {
          Text("Enregistrer")
        }
      }
    }
  }
}

@Composable
private fun DateStepperRow(
  label: String,
  date: LocalDate,
  minDate: LocalDate? = null,
  maxDate: LocalDate? = null,
  onDateChange: (LocalDate) -> Unit
) {
  Surface(
    shape = RoundedCornerShape(12.dp),
    color = MaterialTheme.colorScheme.surfaceContainerLow,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 12.dp, vertical = 6.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically
    ) {
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = label,
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
          text = date.format(frShortDate),
          style = MaterialTheme.typography.titleSmall,
          color = MaterialTheme.colorScheme.onSurface
        )
      }
      IconButton(
        onClick = {
          val candidate = date.minusDays(1)
          if (minDate == null || !candidate.isBefore(minDate)) onDateChange(candidate)
        },
        modifier = Modifier.size(48.dp)
      ) {
        Icon(Icons.Outlined.ChevronLeft, contentDescription = "Jour précédent")
      }
      IconButton(
        onClick = {
          val candidate = date.plusDays(1)
          if (maxDate == null || !candidate.isAfter(maxDate)) onDateChange(candidate)
        },
        modifier = Modifier.size(48.dp)
      ) {
        Icon(Icons.Outlined.ChevronRight, contentDescription = "Jour suivant")
      }
    }
  }
}

private fun buildPeriodDaysSet(entries: List<CycleEntry>, today: LocalDate): Set<LocalDate> {
  val set = mutableSetOf<LocalDate>()
  entries.forEach { entry ->
    val start = entry.startDate
    val end = entry.endDate ?: minOf(today, start.plusDays(3))
    var cur = start
    var guard = 0
    while (!cur.isAfter(end) && guard < 20) {
      set += cur
      cur = cur.plusDays(1)
      guard++
    }
  }
  return set
}
