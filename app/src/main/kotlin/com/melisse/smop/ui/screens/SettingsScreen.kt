package com.melisse.smop.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.melisse.smop.domain.model.AppSettings
import com.melisse.smop.domain.model.AppThemePalette
import com.melisse.smop.domain.model.ThemeModePreference
import com.melisse.smop.ui.components.MelisseCard
import com.melisse.smop.ui.components.MetricTile
import com.melisse.smop.ui.theme.CuratedSeedColors
import com.melisse.smop.ui.theme.LocalSmopColors
import com.melisse.smop.ui.theme.argbToHsl
import com.melisse.smop.ui.theme.colorToArgbInt
import com.melisse.smop.ui.theme.hslToColor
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
  modifier: Modifier = Modifier,
  hasNotificationPermission: Boolean = true,
  onUpdateDailyReminder: (Boolean, Int, Int) -> Unit = { _, _, _ -> },
  onRequestNotificationPermission: () -> Unit = {},
  onSendTestNotification: () -> Unit = {},
  onSelectCustomSeedColor: (Int) -> Unit = {}
) {
  val smop = LocalSmopColors.current
  val presetPalettes = AppThemePalette.entries.filter { it != AppThemePalette.PERSONNALISEE }
  var showTimePicker by remember { mutableStateOf(false) }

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
      DailyReminderSettingsCard(
        enabled = settings.dailyReminderEnabled,
        hour = settings.dailyReminderHour,
        minute = settings.dailyReminderMinute,
        hasPermission = hasNotificationPermission,
        onToggleEnabled = { checked ->
          onUpdateDailyReminder(checked, settings.dailyReminderHour, settings.dailyReminderMinute)
        },
        onSelectPresetTime = { h, m ->
          onUpdateDailyReminder(true, h, m)
        },
        onOpenTimePicker = { showTimePicker = true },
        onRequestPermission = onRequestNotificationPermission,
        onSendTest = onSendTestNotification
      )
    }

    item {
      MelisseCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
          Text(
            text = "Palette de couleurs",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface
          )
          Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            presetPalettes.chunked(2).forEach { pair ->
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .height(IntrinsicSize.Max),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
              ) {
                pair.forEach { palette ->
                  PaletteGalleryTile(
                    palette = palette,
                    customSeedArgb = settings.customSeedArgb,
                    selected = settings.palette == palette,
                    onClick = { onSelectPalette(palette) },
                    modifier = Modifier
                      .weight(1f)
                      .fillMaxHeight()
                  )
                }
                if (pair.size == 1) {
                  Spacer(Modifier.weight(1f))
                }
              }
            }
          }

          HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

          CustomPaletteCreatorCard(
            customSeedArgb = settings.customSeedArgb,
            isSelected = settings.palette == AppThemePalette.PERSONNALISEE,
            onSelectSeedColor = onSelectCustomSeedColor
          )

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
            MetricTile(
              label = "Cycles",
              value = "$cyclesCount",
              containerColor = smop.cardTintRose,
              labelColor = smop.onCardTintRose.copy(alpha = 0.85f),
              valueColor = smop.onCardTintRose,
              modifier = Modifier.weight(1f)
            )
            MetricTile(
              label = "Journal",
              value = "$checkInsCount j",
              containerColor = smop.cardTintSage,
              labelColor = smop.onCardTintSage.copy(alpha = 0.85f),
              valueColor = smop.onCardTintSage,
              modifier = Modifier.weight(1f)
            )
            MetricTile(
              label = "Scans",
              value = "$scansCount",
              containerColor = smop.cardTintSky,
              labelColor = smop.onCardTintSky.copy(alpha = 0.85f),
              valueColor = smop.onCardTintSky,
              modifier = Modifier.weight(1f)
            )
            MetricTile(
              label = "Mes plats",
              value = "$customRecipesCount",
              containerColor = smop.cardTintApricot,
              labelColor = smop.onCardTintApricot.copy(alpha = 0.85f),
              valueColor = smop.onCardTintApricot,
              modifier = Modifier.weight(1f)
            )
          }
          Text(
            text = "Toutes vos saisies restent stockées uniquement sur votre téléphone, sans compte ni télémétrie.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
          FilledTonalButton(
            onClick = onShareMedicalSummary,
            shape = RoundedCornerShape(999.dp),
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
            text = "Mélisse v1.4.0 · Repères ESHRE 2023 · Open Food Facts · ANSES Ciqual",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
        }
      }
    }
  }

  if (showTimePicker) {
    val timePickerState = rememberTimePickerState(
      initialHour = settings.dailyReminderHour,
      initialMinute = settings.dailyReminderMinute,
      is24Hour = true
    )
    AlertDialog(
      onDismissRequest = { showTimePicker = false },
      title = { Text("Heure du rappel quotidien") },
      text = {
        Box(
          modifier = Modifier.fillMaxWidth(),
          contentAlignment = Alignment.Center
        ) {
          TimePicker(state = timePickerState)
        }
      },
      confirmButton = {
        TextButton(
          onClick = {
            onUpdateDailyReminder(true, timePickerState.hour, timePickerState.minute)
            showTimePicker = false
          }
        ) {
          Text("Enregistrer")
        }
      },
      dismissButton = {
        TextButton(onClick = { showTimePicker = false }) {
          Text("Annuler")
        }
      }
    )
  }
}

