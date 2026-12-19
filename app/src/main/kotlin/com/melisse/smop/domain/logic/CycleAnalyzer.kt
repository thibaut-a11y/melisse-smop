package com.melisse.smop.domain.logic

import com.melisse.smop.domain.model.ComputedCycle
import com.melisse.smop.domain.model.CycleEntry
import com.melisse.smop.domain.model.CycleStatus
import com.melisse.smop.domain.model.CycleSummary
import com.melisse.smop.domain.model.DailyFlowEntry
import com.melisse.smop.domain.model.PredictedPeriodWindow
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.math.sqrt

object CycleAnalyzer {
  const val MIN_NORMAL_DAYS = 21
  const val MAX_NORMAL_DAYS = 35
  const val IRREGULARITY_SPREAD_THRESHOLD = 9
  const val MIN_VALID_CYCLE_DAYS = 10
  const val MAX_STATS_CYCLE_DAYS = 99
  const val PROLONGED_ESHRE_DAYS = 90
  const val MIN_CYCLES_FOR_PREDICTION = 3
  const val RECENT_WINDOW_SIZE = 6
  const val MAX_STD_DEV_FOR_PREDICTION = 10.0
  const val MAX_SAME_PERIOD_GAP_DAYS = 2L

  fun deriveCyclesFromDailyFlows(
    dailyFlows: List<DailyFlowEntry>,
    excludedStartDates: Set<LocalDate> = emptySet()
  ): List<CycleEntry> {
    if (dailyFlows.isEmpty()) return emptyList()
    val sorted = dailyFlows
      .associateBy { it.date }
      .values
      .sortedBy { it.date }

    val clusters = mutableListOf<MutableList<DailyFlowEntry>>()
    sorted.forEach { entry ->
      val currentCluster = clusters.lastOrNull()
      if (currentCluster == null) {
        clusters += mutableListOf(entry)
      } else {
        val gap = ChronoUnit.DAYS.between(currentCluster.last().date, entry.date)
        if (gap <= MAX_SAME_PERIOD_GAP_DAYS) {
          currentCluster += entry
        } else {
          clusters += mutableListOf(entry)
        }
      }
    }

    return clusters.map { group ->
      val startDate = group.first().date
      val endDate = group.last().date
      val maxFlow = group.maxBy { it.flow.level }.flow
      val mergedNote = group
        .mapNotNull { it.note.trim().takeIf { text -> text.isNotEmpty() } }
        .distinct()
        .joinToString(" · ")
      CycleEntry(
        id = startDate.toEpochDay(),
        startDate = startDate,
        endDate = endDate,
        flow = maxFlow,
        note = mergedNote,
        excludeFromStats = excludedStartDates.contains(startDate),
        flowDaysCount = group.size
      )
    }
  }

  fun analyzeDailyFlows(
    dailyFlows: List<DailyFlowEntry>,
    excludedStartDates: Set<LocalDate> = emptySet(),
    today: LocalDate = LocalDate.now(),
    minNormalDays: Int = MIN_NORMAL_DAYS,
    maxNormalDays: Int = MAX_NORMAL_DAYS
  ): CycleSummary {
    val entries = deriveCyclesFromDailyFlows(dailyFlows, excludedStartDates)
    val summary = analyze(
      entries = entries,
      today = today,
      minNormalDays = minNormalDays,
      maxNormalDays = maxNormalDays
    )
    return summary.copy(isPeriodActiveToday = dailyFlows.any { it.date == today })
  }

  fun classifyLength(
    lengthDays: Int,
    minNormalDays: Int = MIN_NORMAL_DAYS,
    maxNormalDays: Int = MAX_NORMAL_DAYS
  ): CycleStatus = when {
    lengthDays < minNormalDays -> CycleStatus.TROP_COURT
    lengthDays > maxNormalDays -> CycleStatus.TROP_LONG
    else -> CycleStatus.NORMAL
  }

  fun isCloseToExistingStart(
    candidate: LocalDate,
    entries: List<CycleEntry>,
    ignoreId: Long = 0L,
    minGapDays: Int = 14
  ): Boolean = entries.any { existing ->
    existing.id != ignoreId && abs(ChronoUnit.DAYS.between(existing.startDate, candidate)) < minGapDays
  }

  fun median(values: List<Int>): Double {
    val sorted = values.sorted()
    val mid = sorted.size / 2
    return if (sorted.size % 2 == 1) {
      sorted[mid].toDouble()
    } else {
      (sorted[mid - 1] + sorted[mid]) / 2.0
    }
  }

  fun sampleStdDeviation(values: List<Int>): Double? {
    if (values.size < 2) return null
    val mean = values.average()
    val sumSq = values.sumOf { (it - mean) * (it - mean) }
    return sqrt(sumSq / (values.size - 1).toDouble())
  }

