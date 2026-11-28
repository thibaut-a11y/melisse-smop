package com.melisse.smop.domain.model

import java.time.LocalDate

enum class FlowIntensity(val label: String) {
  LEGER("Léger"),
  MODERE("Modéré"),
  ABONDANT("Abondant")
}

enum class CycleStatus(val shortLabel: String) {
  TROP_COURT("Court"),
  NORMAL("Habituel"),
  TROP_LONG("Long"),
  EN_COURS("En cours");

  val label: String
    get() = labelFor()

  fun labelFor(minNormalDays: Int = 21, maxNormalDays: Int = 35): String = when (this) {
    TROP_COURT -> "Court (< $minNormalDays j)"
    NORMAL -> "Habituel ($minNormalDays-$maxNormalDays j)"
    TROP_LONG -> "Long (> $maxNormalDays j)"
    EN_COURS -> "En cours"
  }
}

data class CycleEntry(
  val id: Long = 0L,
  val startDate: LocalDate,
  val endDate: LocalDate? = null,
  val flow: FlowIntensity = FlowIntensity.MODERE,
  val note: String = "",
  val excludeFromStats: Boolean = false
)

data class ComputedCycle(
  val entry: CycleEntry,
  val lengthDays: Int?,
  val status: CycleStatus,
  val isOutlierExcluded: Boolean = false
)

data class PredictedPeriodWindow(
  val earliestDate: LocalDate,
  val centerDate: LocalDate,
  val latestDate: LocalDate,
  val variationDays: Int,
  val basedOnCycles: Int
)

data class CycleSummary(
  val currentCycleDay: Int?,
  val currentStatus: CycleStatus?,
  val averageLength: Double?,
  val medianLength: Double? = null,
  val stdDeviationDays: Double? = null,
  val minLength: Int?,
  val maxLength: Int?,
  val variabilityDays: Int?,
  val validStatsCount: Int = 0,
  val isIrregular: Boolean,
  val predictedWindow: PredictedPeriodWindow? = null,
  val predictionNotice: String? = null,
  val cyclesLast12Months: Int = 0,
  val hasProlongedCycleOver90Days: Boolean = false,
  val hasOligomenorrheaTrend: Boolean = false,
  val computedCycles: List<ComputedCycle>
)
