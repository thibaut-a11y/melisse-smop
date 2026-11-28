package com.melisse.smop.domain.logic

import com.melisse.smop.domain.model.ComputedCycle
import com.melisse.smop.domain.model.CycleEntry
import com.melisse.smop.domain.model.CycleStatus
import com.melisse.smop.domain.model.CycleSummary
import java.time.LocalDate
import java.time.temporal.ChronoUnit

object CycleAnalyzer {
  const val MIN_NORMAL_DAYS = 21
  const val MAX_NORMAL_DAYS = 35
  const val IRREGULARITY_SPREAD_THRESHOLD = 9

  fun classifyLength(
    lengthDays: Int,
    minNormalDays: Int = MIN_NORMAL_DAYS,
    maxNormalDays: Int = MAX_NORMAL_DAYS
  ): CycleStatus = when {
    lengthDays < minNormalDays -> CycleStatus.TROP_COURT
    lengthDays > maxNormalDays -> CycleStatus.TROP_LONG
    else -> CycleStatus.NORMAL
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
        minLength = null,
        maxLength = null,
        variabilityDays = null,
        isIrregular = false,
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
        ComputedCycle(
          entry = entry,
          lengthDays = length,
          status = classifyLength(length, safeMin, safeMax)
        )
      } else {
        val elapsed = ChronoUnit.DAYS.between(entry.startDate, today).toInt() + 1
        val currentStatus = if (elapsed > safeMax) CycleStatus.TROP_LONG else CycleStatus.EN_COURS
        ComputedCycle(
          entry = entry,
          lengthDays = null,
          status = currentStatus
        )
      }
    }

    val completedLengths = computedAsc.mapNotNull { it.lengthDays }
    val latest = computedAsc.last()
    val currentDay = (ChronoUnit.DAYS.between(latest.entry.startDate, today).toInt() + 1).coerceAtLeast(1)
    val avg = if (completedLengths.isNotEmpty()) completedLengths.average() else null
    val min = completedLengths.minOrNull()
    val max = completedLengths.maxOrNull()
    val spread = if (min != null && max != null) max - min else null
    val hasOutOfRange = completedLengths.any { it < safeMin || it > safeMax } || currentDay > safeMax
    val isIrregular = (spread != null && spread > IRREGULARITY_SPREAD_THRESHOLD) || hasOutOfRange

    return CycleSummary(
      currentCycleDay = currentDay,
      currentStatus = latest.status,
      averageLength = avg,
      minLength = min,
      maxLength = max,
      variabilityDays = spread,
      isIrregular = isIrregular,
      computedCycles = computedAsc.reversed()
    )
  }
}
