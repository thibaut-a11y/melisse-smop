package com.melisse.smop.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.ChevronLeft
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.melisse.smop.domain.model.ComputedCycle
import com.melisse.smop.domain.model.CycleEntry
import com.melisse.smop.domain.model.CycleStatus
import com.melisse.smop.domain.model.CycleSummary
import com.melisse.smop.domain.model.DailyFlowEntry
import com.melisse.smop.domain.model.FlowIntensity
import com.melisse.smop.ui.components.CycleDialCanvas
import com.melisse.smop.ui.components.DailyFlowGrid
import com.melisse.smop.ui.components.DailyFlowSelectorCard
import com.melisse.smop.ui.components.EmptyStateCard
import com.melisse.smop.ui.components.MelisseCard
import com.melisse.smop.ui.components.SectionHeader
import com.melisse.smop.ui.theme.LocalSmopColors
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.time.temporal.TemporalAdjusters
import java.util.Locale
import kotlin.math.roundToInt

private val frShortDate = DateTimeFormatter.ofPattern("d MMM yyyy", Locale.FRANCE)
private val frDayMonth = DateTimeFormatter.ofPattern("d MMM", Locale.FRANCE)
private val frMonthYear = DateTimeFormatter.ofPattern("MMMM yyyy", Locale.FRANCE)
private val cycleWeekLetters = listOf("L", "M", "M", "J", "V", "S", "D")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CycleScreen(
  summary: CycleSummary,
  dailyFlowsByDate: Map<LocalDate, DailyFlowEntry>,
  journalDates: Set<LocalDate>,
  minNormalDays: Int,
  maxNormalDays: Int,
  onSetDailyFlow: (LocalDate, FlowIntensity?, String?) -> Unit,
  onDeleteCyclePeriod: (LocalDate, LocalDate) -> Unit,
  onToggleCycleExcluded: (LocalDate, Boolean) -> Unit,
  onExportSummary: () -> Unit,
  onOpenSettings: () -> Unit,
  modifier: Modifier = Modifier,
  onOpenJournal: () -> Unit = {},
  today: LocalDate = LocalDate.now()
) {
  var showFlowSheet by remember { mutableStateOf(false) }
  var selectedFlowDate by remember { mutableStateOf(today) }
  var visibleMonth by remember { mutableStateOf(YearMonth.from(today)) }
  var cyclePendingDelete by remember { mutableStateOf<CycleEntry?>(null) }

  val smopColors = LocalSmopColors.current
  val periodDates = remember(dailyFlowsByDate) { dailyFlowsByDate.keys }
  val todayFlow = dailyFlowsByDate[today]?.flow

  LazyColumn(
    modifier = modifier.fillMaxSize(),
    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp)
  ) {
    item {
      if (summary.computedCycles.isEmpty()) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
          CycleTopBar(onExportSummary = onExportSummary, onOpenSettings = onOpenSettings)
          EmptyStateCard(
            icon = Icons.Outlined.CalendarMonth,
            title = "Commencer votre suivi",
            description = "Indiquez simplement votre flux les jours où vous avez vos règles. Dès que vous ne renseignez plus de flux, la période se termine automatiquement.",
            actionLabel = "Choisir une autre date",
            onAction = {
              selectedFlowDate = today
              showFlowSheet = true
            }
          )
          DailyFlowSelectorCard(
            title = "Flux d'aujourd'hui",
            subtitle = "Un flux renseigné indique un jour de règles",
            selectedFlow = todayFlow,
            onSelectFlow = { flow -> onSetDailyFlow(today, flow, null) }
          )
        }
      } else {
        CycleHeroSection(
          summary = summary,
          dailyFlowsByDate = dailyFlowsByDate,
          periodDates = periodDates,
          journalDates = journalDates,
          minNormalDays = minNormalDays,
          maxNormalDays = maxNormalDays,
          today = today,
          onExportSummary = onExportSummary,
          onOpenSettings = onOpenSettings,
          onLogNew = {
            selectedFlowDate = today
            showFlowSheet = true
          },
          onDayClick = { clickedDate ->
            if (!clickedDate.isAfter(today)) {
              selectedFlowDate = clickedDate
              showFlowSheet = true
            }
          }
        )
      }
    }

    if (summary.computedCycles.isNotEmpty()) {
      item {
        DailyFlowSelectorCard(
          title = "Flux d'aujourd'hui",
          subtitle = if (todayFlow != null) {
            "Règles notées · ${todayFlow.label}"
          } else {
            "Aucun flux noté aujourd'hui"
          },
          selectedFlow = todayFlow,
          onSelectFlow = { flow -> onSetDailyFlow(today, flow, null) }
        )
      }

      item {
        PastelStatsAndJournalSection(
          summary = summary,
          onOpenJournal = onOpenJournal
        )
      }

      if (summary.predictedWindow != null || summary.predictionNotice != null ||
        summary.hasProlongedCycleOver90Days || summary.hasOligomenorrheaTrend
      ) {
        item {
          CycleInsightsSmopCard(summary = summary)
        }
      }
    }

    if (summary.computedCycles.any { it.lengthDays != null }) {
      item {
        CycleLengthComparisonCard(
          cycles = summary.computedCycles,
          minNormalDays = minNormalDays,
          maxNormalDays = maxNormalDays
        )
      }
    }

    item {
      CycleMonthCalendarCard(
        month = visibleMonth,
        today = today,
        dailyFlowsByDate = dailyFlowsByDate,
        journalDates = journalDates,
        onPrevMonth = { visibleMonth = visibleMonth.minusMonths(1) },
        onNextMonth = { visibleMonth = visibleMonth.plusMonths(1) },
        onDayClick = { clickedDate ->
          if (!clickedDate.isAfter(today)) {
            selectedFlowDate = clickedDate
            showFlowSheet = true
          }
        }
      )
    }

    if (summary.computedCycles.isNotEmpty()) {
      item {
        SectionHeader(
          title = "Historique des cycles",
          subtitle = "Repère configuré : $minNormalDays à $maxNormalDays jours"
        )
      }

      items(summary.computedCycles, key = { it.entry.id }) { computed ->
        CycleHistoryRow(
          computed = computed,
          minNormalDays = minNormalDays,
          maxNormalDays = maxNormalDays,
          today = today,
          cycleNormalColor = smopColors.cycleNormal,
          cycleShortColor = smopColors.cycleShort,
          cycleLongColor = smopColors.cycleLong,
          onEdit = {
            selectedFlowDate = computed.entry.startDate
            showFlowSheet = true
          },
          onToggleExclude = {
            onToggleCycleExcluded(computed.entry.startDate, !computed.entry.excludeFromStats)
          },
          onDelete = { cyclePendingDelete = computed.entry }
        )
      }
    }
  }

  if (showFlowSheet) {
    DailyFlowSheet(
      initialDate = selectedFlowDate,
      dailyFlowsByDate = dailyFlowsByDate,
      today = today,
      onDismiss = { showFlowSheet = false },
      onSave = { date, flow, note ->
        onSetDailyFlow(date, flow, note)
        showFlowSheet = false
      }
    )
  }

  cyclePendingDelete?.let { entry ->
    val end = entry.endDate ?: entry.startDate
    val rangeLabel = if (end == entry.startDate) {
      "du ${entry.startDate.format(frShortDate)}"
    } else {
      "du ${entry.startDate.format(frShortDate)} au ${end.format(frShortDate)}"
    }
    AlertDialog(
      onDismissRequest = { cyclePendingDelete = null },
      title = { Text("Supprimer les flux de cet épisode ?") },
      text = { Text("Les flux enregistrés $rangeLabel seront retirés de votre historique.") },
      confirmButton = {
        TextButton(
          onClick = {
            onDeleteCyclePeriod(entry.startDate, end)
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
private fun CycleTopBar(
  onExportSummary: () -> Unit,
  onOpenSettings: () -> Unit,
  modifier: Modifier = Modifier
) {
  Row(
    modifier = modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically
  ) {
    Text(
      text = "Suivi du cycle",
      style = MaterialTheme.typography.headlineMedium,
      color = MaterialTheme.colorScheme.onSurface,
      modifier = Modifier.weight(1f)
    )
    Surface(
      shape = CircleShape,
      color = MaterialTheme.colorScheme.surface.copy(alpha = 0.72f)
    ) {
      IconButton(onClick = onExportSummary, modifier = Modifier.size(44.dp)) {
        Icon(
          imageVector = Icons.Outlined.Share,
          contentDescription = "Partager le récapitulatif"
        )
      }
    }
    Spacer(Modifier.width(6.dp))
    Surface(
      shape = CircleShape,
      color = MaterialTheme.colorScheme.surface.copy(alpha = 0.72f)
    ) {
      IconButton(onClick = onOpenSettings, modifier = Modifier.size(44.dp)) {
        Icon(
          imageVector = Icons.Outlined.Settings,
          contentDescription = "Paramètres"
        )
      }
    }
  }
}

@Composable
private fun CycleHeroSection(
  summary: CycleSummary,
  dailyFlowsByDate: Map<LocalDate, DailyFlowEntry>,
  periodDates: Set<LocalDate>,
  journalDates: Set<LocalDate>,
  minNormalDays: Int,
  maxNormalDays: Int,
  today: LocalDate,
  onExportSummary: () -> Unit,
  onOpenSettings: () -> Unit,
  onLogNew: () -> Unit,
  onDayClick: (LocalDate) -> Unit
) {
  val smop = LocalSmopColors.current
  val latestEntry = summary.computedCycles.firstOrNull()?.entry
  val periodDays = latestEntry?.let { entry ->
    entry.flowDaysCount ?: run {
      val end = entry.endDate ?: minOf(today, entry.startDate.plusDays(3))
      (ChronoUnit.DAYS.between(entry.startDate, end).toInt() + 1).coerceIn(1, 10)
    }
  } ?: 1
  val todayFlow = dailyFlowsByDate[today]?.flow

  val periodButtonBg = smop.cyclePeriod
  val periodButtonFg = if (periodButtonBg == MaterialTheme.colorScheme.primary) {
    MaterialTheme.colorScheme.onPrimary
  } else {
    MaterialTheme.colorScheme.onSecondary
  }
  val weekStart = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))

  Surface(
    modifier = Modifier.fillMaxWidth(),
    shape = RoundedCornerShape(28.dp),
    color = smop.heroBottom
  ) {
    Box(modifier = Modifier.fillMaxWidth()) {
      Canvas(modifier = Modifier.matchParentSize()) {
        drawRect(
          brush = Brush.verticalGradient(
            colors = listOf(smop.heroTop, smop.heroBottom)
          )
        )
        drawCircle(
          color = smop.heroBlobA.copy(alpha = 0.50f),
          radius = size.width * 0.44f,
          center = Offset(size.width * 0.88f, size.height * 0.16f)
        )
        drawCircle(
          color = smop.heroBlobB.copy(alpha = 0.45f),
          radius = size.width * 0.36f,
          center = Offset(size.width * 0.10f, size.height * 0.78f)
        )
      }

      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 16.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
      ) {
        CycleTopBar(onExportSummary = onExportSummary, onOpenSettings = onOpenSettings)

        Spacer(Modifier.height(14.dp))

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
          for (offset in 0..6) {
            val date = weekStart.plusDays(offset.toLong())
            val isToday = date == today
            val isPeriod = periodDates.contains(date)
            val isJournaled = journalDates.contains(date)
            val circleColor = when {
              isPeriod -> smop.cyclePeriod
              isToday -> MaterialTheme.colorScheme.surface.copy(alpha = 0.92f)
              else -> Color.Transparent
            }
            val dayTextColor = when {
              isPeriod -> periodButtonFg
              else -> MaterialTheme.colorScheme.onSurface
            }

            Column(
              modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(12.dp))
                .clickable { onDayClick(date) }
                .padding(vertical = 4.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
              Text(
                text = if (isToday) "AUJ." else cycleWeekLetters[offset],
                style = MaterialTheme.typography.labelSmall,
                fontWeight = if (isToday) FontWeight.Bold else FontWeight.Medium,
                color = if (isToday) smop.cyclePeriod else MaterialTheme.colorScheme.onSurfaceVariant
              )
              Box(
                modifier = Modifier
                  .size(32.dp)
                  .clip(CircleShape)
                  .background(circleColor)
                  .then(
                    if (isToday && !isPeriod) {
                      Modifier.border(1.5.dp, smop.cyclePeriod, CircleShape)
                    } else {
                      Modifier
                    }
                  ),
                contentAlignment = Alignment.Center
              ) {
                Text(
                  text = date.dayOfMonth.toString(),
                  style = MaterialTheme.typography.labelLarge,
                  fontWeight = if (isToday || isPeriod) FontWeight.Bold else FontWeight.Medium,
                  color = dayTextColor
                )
              }
              Box(
                modifier = Modifier
                  .size(4.dp)
                  .clip(CircleShape)
                  .background(if (isJournaled) smop.cycleNormal else Color.Transparent)
              )
            }
          }
        }

        Spacer(Modifier.height(10.dp))

        CycleDialCanvas(
          currentDay = summary.currentCycleDay ?: 1,
          periodDays = periodDays,
          minNormalDays = minNormalDays,
          maxNormalDays = maxNormalDays,
          status = summary.currentStatus ?: CycleStatus.EN_COURS
        )

        if (summary.isPeriodActiveToday && todayFlow != null) {
          Spacer(Modifier.height(8.dp))
          Surface(
            shape = RoundedCornerShape(999.dp),
            color = smop.cardTintRose
          ) {
            Text(
              text = "Règles en cours · Flux ${todayFlow.label.lowercase(Locale.FRANCE)}",
              style = MaterialTheme.typography.labelMedium,
              fontWeight = FontWeight.SemiBold,
              color = smop.onCardTintRose,
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
            )
          }
        }

        Spacer(Modifier.height(8.dp))

        Row(
          horizontalArrangement = Arrangement.spacedBy(16.dp),
          verticalAlignment = Alignment.CenterVertically
        ) {
          CalendarLegendDot(smop.cyclePeriod, "Règles")
          CalendarLegendDot(smop.excellentContainer, "Plage $minNormalDays-$maxNormalDays j")
        }

        Spacer(Modifier.height(14.dp))

        Button(
          onClick = onLogNew,
          shape = RoundedCornerShape(999.dp),
          modifier = Modifier.height(48.dp),
          contentPadding = PaddingValues(horizontal = 24.dp),
          colors = ButtonDefaults.buttonColors(
            containerColor = periodButtonBg,
            contentColor = periodButtonFg
          )
        ) {
          Icon(Icons.Outlined.CalendarMonth, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(Modifier.width(8.dp))
          Text(
            text = "Noter mon flux",
            style = MaterialTheme.typography.labelLarge
          )
        }
      }
    }
  }
}

@Composable
private fun PastelStatsAndJournalSection(
  summary: CycleSummary,
  onOpenJournal: () -> Unit
) {
  val smop = LocalSmopColors.current
  Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
      PastelMetricCard(
        label = "Médiane",
        value = summary.medianLength?.let { "${it.roundToInt()} j" } ?: "--",
        containerColor = smop.cardTintRose,
        contentColor = smop.onCardTintRose,
        accentColor = smop.cyclePeriod,
        modifier = Modifier.weight(1f)
      )
      PastelMetricCard(
        label = "Min / Max",
        value = if (summary.minLength != null && summary.maxLength != null) {
          "${summary.minLength}-${summary.maxLength} j"
        } else "--",
        containerColor = smop.cardTintSky,
        contentColor = smop.onCardTintSky,
        accentColor = smop.wellnessMedium,
        modifier = Modifier.weight(1f)
      )
      PastelMetricCard(
        label = "Variabilité",
        value = summary.stdDeviationDays?.let {
          String.format(Locale.FRANCE, "±%.0f j", it)
        } ?: summary.variabilityDays?.let { "$it j" } ?: "--",
        containerColor = smop.cardTintLilac,
        contentColor = if (summary.isIrregular) smop.wellnessAlert else smop.onCardTintLilac,
        accentColor = smop.cycleLong,
        modifier = Modifier.weight(1f)
      )
    }

    Surface(
      onClick = onOpenJournal,
      shape = RoundedCornerShape(18.dp),
      color = smop.cardTintSage,
      modifier = Modifier.fillMaxWidth()
    ) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
          modifier = Modifier.weight(1f)
        ) {
          Surface(
            shape = CircleShape,
            color = smop.excellentContainer,
            modifier = Modifier.size(34.dp)
          ) {
            Box(contentAlignment = Alignment.Center) {
              Icon(
                imageVector = Icons.Outlined.EditNote,
                contentDescription = null,
                tint = smop.onCardTintSage,
                modifier = Modifier.size(18.dp)
              )
            }
          }
          Text(
            text = "Noter mon ressenti du jour",
            style = MaterialTheme.typography.titleSmall,
            color = smop.onCardTintSage,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
          )
        }
        Icon(
          imageVector = Icons.Outlined.ChevronRight,
          contentDescription = "Ouvrir le journal",
          tint = smop.onCardTintSage
        )
      }
    }
  }
}

