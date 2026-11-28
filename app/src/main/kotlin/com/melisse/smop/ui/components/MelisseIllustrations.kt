package com.melisse.smop.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.melisse.smop.domain.model.CycleStatus
import com.melisse.smop.domain.model.DailyCheckIn
import com.melisse.smop.domain.model.MealType
import com.melisse.smop.ui.theme.LocalSmopColors
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun CycleDialCanvas(
  currentDay: Int,
  periodDays: Int,
  minNormalDays: Int,
  maxNormalDays: Int,
  status: CycleStatus,
  modifier: Modifier = Modifier
) {
  val smop = LocalSmopColors.current
  val dialMaxDays = maxOf(maxNormalDays + 7, currentDay + 3, 42)
  val targetSweep = (currentDay.toFloat() / dialMaxDays.toFloat()).coerceIn(0.03f, 1f) * 300f
  val animatedSweep by animateFloatAsState(
    targetValue = targetSweep,
    animationSpec = tween(durationMillis = 550, easing = FastOutSlowInEasing),
    label = "cycleDialSweep"
  )

  val startAngle = 120f
  val totalDialSweep = 300f
  val trackColor = MaterialTheme.colorScheme.surfaceContainerHigh
  val normalZoneColor = smop.excellentContainer
  val periodColor = MaterialTheme.colorScheme.secondary
  val progressColor = when (status) {
    CycleStatus.TROP_COURT -> smop.cycleShort
    CycleStatus.TROP_LONG -> smop.cycleLong
    CycleStatus.NORMAL -> smop.cycleNormal
    CycleStatus.EN_COURS -> MaterialTheme.colorScheme.primary
  }
  val markerColor = MaterialTheme.colorScheme.outline
  val surfaceColor = MaterialTheme.colorScheme.surface

  val (statusBg, statusFg, statusLabel) = when (status) {
    CycleStatus.TROP_LONG -> Triple(
      MaterialTheme.colorScheme.secondaryContainer,
      MaterialTheme.colorScheme.onSecondaryContainer,
      "Cycle long (> $maxNormalDays j)"
    )
    CycleStatus.TROP_COURT -> Triple(
      smop.moderateContainer,
      smop.onModerateContainer,
      "Cycle court (< $minNormalDays j)"
    )
    else -> Triple(
      MaterialTheme.colorScheme.primaryContainer,
      MaterialTheme.colorScheme.onPrimaryContainer,
      "Cycle en cours"
    )
  }

  Box(
    modifier = modifier.size(196.dp),
    contentAlignment = Alignment.Center
  ) {
    Canvas(modifier = Modifier.fillMaxSize()) {
      val strokePx = 15.dp.toPx()
      val inset = strokePx / 2f + 10.dp.toPx()
      val arcSize = Size(size.width - inset * 2f, size.height - inset * 2f)
      val topLeft = Offset(inset, inset)

      // Base full track
      drawArc(
        color = trackColor,
        startAngle = startAngle,
        sweepAngle = totalDialSweep,
        useCenter = false,
        topLeft = topLeft,
        size = arcSize,
        style = Stroke(width = strokePx, cap = StrokeCap.Round)
      )

      // Reference normal range band (minNormalDays..maxNormalDays)
      val minFrac = minNormalDays.toFloat() / dialMaxDays.toFloat()
      val maxFrac = maxNormalDays.toFloat() / dialMaxDays.toFloat()
      drawArc(
        color = normalZoneColor,
        startAngle = startAngle + minFrac * totalDialSweep,
        sweepAngle = (maxFrac - minFrac) * totalDialSweep,
        useCenter = false,
        topLeft = topLeft,
        size = arcSize,
        style = Stroke(width = strokePx + 4.dp.toPx(), cap = StrokeCap.Butt)
      )

      // Active cycle progress arc
      drawArc(
        color = progressColor,
        startAngle = startAngle,
        sweepAngle = animatedSweep,
        useCenter = false,
        topLeft = topLeft,
        size = arcSize,
        style = Stroke(width = strokePx, cap = StrokeCap.Round)
      )

      // Period days overlay arc
      val periodSweep = ((periodDays.coerceAtLeast(1).toFloat() / dialMaxDays.toFloat()) * totalDialSweep)
        .coerceAtMost(animatedSweep)
      drawArc(
        color = periodColor,
        startAngle = startAngle,
        sweepAngle = periodSweep,
        useCenter = false,
        topLeft = topLeft,
        size = arcSize,
        style = Stroke(width = strokePx, cap = StrokeCap.Round)
      )

      // Reference ticks for minNormalDays & maxNormalDays
      val center = Offset(size.width / 2f, size.height / 2f)
      val radius = arcSize.width / 2f
      listOf(minFrac, maxFrac).forEach { frac ->
        val angleRad = (startAngle + frac * totalDialSweep) * (PI / 180.0)
        val inner = Offset(
          center.x + ((radius - strokePx * 0.7f) * cos(angleRad)).toFloat(),
          center.y + ((radius - strokePx * 0.7f) * sin(angleRad)).toFloat()
        )
        val outer = Offset(
          center.x + ((radius + strokePx * 0.7f) * cos(angleRad)).toFloat(),
          center.y + ((radius + strokePx * 0.7f) * sin(angleRad)).toFloat()
        )
        drawLine(
          color = markerColor,
          start = inner,
          end = outer,
          strokeWidth = 2.dp.toPx(),
          cap = StrokeCap.Round
        )
      }

      // Current day terminal knob
      val tipRad = (startAngle + animatedSweep) * (PI / 180.0)
      val tipCenter = Offset(
        center.x + (radius * cos(tipRad)).toFloat(),
        center.y + (radius * sin(tipRad)).toFloat()
      )
      drawCircle(color = surfaceColor, radius = 6.dp.toPx(), center = tipCenter)
      drawCircle(color = progressColor, radius = 3.5.dp.toPx(), center = tipCenter)
    }

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
      Text(
        text = "CYCLE ACTUEL",
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant
      )
      Spacer(Modifier.height(2.dp))
      Text(
        text = "Jour $currentDay",
        style = MaterialTheme.typography.displaySmall,
        color = MaterialTheme.colorScheme.onSurface
      )
      Spacer(Modifier.height(6.dp))
      Surface(
        shape = androidx.compose.foundation.shape.RoundedCornerShape(999.dp),
        color = statusBg
      ) {
        Text(
          text = statusLabel,
          style = MaterialTheme.typography.labelSmall,
          fontWeight = FontWeight.SemiBold,
          color = statusFg,
          modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
      }
    }
  }
}

