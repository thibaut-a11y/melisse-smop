package com.melisse.smop

import com.melisse.smop.domain.logic.CycleAnalyzer
import com.melisse.smop.domain.model.CycleEntry
import com.melisse.smop.domain.model.CycleStatus
import com.melisse.smop.domain.model.DailyFlowEntry
import com.melisse.smop.domain.model.FlowIntensity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class CycleAnalyzerTest {

  @Test
  fun `empty entries produce empty summary`() {
    val summary = CycleAnalyzer.analyze(emptyList(), LocalDate.of(2026, 11, 28))
    assertNull(summary.currentCycleDay)
    assertNull(summary.averageLength)
    assertNull(summary.medianLength)
    assertNull(summary.predictedWindow)
    assertFalse(summary.isIrregular)
    assertTrue(summary.computedCycles.isEmpty())
  }

  @Test
  fun `classifies short normal and long cycles accurately`() {
    val today = LocalDate.of(2026, 11, 28)
    val entries = listOf(
      CycleEntry(1L, LocalDate.of(2026, 8, 1), LocalDate.of(2026, 8, 5), FlowIntensity.NORMAL),
      CycleEntry(2L, LocalDate.of(2026, 8, 19), LocalDate.of(2026, 8, 23), FlowIntensity.LEGER),
      CycleEntry(3L, LocalDate.of(2026, 9, 17), LocalDate.of(2026, 9, 22), FlowIntensity.ABONDANT),
      CycleEntry(4L, LocalDate.of(2026, 10, 31), LocalDate.of(2026, 11, 4), FlowIntensity.NORMAL)
    )

    val summary = CycleAnalyzer.analyze(entries, today)
    assertEquals(29, summary.currentCycleDay)
    assertEquals(CycleStatus.EN_COURS, summary.currentStatus)
    assertTrue(summary.isIrregular)
    assertEquals(18, summary.minLength)
    assertEquals(44, summary.maxLength)
    assertEquals(26, summary.variabilityDays)
    assertEquals(29.0, summary.medianLength ?: 0.0, 0.01)
    assertNull(summary.predictedWindow) // Dispersion > 10 j

    assertEquals(CycleStatus.EN_COURS, summary.computedCycles[0].status)
    assertEquals(CycleStatus.TROP_LONG, summary.computedCycles[1].status)
    assertEquals(44, summary.computedCycles[1].lengthDays)
    assertEquals(CycleStatus.NORMAL, summary.computedCycles[2].status)
    assertEquals(29, summary.computedCycles[2].lengthDays)
    assertEquals(CycleStatus.TROP_COURT, summary.computedCycles[3].status)
    assertEquals(18, summary.computedCycles[3].lengthDays)
  }

  @Test
  fun `flags ongoing cycle exceeding 35 days as trop long`() {
    val today = LocalDate.of(2026, 11, 28)
    val entries = listOf(
      CycleEntry(1L, today.minusDays(40))
    )

    val summary = CycleAnalyzer.analyze(entries, today)
    assertEquals(41, summary.currentCycleDay)
    assertEquals(CycleStatus.TROP_LONG, summary.currentStatus)
    assertTrue(summary.isIrregular)
  }

  @Test
  fun `respects custom cycle thresholds and dynamic labels`() {
    val today = LocalDate.of(2026, 11, 28)
    val entries = listOf(
      CycleEntry(1L, LocalDate.of(2026, 9, 1)),
      CycleEntry(2L, LocalDate.of(2026, 10, 9))
    )

    val defaultSummary = CycleAnalyzer.analyze(entries, today, minNormalDays = 21, maxNormalDays = 35)
    assertEquals(CycleStatus.TROP_LONG, defaultSummary.computedCycles[1].status)
    assertEquals("Long (> 35 j)", defaultSummary.computedCycles[1].status.labelFor(21, 35))

    val customSummary = CycleAnalyzer.analyze(entries, today, minNormalDays = 21, maxNormalDays = 40)
    assertEquals(CycleStatus.NORMAL, customSummary.computedCycles[1].status)
    assertEquals("Habituel (21-40 j)", customSummary.computedCycles[1].status.labelFor(21, 40))
  }

  @Test
  fun `filters extreme outliers and manual exclusions from median and prediction`() {
    val today = LocalDate.of(2026, 11, 28)
    val entries = listOf(
      CycleEntry(1L, LocalDate.of(2026, 4, 1)), // 125 j -> outlier auto (> 99 j)
      CycleEntry(2L, LocalDate.of(2026, 8, 4)), // 30 j
      CycleEntry(3L, LocalDate.of(2026, 9, 3)), // 33 j
      CycleEntry(4L, LocalDate.of(2026, 10, 6)), // 28 j
      CycleEntry(5L, LocalDate.of(2026, 11, 3)) // J26 en cours
    )

    val summary = CycleAnalyzer.analyze(entries, today)
    assertEquals(3, summary.validStatsCount)
    assertEquals(30.0, summary.medianLength ?: 0.0, 0.01)
    assertEquals(28, summary.minLength)
    assertEquals(33, summary.maxLength)
    assertTrue(summary.hasProlongedCycleOver90Days)
    assertTrue(summary.computedCycles.last().isOutlierExcluded)
    assertNotNull(summary.predictedWindow)
    val window = summary.predictedWindow!!
    assertEquals(LocalDate.of(2026, 11, 3).plusDays(30), window.centerDate)
  }

  @Test
  fun `detects close starts and ESHRE under 8 cycles per year`() {
    val today = LocalDate.of(2026, 11, 28)
    val entries = listOf(
      CycleEntry(1L, today.minusDays(345)),
      CycleEntry(2L, today.minusDays(285)),
      CycleEntry(3L, today.minusDays(220)),
      CycleEntry(4L, today.minusDays(155)),
      CycleEntry(5L, today.minusDays(80)),
      CycleEntry(6L, today.minusDays(18))
    )

    val summary = CycleAnalyzer.analyze(entries, today)
    assertTrue(summary.hasOligomenorrheaTrend)
    assertEquals(6, summary.cyclesLast12Months)
    assertTrue(CycleAnalyzer.isCloseToExistingStart(today.minusDays(10), entries))
    assertFalse(CycleAnalyzer.isCloseToExistingStart(today, entries))
  }

  @Test
  fun `derives cycles automatically from consecutive daily flows without start or end buttons`() {
    val today = LocalDate.of(2026, 11, 28)
    val flows = listOf(
      DailyFlowEntry(LocalDate.of(2026, 10, 1), FlowIntensity.LEGER, "Début léger"),
      DailyFlowEntry(LocalDate.of(2026, 10, 2), FlowIntensity.ABONDANT),
      DailyFlowEntry(LocalDate.of(2026, 10, 3), FlowIntensity.TRES_ABONDANT),
      // 1 jour sans saisie (gap = 2 j) -> reste dans le même épisode
      DailyFlowEntry(LocalDate.of(2026, 10, 5), FlowIntensity.LEGER),
      // Pause > 2 jours -> nouvel épisode de règles
      DailyFlowEntry(LocalDate.of(2026, 11, 2), FlowIntensity.NORMAL),
      DailyFlowEntry(LocalDate.of(2026, 11, 3), FlowIntensity.ABONDANT),
      DailyFlowEntry(LocalDate.of(2026, 11, 4), FlowIntensity.LEGER)
    )

    val derived = CycleAnalyzer.deriveCyclesFromDailyFlows(
      dailyFlows = flows,
      excludedStartDates = setOf(LocalDate.of(2026, 10, 1))
    )
    assertEquals(2, derived.size)
    assertEquals(LocalDate.of(2026, 10, 1), derived[0].startDate)
    assertEquals(LocalDate.of(2026, 10, 5), derived[0].endDate)
    assertEquals(FlowIntensity.TRES_ABONDANT, derived[0].flow)
    assertEquals(4, derived[0].flowDaysCount)
    assertTrue(derived[0].excludeFromStats)

    assertEquals(LocalDate.of(2026, 11, 2), derived[1].startDate)
    assertEquals(LocalDate.of(2026, 11, 4), derived[1].endDate)
    assertEquals(FlowIntensity.ABONDANT, derived[1].flow)
    assertEquals(3, derived[1].flowDaysCount)
    assertFalse(derived[1].excludeFromStats)

    val summaryStopped = CycleAnalyzer.analyzeDailyFlows(flows, today = today)
    assertFalse(summaryStopped.isPeriodActiveToday)
    assertEquals(27, summaryStopped.currentCycleDay)
    assertEquals(32, summaryStopped.computedCycles[1].lengthDays)

    val summaryActive = CycleAnalyzer.analyzeDailyFlows(
      flows + DailyFlowEntry(today, FlowIntensity.LEGER),
      today = today
    )
    assertTrue(summaryActive.isPeriodActiveToday)
    assertEquals(FlowIntensity.NORMAL, FlowIntensity.fromStorage("MODERE"))
  }
}