@Composable
private fun DailyReminderSettingsCard(
  enabled: Boolean,
  hour: Int,
  minute: Int,
  hasPermission: Boolean,
  onToggleEnabled: (Boolean) -> Unit,
  onSelectPresetTime: (Int, Int) -> Unit,
  onOpenTimePicker: () -> Unit,
  onRequestPermission: () -> Unit,
  onSendTest: () -> Unit
) {
  val smop = LocalSmopColors.current
  val formattedTime = "${hour.toString().padStart(2, '0')}:${minute.toString().padStart(2, '0')}"
  val presets = listOf(9 to 0, 12 to 30, 20 to 0, 21 to 30)

  MelisseCard(modifier = Modifier.fillMaxWidth()) {
    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Row(
          modifier = Modifier.weight(1f),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
          Surface(
            shape = CircleShape,
            color = smop.cardTintRose,
            modifier = Modifier.size(38.dp)
          ) {
            Box(contentAlignment = Alignment.Center) {
              Icon(
                imageVector = Icons.Outlined.NotificationsActive,
                contentDescription = null,
                tint = smop.onCardTintRose,
                modifier = Modifier.size(20.dp)
              )
            }
          }
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = "Rappel quotidien",
              style = MaterialTheme.typography.titleMedium,
              color = MaterialTheme.colorScheme.onSurface
            )
            Text(
              text = "Notification chaque jour pour noter votre flux et votre ressenti",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )
          }
        }
        Spacer(Modifier.width(8.dp))
        Switch(
          checked = enabled,
          onCheckedChange = onToggleEnabled
        )
      }

      if (enabled && !hasPermission) {
        Surface(
          shape = RoundedCornerShape(14.dp),
          color = smop.wellnessL3Bg,
          modifier = Modifier.fillMaxWidth()
        ) {
          Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            Text(
              text = "Autorisez les notifications Android pour recevoir ce rappel chaque jour.",
              style = MaterialTheme.typography.bodySmall,
              color = smop.wellnessL3Fg
            )
            FilledTonalButton(
              onClick = onRequestPermission,
              shape = RoundedCornerShape(999.dp),
              modifier = Modifier.height(40.dp)
            ) {
              Text("Autoriser les notifications")
            }
          }
        }
      }

      if (enabled) {
        Surface(
          onClick = onOpenTimePicker,
          shape = RoundedCornerShape(14.dp),
          color = MaterialTheme.colorScheme.surfaceContainerLow,
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
          modifier = Modifier.fillMaxWidth()
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 14.dp, vertical = 11.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
              Icon(
                imageVector = Icons.Outlined.Schedule,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp)
              )
              Text(
                text = "Heure du rappel",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
              )
            }
            Text(
              text = formattedTime,
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.primary
            )
          }
        }

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
          presets.forEach { (h, m) ->
            val selected = hour == h && minute == m
            val label = "${h.toString().padStart(2, '0')}:${m.toString().padStart(2, '0')}"
            FilterChip(
              selected = selected,
              onClick = { onSelectPresetTime(h, m) },
              label = { Text(label, maxLines = 1) },
              colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
              ),
              modifier = Modifier.weight(1f)
            )
          }
        }

        OutlinedButton(
          onClick = onSendTest,
          shape = RoundedCornerShape(999.dp),
          modifier = Modifier
            .fillMaxWidth()
            .height(44.dp)
        ) {
          Text("Tester la notification")
        }
      }
    }
  }
}