  fun analyze(
    entries: List<CycleEntry>,
    today: LocalDate = LocalDate.now(),
    minNormalDays: Int = MIN_NORMAL_DAYS,
    maxNormalDays: Int = MAX_NORMAL_DAYS
  ): CycleSummary {
    if (entries.isEmpty()) {
      return CycleSummary(
        currentCycleDay = null,
        currentStatus = null,
        averageLength = null,
        medianLength = null,
        stdDeviationDays = null,
        minLength = null,
        maxLength = null,
        variabilityDays = null,
        validStatsCount = 0,
        isIrregular = false,
        predictedWindow = null,
        predictionNotice = null,
        cyclesLast12Months = 0,
        hasProlongedCycleOver90Days = false,
        hasOligomenorrheaTrend = false,
        computedCycles = emptyList()
      )
    }

    val safeMin = minNormalDays.coerceIn(14, 28)
    val safeMax = maxNormalDays.coerceIn(safeMin + 3, 60)

    val chronological = entries.sortedBy { it.startDate }
    val computedAsc = chronological.mapIndexed { index, entry ->
      val next = chronological.getOrNull(index + 1)
      if (next != null) {
        val length = ChronoUnit.DAYS.between(entry.startDate, next.startDate).toInt().coerceAtLeast(1)
        val excluded = entry.excludeFromStats || length < MIN_VALID_CYCLE_DAYS || length > MAX_STATS_CYCLE_DAYS
        ComputedCycle(
          entry = entry,
          lengthDays = length,
          status = classifyLength(length, safeMin, safeMax),
          isOutlierExcluded = excluded
        )
      } else {
        val elapsed = (ChronoUnit.DAYS.between(entry.startDate, today).toInt() + 1).coerceAtLeast(1)
        val currentStatus = if (elapsed > safeMax) CycleStatus.TROP_LONG else CycleStatus.EN_COURS
        ComputedCycle(
          entry = entry,
          lengthDays = null,
          status = currentStatus,
          isOutlierExcluded = entry.excludeFromStats
        )
      }
    }

    val validLengths = computedAsc
      .filter { it.lengthDays != null && !it.isOutlierExcluded }
      .mapNotNull { it.lengthDays }

    val latest = computedAsc.last()
    val currentDay = (ChronoUnit.DAYS.between(latest.entry.startDate, today).toInt() + 1).coerceAtLeast(1)

    val avg = if (validLengths.isNotEmpty()) validLengths.average() else null
    val med = if (validLengths.isNotEmpty()) median(validLengths) else null
    val stdDev = sampleStdDeviation(validLengths)
    val min = validLengths.minOrNull()
    val max = validLengths.maxOrNull()
    val spread = if (min != null && max != null) max - min else null

    val hasOutOfRange = validLengths.any { it < safeMin || it > safeMax } || currentDay > safeMax
    val isIrregular = (spread != null && spread > IRREGULARITY_SPREAD_THRESHOLD) || hasOutOfRange

    // Fenêtre estimée prudente sur les 6 derniers cycles valides (inspirée de drip + Mensinator)
    val recentValid = validLengths.takeLast(RECENT_WINDOW_SIZE)
    var predictedWindow: PredictedPeriodWindow? = null
    var predictionNotice: String? = null

    if (currentDay > MAX_STATS_CYCLE_DAYS) {
      predictionNotice = "Cycle prolongé en cours : fenêtre non estimée."
    } else if (recentValid.size < MIN_CYCLES_FOR_PREDICTION) {
      predictionNotice = "Enregistrez au moins 3 cycles complets pour estimer une fenêtre."
    } else {
      val recentMedian = median(recentValid)
      val recentStdDev = sampleStdDeviation(recentValid) ?: 0.0
      if (recentStdDev > MAX_STD_DEV_FOR_PREDICTION) {
        predictionNotice = "Cycles trop variables pour estimer une fenêtre fiable."
      } else {
        val centerDays = recentMedian.roundToInt().coerceIn((safeMin - 4).coerceAtLeast(14), 60)
        val variation = recentStdDev.roundToInt().coerceIn(2, 7)
        val centerDate = latest.entry.startDate.plusDays(centerDays.toLong())
        predictedWindow = PredictedPeriodWindow(
          earliestDate = centerDate.minusDays(variation.toLong()),
          centerDate = centerDate,
          latestDate = centerDate.plusDays(variation.toLong()),
          variationDays = variation,
          basedOnCycles = recentValid.size
        )
      }
    }

    // Repères cliniques ESHRE 2023 : < 8 cycles / 12 mois, cycle > 90 j
    val cyclesLast12Months = chronological.count {
      !it.startDate.isBefore(today.minusDays(365)) &&
        !it.startDate.isAfter(today) &&
        !it.excludeFromStats
    }
    val hasProlongedCycleOver90Days =
      computedAsc.any { (it.lengthDays ?: 0) > PROLONGED_ESHRE_DAYS } || currentDay > PROLONGED_ESHRE_DAYS
    val trackingSpanDays = ChronoUnit.DAYS.between(chronological.first().startDate, today)
    val hasOligomenorrheaTrend = trackingSpanDays >= 330 && cyclesLast12Months < 8

    return CycleSummary(
      currentCycleDay = currentDay,
      currentStatus = latest.status,
      averageLength = avg,
      medianLength = med,
      stdDeviationDays = stdDev,
      minLength = min,
      maxLength = max,
      variabilityDays = spread,
      validStatsCount = validLengths.size,
      isIrregular = isIrregular,
      predictedWindow = predictedWindow,
      predictionNotice = predictionNotice,
      cyclesLast12Months = cyclesLast12Months,
      hasProlongedCycleOver90Days = hasProlongedCycleOver90Days,
      hasOligomenorrheaTrend = hasOligomenorrheaTrend,
      computedCycles = computedAsc.reversed()
    )
  }
}