@Composable
private fun CycleInsightsSmopCard(summary: CycleSummary) {
  val smop = LocalSmopColors.current
  val win = summary.predictedWindow
  MelisseCard(
    containerColor = smop.cardTintApricot,
    modifier = Modifier.fillMaxWidth()
  ) {
    Column(
      modifier = Modifier.padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
      if (win != null) {
        Text(
          text = "Fenêtre estimée des prochaines règles",
          style = MaterialTheme.typography.labelLarge,
          color = smop.onCardTintApricot
        )
        Text(
          text = "Du ${win.earliestDate.format(frDayMonth)} au ${win.latestDate.format(frDayMonth)}",
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.SemiBold,
          color = smop.cyclePeriod
        )
        Text(
          text = "Basée sur la médiane des ${win.basedOnCycles} derniers cycles (±${win.variationDays} j, repère non contraceptif).",
          style = MaterialTheme.typography.bodySmall,
          color = smop.onCardTintApricot.copy(alpha = 0.85f)
        )
      } else if (summary.predictionNotice != null) {
        Text(
          text = "Observation adaptée au SMOP",
          style = MaterialTheme.typography.labelLarge,
          color = smop.onCardTintApricot
        )
        Text(
          text = summary.predictionNotice,
          style = MaterialTheme.typography.bodySmall,
          color = smop.onCardTintApricot.copy(alpha = 0.85f)
        )
      }

      if (summary.hasProlongedCycleOver90Days || summary.hasOligomenorrheaTrend) {
        Spacer(Modifier.height(2.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          if (summary.hasProlongedCycleOver90Days) {
            Surface(shape = RoundedCornerShape(999.dp), color = smop.wellnessL4Bg) {
              Text(
                text = "Cycle > 90 j (repère ESHRE)",
                style = MaterialTheme.typography.labelSmall,
                color = smop.wellnessL4Fg,
                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
              )
            }
          }
          if (summary.hasOligomenorrheaTrend) {
            Surface(shape = RoundedCornerShape(999.dp), color = smop.wellnessL3Bg) {
              Text(
                text = "< 8 cycles sur 12 mois",
                style = MaterialTheme.typography.labelSmall,
                color = smop.wellnessL3Fg,
                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun PastelMetricCard(
  label: String,
  value: String,
  containerColor: Color,
  contentColor: Color,
  accentColor: Color,
  modifier: Modifier = Modifier
) {
  Surface(
    modifier = modifier,
    shape = RoundedCornerShape(20.dp),
    color = containerColor
  ) {
    Column(
      modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
      verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
      ) {
        Box(
          modifier = Modifier
            .size(7.dp)
            .clip(CircleShape)
            .background(accentColor)
        )
        Text(
          text = label,
          style = MaterialTheme.typography.labelSmall,
          color = contentColor.copy(alpha = 0.85f),
          maxLines = 1,
          overflow = TextOverflow.Ellipsis
        )
      }
      Text(
        text = value,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = contentColor,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
      )
    }
  }
}

@Composable
private fun CycleLengthComparisonCard(
  cycles: List<ComputedCycle>,
  minNormalDays: Int,
  maxNormalDays: Int
) {
  val completed = remember(cycles) {
    cycles.filter { it.lengthDays != null }.take(8).reversed()
  }
  if (completed.isEmpty()) return

  val smop = LocalSmopColors.current
  val maxChartDays = remember(completed, maxNormalDays) {
    maxOf(maxNormalDays + 10, (completed.maxOfOrNull { it.lengthDays ?: maxNormalDays } ?: maxNormalDays) + 5)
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
            Spacer(Modifier.weight(minNormalDays.toFloat()))
            Text(
              text = "$minNormalDays j",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.weight((maxNormalDays - minNormalDays).coerceAtLeast(1).toFloat()))
            Text(
              text = "$maxNormalDays j",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.weight((maxChartDays - maxNormalDays).coerceAtLeast(1).toFloat()))
          }
        }
        Spacer(Modifier.width(92.dp))
      }

      completed.forEach { cycle ->
        val days = cycle.lengthDays ?: return@forEach
        val animatedFraction by animateFloatAsState(
          targetValue = days.toFloat() / maxChartDays.toFloat(),
          animationSpec = tween(durationMillis = 420, easing = FastOutSlowInEasing),
          label = "cycleBar_${cycle.entry.id}"
        )
        val barColor = when (cycle.status) {
          CycleStatus.TROP_COURT -> smop.cycleShort
          CycleStatus.NORMAL -> smop.cycleNormal
          CycleStatus.TROP_LONG -> smop.cycleLong
          CycleStatus.EN_COURS -> MaterialTheme.colorScheme.outline
        }
        val statusText = cycle.status.shortLabel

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
              val xMin = size.width * (minNormalDays.toFloat() / maxChartDays)
              val xMax = size.width * (maxNormalDays.toFloat() / maxChartDays)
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
                topLeft = Offset(xMin, 0f),
                size = Size(xMax - xMin, size.height)
              )
              val fillWidth = (size.width * animatedFraction).coerceAtLeast(8.dp.toPx())
              drawRoundRect(
                color = barColor,
                topLeft = Offset(0f, barTop),
                size = Size(fillWidth, barHeight),
                cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
              )
              val dash = PathEffect.dashPathEffect(floatArrayOf(6f, 6f))
              drawLine(guideColor, Offset(xMin, 0f), Offset(xMin, size.height), strokeWidth = 1.dp.toPx(), pathEffect = dash)
              drawLine(guideColor, Offset(xMax, 0f), Offset(xMax, size.height), strokeWidth = 1.dp.toPx(), pathEffect = dash)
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
  dailyFlowsByDate: Map<LocalDate, DailyFlowEntry>,
  journalDates: Set<LocalDate>,
  onPrevMonth: () -> Unit,
  onNextMonth: () -> Unit,
  onDayClick: (LocalDate) -> Unit
) {
  val smop = LocalSmopColors.current
  val firstDay = month.atDay(1)
  val daysInMonth = month.lengthOfMonth()
  val leadingEmpty = (firstDay.dayOfWeek.value - 1)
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
        cycleWeekLetters.forEach { dayLabel ->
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
              val flowEntry = dailyFlowsByDate[date]
              val isPeriod = flowEntry != null
              val isJournaled = journalDates.contains(date)
              val isToday = date == today
              val isFuture = date.isAfter(today)
              val periodCellBg = when (flowEntry?.flow) {
                FlowIntensity.LEGER -> lerp(MaterialTheme.colorScheme.surface, smop.cardTintRose, 0.50f)
                FlowIntensity.NORMAL -> smop.cardTintRose
                FlowIntensity.ABONDANT -> lerp(smop.cardTintRose, smop.cyclePeriod, 0.18f)
                FlowIntensity.TRES_ABONDANT -> lerp(smop.cardTintRose, smop.cyclePeriod, 0.32f)
                null -> Color.Transparent
              }

              Box(
                modifier = Modifier
                  .weight(1f)
                  .aspectRatio(1f)
                  .padding(2.dp)
                  .clip(CircleShape)
                  .background(
                    when {
                      isPeriod -> periodCellBg
                      isToday -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
                      else -> Color.Transparent
                    }
                  )
                  .then(
                    if (isToday && !isPeriod) {
                      Modifier.border(1.dp, smop.cyclePeriod.copy(alpha = 0.5f), CircleShape)
                    } else {
                      Modifier
                    }
                  )
                  .clickable(enabled = !isFuture) { onDayClick(date) },
                contentAlignment = Alignment.Center
              ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                  Text(
                    text = dayNum.toString(),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = if (isToday || isPeriod) FontWeight.Bold else FontWeight.Normal,
                    color = when {
                      isPeriod -> smop.onCardTintRose
                      isToday -> MaterialTheme.colorScheme.onPrimaryContainer
                      isFuture -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f)
                      else -> MaterialTheme.colorScheme.onSurface
                    }
                  )
                  if (isJournaled) {
                    Spacer(Modifier.height(2.dp))
                    Box(
                      modifier = Modifier
                        .size(4.dp)
                        .clip(CircleShape)
                        .background(smop.cycleNormal)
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
        CalendarLegendDot(smop.cyclePeriod, "Règles")
        CalendarLegendDot(smop.cycleNormal, "Journal saisi")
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
  minNormalDays: Int,
  maxNormalDays: Int,
  today: LocalDate,
  cycleNormalColor: Color,
  cycleShortColor: Color,
  cycleLongColor: Color,
  onEdit: () -> Unit,
  onToggleExclude: () -> Unit,
  onDelete: () -> Unit
) {
  val entry = computed.entry
  val badgeColor = when (computed.status) {
    CycleStatus.NORMAL -> cycleNormalColor
    CycleStatus.TROP_COURT -> cycleShortColor
    CycleStatus.TROP_LONG -> cycleLongColor
    CycleStatus.EN_COURS -> MaterialTheme.colorScheme.tertiary
  }
  val endDate = entry.endDate ?: entry.startDate
  val titleText = if (endDate == entry.startDate) {
    "Le ${entry.startDate.format(frShortDate)}"
  } else {
    "Du ${entry.startDate.format(frDayMonth)} au ${endDate.format(frShortDate)}"
  }
  val daysCount = entry.flowDaysCount ?: (ChronoUnit.DAYS.between(entry.startDate, endDate).toInt() + 1).coerceAtLeast(1)
  val flowSummary = if (daysCount > 1) {
    "$daysCount j de règles · Flux max : ${entry.flow.label.lowercase(Locale.FRANCE)}"
  } else {
    "1 j de règles · Flux : ${entry.flow.label.lowercase(Locale.FRANCE)}"
  }

  MelisseCard(modifier = Modifier.fillMaxWidth()) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(start = 12.dp, end = 6.dp, top = 12.dp, bottom = 12.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      Box(
        modifier = Modifier
          .width(4.dp)
          .height(50.dp)
          .clip(RoundedCornerShape(999.dp))
          .background(badgeColor)
      )
      Spacer(Modifier.width(12.dp))
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = titleText,
          style = MaterialTheme.typography.titleSmall,
          color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(Modifier.height(2.dp))
        Text(
          text = flowSummary,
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
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          val statusLabel = computed.status.labelFor(minNormalDays, maxNormalDays)
          val lengthStr = computed.lengthDays?.let { "$it j · $statusLabel" }
            ?: "En cours (J${(ChronoUnit.DAYS.between(entry.startDate, today).toInt() + 1).coerceAtLeast(1)})"
          Text(
            text = lengthStr,
            style = MaterialTheme.typography.labelMedium,
            color = badgeColor,
            modifier = Modifier.weight(1f, fill = false)
          )
          Surface(
            onClick = onToggleExclude,
            shape = RoundedCornerShape(999.dp),
            color = if (computed.isOutlierExcluded) MaterialTheme.colorScheme.surfaceContainerHigh
            else MaterialTheme.colorScheme.surfaceContainerLow
          ) {
            Text(
              text = if (computed.isOutlierExcluded) "Exclu stats" else "Inclus stats",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
            )
          }
        }
      }
      IconButton(onClick = onEdit, modifier = Modifier.size(44.dp)) {
        Icon(Icons.Outlined.Edit, contentDescription = "Modifier les flux")
      }
      IconButton(onClick = onDelete, modifier = Modifier.size(44.dp)) {
        Icon(
          Icons.Outlined.DeleteOutline,
          contentDescription = "Supprimer cet épisode",
          tint = MaterialTheme.colorScheme.error
        )
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DailyFlowSheet(
  initialDate: LocalDate,
  dailyFlowsByDate: Map<LocalDate, DailyFlowEntry>,
  today: LocalDate,
  onDismiss: () -> Unit,
  onSave: (LocalDate, FlowIntensity?, String?) -> Unit
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  var selectedDate by remember(initialDate) { mutableStateOf(initialDate) }
  var selectedFlow by remember(selectedDate, dailyFlowsByDate) {
    mutableStateOf(dailyFlowsByDate[selectedDate]?.flow)
  }
  var note by remember(selectedDate, dailyFlowsByDate) {
    mutableStateOf(dailyFlowsByDate[selectedDate]?.note.orEmpty())
  }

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
      verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
      Text(
        text = "Flux du jour",
        style = MaterialTheme.typography.headlineSmall,
        color = MaterialTheme.colorScheme.onSurface
      )

      DateStepperRow(
        label = "Jour concerné",
        date = selectedDate,
        maxDate = today,
        onDateChange = { updated -> selectedDate = updated }
      )

      val noneSelected = selectedFlow == null
      Surface(
        onClick = { selectedFlow = null },
        shape = RoundedCornerShape(12.dp),
        color = if (noneSelected) MaterialTheme.colorScheme.surfaceContainerHighest
        else MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(
          width = if (noneSelected) 1.5.dp else 1.dp,
          color = if (noneSelected) MaterialTheme.colorScheme.outline
          else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
        ),
        modifier = Modifier.fillMaxWidth()
      ) {
        Text(
          text = "Aucun flux ce jour (pas de règles)",
          style = MaterialTheme.typography.labelLarge,
          fontWeight = if (noneSelected) FontWeight.SemiBold else FontWeight.Medium,
          color = if (noneSelected) MaterialTheme.colorScheme.onSurface
          else MaterialTheme.colorScheme.onSurfaceVariant,
          textAlign = TextAlign.Center,
          modifier = Modifier.padding(vertical = 11.dp, horizontal = 12.dp)
        )
      }

      DailyFlowGrid(
        selectedFlow = selectedFlow,
        onSelectFlow = { clicked ->
          selectedFlow = if (selectedFlow == clicked) null else clicked
        }
      )

      Text(
        text = "Les règles sont considérées en cours les jours où un flux est renseigné, et terminées dès qu'aucun flux n'est saisi.",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant
      )

      OutlinedTextField(
        value = note,
        onValueChange = { note = it },
        label = { Text("Note du jour (optionnel)") },
        placeholder = { Text("Ex. fatigue, crampes, changement de flux") },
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
          onClick = { onSave(selectedDate, selectedFlow, note) },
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
    shape = RoundedCornerShape(14.dp),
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
        enabled = maxDate == null || date.isBefore(maxDate),
        modifier = Modifier.size(48.dp)
      ) {
        Icon(Icons.Outlined.ChevronRight, contentDescription = "Jour suivant")
      }
    }
  }
}
