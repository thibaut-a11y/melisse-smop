package com.melisse.smop

import com.melisse.smop.domain.logic.CycleAnalyzer
import com.melisse.smop.domain.model.CycleEntry
import com.melisse.smop.domain.model.CycleStatus
import com.melisse.smop.domain.model.FlowIntensity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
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
    assertFalse(summary.isIrregular)
    assertTrue(summary.computedCycles.isEmpty())
  }

  @Test
  fun `classifies short normal and long cycles accurately`() {
    val today = LocalDate.of(2026, 11, 28)
    val entries = listOf(
      CycleEntry(1L, LocalDate.of(2026, 8, 1), LocalDate.of(2026, 8, 5), FlowIntensity.MODERE), // -> 18j (TROP_COURT)
      CycleEntry(2L, LocalDate.of(2026, 8, 19), LocalDate.of(2026, 8, 23), FlowIntensity.LEGER), // -> 29j (NORMAL)
      CycleEntry(3L, LocalDate.of(2026, 9, 17), LocalDate.of(2026, 9, 22), FlowIntensity.ABONDANT), // -> 44j (TROP_LONG)
      CycleEntry(4L, LocalDate.of(2026, 10, 31), LocalDate.of(2026, 11, 4), FlowIntensity.MODERE) // en cours J29
    )

    val summary = CycleAnalyzer.analyze(entries, today)
    assertEquals(29, summary.currentCycleDay)
    assertEquals(CycleStatus.EN_COURS, summary.currentStatus)
    assertTrue(summary.isIrregular)
    assertEquals(18, summary.minLength)
    assertEquals(44, summary.maxLength)
    assertEquals(26, summary.variabilityDays)

    // Reversed order (newest first)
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
      CycleEntry(1L, today.minusDays(40)) // Day 41
    )

    val summary = CycleAnalyzer.analyze(entries, today)
    assertEquals(41, summary.currentCycleDay)
    assertEquals(CycleStatus.TROP_LONG, summary.currentStatus)
    assertTrue(summary.isIrregular)
  }

  @Test
  fun `respects custom cycle thresholds from settings`() {
    val today = LocalDate.of(2026, 11, 28)
    val entries = listOf(
      CycleEntry(1L, LocalDate.of(2026, 9, 1)),
      CycleEntry(2L, LocalDate.of(2026, 10, 9)) // 38 days
    )

    val defaultSummary = CycleAnalyzer.analyze(entries, today, minNormalDays = 21, maxNormalDays = 35)
    assertEquals(CycleStatus.TROP_LONG, defaultSummary.computedCycles[1].status)

    val customSummary = CycleAnalyzer.analyze(entries, today, minNormalDays = 21, maxNormalDays = 40)
    assertEquals(CycleStatus.NORMAL, customSummary.computedCycles[1].status)
  }
}
