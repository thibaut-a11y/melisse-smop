package com.melisse.smop.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Clear
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.melisse.smop.domain.logic.FrenchTextSearch
import com.melisse.smop.domain.model.FoodItem
import com.melisse.smop.domain.model.OffSearchHit
import com.melisse.smop.domain.model.SmopVerdict
import com.melisse.smop.ui.OffSearchUiState
import com.melisse.smop.ui.components.CompactGlycemicMeter
import com.melisse.smop.ui.components.EmptyStateCard
import com.melisse.smop.ui.components.FoodCategoryEmblem
import com.melisse.smop.ui.components.GlycemicIndexBar
import com.melisse.smop.ui.components.MelisseCard
import com.melisse.smop.ui.components.MetricTile
import com.melisse.smop.ui.components.NovaBadge
import com.melisse.smop.ui.components.NutriScorePill
import com.melisse.smop.ui.components.SmopScoreBadge
import com.melisse.smop.ui.components.foodCategoryStyle
import com.melisse.smop.ui.theme.LocalSmopColors
import java.util.Locale

private enum class FoodQuickFilter(val label: String) {
  TOUS("Tout"),
  TRES_ADAPTE("Très adaptés (75+)"),
  IG_BAS("IG bas (≤ 55)"),
  ANTI_INF("Anti-inflammatoires"),
  A_LIMITER("À limiter")
}

private enum class FoodSortOrder(val label: String) {
  SCORE("Score SMOP"),
  IG_ASC("IG croissant"),
  ALPHA("A-Z")
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun FoodLibraryScreen(
  foods: List<FoodItem>,
  offSearchState: OffSearchUiState,
  selectedFood: FoodItem?,
  onSelectFood: (FoodItem?) -> Unit,
  onSearchOnlineOff: (String) -> Unit,
  onClearOnlineOff: () -> Unit,
  onOpenOnlineHitBarcode: (String) -> Unit,
  onOpenSettings: () -> Unit,
  modifier: Modifier = Modifier
) {
  var query by remember { mutableStateOf("") }
  var selectedCategory by remember { mutableStateOf("Tout") }
  var quickFilter by remember { mutableStateOf(FoodQuickFilter.TOUS) }
  var sortOrder by remember { mutableStateOf(FoodSortOrder.SCORE) }
  var filtersExpanded by remember { mutableStateOf(false) }

  val smop = LocalSmopColors.current
  val categories = remember(foods) {
    listOf("Tout") + foods.map { it.category }.distinct()
  }

  val lowGiCount = remember(foods) { foods.count { it.glycemicIndex <= 55 } }
  val antiInfCount = remember(foods) { foods.count { it.antiInflammatory } }
  val topSmopCount = remember(foods) { foods.count { it.smopScore >= 75 } }

  val filteredFoods = remember(foods, query, selectedCategory, quickFilter, sortOrder) {
    val list = foods.filter { item ->
      val matchQuery = FrenchTextSearch.matches(
        "${item.name} ${item.category} ${item.smopExplanation}",
        query
      )
      val matchCat = selectedCategory == "Tout" || item.category == selectedCategory
      val matchQuick = when (quickFilter) {
        FoodQuickFilter.TOUS -> true
        FoodQuickFilter.TRES_ADAPTE -> item.smopScore >= 75
        FoodQuickFilter.IG_BAS -> item.glycemicIndex <= 55
        FoodQuickFilter.ANTI_INF -> item.antiInflammatory
        FoodQuickFilter.A_LIMITER -> item.verdict == SmopVerdict.A_LIMITER || item.verdict == SmopVerdict.A_EQUILIBRER
      }
      matchQuery && matchCat && matchQuick
    }
    when (sortOrder) {
      FoodSortOrder.SCORE -> list.sortedByDescending { it.smopScore }
      FoodSortOrder.IG_ASC -> list.sortedWith(compareBy<FoodItem> { it.glycemicIndex }.thenByDescending { it.smopScore })
      FoodSortOrder.ALPHA -> list.sortedBy { FrenchTextSearch.normalize(it.name) }
    }
  }

  val hasExtraFilters = quickFilter != FoodQuickFilter.TOUS || sortOrder != FoodSortOrder.SCORE
  val chipColors = FilterChipDefaults.filterChipColors(
    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
  )

  LazyColumn(
    modifier = modifier.fillMaxSize(),
    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp)
  ) {
    item {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Text(
          text = "Aliments",
          style = MaterialTheme.typography.headlineMedium,
          color = MaterialTheme.colorScheme.onBackground,
          modifier = Modifier.weight(1f)
        )
        Surface(
          shape = CircleShape,
          color = MaterialTheme.colorScheme.surfaceContainerLow
        ) {
          IconButton(onClick = onOpenSettings, modifier = Modifier.size(44.dp)) {
            Icon(Icons.Outlined.Settings, contentDescription = "Paramètres")
          }
        }
      }
    }

