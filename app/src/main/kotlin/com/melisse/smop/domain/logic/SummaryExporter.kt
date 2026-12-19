package com.melisse.smop.domain.logic

import com.melisse.smop.domain.model.CycleSummary
import com.melisse.smop.domain.model.DailyCheckIn
import java.time.format.DateTimeFormatter
import java.util.Locale

object SummaryExporter {
  private val frDate = DateTimeFormatter.ofPattern("dd/MM/yyyy", Locale.FRANCE)

  fun buildMedicalSummary(
    cycleSummary: CycleSummary,
    checkIns: List<DailyCheckIn>,
    minNormalDays: Int = 21,
    maxNormalDays: Int = 35
  ): String {
    val sb = StringBuilder()
    sb.appendLine("Mélisse - Récapitulatif de suivi SMOP")
    sb.appendLine("======================================")
    sb.appendLine()
    sb.appendLine("1. CYCLES MENSTRUELS")
    if (cycleSummary.computedCycles.isEmpty()) {
      sb.appendLine("Aucun cycle enregistré pour le moment.")
    } else {
      cycleSummary.currentCycleDay?.let {
        val statusText = cycleSummary.currentStatus?.labelFor(minNormalDays, maxNormalDays) ?: "En cours"
        sb.appendLine("Cycle actuel : Jour $it ($statusText)")
      }
      cycleSummary.medianLength?.let { med ->
        val avg = cycleSummary.averageLength ?: med
        val stdStr = cycleSummary.stdDeviationDays?.let {
          String.format(Locale.FRANCE, " | écart-type : ±%.1f j", it)
        } ?: ""
        sb.appendLine(
          String.format(
            Locale.FRANCE,
            "Durée médiane : %.1f jours | Moyenne : %.1f jours (min %d j, max %d j%s)",
            med,
            avg,
            cycleSummary.minLength ?: 0,
            cycleSummary.maxLength ?: 0,
            stdStr
          )
        )
      }
      cycleSummary.predictedWindow?.let { win ->
        sb.appendLine(
          "Prochaine fenêtre estimée : du ${win.earliestDate.format(frDate)} au ${win.latestDate.format(frDate)} (±${win.variationDays} j sur ${win.basedOnCycles} cycles)"
        )
      }
      sb.appendLine(
        if (cycleSummary.isIrregular) "Tendance : Cycles irréguliers ou hors plage $minNormalDays-$maxNormalDays jours"
        else "Tendance : Cycles dans la plage $minNormalDays-$maxNormalDays jours"
      )
      if (cycleSummary.cyclesLast12Months > 0) {
        sb.appendLine("Cycles enregistrés sur 12 mois : ${cycleSummary.cyclesLast12Months}")
      }
      if (cycleSummary.hasProlongedCycleOver90Days) {
        sb.appendLine("Observation ESHRE : au moins un cycle supérieur à 90 jours relevé.")
      }
      if (cycleSummary.hasOligomenorrheaTrend) {
        sb.appendLine("Observation ESHRE : moins de 8 cycles observés sur 12 mois.")
      }
      sb.appendLine("Derniers cycles :")
      cycleSummary.computedCycles.take(6).forEach { c ->
        val start = c.entry.startDate.format(frDate)
        val end = c.entry.endDate
        val periodLabel = if (end != null && end != c.entry.startDate) {
          "Du $start au ${end.format(frDate)}"
        } else {
          "Le $start"
        }
        val daysCount = c.entry.flowDaysCount
        val flowInfo = c.entry.flow.label.lowercase(Locale.FRANCE)
        val periodDetail = if (daysCount != null) {
          val flowPrefix = if (daysCount > 1) "flux max $flowInfo" else "flux $flowInfo"
          " ($daysCount j de règles, $flowPrefix)"
        } else {
          " (flux $flowInfo)"
        }
        val len = c.lengthDays?.let { "$it jours" } ?: "en cours"
        val excl = if (c.isOutlierExcluded) " [exclu stats]" else ""
        sb.appendLine(" - $periodLabel$periodDetail : cycle $len (${c.status.labelFor(minNormalDays, maxNormalDays)})$excl")
      }
    }

    sb.appendLine()
    sb.appendLine("2. BIEN-ÊTRE ET SYMPTÔMES RÉCENTS (14 DERNIÈRES ENTRÉES)")
    val recent = checkIns.sortedByDescending { it.date }.take(14)
    if (recent.isEmpty()) {
      sb.appendLine("Aucune journée enregistrée pour le moment.")
    } else {
      val avgStress = recent.map { it.stress }.average()
      val avgMood = recent.map { it.mood }.average()
      val avgEnergy = recent.map { it.energy }.average()
      val avgSleep = recent.map { it.sleep }.average()
      sb.appendLine(
        String.format(
          Locale.FRANCE,
          "Moyennes (/5) -> Stress : %.1f | Humeur : %.1f | Énergie : %.1f | Sommeil : %.1f",
          avgStress,
          avgMood,
          avgEnergy,
          avgSleep
        )
      )

      val freq = mutableMapOf<String, Int>()
      recent.forEach { day ->
        day.symptoms.keys.forEach { name ->
          freq[name] = (freq[name] ?: 0) + 1
        }
      }
      if (freq.isNotEmpty()) {
        sb.appendLine("Symptômes les plus fréquents :")
        freq.entries.sortedByDescending { it.value }.take(8).forEach { (name, count) ->
          sb.appendLine(" - $name : $count jour(s)")
        }
      }
    }

    sb.appendLine()
    sb.appendLine("Note : données saisies personnellement à titre d'observation, ne constitue pas un diagnostic médical.")
    return sb.toString()
  }
}
