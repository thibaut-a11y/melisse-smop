package com.melisse.smop.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.melisse.smop.domain.model.SmopVerdict
import com.melisse.smop.ui.theme.LocalSmopColors

@Composable
fun verdictPalette(verdict: SmopVerdict): Triple<Color, Color, Color> {
  val smop = LocalSmopColors.current
  return when (verdict) {
    SmopVerdict.TRES_ADAPTE -> Triple(smop.excellent, smop.excellentContainer, smop.onExcellentContainer)
    SmopVerdict.ADAPTE -> Triple(smop.good, smop.goodContainer, smop.onGoodContainer)
    SmopVerdict.A_EQUILIBRER -> Triple(smop.moderate, smop.moderateContainer, smop.onModerateContainer)
    SmopVerdict.A_LIMITER -> Triple(smop.limit, smop.limitContainer, smop.onLimitContainer)
  }
}

@Composable
fun scorePalette(score: Int): Triple<Color, Color, Color> {
  val verdict = when {
    score >= 75 -> SmopVerdict.TRES_ADAPTE
    score >= 55 -> SmopVerdict.ADAPTE
    score >= 35 -> SmopVerdict.A_EQUILIBRER
    else -> SmopVerdict.A_LIMITER
  }
  return verdictPalette(verdict)
}

@Composable
fun MelisseCard(
  modifier: Modifier = Modifier,
  containerColor: Color = MaterialTheme.colorScheme.surface,
  cornerRadius: Dp = 22.dp,
  borderColor: Color? = null,
  onClick: (() -> Unit)? = null,
  content: @Composable () -> Unit
) {
  val shape = RoundedCornerShape(cornerRadius)
  val border = borderColor?.let { BorderStroke(1.dp, it) }
  if (onClick != null) {
    Surface(
      onClick = onClick,
      modifier = modifier,
      shape = shape,
      color = containerColor,
      border = border,
      content = content
    )
  } else {
    Surface(
      modifier = modifier,
      shape = shape,
      color = containerColor,
      border = border,
      content = content
    )
  }
}

@Composable
fun SmopScoreBadge(
  score: Int,
  verdict: SmopVerdict,
  modifier: Modifier = Modifier,
  compact: Boolean = false
) {
  val (dotColor, containerColor, textColor) = verdictPalette(verdict)
  Surface(
    modifier = modifier,
    shape = RoundedCornerShape(999.dp),
    color = containerColor
  ) {
    Row(
      modifier = Modifier.padding(
        horizontal = if (compact) 10.dp else 12.dp,
        vertical = if (compact) 5.dp else 7.dp
      ),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
      Box(
        modifier = Modifier
          .size(8.dp)
          .clip(CircleShape)
          .background(dotColor)
      )
      Text(
        text = "$score/100",
        style = if (compact) MaterialTheme.typography.labelMedium else MaterialTheme.typography.labelLarge,
        fontWeight = FontWeight.Bold,
        color = textColor
      )
      if (!compact) {
        Text(
          text = verdict.label,
          style = MaterialTheme.typography.labelMedium,
          color = textColor,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis
        )
      }
    }
  }
}

@Composable
fun NovaBadge(novaGroup: Int?, modifier: Modifier = Modifier) {
  if (novaGroup == null) return
  val smop = LocalSmopColors.current
  val (bg, fg, label) = when (novaGroup) {
    1 -> Triple(smop.excellentContainer, smop.onExcellentContainer, "NOVA 1 · Brut")
    2 -> Triple(smop.goodContainer, smop.onGoodContainer, "NOVA 2 · Culinaire")
    3 -> Triple(smop.moderateContainer, smop.onModerateContainer, "NOVA 3 · Transformé")
    else -> Triple(smop.limitContainer, smop.onLimitContainer, "NOVA 4 · Ultra-trans.")
  }
  Surface(
    modifier = modifier,
    shape = RoundedCornerShape(10.dp),
    color = bg
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall,
      color = fg,
      maxLines = 1,
      modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
    )
  }
}

@Composable
fun NutriScorePill(grade: String?, modifier: Modifier = Modifier) {
  val clean = grade?.uppercase()?.takeIf { it in listOf("A", "B", "C", "D", "E") } ?: return
  val smop = LocalSmopColors.current
  val (bg, fg) = when (clean) {
    "A" -> smop.excellentContainer to smop.onExcellentContainer
    "B" -> smop.goodContainer to smop.onGoodContainer
    "C" -> smop.moderateContainer to smop.onModerateContainer
    "D" -> smop.moderateContainer to smop.onModerateContainer
    else -> smop.limitContainer to smop.onLimitContainer
  }
  Surface(
    modifier = modifier,
    shape = RoundedCornerShape(10.dp),
    color = bg
  ) {
    Text(
      text = "Nutri-Score $clean",
      style = MaterialTheme.typography.labelSmall,
      color = fg,
      maxLines = 1,
      modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
    )
  }
}

