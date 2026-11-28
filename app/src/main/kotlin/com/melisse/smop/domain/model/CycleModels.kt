package com.melisse.smop.domain.model

import java.time.LocalDate

enum class FlowIntensity(val label: String) {
  LEGER("Léger"),
  MODERE("Modéré"),
  ABONDANT("Abondant")
}

enum class CycleStatus(val label: String) {
  TROP_COURT("Trop court (< 21 j)"),
  NORMAL("Habituel (21-35 j)"),
  TROP_LONG("Trop long (> 35 j)"),
  EN_COURS("En cours")
}

data class CycleEntry(
  val id: Long = 0L,
  val startDate: LocalDate,
  val endDate: LocalDate? = null,
  val flow: FlowIntensity = FlowIntensity.MODERE,
  val note: String = ""
)

data class ComputedCycle(
  val entry: CycleEntry,
  val lengthDays: Int?,
  val status: CycleStatus
)

data class CycleSummary(
  val currentCycleDay: Int?,
  val currentStatus: CycleStatus?,
  val averageLength: Double?,
  val minLength: Int?,
  val maxLength: Int?,
  val variabilityDays: Int?,
  val isIrregular: Boolean,
  val computedCycles: List<ComputedCycle>
)