@Composable
fun MealMomentGlyph(
  mealType: MealType,
  tint: Color = MaterialTheme.colorScheme.primary,
  modifier: Modifier = Modifier
) {
  Canvas(modifier = modifier.size(20.dp)) {
    val w = size.width
    val h = size.height
    val stroke = 1.8.dp.toPx()
    when (mealType) {
      MealType.PETIT_DEJEUNER -> {
        // Horizon + rising half-sun
        drawLine(tint, Offset(w * 0.14f, h * 0.72f), Offset(w * 0.86f, h * 0.72f), stroke, StrokeCap.Round)
        drawArc(
          color = tint,
          startAngle = 180f,
          sweepAngle = 180f,
          useCenter = false,
          topLeft = Offset(w * 0.28f, h * 0.44f),
          size = Size(w * 0.44f, h * 0.44f),
          style = Stroke(stroke, cap = StrokeCap.Round)
        )
        drawLine(tint, Offset(w * 0.50f, h * 0.18f), Offset(w * 0.50f, h * 0.30f), stroke, StrokeCap.Round)
        drawLine(tint, Offset(w * 0.24f, h * 0.28f), Offset(w * 0.32f, h * 0.36f), stroke, StrokeCap.Round)
        drawLine(tint, Offset(w * 0.76f, h * 0.28f), Offset(w * 0.68f, h * 0.36f), stroke, StrokeCap.Round)
      }
      MealType.DEJEUNER -> {
        // Botanical leaf inside plate rim
        drawCircle(
          color = tint,
          radius = w * 0.38f,
          center = Offset(w / 2f, h / 2f),
          style = Stroke(stroke)
        )
        val leaf = Path().apply {
          moveTo(w * 0.34f, h * 0.64f)
          quadraticTo(w * 0.34f, h * 0.34f, w * 0.66f, h * 0.34f)
          quadraticTo(w * 0.66f, h * 0.64f, w * 0.34f, h * 0.64f)
          close()
        }
        drawPath(leaf, color = tint, style = Stroke(stroke))
      }
      MealType.COLLATION -> {
        // Almond / seed silhouette
        val seed = Path().apply {
          moveTo(w * 0.50f, h * 0.16f)
          cubicTo(w * 0.80f, h * 0.34f, w * 0.80f, h * 0.76f, w * 0.50f, h * 0.86f)
          cubicTo(w * 0.20f, h * 0.76f, w * 0.20f, h * 0.34f, w * 0.50f, h * 0.16f)
          close()
        }
        drawPath(seed, color = tint, style = Stroke(stroke))
        drawLine(tint, Offset(w * 0.50f, h * 0.32f), Offset(w * 0.50f, h * 0.72f), stroke * 0.8f, StrokeCap.Round)
      }
      MealType.DINER -> {
        // Quiet crescent + star dot
        val r = w * 0.34f
        drawArc(
          color = tint,
          startAngle = 45f,
          sweepAngle = 240f,
          useCenter = false,
          topLeft = Offset(w * 0.18f, h * 0.18f),
          size = Size(r * 2f, r * 2f),
          style = Stroke(stroke, cap = StrokeCap.Round)
        )
        drawCircle(tint, radius = 1.6.dp.toPx(), center = Offset(w * 0.74f, h * 0.32f))
      }
    }
  }
}