@Composable
private fun CustomPaletteCreatorCard(
  customSeedArgb: Int,
  isSelected: Boolean,
  onSelectSeedColor: (Int) -> Unit
) {
  val preview = palettePreviewSwatches(AppThemePalette.PERSONNALISEE, customSeedArgb)
  val currentHsl = argbToHsl(customSeedArgb)
  val activeHueColor = hslToColor(currentHsl.h, 0.56f, 0.44f)

  Surface(
    shape = RoundedCornerShape(18.dp),
    color = if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
    else MaterialTheme.colorScheme.surfaceContainerLow,
    border = BorderStroke(
      width = if (isSelected) 2.dp else 1.dp,
      color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
    ),
    modifier = Modifier.fillMaxWidth()
  ) {
    Column(
      modifier = Modifier.padding(12.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = "Créer ma palette personnalisée",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface
          )
          Text(
            text = "Choisissez une couleur de base harmonisée",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
          SwatchCircle(preview.hero)
          SwatchCircle(preview.primary)
          SwatchCircle(preview.secondary)
          if (isSelected) {
            Surface(
              shape = CircleShape,
              color = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(20.dp)
            ) {
              Box(contentAlignment = Alignment.Center) {
                Icon(
                  Icons.Outlined.Check,
                  contentDescription = "Active",
                  tint = MaterialTheme.colorScheme.onPrimary,
                  modifier = Modifier.size(13.dp)
                )
              }
            }
          }
        }
      }

      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        CuratedSeedColors.chunked(6).forEach { rowSeeds ->
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
          ) {
            rowSeeds.forEach { (label, seedInt) ->
              val swatchColor = Color(seedInt)
              val chosen = isSelected && seedInt == customSeedArgb
              Surface(
                onClick = { onSelectSeedColor(seedInt) },
                shape = CircleShape,
                color = swatchColor,
                border = BorderStroke(
                  width = if (chosen) 2.5.dp else 1.dp,
                  color = if (chosen) MaterialTheme.colorScheme.onSurface else Color.Black.copy(alpha = 0.14f)
                ),
                modifier = Modifier.size(34.dp)
              ) {
                if (chosen) {
                  Box(contentAlignment = Alignment.Center) {
                    Icon(
                      Icons.Outlined.Check,
                      contentDescription = label,
                      tint = Color.White,
                      modifier = Modifier.size(16.dp)
                    )
                  }
                }
              }
            }
          }
        }
      }

      Column {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Text(
            text = "Ajuster la teinte librement",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
          Text(
            text = "${currentHsl.h.toInt()}°",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = preview.primary
          )
        }
        Slider(
          value = currentHsl.h,
          onValueChange = { hue ->
            val generated = hslToColor(hue, 0.52f, 0.44f)
            onSelectSeedColor(colorToArgbInt(generated))
          },
          valueRange = 0f..360f,
          colors = SliderDefaults.colors(
            thumbColor = activeHueColor,
            activeTrackColor = activeHueColor
          )
        )
      }
    }
  }
}

@Composable
private fun PaletteGalleryTile(
  palette: AppThemePalette,
  customSeedArgb: Int,
  selected: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier
) {
  val swatches = palettePreviewSwatches(palette, customSeedArgb)
  val borderColor by animateColorAsState(
    targetValue = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
    animationSpec = tween(220),
    label = "paletteTileBorder_${palette.name}"
  )
  val containerColor by animateColorAsState(
    targetValue = if (selected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.42f)
    else MaterialTheme.colorScheme.surfaceContainerLow,
    animationSpec = tween(220),
    label = "paletteTileContainer_${palette.name}"
  )
  val scale by animateFloatAsState(
    targetValue = if (selected) 1.02f else 1f,
    animationSpec = spring(
      dampingRatio = Spring.DampingRatioMediumBouncy,
      stiffness = Spring.StiffnessMediumLow
    ),
    label = "paletteTileScale_${palette.name}"
  )

  Surface(
    onClick = onClick,
    modifier = modifier.graphicsLayer {
      scaleX = scale
      scaleY = scale
    },
    shape = RoundedCornerShape(18.dp),
    color = containerColor,
    border = BorderStroke(if (selected) 2.dp else 1.dp, borderColor)
  ) {
    Column {
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .height(34.dp)
          .background(swatches.hero)
          .padding(horizontal = 10.dp),
        contentAlignment = Alignment.CenterStart
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            SwatchCircle(swatches.primary)
            SwatchCircle(swatches.secondary)
            SwatchCircle(swatches.surface)
          }
          if (selected) {
            Surface(
              shape = CircleShape,
              color = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(20.dp)
            ) {
              Box(contentAlignment = Alignment.Center) {
                Icon(
                  Icons.Outlined.Check,
                  contentDescription = "Sélectionné",
                  tint = MaterialTheme.colorScheme.onPrimary,
                  modifier = Modifier.size(13.dp)
                )
              }
            }
          }
        }
      }

      Column(
        modifier = Modifier.padding(horizontal = 11.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp)
      ) {
        Text(
          text = palette.title,
          style = MaterialTheme.typography.titleSmall,
          fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
          color = MaterialTheme.colorScheme.onSurface,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis
        )
        Text(
          text = palette.subtitle,
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis
        )
      }
    }
  }
}

@Composable
private fun SwatchCircle(color: Color) {
  Box(
    modifier = Modifier
      .size(16.dp)
      .clip(CircleShape)
      .background(color)
      .border(1.dp, Color.Black.copy(alpha = 0.16f), CircleShape)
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
    shape = RoundedCornerShape(14.dp),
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
