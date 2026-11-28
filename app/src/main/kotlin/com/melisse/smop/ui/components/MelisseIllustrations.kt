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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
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
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.melisse.smop.domain.logic.FrenchTextSearch
import com.melisse.smop.domain.model.CycleStatus
import com.melisse.smop.domain.model.DailyCheckIn
import com.melisse.smop.domain.model.MealType
import com.melisse.smop.ui.theme.LocalSmopColors
import com.melisse.smop.ui.theme.SmopSemanticColors
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@Immutable
data class CardVisualColors(
  val cardBg: Color,
  val cardFg: Color,
  val emblemBg: Color,
  val accent: Color
)

fun mealTypeCardColors(mealType: MealType, smop: SmopSemanticColors): CardVisualColors = when (mealType) {
  MealType.PETIT_DEJEUNER -> CardVisualColors(
    cardBg = smop.cardTintApricot,
    cardFg = smop.onCardTintApricot,
    emblemBg = smop.wellnessL3Bg,
    accent = smop.wellnessL4Accent
  )
  MealType.DEJEUNER -> CardVisualColors(
    cardBg = smop.cardTintSage,
    cardFg = smop.onCardTintSage,
    emblemBg = smop.excellentContainer,
    accent = smop.excellent
  )
  MealType.COLLATION -> CardVisualColors(
    cardBg = smop.cardTintRose,
    cardFg = smop.onCardTintRose,
    emblemBg = smop.heroTop,
    accent = smop.cyclePeriod
  )
  MealType.DINER -> CardVisualColors(
    cardBg = smop.cardTintLilac,
    cardFg = smop.onCardTintLilac,
    emblemBg = smop.cardTintSky,
    accent = smop.cycleLong
  )
}