@Composable
fun WellnessAxisGlyph(
  axisKey: String,
  tint: Color,
  modifier: Modifier = Modifier
) {
  Canvas(modifier = modifier.size(18.dp)) {
    val w = size.width
    val h = size.height
    val stroke = 1.7.dp.toPx()
    when (axisKey) {
      "stress" -> {
        // Calm wave vs spike
        val p = Path().apply {
          moveTo(w * 0.1f, h * 0.55f)
          lineTo(w * 0.32f, h * 0.55f)
          lineTo(w * 0.44f, h * 0.24f)
          lineTo(w * 0.58f, h * 0.78f)
          lineTo(w * 0.70f, h * 0.50f)
          lineTo(w * 0.90f, h * 0.50f)
        }
        drawPath(p, color = tint, style = Stroke(stroke, cap = StrokeCap.Round))
      }
      "mood" -> {
        // Soft circle + curve
        drawCircle(tint, radius = w * 0.38f, center = Offset(w / 2f, h / 2f), style = Stroke(stroke))
        drawArc(
          color = tint,
          startAngle = 20f,
          sweepAngle = 140f,
          useCenter = false,
          topLeft = Offset(w * 0.30f, h * 0.34f),
          size = Size(w * 0.40f, h * 0.36f),
          style = Stroke(stroke, cap = StrokeCap.Round)
        )
      }
      "energy" -> {
        // Clean botanical spark / bolt
        val bolt = Path().apply {
          moveTo(w * 0.56f, h * 0.14f)
          lineTo(w * 0.26f, h * 0.54f)
          lineTo(w * 0.50f, h * 0.54f)
          lineTo(w * 0.44f, h * 0.86f)
          lineTo(w * 0.74f, h * 0.46f)
          lineTo(w * 0.50f, h * 0.46f)
          close()
        }
        drawPath(bolt, color = tint, style = Stroke(stroke))
      }
      else -> {
        // Sleep crescent
        drawArc(
          color = tint,
          startAngle = 40f,
          sweepAngle = 250f,
          useCenter = false,
          topLeft = Offset(w * 0.16f, h * 0.16f),
          size = Size(w * 0.68f, h * 0.68f),
          style = Stroke(stroke, cap = StrokeCap.Round)
        )
      }
    }
  }
}

