package com.melisse.smop.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.melisse.smop.domain.model.AppSettings
import com.melisse.smop.domain.model.AppThemePalette
import com.melisse.smop.domain.model.ThemeModePreference
import com.melisse.smop.ui.components.MelisseCard
import com.melisse.smop.ui.components.MetricTile
import com.melisse.smop.ui.theme.palettePreviewSwatches

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
  settings: AppSettings,
  cyclesCount: Int,
  checkInsCount: Int,
  scansCount: Int,
  customRecipesCount: Int,
  onSelectPalette: (AppThemePalette) -> Unit,
  onSelectThemeMode: (ThemeModePreference) -> Unit,
  onUpdateCycleBounds: (Int, Int) -> Unit,
  onShareMedicalSummary: () -> Unit,
  onBack: () -> Unit,
  modifier: Modifier = Modifier
) {
  LazyColumn(
    modifier = modifier.fillMaxSize(),
    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp)
  ) {
    item {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
      ) {
        IconButton(onClick = onBack, modifier = Modifier.size(48.dp)) {
          Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "Retour")
        }
        Spacer(Modifier.width(4.dp))
        Text(
          text = "Paramètres",
          style = MaterialTheme.typography.headlineMedium,
          color = MaterialTheme.colorScheme.onBackground
        )
      }
    }

    item {
      MelisseCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
          Text(
            text = "Palette de couleurs",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface
          )
          Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            AppThemePalette.entries.forEach { palette ->
              PaletteOptionRow(
                palette = palette,
                selected = settings.palette == palette,
                onClick = { onSelectPalette(palette) }
              )
            }
          }

          HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

          Text(
            text = "Mode d'affichage",
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface
          )
          SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            ThemeModePreference.entries.forEachIndexed { index, mode ->
              SegmentedButton(
                selected = settings.themeMode == mode,
                onClick = { onSelectThemeMode(mode) },
                shape = SegmentedButtonDefaults.itemShape(index = index, count = ThemeModePreference.entries.size),
                colors = SegmentedButtonDefaults.colors(
                  activeContainerColor = MaterialTheme.colorScheme.primaryContainer,
                  activeContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                ),
                modifier = Modifier.height(46.dp)
              ) {
                Text(mode.label, maxLines = 1)
              }
            }
          }
        }
      }
    }

    item {
      MelisseCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Text(
              text = "Repères de durée de cycle",
              style = MaterialTheme.typography.titleMedium,
              color = MaterialTheme.colorScheme.onSurface
            )
            if (settings.minNormalCycleDays != 21 || settings.maxNormalCycleDays != 35) {
              TextButton(onClick = { onUpdateCycleBounds(21, 35) }) {
                Text("21-35 j")
              }
            }
          }
          Text(
            text = "Plage utilisée pour repérer les cycles courts ou longs dans le suivi.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
          BoundsStepperRow(
            label = "Seuil cycle court (min)",
            valueDays = settings.minNormalCycleDays,
            onDecrement = {
              if (settings.minNormalCycleDays > 14) {
                onUpdateCycleBounds(settings.minNormalCycleDays - 1, settings.maxNormalCycleDays)
              }
            },
            onIncrement = {
              if (settings.minNormalCycleDays + 3 < settings.maxNormalCycleDays && settings.minNormalCycleDays < 28) {
                onUpdateCycleBounds(settings.minNormalCycleDays + 1, settings.maxNormalCycleDays)
              }
            }
          )
          BoundsStepperRow(
            label = "Seuil cycle long (max)",
            valueDays = settings.maxNormalCycleDays,
            onDecrement = {
              if (settings.maxNormalCycleDays - 3 > settings.minNormalCycleDays) {
                onUpdateCycleBounds(settings.minNormalCycleDays, settings.maxNormalCycleDays - 1)
              }
            },
            onIncrement = {
              if (settings.maxNormalCycleDays < 60) {
                onUpdateCycleBounds(settings.minNormalCycleDays, settings.maxNormalCycleDays + 1)
              }
            }
          )
        }
      }
    }

    item {
      MelisseCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
          Text(
            text = "Données locales et export",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface
          )
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            MetricTile("Cycles", "$cyclesCount", modifier = Modifier.weight(1f))
            MetricTile("Journal", "$checkInsCount j", modifier = Modifier.weight(1f))
            MetricTile("Scans", "$scansCount", modifier = Modifier.weight(1f))
            MetricTile("Mes plats", "$customRecipesCount", modifier = Modifier.weight(1f))
          }
          Text(
            text = "Toutes vos saisies restent stockées uniquement sur votre téléphone, sans compte ni télémétrie.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
          FilledTonalButton(
            onClick = onShareMedicalSummary,
            modifier = Modifier
              .fillMaxWidth()
              .height(48.dp),
            colors = ButtonDefaults.filledTonalButtonColors(
              containerColor = MaterialTheme.colorScheme.primaryContainer,
              contentColor = MaterialTheme.colorScheme.onPrimaryContainer
            )
          ) {
            Icon(Icons.Outlined.Share, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text("Partager le récapitulatif médical")
          }
        }
      }
    }

    item {
      MelisseCard(
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = Modifier.fillMaxWidth()
      ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text(
            text = "Information et cadre d'usage",
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface
          )
          Text(
            text = "Outil personnel d'observation : avec un SMOP, des cycles irréguliers ou longs sont fréquents. Cette application ne constitue ni un diagnostic médical ni un moyen de contraception et ne remplace pas l'avis d'un professionnel de santé.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
          HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
          Text(
            text = "Mélisse v1.1.0 · Données produits via Open Food Facts · Repères nutritionnels inspirés ANSES Ciqual",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
        }
      }
    }
  }
}

