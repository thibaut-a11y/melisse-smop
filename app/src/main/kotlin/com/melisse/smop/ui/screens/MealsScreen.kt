package com.melisse.smop.ui.screens

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.Clear
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.RestaurantMenu
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.melisse.smop.domain.logic.FrenchTextSearch
import com.melisse.smop.domain.model.DailyCheckIn
import com.melisse.smop.domain.model.MealType
import com.melisse.smop.domain.model.RecipeItem
import com.melisse.smop.domain.model.SmopVerdict
import com.melisse.smop.ui.components.EmptyStateCard
import com.melisse.smop.ui.components.MelisseCard
import com.melisse.smop.ui.components.MetricTile
import com.melisse.smop.ui.components.SectionHeader
import com.melisse.smop.ui.components.SmopScoreBadge
import java.time.LocalTime

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MealsScreen(
  recipes: List<RecipeItem>,
  favoriteIds: Set<String>,
  todayCheckIn: DailyCheckIn?,
  onToggleFavorite: (String) -> Unit,
  modifier: Modifier = Modifier,
  currentHour: Int = LocalTime.now().hour
) {
  var selectedMealType by remember { mutableStateOf<MealType?>(null) }
  var selectedTag by remember { mutableStateOf("Tous") }
  var onlyFavorites by remember { mutableStateOf(false) }
  var query by remember { mutableStateOf("") }
  var openedRecipe by remember { mutableStateOf<RecipeItem?>(null) }

  val availableTags = remember(recipes) {
    listOf("Tous") + recipes.flatMap { it.tags }.distinct()
  }

  val contextualSuggestion = remember(recipes, todayCheckIn, currentHour) {
    pickContextualSuggestion(recipes, todayCheckIn, currentHour)
  }

  val filteredRecipes = remember(recipes, selectedMealType, selectedTag, onlyFavorites, favoriteIds, query) {
    recipes.filter { rec ->
      val matchMeal = selectedMealType == null || rec.mealType == selectedMealType
      val matchTag = selectedTag == "Tous" || rec.tags.contains(selectedTag)
      val matchFav = !onlyFavorites || favoriteIds.contains(rec.id)
      val matchQuery = FrenchTextSearch.matches(
        "${rec.title} ${rec.ingredients.joinToString(" ")} ${rec.whySmop}",
        query
      )
      matchMeal && matchTag && matchFav && matchQuery
    }
  }

  LazyColumn(
    modifier = modifier.fillMaxSize(),
    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp)
  ) {
    item {
      Column {
        Text(
          text = "Suggestions de plats",
          style = MaterialTheme.typography.headlineMedium,
          color = MaterialTheme.colorScheme.onBackground
        )
        Text(
          text = "Idées simples à index glycémique bas pour soutenir l'équilibre insulinique",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant
        )
      }
    }

    if (contextualSuggestion != null) {
      item {
        ContextualSuggestionBanner(
          recipe = contextualSuggestion.first,
          reason = contextualSuggestion.second,
          onClick = { openedRecipe = contextualSuggestion.first }
        )
      }
    }

    item {
      OutlinedTextField(
        value = query,
        onValueChange = { query = it },
        leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
        trailingIcon = {
          if (query.isNotEmpty()) {
            IconButton(onClick = { query = "" }, modifier = Modifier.size(48.dp)) {
              Icon(Icons.Outlined.Clear, contentDescription = "Effacer")
            }
          }
        },
        placeholder = { Text("Chercher un ingrédient ou un plat...") },
        shape = RoundedCornerShape(14.dp),
        singleLine = true,
        modifier = Modifier.fillMaxWidth()
      )
    }

    item {
      val chipColors = FilterChipDefaults.filterChipColors(
        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
        selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
      )
      LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        item {
          FilterChip(
            selected = selectedMealType == null && !onlyFavorites,
            onClick = {
              selectedMealType = null
              onlyFavorites = false
            },
            label = { Text("Tous") },
            colors = chipColors,
            modifier = Modifier.height(44.dp)
          )
        }
        items(MealType.entries) { type ->
          FilterChip(
            selected = selectedMealType == type,
            onClick = {
              selectedMealType = if (selectedMealType == type) null else type
            },
            label = { Text(type.label) },
            colors = chipColors,
            modifier = Modifier.height(44.dp)
          )
        }
        item {
          FilterChip(
            selected = onlyFavorites,
            onClick = { onlyFavorites = !onlyFavorites },
            label = { Text("Favoris (${favoriteIds.size})") },
            colors = chipColors,
            modifier = Modifier.height(44.dp)
          )
        }
      }
    }

    item {
      val chipColors = FilterChipDefaults.filterChipColors(
        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
        selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
      )
      LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(availableTags) { tag ->
          FilterChip(
            selected = selectedTag == tag,
            onClick = { selectedTag = tag },
            label = { Text(tag) },
            colors = chipColors,
            modifier = Modifier.height(40.dp)
          )
        }
      }
    }

    if (filteredRecipes.isEmpty()) {
      item {
        EmptyStateCard(
          icon = Icons.Outlined.RestaurantMenu,
          title = "Aucune recette ne correspond",
          description = "Modifiez les filtres ou la recherche pour explorer les 24 suggestions adaptées au SMOP.",
          actionLabel = "Tout afficher",
          onAction = {
            selectedMealType = null
            selectedTag = "Tous"
            onlyFavorites = false
            query = ""
          }
        )
      }
    } else {
      item {
        SectionHeader(title = "${filteredRecipes.size} idée(s) de repas")
      }
      items(filteredRecipes, key = { it.id }) { recipe ->
        RecipeCard(
          recipe = recipe,
          isFavorite = favoriteIds.contains(recipe.id),
          onToggleFavorite = { onToggleFavorite(recipe.id) },
          onClick = { openedRecipe = recipe }
        )
      }
    }
  }

  val activeRecipe = openedRecipe
  if (activeRecipe != null) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
      onDismissRequest = { openedRecipe = null },
      sheetState = sheetState,
      containerColor = MaterialTheme.colorScheme.surface
    ) {
      RecipeDetailContent(
        recipe = activeRecipe,
        isFavorite = favoriteIds.contains(activeRecipe.id),
        onToggleFavorite = { onToggleFavorite(activeRecipe.id) },
        onClose = { openedRecipe = null }
      )
    }
  }
}

