package com.melisse.smop.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Fastfood
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.melisse.smop.domain.model.FoodItem
import com.melisse.smop.domain.model.ReasonImpact
import com.melisse.smop.domain.model.ScannedProduct
import com.melisse.smop.ui.components.MelisseCard
import com.melisse.smop.ui.components.MetricTile
import com.melisse.smop.ui.components.NovaBadge
import com.melisse.smop.ui.components.NutriScorePill
import com.melisse.smop.ui.components.SmopScoreBadge
import com.melisse.smop.ui.theme.LocalSmopColors
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProductAnalysisContent(
  product: ScannedProduct,
  alternativeFoods: List<FoodItem>,
  onClose: () -> Unit,
  onSelectAlternativeFood: (FoodItem) -> Unit,
  modifier: Modifier = Modifier
) {
  val smop = LocalSmopColors.current

  Column(
    modifier = modifier
      .fillMaxWidth()
      .verticalScroll(rememberScrollState())
      .padding(horizontal = 20.dp)
      .padding(bottom = 28.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp)
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.Top
    ) {
      Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.size(72.dp)
      ) {
        if (!product.imageUrl.isNullOrBlank()) {
          AsyncImage(
            model = product.imageUrl,
            contentDescription = product.name,
            contentScale = ContentScale.Crop,
            modifier = Modifier.size(72.dp)
          )
        } else {
          Box(contentAlignment = Alignment.Center) {
            Icon(
              Icons.Outlined.Fastfood,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.size(28.dp)
            )
          }
        }
      }
      Spacer(Modifier.width(12.dp))
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = product.name,
          style = MaterialTheme.typography.titleLarge,
          color = MaterialTheme.colorScheme.onSurface
        )
        Text(
          text = "${product.brand} · ${product.barcode}",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(8.dp))
        SmopScoreBadge(score = product.smopScore, verdict = product.verdict)
      }
      IconButton(onClick = onClose, modifier = Modifier.size(48.dp)) {
        Icon(Icons.Outlined.Close, contentDescription = "Fermer la fiche")
      }
    }

    FlowRow(
      horizontalArrangement = Arrangement.spacedBy(8.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
      NutriScorePill(product.nutriscoreGrade)
      NovaBadge(product.novaGroup)
      Surface(
        shape = RoundedCornerShape(8.dp),
        color = MaterialTheme.colorScheme.secondaryContainer
      ) {
        Text(
          text = product.glycemicEstimate,
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSecondaryContainer,
          modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
      }
    }

    MelisseCard(
      containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
    ) {
      Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
          text = "Conseil d'équilibre SMOP",
          style = MaterialTheme.typography.labelLarge,
          color = MaterialTheme.colorScheme.onPrimaryContainer
        )
        Text(
          text = product.pairingAdvice,
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onPrimaryContainer
        )
      }
    }

    if (product.reasons.isNotEmpty()) {
      MelisseCard {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Text(
            text = "Analyse détaillée (pour 100 g)",
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface
          )
          product.reasons.forEach { reason ->
            val dotColor = when (reason.impact) {
              ReasonImpact.POSITIF -> smop.excellent
              ReasonImpact.NEUTRE -> MaterialTheme.colorScheme.outline
              ReasonImpact.VIGILANCE -> smop.moderate
              ReasonImpact.NEGATIF -> smop.limit
            }
            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.Top
            ) {
              Box(
                modifier = Modifier
                  .padding(top = 6.dp)
                  .size(9.dp)
                  .clip(CircleShape)
                  .background(dotColor)
              )
              Spacer(Modifier.width(10.dp))
              Column {
                Text(
                  text = reason.label,
                  style = MaterialTheme.typography.labelLarge,
                  color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                  text = reason.detail,
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant
                )
              }
            }
          }
        }
      }
    }

    MelisseCard {
      Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
          text = "Valeurs nutritionnelles pour 100 g",
          style = MaterialTheme.typography.titleSmall,
          color = MaterialTheme.colorScheme.onSurface
        )
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          MetricTile("Énergie", formatGramOrKcal(product.kcal, "kcal"), modifier = Modifier.weight(1f))
          MetricTile("Glucides", formatGramOrKcal(product.carbs, "g"), modifier = Modifier.weight(1f))
          MetricTile("Dont sucres", formatGramOrKcal(product.sugars, "g"), modifier = Modifier.weight(1f))
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          MetricTile("Fibres", formatGramOrKcal(product.fiber, "g"), modifier = Modifier.weight(1f))
          MetricTile("Protéines", formatGramOrKcal(product.protein, "g"), modifier = Modifier.weight(1f))
          MetricTile("Lipides", formatGramOrKcal(product.fat, "g"), modifier = Modifier.weight(1f))
        }
      }
    }

    if (!product.ingredientsText.isNullOrBlank()) {
      MelisseCard {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
          Text(
            text = "Liste des ingrédients",
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface
          )
          Text(
            text = product.ingredientsText,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
          if (product.additives.isNotEmpty()) {
            HorizontalDivider(
              modifier = Modifier.padding(vertical = 4.dp),
              color = MaterialTheme.colorScheme.outlineVariant
            )
            Text(
              text = "Additifs recensés : ${product.additives.joinToString(", ")}",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )
          }
        }
      }
    }

    if (alternativeFoods.isNotEmpty()) {
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
          text = "Alternatives naturelles mieux notées pour le SMOP",
          style = MaterialTheme.typography.titleSmall,
          color = MaterialTheme.colorScheme.onSurface
        )
        alternativeFoods.forEach { alt ->
          Surface(
            modifier = Modifier
              .fillMaxWidth()
              .clickable { onSelectAlternativeFood(alt) },
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
          ) {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = alt.name,
                  style = MaterialTheme.typography.titleSmall,
                  color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                  text = "IG ${alt.glycemicIndex} · ${alt.servingLabel}",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant
                )
              }
              SmopScoreBadge(score = alt.smopScore, verdict = alt.verdict, compact = true)
            }
          }
        }
      }
    }

    Text(
      text = "Données produit issues d'Open Food Facts. Score SMOP calculé localement selon les sucres, fibres, protéines, ingrédients et degré de transformation NOVA.",
      style = MaterialTheme.typography.labelSmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant
    )
  }
}

private fun formatGramOrKcal(value: Double?, unit: String): String {
  if (value == null) return "--"
  return if (unit == "kcal") {
    String.format(Locale.FRANCE, "%.0f kcal", value)
  } else {
    String.format(Locale.FRANCE, "%.1f %s", value, unit)
  }
}
