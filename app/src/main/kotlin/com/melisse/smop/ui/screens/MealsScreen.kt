package com.melisse.smop.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Clear
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.RestaurantMenu
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.melisse.smop.domain.logic.FrenchTextSearch
import com.melisse.smop.domain.model.DailyCheckIn
import com.melisse.smop.domain.model.MealType
import com.melisse.smop.domain.model.RecipeItem
import com.melisse.smop.domain.model.SmopVerdict
import com.melisse.smop.ui.components.DishIllustrationEmblem
import com.melisse.smop.ui.components.EmptyStateCard
import com.melisse.smop.ui.components.MealMomentGlyph
import com.melisse.smop.ui.components.MelisseCard
import com.melisse.smop.ui.components.MetricTile
import com.melisse.smop.ui.components.SmopScoreBadge
import com.melisse.smop.ui.components.mealTypeCardColors
import com.melisse.smop.ui.theme.LocalSmopColors
import java.time.LocalTime

private enum class MealFilterSegment {
  TOUT,
  PETIT_DEJ,
  DEJEUNER,
  COLLATION,
  DINER,
  MES_PLATS,
  FAVORIS
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun MealsScreen(
  recipes: List<RecipeItem>,
  favoriteIds: Set<String>,
  todayCheckIn: DailyCheckIn?,
  onToggleFavorite: (String) -> Unit,
  onSaveCustomRecipe: (
    existingId: String?,
    title: String,
    mealType: MealType,
    prepMinutes: Int,
    kcalApprox: Int,
    proteinG: Int,
    fiberG: Int,
    carbsG: Int,
    glycemicLabel: String,
    smopScore: Int,
    tags: List<String>,
    whySmop: String,
    plateOrderTip: String,
    ingredients: List<String>,
    steps: List<String>
  ) -> Unit,
  onDeleteCustomRecipe: (String) -> Unit,
  onOpenSettings: () -> Unit,
  modifier: Modifier = Modifier,
  currentHour: Int = LocalTime.now().hour
) {
  var segment by remember { mutableStateOf(MealFilterSegment.TOUT) }
  var selectedTag by remember { mutableStateOf("Tout") }
  var filtersExpanded by remember { mutableStateOf(false) }
  var query by remember { mutableStateOf("") }
  var openedRecipe by remember { mutableStateOf<RecipeItem?>(null) }
  var showCreateSheet by remember { mutableStateOf(false) }
  var editingRecipe by remember { mutableStateOf<RecipeItem?>(null) }
  var recipePendingDelete by remember { mutableStateOf<RecipeItem?>(null) }

  val availableTags = remember(recipes) {
    listOf("Tout") + recipes.flatMap { it.tags }.distinct()
  }

  val contextualSuggestion = remember(recipes, todayCheckIn, currentHour) {
    pickContextualSuggestion(recipes, todayCheckIn, currentHour)
  }

  val filteredRecipes = remember(recipes, segment, selectedTag, favoriteIds, query) {
    recipes.filter { rec ->
      val matchSegment = when (segment) {
        MealFilterSegment.TOUT -> true
        MealFilterSegment.PETIT_DEJ -> rec.mealType == MealType.PETIT_DEJEUNER
        MealFilterSegment.DEJEUNER -> rec.mealType == MealType.DEJEUNER
        MealFilterSegment.COLLATION -> rec.mealType == MealType.COLLATION
        MealFilterSegment.DINER -> rec.mealType == MealType.DINER
        MealFilterSegment.MES_PLATS -> rec.isCustom
        MealFilterSegment.FAVORIS -> favoriteIds.contains(rec.id)
      }
      val matchTag = selectedTag == "Tout" || rec.tags.contains(selectedTag)
      val matchQuery = FrenchTextSearch.matches(
        "${rec.title} ${rec.ingredients.joinToString(" ")} ${rec.whySmop}",
        query
      )
      matchSegment && matchTag && matchQuery
    }
  }

  val chipColors = FilterChipDefaults.filterChipColors(
    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
  )
  val hasTagFilter = selectedTag != "Tout"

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
          text = "Idées de plats",
          style = MaterialTheme.typography.headlineMedium,
          color = MaterialTheme.colorScheme.onBackground,
          modifier = Modifier.weight(1f)
        )
        FilledTonalButton(
          onClick = {
            editingRecipe = null
            showCreateSheet = true
          },
          shape = RoundedCornerShape(999.dp),
          modifier = Modifier.height(42.dp)
        ) {
          Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(Modifier.width(4.dp))
          Text("Ajouter")
        }
        Spacer(Modifier.width(4.dp))
        IconButton(onClick = onOpenSettings, modifier = Modifier.size(48.dp)) {
          Icon(Icons.Outlined.Settings, contentDescription = "Paramètres")
        }
      }
    }

    if (contextualSuggestion != null) {
      item {
        ContextualSuggestionBanner(
          recipe = contextualSuggestion,
          onClick = { openedRecipe = contextualSuggestion }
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
          onValueChange = { query = it },
          leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
          trailingIcon = {
            if (query.isNotEmpty()) {
              IconButton(onClick = { query = "" }, modifier = Modifier.size(48.dp)) {
                Icon(Icons.Outlined.Clear, contentDescription = "Effacer")
              }
            }
          },
          placeholder = { Text("Rechercher un plat...", maxLines = 1) },
          shape = RoundedCornerShape(16.dp),
          singleLine = true,
          modifier = Modifier.weight(1f)
        )
        FilledTonalIconButton(
          onClick = { filtersExpanded = !filtersExpanded },
          colors = IconButtonDefaults.filledTonalIconButtonColors(
            containerColor = if (filtersExpanded || hasTagFilter) {
              MaterialTheme.colorScheme.primaryContainer
            } else {
              MaterialTheme.colorScheme.surfaceContainerHigh
            },
            contentColor = if (filtersExpanded || hasTagFilter) {
              MaterialTheme.colorScheme.onPrimaryContainer
            } else {
              MaterialTheme.colorScheme.onSurface
            }
          ),
          modifier = Modifier.size(52.dp)
        ) {
          BadgedBox(
            badge = {
              if (hasTagFilter) Badge(containerColor = MaterialTheme.colorScheme.primary)
            }
          ) {
            Icon(Icons.Outlined.Tune, contentDescription = "Filtres par thème")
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
              text = "Objectifs et préférences",
              style = MaterialTheme.typography.labelLarge,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            FlowRow(
              horizontalArrangement = Arrangement.spacedBy(6.dp),
              verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
              availableTags.forEach { tag ->
                FilterChip(
                  selected = selectedTag == tag,
                  onClick = { selectedTag = tag },
                  label = { Text(tag) },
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
        item {
          MealSegmentPill(
            label = "Tout",
            mealType = null,
            selected = segment == MealFilterSegment.TOUT,
            onClick = { segment = MealFilterSegment.TOUT }
          )
        }
        item {
          MealSegmentPill(
            label = MealType.PETIT_DEJEUNER.shortLabel,
            mealType = MealType.PETIT_DEJEUNER,
            selected = segment == MealFilterSegment.PETIT_DEJ,
            onClick = { segment = MealFilterSegment.PETIT_DEJ }
          )
        }
        item {
          MealSegmentPill(
            label = MealType.DEJEUNER.shortLabel,
            mealType = MealType.DEJEUNER,
            selected = segment == MealFilterSegment.DEJEUNER,
            onClick = { segment = MealFilterSegment.DEJEUNER }
          )
        }
        item {
          MealSegmentPill(
            label = MealType.COLLATION.shortLabel,
            mealType = MealType.COLLATION,
            selected = segment == MealFilterSegment.COLLATION,
            onClick = { segment = MealFilterSegment.COLLATION }
          )
        }
        item {
          MealSegmentPill(
            label = MealType.DINER.shortLabel,
            mealType = MealType.DINER,
            selected = segment == MealFilterSegment.DINER,
            onClick = { segment = MealFilterSegment.DINER }
          )
        }
        item {
          val customCount = recipes.count { it.isCustom }
          MealSegmentPill(
            label = if (customCount > 0) "Mes plats ($customCount)" else "Mes plats",
            mealType = null,
            selected = segment == MealFilterSegment.MES_PLATS,
            onClick = { segment = MealFilterSegment.MES_PLATS }
          )
        }
        item {
          MealSegmentPill(
            label = "Favoris (${favoriteIds.size})",
            mealType = null,
            selected = segment == MealFilterSegment.FAVORIS,
            onClick = { segment = MealFilterSegment.FAVORIS }
          )
        }
      }
    }

    if (filteredRecipes.isEmpty()) {
      item {
        if (segment == MealFilterSegment.MES_PLATS) {
          EmptyStateCard(
            icon = Icons.Outlined.RestaurantMenu,
            title = "Aucun plat personnel",
            description = "Ajoutez vos propres recettes favorites pour les retrouver ici à tout moment.",
            actionLabel = "Ajouter un plat",
            onAction = {
              editingRecipe = null
              showCreateSheet = true
            }
          )
        } else {
          EmptyStateCard(
            icon = Icons.Outlined.RestaurantMenu,
            title = "Aucun plat ne correspond",
            description = "Modifiez la recherche ou réinitialisez les filtres.",
            actionLabel = "Tout afficher",
            onAction = {
              segment = MealFilterSegment.TOUT
              selectedTag = "Tout"
              query = ""
            }
          )
        }
      }
    } else {
      item {
        Text(
          text = "${filteredRecipes.size} plat(s)",
          style = MaterialTheme.typography.labelLarge,
          color = MaterialTheme.colorScheme.onSurfaceVariant
        )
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
        onEdit = {
          openedRecipe = null
          editingRecipe = activeRecipe
          showCreateSheet = true
        },
        onDelete = {
          openedRecipe = null
          recipePendingDelete = activeRecipe
        },
        onClose = { openedRecipe = null }
      )
    }
  }

  if (showCreateSheet) {
    AddEditRecipeSheet(
      initialRecipe = editingRecipe,
      onDismiss = { showCreateSheet = false },
      onSave = { title, mealType, prepMinutes, kcal, prot, fib, carbs, giLabel, score, tags, why, tip, ings, steps ->
        onSaveCustomRecipe(
          editingRecipe?.id,
          title, mealType, prepMinutes, kcal, prot, fib, carbs, giLabel, score, tags, why, tip, ings, steps
        )
        showCreateSheet = false
      }
    )
  }

  recipePendingDelete?.let { rec ->
    AlertDialog(
      onDismissRequest = { recipePendingDelete = null },
      title = { Text("Supprimer ce plat personnel ?") },
      text = { Text("« ${rec.title} » sera retiré de vos plats enregistrés.") },
      confirmButton = {
        TextButton(
          onClick = {
            onDeleteCustomRecipe(rec.id)
            recipePendingDelete = null
          }
        ) {
          Text("Supprimer", color = MaterialTheme.colorScheme.error)
        }
      },
      dismissButton = {
        TextButton(onClick = { recipePendingDelete = null }) {
          Text("Annuler")
        }
      }
    )
  }
}

@Composable
private fun MealSegmentPill(
  label: String,
  mealType: MealType?,
  selected: Boolean,
  onClick: () -> Unit
) {
  val smop = LocalSmopColors.current
  val colors = mealType?.let { mealTypeCardColors(it, smop) }
  val bg = when {
    selected && colors != null -> colors.cardBg
    selected -> MaterialTheme.colorScheme.primaryContainer
    else -> MaterialTheme.colorScheme.surface
  }
  val fg = when {
    selected && colors != null -> colors.cardFg
    selected -> MaterialTheme.colorScheme.onPrimaryContainer
    else -> MaterialTheme.colorScheme.onSurfaceVariant
  }

  Surface(
    onClick = onClick,
    shape = RoundedCornerShape(14.dp),
    color = bg,
    border = if (selected) {
      BorderStroke(1.5.dp, (colors?.accent ?: MaterialTheme.colorScheme.primary).copy(alpha = 0.65f))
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
      if (mealType != null) {
        MealMomentGlyph(
          mealType = mealType,
          tint = if (selected) (colors?.accent ?: fg) else MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.size(16.dp)
        )
      }
      Text(
        text = label,
        style = MaterialTheme.typography.labelLarge,
        color = fg
      )
    }
  }
}

@Composable
private fun ContextualSuggestionBanner(
  recipe: RecipeItem,
  onClick: () -> Unit
) {
  val smop = LocalSmopColors.current
  val mealColors = mealTypeCardColors(recipe.mealType, smop)

  Surface(
    onClick = onClick,
    shape = RoundedCornerShape(24.dp),
    color = smop.heroBottom,
    modifier = Modifier.fillMaxWidth()
  ) {
    Box(modifier = Modifier.fillMaxWidth()) {
      Canvas(modifier = Modifier.matchParentSize()) {
        drawRect(
          brush = Brush.verticalGradient(
            colors = listOf(smop.heroTop, smop.heroBottom)
          )
        )
        drawCircle(
          color = smop.heroBlobA.copy(alpha = 0.42f),
          radius = size.height * 0.85f,
          center = Offset(size.width * 0.92f, size.height * 0.25f)
        )
      }

      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
      ) {
        DishIllustrationEmblem(
          recipeTitle = recipe.title,
          mealType = recipe.mealType,
          containerColor = mealColors.emblemBg,
          iconColor = mealColors.cardFg,
          accentColor = mealColors.accent,
          size = 52.dp
        )
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
          Text(
            text = "Suggestion du moment",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
          Text(
            text = recipe.title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface
          )
        }
        Spacer(Modifier.width(8.dp))
        Surface(
          shape = RoundedCornerShape(999.dp),
          color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f)
        ) {
          Text(
            text = "${recipe.prepMinutes} min",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
          )
        }
      }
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
  val smop = LocalSmopColors.current
  val colors = mealTypeCardColors(recipe.mealType, smop)
  val verdict = if (recipe.smopScore >= 75) SmopVerdict.TRES_ADAPTE else SmopVerdict.ADAPTE
  val heartScale by animateFloatAsState(
    targetValue = if (isFavorite) 1.15f else 1f,
    animationSpec = spring(
      dampingRatio = Spring.DampingRatioMediumBouncy,
      stiffness = Spring.StiffnessMediumLow
    ),
    label = "favScale_${recipe.id}"
  )

  MelisseCard(
    onClick = onClick,
    containerColor = colors.cardBg,
    cornerRadius = 22.dp,
    modifier = Modifier.fillMaxWidth()
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(start = 12.dp, end = 6.dp, top = 12.dp, bottom = 12.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      DishIllustrationEmblem(
        recipeTitle = recipe.title,
        mealType = recipe.mealType,
        containerColor = colors.emblemBg,
        iconColor = colors.cardFg,
        accentColor = colors.accent,
        size = 54.dp
      )
      Spacer(Modifier.width(12.dp))
      Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.Top
        ) {
          Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
              MealMomentGlyph(
                mealType = recipe.mealType,
                tint = colors.accent,
                modifier = Modifier.size(15.dp)
              )
              Text(
                text = recipe.mealType.label,
                style = MaterialTheme.typography.labelSmall,
                color = colors.accent
              )
              if (recipe.isCustom) {
                Surface(
                  shape = RoundedCornerShape(999.dp),
                  color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f)
                ) {
                  Text(
                    text = "Perso",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.cardFg,
                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                  )
                }
              }
            }
            Text(
              text = recipe.title,
              style = MaterialTheme.typography.titleMedium,
              color = colors.cardFg
            )
          }
          IconButton(
            onClick = onToggleFavorite,
            modifier = Modifier
              .size(44.dp)
              .graphicsLayer {
                scaleX = heartScale
                scaleY = heartScale
              }
          ) {
            Icon(
              imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
              contentDescription = if (isFavorite) "Retirer des favoris" else "Ajouter aux favoris",
              tint = if (isFavorite) smop.cyclePeriod else colors.cardFg.copy(alpha = 0.72f)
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
              modifier = Modifier.size(14.dp),
              tint = colors.cardFg.copy(alpha = 0.82f)
            )
            Text(
              text = "${recipe.prepMinutes} min",
              style = MaterialTheme.typography.labelMedium,
              color = colors.cardFg.copy(alpha = 0.88f)
            )
          }
          Text(
            text = "${recipe.proteinG} g prot. · ${recipe.glycemicLabel}",
            style = MaterialTheme.typography.labelMedium,
            color = colors.cardFg.copy(alpha = 0.88f)
          )
        }
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun RecipeDetailContent(
  recipe: RecipeItem,
  isFavorite: Boolean,
  onToggleFavorite: () -> Unit,
  onEdit: () -> Unit,
  onDelete: () -> Unit,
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
      if (recipe.isCustom) {
        IconButton(onClick = onEdit, modifier = Modifier.size(48.dp)) {
          Icon(Icons.Outlined.Edit, contentDescription = "Modifier ce plat")
        }
        IconButton(onClick = onDelete, modifier = Modifier.size(48.dp)) {
          Icon(Icons.Outlined.DeleteOutline, contentDescription = "Supprimer ce plat", tint = MaterialTheme.colorScheme.error)
        }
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
          color = MaterialTheme.colorScheme.onPrimaryContainer
        )
        if (recipe.plateOrderTip.isNotBlank()) {
          Spacer(Modifier.height(2.dp))
          Text(
            text = "Astuce assiette : ${recipe.plateOrderTip}",
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onPrimaryContainer
          )
        }
      }
    }

    if (recipe.ingredients.isNotEmpty()) {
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
    }

    if (recipe.steps.isNotEmpty()) {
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
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun AddEditRecipeSheet(
  initialRecipe: RecipeItem?,
  onDismiss: () -> Unit,
  onSave: (
    title: String,
    mealType: MealType,
    prepMinutes: Int,
    kcalApprox: Int,
    proteinG: Int,
    fiberG: Int,
    carbsG: Int,
    glycemicLabel: String,
    smopScore: Int,
    tags: List<String>,
    whySmop: String,
    plateOrderTip: String,
    ingredients: List<String>,
    steps: List<String>
  ) -> Unit
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  var title by remember { mutableStateOf(initialRecipe?.title ?: "") }
  var mealType by remember { mutableStateOf(initialRecipe?.mealType ?: MealType.DEJEUNER) }
  var minutesText by remember { mutableStateOf((initialRecipe?.prepMinutes ?: 15).toString()) }
  var proteinText by remember { mutableStateOf((initialRecipe?.proteinG ?: 22).toString()) }
  var kcalText by remember { mutableStateOf((initialRecipe?.kcalApprox ?: 420).toString()) }
  var glycemicLabel by remember { mutableStateOf(initialRecipe?.glycemicLabel ?: "IG bas") }
  var ingredientsText by remember { mutableStateOf(initialRecipe?.ingredients?.joinToString("\n") ?: "") }
  var stepsText by remember { mutableStateOf(initialRecipe?.steps?.joinToString("\n") ?: "") }
  var noteText by remember { mutableStateOf(initialRecipe?.whySmop ?: "") }

  val chipColors = FilterChipDefaults.filterChipColors(
    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
  )

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = MaterialTheme.colorScheme.surface
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .verticalScroll(rememberScrollState())
        .padding(horizontal = 20.dp)
        .padding(bottom = 28.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
      Text(
        text = if (initialRecipe == null) "Ajouter mon plat" else "Modifier mon plat",
        style = MaterialTheme.typography.headlineSmall,
        color = MaterialTheme.colorScheme.onSurface
      )

      OutlinedTextField(
        value = title,
        onValueChange = { title = it },
        label = { Text("Nom du plat") },
        placeholder = { Text("Ex. Bowl saumon avocat et quinoa") },
        singleLine = true,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth()
      )

      Text("Moment du repas", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
      FlowRow(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
      ) {
        MealType.entries.forEach { type ->
          FilterChip(
            selected = mealType == type,
            onClick = { mealType = type },
            label = { Text(type.shortLabel) },
            colors = chipColors
          )
        }
      }

      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(
          value = minutesText,
          onValueChange = { minutesText = it.filter { ch -> ch.isDigit() }.take(3) },
          label = { Text("Min") },
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
          singleLine = true,
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.weight(1f)
        )
        OutlinedTextField(
          value = proteinText,
          onValueChange = { proteinText = it.filter { ch -> ch.isDigit() }.take(3) },
          label = { Text("Prot. (g)") },
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
          singleLine = true,
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.weight(1f)
        )
        OutlinedTextField(
          value = kcalText,
          onValueChange = { kcalText = it.filter { ch -> ch.isDigit() }.take(4) },
          label = { Text("Kcal") },
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
          singleLine = true,
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.weight(1f)
        )
      }

      Text("Index glycémique estimé", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
      Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        listOf("IG très bas", "IG bas", "IG modéré").forEach { label ->
          FilterChip(
            selected = glycemicLabel == label,
            onClick = { glycemicLabel = label },
            label = { Text(label) },
            colors = chipColors
          )
        }
      }

      OutlinedTextField(
        value = ingredientsText,
        onValueChange = { ingredientsText = it },
        label = { Text("Ingrédients (un par ligne)") },
        placeholder = { Text("130 g saumon\n80 g quinoa cuit\n1/2 avocat") },
        shape = RoundedCornerShape(14.dp),
        minLines = 3,
        maxLines = 6,
        modifier = Modifier.fillMaxWidth()
      )

      OutlinedTextField(
        value = stepsText,
        onValueChange = { stepsText = it },
        label = { Text("Étapes (une par ligne, optionnel)") },
        shape = RoundedCornerShape(14.dp),
        minLines = 2,
        maxLines = 5,
        modifier = Modifier.fillMaxWidth()
      )

      OutlinedTextField(
        value = noteText,
        onValueChange = { noteText = it },
        label = { Text("Note / intérêt SMOP (optionnel)") },
        shape = RoundedCornerShape(14.dp),
        maxLines = 3,
        modifier = Modifier.fillMaxWidth()
      )

      HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedButton(
          onClick = onDismiss,
          modifier = Modifier
            .weight(1f)
            .height(48.dp)
        ) {
          Text("Annuler")
        }
        Button(
          onClick = {
            val mins = minutesText.toIntOrNull() ?: 15
            val prot = proteinText.toIntOrNull() ?: 20
            val kcal = kcalText.toIntOrNull() ?: 400
            val score = when (glycemicLabel) {
              "IG très bas" -> 92
              "IG bas" -> 86
              else -> 72
            }
            val ings = ingredientsText.lines().map { it.trim() }.filter { it.isNotEmpty() }
            val steps = stepsText.lines().map { it.trim() }.filter { it.isNotEmpty() }
            onSave(
              title,
              mealType,
              mins,
              kcal,
              prot,
              initialRecipe?.fiberG ?: 7,
              initialRecipe?.carbsG ?: 25,
              glycemicLabel,
              score,
              listOf("Perso"),
              noteText,
              initialRecipe?.plateOrderTip ?: "Commencer idéalement par les légumes ou protéines.",
              ings,
              steps
            )
          },
          enabled = title.trim().isNotEmpty(),
          modifier = Modifier
            .weight(1f)
            .height(48.dp)
        ) {
          Text("Enregistrer")
        }
      }
    }
  }
}

private fun pickContextualSuggestion(
  recipes: List<RecipeItem>,
  todayCheckIn: DailyCheckIn?,
  currentHour: Int
): RecipeItem? {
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
    hasCravings -> mealCandidates.firstOrNull { it.tags.contains("Anti-fringales") } ?: mealCandidates.first()
    hasInflammationOrPain -> mealCandidates.firstOrNull {
      it.tags.contains("Anti-inflammatoire") || it.tags.contains("Riche en oméga-3")
    } ?: mealCandidates.first()
    highStressOrFatigue -> mealCandidates.firstOrNull { it.tags.contains("Express") } ?: mealCandidates.first()
    else -> mealCandidates.maxByOrNull { it.smopScore } ?: mealCandidates.first()
  }
}