@Composable
private fun ContextualSuggestionBanner(
  recipe: RecipeItem,
  reason: String,
  onClick: () -> Unit
) {
  MelisseCard(
    onClick = onClick,
    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
    modifier = Modifier.fillMaxWidth()
  ) {
    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Text(
          text = "Suggestion du moment · ${recipe.mealType.label}",
          style = MaterialTheme.typography.labelLarge,
          color = MaterialTheme.colorScheme.onPrimaryContainer
        )
        Text(
          text = "${recipe.prepMinutes} min",
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.onPrimaryContainer
        )
      }
      Text(
        text = recipe.title,
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onPrimaryContainer
      )
      Text(
        text = reason,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
      )
    }
  }
}

@Composable
private fun RecipeCard(
  recipe: RecipeItem,
  isFavorite: Boolean,
  onToggleFavorite: () -> Unit,
  onClick: () -> Unit
) {
  val verdict = if (recipe.smopScore >= 75) SmopVerdict.TRES_ADAPTE else SmopVerdict.ADAPTE

  MelisseCard(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top
      ) {
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
          Text(
            text = recipe.mealType.label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.primary
          )
          Text(
            text = recipe.title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface
          )
        }
        IconButton(onClick = onToggleFavorite, modifier = Modifier.size(48.dp)) {
          Icon(
            imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
            contentDescription = if (isFavorite) "Retirer des favoris" else "Ajouter aux favoris",
            tint = if (isFavorite) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant
          )
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically
      ) {
        SmopScoreBadge(score = recipe.smopScore, verdict = verdict, compact = true)
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
          Icon(
            Icons.Outlined.Schedule,
            contentDescription = null,
            modifier = Modifier.size(15.dp),
            tint = MaterialTheme.colorScheme.onSurfaceVariant
          )
          Text(
            text = "${recipe.prepMinutes} min",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
        }
        Text(
          text = "${recipe.glycemicLabel} · ${recipe.proteinG} g prot.",
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant
        )
      }

      Text(
        text = recipe.whySmop,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant
      )
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun RecipeDetailContent(
  recipe: RecipeItem,
  isFavorite: Boolean,
  onToggleFavorite: () -> Unit,
  onClose: () -> Unit
) {
  val verdict = if (recipe.smopScore >= 75) SmopVerdict.TRES_ADAPTE else SmopVerdict.ADAPTE
  Column(
    modifier = Modifier
      .fillMaxWidth()
      .verticalScroll(rememberScrollState())
      .padding(horizontal = 20.dp)
      .padding(bottom = 28.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp)
  ) {
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = "${recipe.mealType.label} · ${recipe.prepMinutes} min",
          style = MaterialTheme.typography.labelLarge,
          color = MaterialTheme.colorScheme.primary
        )
        Spacer(Modifier.height(2.dp))
        Text(
          text = recipe.title,
          style = MaterialTheme.typography.headlineSmall,
          color = MaterialTheme.colorScheme.onSurface
        )
      }
      IconButton(onClick = onToggleFavorite, modifier = Modifier.size(48.dp)) {
        Icon(
          imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
          contentDescription = "Favori",
          tint = if (isFavorite) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant
        )
      }
      IconButton(onClick = onClose, modifier = Modifier.size(48.dp)) {
        Icon(Icons.Outlined.Close, contentDescription = "Fermer")
      }
    }

    FlowRow(
      horizontalArrangement = Arrangement.spacedBy(8.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
      SmopScoreBadge(score = recipe.smopScore, verdict = verdict)
      Surface(shape = RoundedCornerShape(999.dp), color = MaterialTheme.colorScheme.surfaceContainerLow) {
        Text(
          text = recipe.glycemicLabel,
          style = MaterialTheme.typography.labelMedium,
          modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
        )
      }
      recipe.tags.forEach { tag ->
        Surface(shape = RoundedCornerShape(999.dp), color = MaterialTheme.colorScheme.surfaceContainerLow) {
          Text(
            text = tag,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
          )
        }
      }
    }

    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      MetricTile("Calories", "~${recipe.kcalApprox} kcal", modifier = Modifier.weight(1f))
      MetricTile("Protéines", "${recipe.proteinG} g", modifier = Modifier.weight(1f))
      MetricTile("Fibres", "${recipe.fiberG} g", modifier = Modifier.weight(1f))
      MetricTile("Glucides", "${recipe.carbsG} g", modifier = Modifier.weight(1f))
    }

    MelisseCard(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)) {
      Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
          text = "Intérêt pour le SMOP",
          style = MaterialTheme.typography.titleSmall,
          color = MaterialTheme.colorScheme.onPrimaryContainer
        )
        Text(
          text = recipe.whySmop,
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(Modifier.height(2.dp))
        Text(
          text = "Astuce assiette : ${recipe.plateOrderTip}",
          style = MaterialTheme.typography.bodySmall,
          fontWeight = FontWeight.Medium,
          color = MaterialTheme.colorScheme.onPrimaryContainer
        )
      }
    }

    MelisseCard {
      Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
          text = "Ingrédients (1 personne)",
          style = MaterialTheme.typography.titleSmall,
          color = MaterialTheme.colorScheme.onSurface
        )
        recipe.ingredients.forEach { ing ->
          Text(
            text = "- $ing",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface
          )
        }
      }
    }

    MelisseCard {
      Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
          text = "Préparation",
          style = MaterialTheme.typography.titleSmall,
          color = MaterialTheme.colorScheme.onSurface
        )
        recipe.steps.forEachIndexed { idx, step ->
          Row(verticalAlignment = Alignment.Top) {
            Text(
              text = "${idx + 1}.",
              style = MaterialTheme.typography.labelLarge,
              color = MaterialTheme.colorScheme.primary,
              modifier = Modifier.width(22.dp)
            )
            Text(
              text = step,
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurface,
              modifier = Modifier.weight(1f)
            )
          }
        }
      }
    }
  }
}