@Composable
private fun PaletteOptionRow(
  palette: AppThemePalette,
  selected: Boolean,
  onClick: () -> Unit
) {
  val (swatchPrimary, swatchSecondary, swatchBg) = palettePreviewSwatches(palette)
  val borderColor by animateColorAsState(
    targetValue = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
    label = "paletteBorder"
  )
  val containerColor by animateColorAsState(
    targetValue = if (selected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)
    else MaterialTheme.colorScheme.surfaceContainerLow,
    label = "paletteContainer"
  )

  Surface(
    onClick = onClick,
    modifier = Modifier.fillMaxWidth(),
    shape = RoundedCornerShape(14.dp),
    color = containerColor,
    border = BorderStroke(if (selected) 1.5.dp else 1.dp, borderColor)
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 12.dp, vertical = 11.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        SwatchCircle(swatchPrimary)
        SwatchCircle(swatchSecondary)
        SwatchCircle(swatchBg)
      }
      Spacer(Modifier.width(12.dp))
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = palette.title,
          style = MaterialTheme.typography.titleSmall,
          fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
          color = MaterialTheme.colorScheme.onSurface
        )
        Text(
          text = palette.subtitle,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant
        )
      }
      if (selected) {
        Surface(
          shape = CircleShape,
          color = MaterialTheme.colorScheme.primary,
          modifier = Modifier.size(26.dp)
        ) {
          Box(contentAlignment = Alignment.Center) {
            Icon(
              Icons.Outlined.Check,
              contentDescription = "Sélectionné",
              tint = MaterialTheme.colorScheme.onPrimary,
              modifier = Modifier.size(16.dp)
            )
          }
        }
      }
    }
  }
}

@Composable
private fun SwatchCircle(color: androidx.compose.ui.graphics.Color) {
  Box(
    modifier = Modifier
      .size(20.dp)
      .clip(CircleShape)
      .background(color)
      .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f), CircleShape)
  )
}

@Composable
private fun BoundsStepperRow(
  label: String,
  valueDays: Int,
  onDecrement: () -> Unit,
  onIncrement: () -> Unit
) {
  Surface(
    shape = RoundedCornerShape(12.dp),
    color = MaterialTheme.colorScheme.surfaceContainerLow
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 12.dp, vertical = 6.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween
    ) {
      Column(modifier = Modifier.weight(1f)) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
        Text("$valueDays jours", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
      }
      OutlinedButton(
        onClick = onDecrement,
        contentPadding = PaddingValues(0.dp),
        modifier = Modifier.size(44.dp)
      ) {
        Icon(Icons.Outlined.Remove, contentDescription = "Diminuer", modifier = Modifier.size(18.dp))
      }
      Spacer(Modifier.width(8.dp))
      OutlinedButton(
        onClick = onIncrement,
        contentPadding = PaddingValues(0.dp),
        modifier = Modifier.size(44.dp)
      ) {
        Icon(Icons.Outlined.Add, contentDescription = "Augmenter", modifier = Modifier.size(18.dp))
      }
    }
  }
}