@Composable
fun ScannerHeroIllustration(
  modifier: Modifier = Modifier
) {
  val primary = MaterialTheme.colorScheme.primary
  val lineColor = MaterialTheme.colorScheme.onSurface
  val frameColor = MaterialTheme.colorScheme.outline
  val infinite = rememberInfiniteTransition(label = "scanLine")
  val sweepY by infinite.animateFloat(
    initialValue = 0.24f,
    targetValue = 0.76f,
    animationSpec = infiniteRepeatable(
      animation = tween(durationMillis = 1800, easing = FastOutSlowInEasing),
      repeatMode = RepeatMode.Reverse
    ),
    label = "scanLaserY"
  )

  Canvas(
    modifier = modifier
      .size(width = 160.dp, height = 96.dp)
  ) {
    val w = size.width
    val h = size.height
    val corner = 16.dp.toPx()
    val frameStroke = 2.5.dp.toPx()

    // Corner viewfinder brackets
    drawLine(frameColor, Offset(6f, 6f), Offset(6f + corner, 6f), frameStroke, StrokeCap.Round)
    drawLine(frameColor, Offset(6f, 6f), Offset(6f, 6f + corner), frameStroke, StrokeCap.Round)

    drawLine(frameColor, Offset(w - 6f - corner, 6f), Offset(w - 6f, 6f), frameStroke, StrokeCap.Round)
    drawLine(frameColor, Offset(w - 6f, 6f), Offset(w - 6f, 6f + corner), frameStroke, StrokeCap.Round)

    drawLine(frameColor, Offset(6f, h - 6f), Offset(6f + corner, h - 6f), frameStroke, StrokeCap.Round)
    drawLine(frameColor, Offset(6f, h - 6f - corner), Offset(6f, h - 6f), frameStroke, StrokeCap.Round)

    drawLine(frameColor, Offset(w - 6f - corner, h - 6f), Offset(w - 6f, h - 6f), frameStroke, StrokeCap.Round)
    drawLine(frameColor, Offset(w - 6f, h - 6f - corner), Offset(w - 6f, h - 6f), frameStroke, StrokeCap.Round)

    // Barcode vertical bars
    val barWidths = listOf(3f, 1.5f, 4f, 2f, 1.5f, 3.5f, 2f, 4f, 1.5f, 3f, 2f, 4f, 1.5f, 3f)
    var x = w * 0.21f
    val top = h * 0.25f
    val bottom = h * 0.75f
    barWidths.forEachIndexed { index, bw ->
      val px = bw.dp.toPx() * 0.85f
      if (x + px < w * 0.80f) {
        drawRoundRect(
          color = lineColor.copy(alpha = 0.78f),
          topLeft = Offset(x, top),
          size = Size(px, bottom - top),
          cornerRadius = CornerRadius(1.dp.toPx(), 1.dp.toPx())
        )
      }
      x += px + (if (index % 2 == 0) 4.dp.toPx() else 2.5.dp.toPx())
    }

    // Gentle animated scan line
    val yPos = h * sweepY
    drawLine(
      color = primary,
      start = Offset(w * 0.14f, yPos),
      end = Offset(w * 0.86f, yPos),
      strokeWidth = 2.dp.toPx(),
      cap = StrokeCap.Round
    )
  }
}