@Composable
fun CompactGlycemicMeter(
  glycemicIndex: Int,
  modifier: Modifier = Modifier
) {
  val smop = LocalSmopColors.current
  val fraction = (glycemicIndex.coerceIn(0, 100)) / 100f
  val activeColor = when {
    glycemicIndex <= 35 -> smop.excellent
    glycemicIndex <= 55 -> smop.good
    glycemicIndex < 70 -> smop.moderate
    else -> smop.limit
  }
  val trackColor = MaterialTheme.colorScheme.surfaceContainerHigh

  Row(
    modifier = modifier,
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(6.dp)
  ) {
    Canvas(
      modifier = Modifier
        .width(46.dp)
        .height(6.dp)
    ) {
      val radius = CornerRadius(size.height / 2f, size.height / 2f)
      drawRoundRect(
        color = trackColor,
        topLeft = Offset.Zero,
        size = size,
        cornerRadius = radius
      )
      if (fraction > 0f) {
        drawRoundRect(
          color = activeColor,
          topLeft = Offset.Zero,
          size = Size((size.width * fraction).coerceAtLeast(size.height), size.height),
          cornerRadius = radius
        )
      }
    }
    Text(
      text = "IG $glycemicIndex",
      style = MaterialTheme.typography.labelMedium,
      fontWeight = FontWeight.SemiBold,
      color = activeColor
    )
  }
}

@Composable
fun GlycemicIndexBar(
  glycemicIndex: Int,
  modifier: Modifier = Modifier
) {
  val smop = LocalSmopColors.current
  val fraction = (glycemicIndex.coerceIn(0, 100)) / 100f
  val activeColor = when {
    glycemicIndex <= 35 -> smop.excellent
    glycemicIndex <= 55 -> smop.good
    glycemicIndex < 70 -> smop.moderate
    else -> smop.limit
  }
  val trackColor = MaterialTheme.colorScheme.surfaceContainerHigh
  val markerColor = MaterialTheme.colorScheme.outline

  Column(modifier = modifier.fillMaxWidth()) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically
    ) {
      Text(
        text = "Index glycémique (IG)",
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant
      )
      Text(
        text = "$glycemicIndex / 100",
        style = MaterialTheme.typography.labelLarge,
        fontWeight = FontWeight.Bold,
        color = activeColor
      )
    }
    Spacer(Modifier.height(6.dp))
    Canvas(
      modifier = Modifier
        .fillMaxWidth()
        .height(14.dp)
    ) {
      val barHeight = 8.dp.toPx()
      val yTop = (size.height - barHeight) / 2f
      drawRoundRect(
        color = trackColor,
        topLeft = Offset(0f, yTop),
        size = Size(size.width, barHeight),
        cornerRadius = CornerRadius(barHeight / 2f, barHeight / 2f)
      )
      if (fraction > 0f) {
        drawRoundRect(
          color = activeColor,
          topLeft = Offset(0f, yTop),
          size = Size((size.width * fraction).coerceAtLeast(barHeight), barHeight),
          cornerRadius = CornerRadius(barHeight / 2f, barHeight / 2f)
        )
      }
      listOf(0.55f, 0.70f).forEach { mark ->
        val x = size.width * mark
        drawLine(
          color = markerColor,
          start = Offset(x, 0f),
          end = Offset(x, size.height),
          strokeWidth = 1.5.dp.toPx(),
          cap = StrokeCap.Round
        )
      }
    }
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween
    ) {
      Text(
        text = "0 · Bas (≤ 55)",
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant
      )
      Text(
        text = "≥ 70 · Élevé",
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant
      )
    }
  }
}

@Composable
fun SectionHeader(
  title: String,
  subtitle: String? = null,
  modifier: Modifier = Modifier,
  action: (@Composable () -> Unit)? = null
) {
  Row(
    modifier = modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically
  ) {
    Column(modifier = Modifier.weight(1f)) {
      Text(
        text = title,
        style = MaterialTheme.typography.titleLarge,
        color = MaterialTheme.colorScheme.onSurface
      )
      if (!subtitle.isNullOrBlank()) {
        Spacer(Modifier.height(2.dp))
        Text(
          text = subtitle,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant
        )
      }
    }
    if (action != null) {
      Spacer(Modifier.width(12.dp))
      action()
    }
  }
}

@Composable
fun MetricTile(
  label: String,
  value: String,
  modifier: Modifier = Modifier,
  containerColor: Color = MaterialTheme.colorScheme.surfaceContainerLow,
  labelColor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
  valueColor: Color = MaterialTheme.colorScheme.onSurface
) {
  Surface(
    modifier = modifier,
    shape = RoundedCornerShape(16.dp),
    color = containerColor
  ) {
    Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        color = labelColor,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
      )
      Spacer(Modifier.height(3.dp))
      Text(
        text = value,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.SemiBold,
        color = valueColor,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
      )
    }
  }
}

@Composable
fun EmptyStateCard(
  icon: ImageVector,
  title: String,
  description: String,
  actionLabel: String? = null,
  onAction: (() -> Unit)? = null,
  modifier: Modifier = Modifier
) {
  MelisseCard(
    modifier = modifier.fillMaxWidth(),
    containerColor = MaterialTheme.colorScheme.surfaceContainerLow
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(20.dp),
      horizontalAlignment = Alignment.Start
    ) {
      Surface(
        shape = CircleShape,
        color = MaterialTheme.colorScheme.primaryContainer,
        modifier = Modifier.size(44.dp)
      ) {
        Box(contentAlignment = Alignment.Center) {
          Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onPrimaryContainer,
            modifier = Modifier.size(22.dp)
          )
        }
      }
      Spacer(Modifier.height(12.dp))
      Text(
        text = title,
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onSurface
      )
      Spacer(Modifier.height(4.dp))
      Text(
        text = description,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant
      )
      if (actionLabel != null && onAction != null) {
        Spacer(Modifier.height(14.dp))
        FilledTonalButton(
          onClick = onAction,
          modifier = Modifier.height(48.dp),
          colors = ButtonDefaults.filledTonalButtonColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
          )
        ) {
          Text(actionLabel)
        }
      }
    }
  }
}