private fun pickContextualSuggestion(
  recipes: List<RecipeItem>,
  todayCheckIn: DailyCheckIn?,
  currentHour: Int
): Pair<RecipeItem, String>? {
  if (recipes.isEmpty()) return null
  val targetMeal = when {
    currentHour < 11 -> MealType.PETIT_DEJEUNER
    currentHour < 15 -> MealType.DEJEUNER
    currentHour < 18 -> MealType.COLLATION
    else -> MealType.DINER
  }
  val mealCandidates = recipes.filter { it.mealType == targetMeal }.ifEmpty { recipes }

  val hasCravings = todayCheckIn?.symptoms?.keys?.any {
    it.contains("Fringale", ignoreCase = true) || it.contains("Coup de barre", ignoreCase = true)
  } == true
  val hasInflammationOrPain = todayCheckIn?.symptoms?.keys?.any {
    it.contains("Crampes", ignoreCase = true) || it.contains("Acné", ignoreCase = true) || it.contains("Ballonnements", ignoreCase = true)
  } == true
  val highStressOrFatigue = (todayCheckIn?.stress ?: 0) >= 4 || (todayCheckIn?.energy ?: 5) <= 2

  return when {
    hasCravings -> {
      val picked = mealCandidates.firstOrNull { it.tags.contains("Anti-fringales") } ?: mealCandidates.first()
      picked to "Sélectionné pour stabiliser la glycémie suite aux fringales ou coups de barre notés aujourd'hui."
    }
    hasInflammationOrPain -> {
      val picked = mealCandidates.firstOrNull { it.tags.contains("Anti-inflammatoire") || it.tags.contains("Riche en oméga-3") }
        ?: mealCandidates.first()
      picked to "Riche en composés anti-inflammatoires adaptés aux symptômes ressentis aujourd'hui."
    }
    highStressOrFatigue -> {
      val picked = mealCandidates.firstOrNull { it.tags.contains("Express") } ?: mealCandidates.first()
      picked to "Recette rapide et nourrissante pensée pour limiter la fatigue en cuisine aujourd'hui."
    }
    else -> {
      val picked = mealCandidates.maxByOrNull { it.smopScore } ?: mealCandidates.first()
      picked to "Adapté au moment de la journée pour maintenir une glycémie stable."
    }
  }
}