fun foodCategoryStyle(category: String, smop: SmopSemanticColors): CardVisualColors {
  val key = FrenchTextSearch.normalize(category)
  return when {
    key.contains("legume") -> CardVisualColors(smop.cardTintSage, smop.onCardTintSage, smop.excellentContainer, smop.excellent)
    key.contains("legumineuse") -> CardVisualColors(smop.cardTintSage, smop.onCardTintSage, smop.goodContainer, smop.good)
    key.contains("feculent") -> CardVisualColors(smop.cardTintApricot, smop.onCardTintApricot, smop.wellnessL3Bg, smop.wellnessL3Accent)
    key.contains("fruit") -> CardVisualColors(smop.cardTintRose, smop.onCardTintRose, smop.heroTop, smop.cyclePeriod)
    key.contains("proteine") -> CardVisualColors(smop.cardTintRose, smop.onCardTintRose, smop.wellnessL4Bg, smop.wellnessL4Accent)
    key.contains("laitier") -> CardVisualColors(smop.cardTintSky, smop.onCardTintSky, smop.excellentContainer, smop.wellnessMedium)
    key.contains("oleagineux") -> CardVisualColors(smop.cardTintApricot, smop.onCardTintApricot, smop.moderateContainer, smop.moderate)
    key.contains("douceur") -> CardVisualColors(smop.cardTintLilac, smop.onCardTintLilac, smop.heroTop, smop.cycleLong)
    key.contains("boisson") -> CardVisualColors(smop.cardTintSky, smop.onCardTintSky, smop.excellentContainer, smop.wellnessMedium)
    key.contains("condiment") -> CardVisualColors(smop.cardTintSage, smop.onCardTintSage, smop.wellnessL2Bg, smop.wellnessL2Accent)
    else -> CardVisualColors(smop.cardTintLilac, smop.onCardTintLilac, smop.cardTintSky, smop.wellnessMedium)
  }
}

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
  val trackColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.65f)
  val normalZoneColor = smop.excellentContainer
  val periodColor = smop.cyclePeriod
  val progressColor = when (status) {
    CycleStatus.TROP_COURT -> smop.cycleShort
    CycleStatus.TROP_LONG -> smop.cycleLong
    CycleStatus.NORMAL, CycleStatus.EN_COURS -> smop.cycleNormal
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
      surfaceColor.copy(alpha = 0.90f),
      MaterialTheme.colorScheme.onSurface,
      "Cycle en cours"
    )
  }

  Box(
    modifier = modifier.size(200.dp),
    contentAlignment = Alignment.Center
  ) {
    Canvas(modifier = Modifier.fillMaxSize()) {
      val strokePx = 15.dp.toPx()
      val inset = strokePx / 2f + 10.dp.toPx()
      val arcSize = Size(size.width - inset * 2f, size.height - inset * 2f)
      val topLeft = Offset(inset, inset)
      val center = Offset(size.width / 2f, size.height / 2f)

      // Halo central doux pour détacher le cadran sur le dégradé hero
      drawCircle(
        color = surfaceColor.copy(alpha = 0.72f),
        radius = size.minDimension * 0.43f,
        center = center
      )

      drawArc(
        color = trackColor,
        startAngle = startAngle,
        sweepAngle = totalDialSweep,
        useCenter = false,
        topLeft = topLeft,
        size = arcSize,
        style = Stroke(width = strokePx, cap = StrokeCap.Round)
      )

      val minFrac = minNormalDays.toFloat() / dialMaxDays.toFloat()
      val maxFrac = maxNormalDays.toFloat() / dialMaxDays.toFloat()
      drawArc(
        color = normalZoneColor.copy(alpha = 0.85f),
        startAngle = startAngle + minFrac * totalDialSweep,
        sweepAngle = (maxFrac - minFrac) * totalDialSweep,
        useCenter = false,
        topLeft = topLeft,
        size = arcSize,
        style = Stroke(width = strokePx + 4.dp.toPx(), cap = StrokeCap.Butt)
      )

      drawArc(
        color = progressColor,
        startAngle = startAngle,
        sweepAngle = animatedSweep,
        useCenter = false,
        topLeft = topLeft,
        size = arcSize,
        style = Stroke(width = strokePx, cap = StrokeCap.Round)
      )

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

      val tipRad = (startAngle + animatedSweep) * (PI / 180.0)
      val tipCenter = Offset(
        center.x + (radius * cos(tipRad)).toFloat(),
        center.y + (radius * sin(tipRad)).toFloat()
      )
      drawCircle(color = surfaceColor, radius = 6.5.dp.toPx(), center = tipCenter)
      drawCircle(color = progressColor, radius = 4.dp.toPx(), center = tipCenter)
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
        shape = RoundedCornerShape(999.dp),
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
  Canvas(modifier = modifier.size(18.dp)) {
    val w = size.width
    val h = size.height
    val stroke = 1.7.dp.toPx()
    when (mealType) {
      MealType.PETIT_DEJEUNER -> {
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
        drawPath(leaf, color = tint, style = Stroke(stroke, join = StrokeJoin.Round))
      }
      MealType.COLLATION -> {
        val seed = Path().apply {
          moveTo(w * 0.50f, h * 0.16f)
          cubicTo(w * 0.80f, h * 0.34f, w * 0.80f, h * 0.76f, w * 0.50f, h * 0.86f)
          cubicTo(w * 0.20f, h * 0.76f, w * 0.20f, h * 0.34f, w * 0.50f, h * 0.16f)
          close()
        }
        drawPath(seed, color = tint, style = Stroke(stroke, join = StrokeJoin.Round))
        drawLine(tint, Offset(w * 0.50f, h * 0.32f), Offset(w * 0.50f, h * 0.72f), stroke * 0.8f, StrokeCap.Round)
      }
      MealType.DINER -> {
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
fun DishIllustrationEmblem(
  recipeTitle: String,
  mealType: MealType,
  containerColor: Color,
  iconColor: Color,
  accentColor: Color,
  modifier: Modifier = Modifier,
  size: Dp = 54.dp
) {
  val norm = FrenchTextSearch.normalize(recipeTitle)
  val motif = when {
    listOf("saumon", "truite", "maquereau", "thon", "sardine", "poisson", "cabillaud", "dorade", "crevette").any { norm.contains(it) } -> 1
    listOf("oeuf", "omelette", "shakshuka", "crepe", "pancake", "muffin", "frittata").any { norm.contains(it) } -> 2
    listOf("porridge", "yaourt", "skyr", "chia", "granola", "fromage blanc", "cottage", "muesli", "kasha", "overnight").any { norm.contains(it) } -> 3
    listOf("avocat", "tartine", "toast", "pain", "galette").any { norm.contains(it) } -> 4
    listOf("soupe", "veloute", "bouillon", "potage", "dahl").any { norm.contains(it) } -> 5
    listOf("lentille", "pois chiche", "houmous", "quinoa", "riz", "edamame", "haricot", "sarrasin").any { norm.contains(it) } -> 6
    listOf("salade", "roquette", "epinard", "crudite", "brocoli", "courgette", "legume", "concombre", "poireau", "chou").any { norm.contains(it) } -> 7
    listOf("amande", "noix", "graine", "noisette", "chocolat", "framboise", "myrtille", "pomme", "poire", "kiwi", "baie").any { norm.contains(it) } -> 8
    else -> when (mealType) {
      MealType.PETIT_DEJEUNER -> 3
      MealType.DEJEUNER -> 7
      MealType.COLLATION -> 8
      MealType.DINER -> 5
    }
  }

  Surface(
    modifier = modifier.size(size),
    shape = RoundedCornerShape(18.dp),
    color = containerColor
  ) {
    Canvas(
      modifier = Modifier
        .fillMaxSize()
        .padding(11.dp)
    ) {
      val w = this.size.width
      val h = this.size.height
      val stroke = 2.dp.toPx()

      when (motif) {
        1 -> {
          // Poisson nordique + quartier de citron
          val body = Path().apply {
            moveTo(w * 0.14f, h * 0.52f)
            quadraticTo(w * 0.44f, h * 0.22f, w * 0.72f, h * 0.52f)
            quadraticTo(w * 0.44f, h * 0.82f, w * 0.14f, h * 0.52f)
            close()
          }
          drawPath(body, color = accentColor.copy(alpha = 0.22f))
          drawPath(body, color = iconColor, style = Stroke(stroke, cap = StrokeCap.Round, join = StrokeJoin.Round))
          val tail = Path().apply {
            moveTo(w * 0.72f, h * 0.52f)
            lineTo(w * 0.90f, h * 0.34f)
            lineTo(w * 0.90f, h * 0.70f)
            close()
          }
          drawPath(tail, color = iconColor, style = Stroke(stroke, join = StrokeJoin.Round))
          drawCircle(iconColor, radius = 1.6.dp.toPx(), center = Offset(w * 0.28f, h * 0.50f))
        }
        2 -> {
          // Oeuf au plat dans poêle ronde
          drawCircle(iconColor, radius = w * 0.40f, center = Offset(w * 0.50f, h * 0.52f), style = Stroke(stroke))
          drawCircle(accentColor.copy(alpha = 0.45f), radius = w * 0.18f, center = Offset(w * 0.54f, h * 0.50f))
          drawCircle(iconColor, radius = w * 0.17f, center = Offset(w * 0.54f, h * 0.50f), style = Stroke(stroke * 0.85f))
          drawLine(iconColor, Offset(w * 0.10f, h * 0.16f), Offset(w * 0.24f, h * 0.28f), stroke, StrokeCap.Round)
        }
        3 -> {
          // Bol petit-déjeuner avec baies et cuillère
          drawArc(
            color = accentColor.copy(alpha = 0.22f),
            startAngle = 0f,
            sweepAngle = 180f,
            useCenter = true,
            topLeft = Offset(w * 0.14f, h * 0.22f),
            size = Size(w * 0.72f, h * 0.62f)
          )
          drawArc(
            color = iconColor,
            startAngle = 0f,
            sweepAngle = 180f,
            useCenter = false,
            topLeft = Offset(w * 0.14f, h * 0.22f),
            size = Size(w * 0.72f, h * 0.62f),
            style = Stroke(stroke, cap = StrokeCap.Round)
          )
          drawLine(iconColor, Offset(w * 0.14f, h * 0.53f), Offset(w * 0.86f, h * 0.53f), stroke, StrokeCap.Round)
          drawCircle(accentColor, radius = 2.6.dp.toPx(), center = Offset(w * 0.36f, h * 0.42f))
          drawCircle(accentColor, radius = 2.6.dp.toPx(), center = Offset(w * 0.52f, h * 0.39f))
          drawLine(iconColor, Offset(w * 0.68f, h * 0.48f), Offset(w * 0.84f, h * 0.20f), stroke * 0.9f, StrokeCap.Round)
        }
        4 -> {
          // Demi-avocat avec noyau
          val avo = Path().apply {
            moveTo(w * 0.50f, h * 0.12f)
            cubicTo(w * 0.78f, h * 0.24f, w * 0.82f, h * 0.84f, w * 0.50f, h * 0.88f)
            cubicTo(w * 0.18f, h * 0.84f, w * 0.22f, h * 0.24f, w * 0.50f, h * 0.12f)
            close()
          }
          drawPath(avo, color = accentColor.copy(alpha = 0.20f))
          drawPath(avo, color = iconColor, style = Stroke(stroke, join = StrokeJoin.Round))
          drawCircle(accentColor, radius = w * 0.14f, center = Offset(w * 0.50f, h * 0.60f))
        }
        5 -> {
          // Bol chaud avec courbes vapeur
          drawArc(
            color = iconColor,
            startAngle = 0f,
            sweepAngle = 180f,
            useCenter = false,
            topLeft = Offset(w * 0.16f, h * 0.32f),
            size = Size(w * 0.68f, h * 0.54f),
            style = Stroke(stroke, cap = StrokeCap.Round)
          )
          drawLine(iconColor, Offset(w * 0.16f, h * 0.59f), Offset(w * 0.84f, h * 0.59f), stroke, StrokeCap.Round)
          listOf(0.36f, 0.56f).forEach { rx ->
            val steam = Path().apply {
              moveTo(w * rx, h * 0.46f)
              quadraticTo(w * (rx - 0.06f), h * 0.32f, w * rx, h * 0.18f)
            }
            drawPath(steam, color = accentColor, style = Stroke(stroke * 0.85f, cap = StrokeCap.Round))
          }
        }
        6 -> {
          // Bol céréales / légumineuses et graines
          drawArc(
            color = iconColor,
            startAngle = 0f,
            sweepAngle = 180f,
            useCenter = false,
            topLeft = Offset(w * 0.15f, h * 0.26f),
            size = Size(w * 0.70f, h * 0.58f),
            style = Stroke(stroke, cap = StrokeCap.Round)
          )
          drawLine(iconColor, Offset(w * 0.15f, h * 0.55f), Offset(w * 0.85f, h * 0.55f), stroke, StrokeCap.Round)
          drawCircle(accentColor, radius = 2.6.dp.toPx(), center = Offset(w * 0.34f, h * 0.43f))
          drawCircle(accentColor, radius = 2.6.dp.toPx(), center = Offset(w * 0.50f, h * 0.38f))
          drawCircle(accentColor, radius = 2.6.dp.toPx(), center = Offset(w * 0.66f, h * 0.43f))
        }
        7 -> {
          // Assiette botanique à double feuille
          drawCircle(iconColor.copy(alpha = 0.28f), radius = w * 0.42f, center = Offset(w / 2f, h / 2f), style = Stroke(stroke * 0.8f))
          val leaf1 = Path().apply {
            moveTo(w * 0.24f, h * 0.72f)
            quadraticTo(w * 0.24f, h * 0.30f, w * 0.68f, h * 0.28f)
            quadraticTo(w * 0.68f, h * 0.72f, w * 0.24f, h * 0.72f)
            close()
          }
          drawPath(leaf1, color = accentColor.copy(alpha = 0.24f))
          drawPath(leaf1, color = iconColor, style = Stroke(stroke, join = StrokeJoin.Round))
          drawLine(iconColor, Offset(w * 0.26f, h * 0.70f), Offset(w * 0.60f, h * 0.36f), stroke * 0.8f, StrokeCap.Round)
        }
        else -> {
          // Duo graine / amande & baie
          val almond = Path().apply {
            moveTo(w * 0.38f, h * 0.18f)
            cubicTo(w * 0.64f, h * 0.34f, w * 0.64f, h * 0.76f, w * 0.38f, h * 0.86f)
            cubicTo(w * 0.14f, h * 0.76f, w * 0.14f, h * 0.34f, w * 0.38f, h * 0.18f)
            close()
          }
          drawPath(almond, color = accentColor.copy(alpha = 0.25f))
          drawPath(almond, color = iconColor, style = Stroke(stroke, join = StrokeJoin.Round))
          drawCircle(accentColor, radius = w * 0.16f, center = Offset(w * 0.72f, h * 0.62f))
        }
      }
    }
  }
}

@Composable
fun FoodCategoryEmblem(
  category: String,
  iconColor: Color,
  accentColor: Color,
  modifier: Modifier = Modifier,
  size: Dp = 24.dp
) {
  val key = FrenchTextSearch.normalize(category)
  Canvas(modifier = modifier.size(size)) {
    val w = this.size.width
    val h = this.size.height
    val stroke = (w * 0.085f).coerceAtLeast(1.4.dp.toPx())

    when {
      key == "tout" -> {
        val r = w * 0.13f
        drawCircle(iconColor, r, Offset(w * 0.30f, h * 0.30f))
        drawCircle(accentColor, r, Offset(w * 0.70f, h * 0.30f))
        drawCircle(accentColor, r, Offset(w * 0.30f, h * 0.70f))
        drawCircle(iconColor, r, Offset(w * 0.70f, h * 0.70f))
      }
      key.contains("legume") -> {
        val leaf = Path().apply {
          moveTo(w * 0.22f, h * 0.76f)
          quadraticTo(w * 0.22f, h * 0.26f, w * 0.78f, h * 0.24f)
          quadraticTo(w * 0.76f, h * 0.76f, w * 0.22f, h * 0.76f)
          close()
        }
        drawPath(leaf, accentColor.copy(alpha = 0.24f))
        drawPath(leaf, iconColor, style = Stroke(stroke, join = StrokeJoin.Round))
        drawLine(iconColor, Offset(w * 0.24f, h * 0.74f), Offset(w * 0.64f, h * 0.36f), stroke * 0.85f, StrokeCap.Round)
      }
      key.contains("legumineuse") -> {
        val pod = Path().apply {
          moveTo(w * 0.18f, h * 0.76f)
          quadraticTo(w * 0.24f, h * 0.22f, w * 0.84f, h * 0.22f)
          quadraticTo(w * 0.76f, h * 0.78f, w * 0.18f, h * 0.76f)
          close()
        }
        drawPath(pod, iconColor, style = Stroke(stroke, join = StrokeJoin.Round))
        drawCircle(accentColor, w * 0.07f, Offset(w * 0.38f, h * 0.60f))
        drawCircle(accentColor, w * 0.07f, Offset(w * 0.52f, h * 0.48f))
        drawCircle(accentColor, w * 0.07f, Offset(w * 0.66f, h * 0.36f))
      }
      key.contains("feculent") -> {
        drawLine(iconColor, Offset(w * 0.50f, h * 0.18f), Offset(w * 0.50f, h * 0.86f), stroke, StrokeCap.Round)
        listOf(0.32f, 0.50f, 0.68f).forEach { ry ->
          drawLine(accentColor, Offset(w * 0.50f, h * ry), Offset(w * 0.28f, h * (ry - 0.12f)), stroke, StrokeCap.Round)
          drawLine(accentColor, Offset(w * 0.50f, h * ry), Offset(w * 0.72f, h * (ry - 0.12f)), stroke, StrokeCap.Round)
        }
      }
      key.contains("fruit") -> {
        drawCircle(accentColor.copy(alpha = 0.22f), w * 0.28f, Offset(w * 0.50f, h * 0.58f))
        drawCircle(iconColor, w * 0.28f, Offset(w * 0.50f, h * 0.58f), style = Stroke(stroke))
        drawLine(iconColor, Offset(w * 0.50f, h * 0.30f), Offset(w * 0.54f, h * 0.16f), stroke, StrokeCap.Round)
        drawLine(accentColor, Offset(w * 0.52f, h * 0.22f), Offset(w * 0.70f, h * 0.18f), stroke, StrokeCap.Round)
      }
      key.contains("proteine") -> {
        val egg = Path().apply {
          moveTo(w * 0.50f, h * 0.14f)
          cubicTo(w * 0.78f, h * 0.32f, w * 0.80f, h * 0.84f, w * 0.50f, h * 0.86f)
          cubicTo(w * 0.20f, h * 0.84f, w * 0.22f, h * 0.32f, w * 0.50f, h * 0.14f)
          close()
        }
        drawPath(egg, accentColor.copy(alpha = 0.22f))
        drawPath(egg, iconColor, style = Stroke(stroke, join = StrokeJoin.Round))
      }
      key.contains("laitier") -> {
        drawRoundRect(
          color = accentColor.copy(alpha = 0.22f),
          topLeft = Offset(w * 0.28f, h * 0.34f),
          size = Size(w * 0.44f, h * 0.50f),
          cornerRadius = CornerRadius(w * 0.08f, w * 0.08f)
        )
        drawRoundRect(
          color = iconColor,
          topLeft = Offset(w * 0.28f, h * 0.34f),
          size = Size(w * 0.44f, h * 0.50f),
          cornerRadius = CornerRadius(w * 0.08f, w * 0.08f),
          style = Stroke(stroke)
        )
        drawLine(iconColor, Offset(w * 0.34f, h * 0.20f), Offset(w * 0.66f, h * 0.20f), stroke, StrokeCap.Round)
        drawLine(iconColor, Offset(w * 0.34f, h * 0.20f), Offset(w * 0.28f, h * 0.34f), stroke, StrokeCap.Round)
        drawLine(iconColor, Offset(w * 0.66f, h * 0.20f), Offset(w * 0.72f, h * 0.34f), stroke, StrokeCap.Round)
      }
      key.contains("oleagineux") -> {
        val nut = Path().apply {
          moveTo(w * 0.50f, h * 0.14f)
          cubicTo(w * 0.80f, h * 0.34f, w * 0.80f, h * 0.78f, w * 0.50f, h * 0.86f)
          cubicTo(w * 0.20f, h * 0.78f, w * 0.20f, h * 0.34f, w * 0.50f, h * 0.14f)
          close()
        }
        drawPath(nut, accentColor.copy(alpha = 0.24f))
        drawPath(nut, iconColor, style = Stroke(stroke, join = StrokeJoin.Round))
        drawLine(iconColor, Offset(w * 0.50f, h * 0.32f), Offset(w * 0.50f, h * 0.72f), stroke * 0.8f, StrokeCap.Round)
      }
      key.contains("douceur") -> {
        drawRoundRect(
          color = accentColor.copy(alpha = 0.24f),
          topLeft = Offset(w * 0.22f, h * 0.22f),
          size = Size(w * 0.56f, h * 0.56f),
          cornerRadius = CornerRadius(w * 0.10f, w * 0.10f)
        )
        drawRoundRect(
          color = iconColor,
          topLeft = Offset(w * 0.22f, h * 0.22f),
          size = Size(w * 0.56f, h * 0.56f),
          cornerRadius = CornerRadius(w * 0.10f, w * 0.10f),
          style = Stroke(stroke)
        )
        drawLine(iconColor, Offset(w * 0.50f, h * 0.22f), Offset(w * 0.50f, h * 0.78f), stroke * 0.8f)
        drawLine(iconColor, Offset(w * 0.22f, h * 0.50f), Offset(w * 0.78f, h * 0.50f), stroke * 0.8f)
      }
      key.contains("boisson") -> {
        drawArc(
          color = iconColor,
          startAngle = 0f,
          sweepAngle = 180f,
          useCenter = false,
          topLeft = Offset(w * 0.20f, h * 0.26f),
          size = Size(w * 0.52f, h * 0.56f),
          style = Stroke(stroke, cap = StrokeCap.Round)
        )
        drawLine(iconColor, Offset(w * 0.20f, h * 0.54f), Offset(w * 0.72f, h * 0.54f), stroke, StrokeCap.Round)
        drawArc(
          color = iconColor,
          startAngle = -90f,
          sweepAngle = 180f,
          useCenter = false,
          topLeft = Offset(w * 0.64f, h * 0.54f),
          size = Size(w * 0.20f, h * 0.22f),
          style = Stroke(stroke, cap = StrokeCap.Round)
        )
        drawLine(accentColor, Offset(w * 0.40f, h * 0.24f), Offset(w * 0.40f, h * 0.40f), stroke * 0.85f, StrokeCap.Round)
        drawLine(accentColor, Offset(w * 0.54f, h * 0.20f), Offset(w * 0.54f, h * 0.36f), stroke * 0.85f, StrokeCap.Round)
      }
      key.contains("condiment") -> {
        val drop = Path().apply {
          moveTo(w * 0.50f, h * 0.16f)
          cubicTo(w * 0.78f, h * 0.46f, w * 0.78f, h * 0.84f, w * 0.50f, h * 0.84f)
          cubicTo(w * 0.22f, h * 0.84f, w * 0.22f, h * 0.46f, w * 0.50f, h * 0.16f)
          close()
        }
        drawPath(drop, accentColor.copy(alpha = 0.26f))
        drawPath(drop, iconColor, style = Stroke(stroke, join = StrokeJoin.Round))
      }
      else -> {
        // Plats courants : cloche + assiette
        drawArc(
          color = iconColor,
          startAngle = 180f,
          sweepAngle = 180f,
          useCenter = false,
          topLeft = Offset(w * 0.18f, h * 0.36f),
          size = Size(w * 0.64f, h * 0.64f),
          style = Stroke(stroke, cap = StrokeCap.Round)
        )
        drawLine(iconColor, Offset(w * 0.12f, h * 0.72f), Offset(w * 0.88f, h * 0.72f), stroke, StrokeCap.Round)
        drawCircle(accentColor, w * 0.06f, Offset(w * 0.50f, h * 0.28f))
      }
    }
  }
}

@Composable
fun SymptomVectorGlyph(
  symptomName: String,
  tint: Color,
  modifier: Modifier = Modifier
) {
  val key = FrenchTextSearch.normalize(symptomName)
  Canvas(modifier = modifier.size(22.dp)) {
    val w = size.width
    val h = size.height
    val stroke = 1.8.dp.toPx()

    when {
      key.contains("crampe") -> {
        val p = Path().apply {
          moveTo(w * 0.14f, h * 0.58f)
          quadraticTo(w * 0.30f, h * 0.26f, w * 0.46f, h * 0.58f)
          quadraticTo(w * 0.62f, h * 0.82f, w * 0.86f, h * 0.42f)
        }
        drawPath(p, tint, style = Stroke(stroke, cap = StrokeCap.Round))
      }
      key.contains("lombaire") -> {
        drawLine(tint, Offset(w * 0.50f, h * 0.18f), Offset(w * 0.50f, h * 0.82f), stroke * 0.9f, StrokeCap.Round)
        listOf(0.32f, 0.52f, 0.72f).forEach { ry ->
          drawCircle(tint, 2.2.dp.toPx(), Offset(w * 0.50f, h * ry))
        }
      }
      key.contains("sein") -> {
        drawArc(tint, 20f, 140f, false, Offset(w * 0.14f, h * 0.32f), Size(w * 0.34f, h * 0.36f), style = Stroke(stroke, cap = StrokeCap.Round))
        drawArc(tint, 20f, 140f, false, Offset(w * 0.52f, h * 0.32f), Size(w * 0.34f, h * 0.36f), style = Stroke(stroke, cap = StrokeCap.Round))
      }
      key.contains("spotting") -> {
        val drop = Path().apply {
          moveTo(w * 0.50f, h * 0.18f)
          cubicTo(w * 0.76f, h * 0.48f, w * 0.74f, h * 0.82f, w * 0.50f, h * 0.82f)
          cubicTo(w * 0.26f, h * 0.82f, w * 0.24f, h * 0.48f, w * 0.50f, h * 0.18f)
          close()
        }
        drawPath(drop, tint, style = Stroke(stroke, join = StrokeJoin.Round))
      }
      key.contains("tete") -> {
        drawCircle(tint, w * 0.30f, Offset(w * 0.50f, h * 0.54f), style = Stroke(stroke))
        drawLine(tint, Offset(w * 0.26f, h * 0.22f), Offset(w * 0.36f, h * 0.30f), stroke, StrokeCap.Round)
        drawLine(tint, Offset(w * 0.74f, h * 0.22f), Offset(w * 0.64f, h * 0.30f), stroke, StrokeCap.Round)
      }
      key.contains("fatigue") || key.contains("coup de barre") -> {
        drawArc(tint, 20f, 140f, false, Offset(w * 0.20f, h * 0.36f), Size(w * 0.60f, h * 0.34f), style = Stroke(stroke, cap = StrokeCap.Round))
        drawLine(tint, Offset(w * 0.36f, h * 0.26f), Offset(w * 0.64f, h * 0.26f), stroke * 0.8f, StrokeCap.Round)
      }
      key.contains("fringale") -> {
        drawCircle(tint, w * 0.32f, Offset(w * 0.50f, h * 0.50f), style = Stroke(stroke))
        drawCircle(tint, 2.2.dp.toPx(), Offset(w * 0.50f, h * 0.50f))
      }
      key.contains("ballonnement") -> {
        drawCircle(tint, w * 0.36f, Offset(w * 0.50f, h * 0.50f), style = Stroke(stroke))
        drawCircle(tint, w * 0.16f, Offset(w * 0.50f, h * 0.50f), style = Stroke(stroke * 0.8f))
      }
      key.contains("digestif") -> {
        drawArc(tint, 0f, 270f, false, Offset(w * 0.22f, h * 0.22f), Size(w * 0.56f, h * 0.56f), style = Stroke(stroke, cap = StrokeCap.Round))
        drawArc(tint, 90f, 220f, false, Offset(w * 0.36f, h * 0.36f), Size(w * 0.28f, h * 0.28f), style = Stroke(stroke * 0.85f, cap = StrokeCap.Round))
      }
      key.contains("acne") -> {
        drawCircle(tint, 2.5.dp.toPx(), Offset(w * 0.34f, h * 0.42f))
        drawCircle(tint, 2.dp.toPx(), Offset(w * 0.64f, h * 0.36f))
        drawCircle(tint, 2.2.dp.toPx(), Offset(w * 0.54f, h * 0.66f))
      }
      key.contains("gras") || key.contains("cheveux") || key.contains("pilosite") -> {
        val wave = Path().apply {
          moveTo(w * 0.22f, h * 0.74f)
          cubicTo(w * 0.30f, h * 0.30f, w * 0.64f, h * 0.68f, w * 0.78f, h * 0.26f)
        }
        drawPath(wave, tint, style = Stroke(stroke, cap = StrokeCap.Round))
      }
      key.contains("anxiete") -> {
        val wave = Path().apply {
          moveTo(w * 0.16f, h * 0.62f)
          lineTo(w * 0.34f, h * 0.34f)
          lineTo(w * 0.52f, h * 0.66f)
          lineTo(w * 0.70f, h * 0.44f)
          lineTo(w * 0.84f, h * 0.48f)
        }
        drawPath(wave, tint, style = Stroke(stroke, cap = StrokeCap.Round, join = StrokeJoin.Round))
      }
      key.contains("brouillard") -> {
        drawLine(tint, Offset(w * 0.20f, h * 0.36f), Offset(w * 0.76f, h * 0.36f), stroke, StrokeCap.Round)
        drawLine(tint, Offset(w * 0.28f, h * 0.54f), Offset(w * 0.84f, h * 0.54f), stroke, StrokeCap.Round)
        drawLine(tint, Offset(w * 0.18f, h * 0.72f), Offset(w * 0.64f, h * 0.72f), stroke, StrokeCap.Round)
      }
      key.contains("reveil") -> {
        drawArc(tint, 40f, 250f, false, Offset(w * 0.20f, h * 0.20f), Size(w * 0.60f, h * 0.60f), style = Stroke(stroke, cap = StrokeCap.Round))
        drawCircle(tint, 1.8.dp.toPx(), Offset(w * 0.76f, h * 0.30f))
      }
      else -> {
        drawLine(tint, Offset(w * 0.50f, h * 0.20f), Offset(w * 0.50f, h * 0.80f), stroke, StrokeCap.Round)
        drawLine(tint, Offset(w * 0.20f, h * 0.50f), Offset(w * 0.80f, h * 0.50f), stroke, StrokeCap.Round)
        drawCircle(tint, 2.2.dp.toPx(), Offset(w * 0.50f, h * 0.50f))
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

    drawLine(frameColor, Offset(6f, 6f), Offset(6f + corner, 6f), frameStroke, StrokeCap.Round)
    drawLine(frameColor, Offset(6f, 6f), Offset(6f, 6f + corner), frameStroke, StrokeCap.Round)

    drawLine(frameColor, Offset(w - 6f - corner, 6f), Offset(w - 6f, 6f), frameStroke, StrokeCap.Round)
    drawLine(frameColor, Offset(w - 6f, 6f), Offset(w - 6f, 6f + corner), frameStroke, StrokeCap.Round)

    drawLine(frameColor, Offset(6f, h - 6f), Offset(6f + corner, h - 6f), frameStroke, StrokeCap.Round)
    drawLine(frameColor, Offset(6f, h - 6f - corner), Offset(6f, h - 6f), frameStroke, StrokeCap.Round)

    drawLine(frameColor, Offset(w - 6f - corner, h - 6f), Offset(w - 6f, h - 6f), frameStroke, StrokeCap.Round)
    drawLine(frameColor, Offset(w - 6f, h - 6f - corner), Offset(w - 6f, h - 6f), frameStroke, StrokeCap.Round)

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
  val stressColor = smop.wellnessAlert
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