    item {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        FoodShortcutTile(
          title = "IG bas (≤ 55)",
          subtitle = "$lowGiCount fiches",
          selected = quickFilter == FoodQuickFilter.IG_BAS,
          containerColor = smop.cardTintSage,
          contentColor = smop.onCardTintSage,
          accentColor = smop.excellent,
          onClick = {
            quickFilter = if (quickFilter == FoodQuickFilter.IG_BAS) FoodQuickFilter.TOUS else FoodQuickFilter.IG_BAS
          },
          modifier = Modifier.weight(1f)
        )
        FoodShortcutTile(
          title = "Anti-inflam.",
          subtitle = "$antiInfCount alliés",
          selected = quickFilter == FoodQuickFilter.ANTI_INF,
          containerColor = smop.cardTintRose,
          contentColor = smop.onCardTintRose,
          accentColor = smop.cyclePeriod,
          onClick = {
            quickFilter = if (quickFilter == FoodQuickFilter.ANTI_INF) FoodQuickFilter.TOUS else FoodQuickFilter.ANTI_INF
          },
          modifier = Modifier.weight(1f)
        )
        FoodShortcutTile(
          title = "Top SMOP",
          subtitle = "$topSmopCount score 75+",
          selected = quickFilter == FoodQuickFilter.TRES_ADAPTE,
          containerColor = smop.cardTintLilac,
          contentColor = smop.onCardTintLilac,
          accentColor = smop.cycleLong,
          onClick = {
            quickFilter = if (quickFilter == FoodQuickFilter.TRES_ADAPTE) FoodQuickFilter.TOUS else FoodQuickFilter.TRES_ADAPTE
          },
          modifier = Modifier.weight(1f)
        )
      }
    }

    item {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        OutlinedTextField(
          value = query,
          onValueChange = {
            query = it
            if (it.isBlank()) onClearOnlineOff()
          },
          leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
          trailingIcon = {
            if (query.isNotEmpty()) {
              IconButton(
                onClick = {
                  query = ""
                  onClearOnlineOff()
                },
                modifier = Modifier.size(48.dp)
              ) {
                Icon(Icons.Outlined.Clear, contentDescription = "Effacer")
              }
            }
          },
          placeholder = { Text("Rechercher un aliment...", maxLines = 1) },
          shape = RoundedCornerShape(16.dp),
          singleLine = true,
          modifier = Modifier.weight(1f)
        )
        FilledTonalIconButton(
          onClick = { filtersExpanded = !filtersExpanded },
          colors = IconButtonDefaults.filledTonalIconButtonColors(
            containerColor = if (filtersExpanded || hasExtraFilters) {
              MaterialTheme.colorScheme.primaryContainer
            } else {
              MaterialTheme.colorScheme.surfaceContainerHigh
            },
            contentColor = if (filtersExpanded || hasExtraFilters) {
              MaterialTheme.colorScheme.onPrimaryContainer
            } else {
              MaterialTheme.colorScheme.onSurface
            }
          ),
          modifier = Modifier.size(52.dp)
        ) {
          BadgedBox(
            badge = {
              if (hasExtraFilters) {
                Badge(containerColor = MaterialTheme.colorScheme.primary)
              }
            }
          ) {
            Icon(Icons.Outlined.Tune, contentDescription = "Filtres et tri")
          }
        }
      }
    }

    item {
      AnimatedVisibility(
        visible = filtersExpanded,
        enter = fadeIn() + expandVertically(),
        exit = fadeOut() + shrinkVertically()
      ) {
        MelisseCard(
          containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
          modifier = Modifier.fillMaxWidth()
        ) {
          Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
              text = "Critères SMOP",
              style = MaterialTheme.typography.labelLarge,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            FlowRow(
              horizontalArrangement = Arrangement.spacedBy(6.dp),
              verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
              FoodQuickFilter.entries.forEach { filter ->
                FilterChip(
                  selected = quickFilter == filter,
                  onClick = { quickFilter = filter },
                  label = { Text(filter.label) },
                  colors = chipColors
                )
              }
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Text(
              text = "Trier par",
              style = MaterialTheme.typography.labelLarge,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
              FoodSortOrder.entries.forEach { order ->
                FilterChip(
                  selected = sortOrder == order,
                  onClick = { sortOrder = order },
                  label = { Text(order.label) },
                  colors = chipColors
                )
              }
            }
          }
        }
      }
    }

    item {
      LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(categories) { cat ->
          val selected = selectedCategory == cat
          val catStyle = if (cat == "Tout") null else foodCategoryStyle(cat, smop)
          val pillBg = when {
            selected && catStyle != null -> catStyle.cardBg
            selected -> MaterialTheme.colorScheme.primaryContainer
            else -> MaterialTheme.colorScheme.surface
          }
          val pillFg = when {
            selected && catStyle != null -> catStyle.cardFg
            selected -> MaterialTheme.colorScheme.onPrimaryContainer
            else -> MaterialTheme.colorScheme.onSurfaceVariant
          }
          val pillAccent = catStyle?.accent ?: MaterialTheme.colorScheme.primary

          Surface(
            onClick = { selectedCategory = cat },
            shape = RoundedCornerShape(14.dp),
            color = pillBg,
            border = if (selected) {
              BorderStroke(1.5.dp, pillAccent.copy(alpha = 0.65f))
            } else {
              BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f))
            },
            modifier = Modifier.height(40.dp)
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 12.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
              FoodCategoryEmblem(
                category = cat,
                iconColor = if (selected) pillFg else MaterialTheme.colorScheme.onSurfaceVariant,
                accentColor = pillAccent,
                size = 18.dp
              )
              Text(
                text = cat,
                style = MaterialTheme.typography.labelLarge,
                color = pillFg
              )
            }
          }
        }
      }
    }

    if (query.trim().length >= 2) {
      item {
        MelisseCard(
          containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
          modifier = Modifier.fillMaxWidth()
        ) {
          Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = "Chercher un produit du commerce",
                  style = MaterialTheme.typography.titleSmall,
                  color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                  text = "Open Food Facts en ligne",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant
                )
              }
              Spacer(Modifier.width(8.dp))
              Button(
                onClick = { onSearchOnlineOff(query) },
                enabled = !offSearchState.isSearching,
                modifier = Modifier.height(48.dp)
              ) {
                if (offSearchState.isSearching) {
                  CircularProgressIndicator(
                    modifier = Modifier.size(18.dp),
                    strokeWidth = 2.dp,
                    color = MaterialTheme.colorScheme.onPrimary
                  )
                } else {
                  Icon(Icons.Outlined.Public, contentDescription = null, modifier = Modifier.size(18.dp))
                  Spacer(Modifier.width(6.dp))
                  Text("Chercher")
                }
              }
            }

            if (!offSearchState.errorMessage.isNullOrBlank()) {
              Text(
                text = offSearchState.errorMessage,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error
              )
            }

            if (offSearchState.hits.isNotEmpty()) {
              HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
              Text(
                text = "Résultats Open Food Facts (${offSearchState.hits.size})",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary
              )
              offSearchState.hits.forEach { hit ->
                OffSearchHitRow(hit = hit, onClick = { onOpenOnlineHitBarcode(hit.code) })
              }
            } else if (!offSearchState.isSearching && offSearchState.lastQuery.isNotBlank() && offSearchState.errorMessage == null) {
              Text(
                text = "Aucun produit trouvé pour « ${offSearchState.lastQuery} ».",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
              )
            }
          }
        }
      }
    }

    if (filteredFoods.isEmpty()) {
      item {
        EmptyStateCard(
          icon = Icons.Outlined.Search,
          title = "Aucun aliment local ne correspond",
          description = "Modifiez la recherche ou réinitialisez les filtres.",
          actionLabel = "Réinitialiser",
          onAction = {
            query = ""
            selectedCategory = "Tout"
            quickFilter = FoodQuickFilter.TOUS
            sortOrder = FoodSortOrder.SCORE
          }
        )
      }
    } else {
      item {
        Text(
          text = "${filteredFoods.size} aliment(s)",
          style = MaterialTheme.typography.labelLarge,
          color = MaterialTheme.colorScheme.onSurfaceVariant
        )
      }

      items(filteredFoods, key = { it.id }) { food ->
        FoodSummaryCard(
          food = food,
          onClick = { onSelectFood(food) }
        )
      }
    }
  }

  if (selectedFood != null) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val alternatives = remember(selectedFood, foods) {
      selectedFood.betterAlternativeIds.mapNotNull { id -> foods.firstOrNull { it.id == id } }
    }
    ModalBottomSheet(
      onDismissRequest = { onSelectFood(null) },
      sheetState = sheetState,
      containerColor = MaterialTheme.colorScheme.surface
    ) {
      FoodDetailContent(
        food = selectedFood,
        alternatives = alternatives,
        onClose = { onSelectFood(null) },
        onSelectAlternative = { onSelectFood(it) }
      )
    }
  }
}

