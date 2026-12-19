package com.melisse.smop.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.melisse.smop.domain.model.FlowIntensity
import com.melisse.smop.ui.theme.LocalSmopColors

@Composable
fun FlowDropletGlyph(
  level: Int,
  tint: Color,
  modifier: Modifier = Modifier
) {
  val count = level.coerceIn(1, 4)
  val widthDp = (count * 7 + (count - 1) * 3).dp
  Canvas(
    modifier = modifier
      .width(widthDp)
      .height(14.dp)
  ) {
    val dropW = 6.5.dp.toPx()
    val dropH = 10.5.dp.toPx()
    val gap = 2.5.dp.toPx()
    val totalW = count * dropW + (count - 1) * gap
    val startX = (size.width - totalW) / 2f
    val topY = (size.height - dropH) / 2f

    for (i in 0 until count) {
      val left = startX + i * (dropW + gap)
      val cx = left + dropW / 2f
      val path = Path().apply {
        moveTo(cx, topY)
        cubicTo(
          left + dropW * 0.92f, topY + dropH * 0.44f,
          left + dropW, topY + dropH * 0.72f,
          cx, topY + dropH
        )
        cubicTo(
          left, topY + dropH * 0.72f,
          left + dropW * 0.08f, topY + dropH * 0.44f,
          cx, topY
        )
        close()
      }
      drawPath(path = path, color = tint, style = Fill)
    }
  }
}

@Composable
fun DailyFlowSelectorCard(
  title: String,
  selectedFlow: FlowIntensity?,
  onSelectFlow: (FlowIntensity?) -> Unit,
  modifier: Modifier = Modifier,
  subtitle: String? = null
) {
  val smop = LocalSmopColors.current

  MelisseCard(modifier = modifier.fillMaxWidth()) {
    Column(
      modifier = Modifier.padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface
          )
          if (!subtitle.isNullOrBlank()) {
            Text(
              text = subtitle,
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )
          }
        }
        val noneSelected = selectedFlow == null
        val noneBg by animateColorAsState(
          targetValue = if (noneSelected) MaterialTheme.colorScheme.surfaceContainerHighest
          else MaterialTheme.colorScheme.surfaceContainerLow,
          animationSpec = tween(200),
          label = "flowNoneBg"
        )
        Surface(
          onClick = { onSelectFlow(null) },
          shape = RoundedCornerShape(999.dp),
          color = noneBg,
          border = BorderStroke(
            width = if (noneSelected) 1.5.dp else 1.dp,
            color = if (noneSelected) MaterialTheme.colorScheme.outline
            else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)
          )
        ) {
          Text(
            text = "Aucun",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = if (noneSelected) FontWeight.SemiBold else FontWeight.Medium,
            color = if (noneSelected) MaterialTheme.colorScheme.onSurface
            else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
          )
        }
      }

      DailyFlowGrid(
        selectedFlow = selectedFlow,
        onSelectFlow = { clicked ->
          onSelectFlow(if (selectedFlow == clicked) null else clicked)
        },
        cardTintRose = smop.cardTintRose,
        onCardTintRose = smop.onCardTintRose,
        cyclePeriod = smop.cyclePeriod
      )
    }
  }
}

@Composable
fun DailyFlowGrid(
  selectedFlow: FlowIntensity?,
  onSelectFlow: (FlowIntensity) -> Unit,
  modifier: Modifier = Modifier,
  cardTintRose: Color = LocalSmopColors.current.cardTintRose,
  onCardTintRose: Color = LocalSmopColors.current.onCardTintRose,
  cyclePeriod: Color = LocalSmopColors.current.cyclePeriod
) {
  val rows = listOf(
    listOf(FlowIntensity.LEGER, FlowIntensity.NORMAL),
    listOf(FlowIntensity.ABONDANT, FlowIntensity.TRES_ABONDANT)
  )

  Column(
    modifier = modifier.fillMaxWidth(),
    verticalArrangement = Arrangement.spacedBy(8.dp)
  ) {
    rows.forEach { rowItems ->
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        rowItems.forEach { option ->
          val selected = selectedFlow == option
          val tintStrength = when (option) {
            FlowIntensity.LEGER -> 0.42f
            FlowIntensity.NORMAL -> 0.66f
            FlowIntensity.ABONDANT -> 0.88f
            FlowIntensity.TRES_ABONDANT -> 1.0f
          }
          val activeBg = lerp(MaterialTheme.colorScheme.surface, cardTintRose, tintStrength)
          val bgColor by animateColorAsState(
            targetValue = if (selected) activeBg else MaterialTheme.colorScheme.surfaceContainerLow,
            animationSpec = tween(220),
            label = "flowTileBg_${option.name}"
          )
          val borderColor by animateColorAsState(
            targetValue = if (selected) cyclePeriod.copy(alpha = 0.55f + 0.1f * option.level)
            else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
            animationSpec = tween(220),
            label = "flowTileBorder_${option.name}"
          )
          val scale by animateFloatAsState(
            targetValue = if (selected) 1.02f else 1f,
            animationSpec = spring(
              dampingRatio = Spring.DampingRatioMediumBouncy,
              stiffness = Spring.StiffnessMediumLow
            ),
            label = "flowTileScale_${option.name}"
          )
          val dropletTint = if (selected) cyclePeriod else cyclePeriod.copy(alpha = 0.45f)
          val textColor = if (selected) onCardTintRose else MaterialTheme.colorScheme.onSurface

          Surface(
            onClick = { onSelectFlow(option) },
            modifier = Modifier
              .weight(1f)
              .height(48.dp)
              .graphicsLayer {
                scaleX = scale
                scaleY = scale
              },
            shape = RoundedCornerShape(14.dp),
            color = bgColor,
            border = BorderStroke(if (selected) 1.8.dp else 1.dp, borderColor)
          ) {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
              FlowDropletGlyph(
                level = option.level,
                tint = dropletTint,
                modifier = Modifier.height(14.dp)
              )
              Text(
                text = option.label,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = textColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
              )
            }
          }
        }
      }
    }
  }
}