@Composable
fun WellnessTrendChart(
  logsAsc: List<DailyCheckIn>,
  selectedDate: LocalDate?,
  showStress: Boolean,
  showMood: Boolean,
  showEnergy: Boolean,
  showSleep: Boolean,
  onSelectDate: (LocalDate) -> Unit,
  modifier: Modifier = Modifier
) {
  if (logsAsc.isEmpty()) return
  val smop = LocalSmopColors.current
  val stressColor = smop.moderate
  val moodColor = MaterialTheme.colorScheme.primary
  val energyColor = MaterialTheme.colorScheme.tertiary
  val sleepColor = MaterialTheme.colorScheme.secondary
  val gridColor = MaterialTheme.colorScheme.outlineVariant
  val symptomBarColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.28f)
  val selectionHighlight = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
  val surfaceColor = MaterialTheme.colorScheme.surface
  val frShort = DateTimeFormatter.ofPattern("dd/MM", Locale.FRANCE)

  Column(modifier = modifier.fillMaxWidth()) {
    Canvas(
      modifier = Modifier
        .fillMaxWidth()
        .height(172.dp)
        .pointerInput(logsAsc) {
          detectTapGestures { tapOffset ->
            if (logsAsc.size == 1) {
              onSelectDate(logsAsc.first().date)
            } else {
              val padX = 16.dp.toPx()
              val usableW = (size.width - padX * 2f).coerceAtLeast(1f)
              val stepX = usableW / (logsAsc.size - 1).coerceAtLeast(1)
              val idx = ((tapOffset.x - padX) / stepX).roundToInt().coerceIn(0, logsAsc.lastIndex)
              onSelectDate(logsAsc[idx].date)
            }
          }
        }
    ) {
      val padX = 16.dp.toPx()
      val topY = 12.dp.toPx()
      val chartBottom = size.height - 26.dp.toPx()
      val chartHeight = (chartBottom - topY).coerceAtLeast(1f)
      val usableW = (size.width - padX * 2f).coerceAtLeast(1f)

      fun xFor(index: Int): Float = if (logsAsc.size == 1) {
        size.width / 2f
      } else {
        padX + (index.toFloat() / (logsAsc.size - 1).toFloat()) * usableW
      }

      fun yFor(score: Int): Float {
        val norm = ((score.coerceIn(1, 5) - 1) / 4f)
        return chartBottom - norm * chartHeight
      }

      // Horizontal level guides (1, 3, 5)
      val dash = PathEffect.dashPathEffect(floatArrayOf(6f, 6f))
      listOf(1, 3, 5).forEach { lvl ->
        val y = yFor(lvl)
        drawLine(
          color = gridColor,
          start = Offset(padX, y),
          end = Offset(size.width - padX, y),
          strokeWidth = 1.dp.toPx(),
          pathEffect = if (lvl == 3) dash else null
        )
      }

      // Subtle symptom count bars along bottom strip
      val maxSymptoms = (logsAsc.maxOfOrNull { it.symptoms.size } ?: 1).coerceAtLeast(1)
      val barW = (usableW / logsAsc.size.coerceAtLeast(1)).coerceIn(6.dp.toPx(), 16.dp.toPx())
      logsAsc.forEachIndexed { idx, day ->
        val x = xFor(idx)
        if (day.date == selectedDate) {
          drawRoundRect(
            color = selectionHighlight,
            topLeft = Offset(x - 10.dp.toPx(), topY - 4.dp.toPx()),
            size = Size(20.dp.toPx(), size.height - topY),
            cornerRadius = CornerRadius(10.dp.toPx(), 10.dp.toPx())
          )
        }
        if (day.symptoms.isNotEmpty()) {
          val hFrac = day.symptoms.size.toFloat() / maxSymptoms.toFloat()
          val bh = (18.dp.toPx() * hFrac).coerceAtLeast(4.dp.toPx())
          drawRoundRect(
            color = symptomBarColor,
            topLeft = Offset(x - barW / 2f, size.height - 2.dp.toPx() - bh),
            size = Size(barW, bh),
            cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx())
          )
        }
      }

      fun drawSeries(enabled: Boolean, color: Color, selector: (DailyCheckIn) -> Int) {
        if (!enabled) return
        if (logsAsc.size > 1) {
          val path = Path()
          logsAsc.forEachIndexed { idx, day ->
            val pt = Offset(xFor(idx), yFor(selector(day)))
            if (idx == 0) path.moveTo(pt.x, pt.y) else path.lineTo(pt.x, pt.y)
          }
          drawPath(path, color = color, style = Stroke(width = 2.4.dp.toPx(), cap = StrokeCap.Round))
        }
        logsAsc.forEachIndexed { idx, day ->
          val pt = Offset(xFor(idx), yFor(selector(day)))
          val isSel = day.date == selectedDate
          if (isSel) {
            drawCircle(color = surfaceColor, radius = 6.dp.toPx(), center = pt)
            drawCircle(color = color, radius = 4.5.dp.toPx(), center = pt)
          } else {
            drawCircle(color = color, radius = 3.dp.toPx(), center = pt)
          }
        }
      }

      drawSeries(showStress, stressColor) { it.stress }
      drawSeries(showMood, moodColor) { it.mood }
      drawSeries(showEnergy, energyColor) { it.energy }
      drawSeries(showSleep, sleepColor) { it.sleep }
    }

    Spacer(Modifier.height(4.dp))
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 8.dp),
      horizontalArrangement = Arrangement.SpaceBetween
    ) {
      Text(
        text = logsAsc.first().date.format(frShort),
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant
      )
      if (logsAsc.size >= 5) {
        Text(
          text = logsAsc[logsAsc.size / 2].date.format(frShort),
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant
        )
      }
      Text(
        text = logsAsc.last().date.format(frShort),
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant
      )
    }
    Spacer(Modifier.height(4.dp))
    Text(
      text = "Barres basses : nb de symptômes · Touchez un point",
      style = MaterialTheme.typography.labelSmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
      modifier = Modifier.padding(horizontal = 8.dp)
    )
  }
}