@Composable
private fun FoodShortcutTile(
  title: String,
  subtitle: String,
  selected: Boolean,
  containerColor: Color,
  contentColor: Color,
  accentColor: Color,
  onClick: () -> Unit,
  modifier: Modifier = Modifier
) {
  Surface(
    onClick = onClick,
    modifier = modifier,
    shape = RoundedCornerShape(18.dp),
    color = containerColor,
    border = if (selected) BorderStroke(1.5.dp, accentColor) else null
  ) {
    Column(
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
      verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
      Text(
        text = title,
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.Bold,
        color = contentColor,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
      )
      Text(
        text = subtitle,
        style = MaterialTheme.typography.labelSmall,
        color = contentColor.copy(alpha = 0.80f),
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
      )
    }
  }
}

@Composable
private fun FoodSummaryCard(
  food: FoodItem,
  onClick: () -> Unit
) {
  val smop = LocalSmopColors.current
  val catStyle = foodCategoryStyle(food.category, smop)
  val tintedCardBg = lerp(MaterialTheme.colorScheme.surface, catStyle.cardBg, 0.42f)

  MelisseCard(
    onClick = onClick,
    containerColor = tintedCardBg,
    cornerRadius = 20.dp,
    modifier = Modifier.fillMaxWidth()
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 12.dp, vertical = 12.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically
    ) {
      Surface(
        shape = RoundedCornerShape(16.dp),
        color = catStyle.emblemBg,
        modifier = Modifier.size(48.dp)
      ) {
        Box(contentAlignment = Alignment.Center) {
          FoodCategoryEmblem(
            category = food.category,
            iconColor = catStyle.cardFg,
            accentColor = catStyle.accent,
            size = 24.dp
          )
        }
      }
      Spacer(Modifier.width(12.dp))
      Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
          text = food.name,
          style = MaterialTheme.typography.titleSmall,
          fontWeight = FontWeight.SemiBold,
          color = MaterialTheme.colorScheme.onSurface
        )
        Text(
          text = "${food.category} · ${food.servingLabel}",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          CompactGlycemicMeter(glycemicIndex = food.glycemicIndex)
          Text(
            text = String.format(Locale.FRANCE, "CG %.1f", food.glycemicLoad),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
          if (food.antiInflammatory) {
            Surface(
              shape = RoundedCornerShape(999.dp),
              color = MaterialTheme.colorScheme.surface.copy(alpha = 0.78f)
            ) {
              Text(
                text = "Anti-inf.",
                style = MaterialTheme.typography.labelSmall,
                color = catStyle.accent,
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
              )
            }
          }
        }
      }
      Spacer(Modifier.width(8.dp))
      SmopScoreBadge(score = food.smopScore, verdict = food.verdict, compact = true)
    }
  }
}

@Composable
private fun OffSearchHitRow(hit: OffSearchHit, onClick: () -> Unit) {
  Surface(
    modifier = Modifier
      .fillMaxWidth()
      .clickable(onClick = onClick),
    shape = RoundedCornerShape(14.dp),
    color = MaterialTheme.colorScheme.surface
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 12.dp, vertical = 10.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically
    ) {
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = hit.name,
          style = MaterialTheme.typography.titleSmall,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis
        )
        Text(
          text = hit.brand,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis
        )
      }
      Spacer(Modifier.width(8.dp))
      Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        NutriScorePill(hit.nutriscoreGrade)
        NovaBadge(hit.novaGroup)
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FoodDetailContent(
  food: FoodItem,
  alternatives: List<FoodItem>,
  onClose: () -> Unit,
  onSelectAlternative: (FoodItem) -> Unit
) {
  Column(
    modifier = Modifier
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
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = food.name,
          style = MaterialTheme.typography.headlineSmall,
          color = MaterialTheme.colorScheme.onSurface
        )
        Text(
          text = "${food.category} · Portion repère : ${food.servingLabel}",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(8.dp))
        FlowRow(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          SmopScoreBadge(score = food.smopScore, verdict = food.verdict)
          if (food.antiInflammatory) {
            Surface(
              shape = RoundedCornerShape(999.dp),
              color = MaterialTheme.colorScheme.tertiaryContainer
            ) {
              Text(
                text = "Allié anti-inflammatoire",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onTertiaryContainer,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
              )
            }
          }
        }
      }
      IconButton(onClick = onClose, modifier = Modifier.size(48.dp)) {
        Icon(Icons.Outlined.Close, contentDescription = "Fermer")
      }
    }

    MelisseCard {
      Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        GlycemicIndexBar(glycemicIndex = food.glycemicIndex)
        Text(
          text = String.format(
            Locale.FRANCE,
            "Charge glycémique estimée pour %s : %.1f",
            food.servingLabel,
            food.glycemicLoad
          ),
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant
        )
      }
    }

    MelisseCard {
      Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
          text = "Pourquoi cette note pour le SMOP ?",
          style = MaterialTheme.typography.titleSmall,
          color = MaterialTheme.colorScheme.onSurface
        )
        Text(
          text = food.smopExplanation,
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant
        )
      }
    }

    MelisseCard(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)) {
      Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
          text = "Comment l'associer dans l'assiette",
          style = MaterialTheme.typography.labelLarge,
          color = MaterialTheme.colorScheme.onPrimaryContainer
        )
        Text(
          text = food.pairingTip,
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onPrimaryContainer
        )
      }
    }

    MelisseCard {
      Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
          text = "Repères nutritionnels pour 100 g",
          style = MaterialTheme.typography.titleSmall,
          color = MaterialTheme.colorScheme.onSurface
        )
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          MetricTile("Énergie", String.format(Locale.FRANCE, "%.0f kcal", food.kcal), modifier = Modifier.weight(1f))
          MetricTile("Glucides", String.format(Locale.FRANCE, "%.1f g", food.carbs), modifier = Modifier.weight(1f))
          MetricTile("Dont sucres", String.format(Locale.FRANCE, "%.1f g", food.sugars), modifier = Modifier.weight(1f))
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          MetricTile("Fibres", String.format(Locale.FRANCE, "%.1f g", food.fiber), modifier = Modifier.weight(1f))
          MetricTile("Protéines", String.format(Locale.FRANCE, "%.1f g", food.protein), modifier = Modifier.weight(1f))
          MetricTile("Lipides", String.format(Locale.FRANCE, "%.1f g", food.fat), modifier = Modifier.weight(1f))
        }
      }
    }

    if (alternatives.isNotEmpty()) {
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
          text = "Alternatives à privilégier",
          style = MaterialTheme.typography.titleSmall,
          color = MaterialTheme.colorScheme.onSurface
        )
        alternatives.forEach { alt ->
          Surface(
            modifier = Modifier
              .fillMaxWidth()
              .clickable { onSelectAlternative(alt) },
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLow
          ) {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Text(alt.name, style = MaterialTheme.typography.titleSmall)
                Text(
                  "IG ${alt.glycemicIndex} · ${alt.servingLabel}",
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
  }
}
