package com.example.saltpepper.recipes.screen

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil3.compose.SubcomposeAsyncImage
import com.example.saltpepper.core.common.model.MeasuringUnit
import com.example.saltpepper.core.ui.component.badge.FilledBadge
import com.example.saltpepper.core.ui.component.screen.ErrorScreen
import com.example.saltpepper.core.ui.component.screen.LoadingScreen
import com.example.saltpepper.core.ui.component.stepper.Stepper
import com.example.saltpepper.core.ui.icon.SaltPepperIcons
import com.example.saltpepper.core.ui.theme.SaltPepperTheme
import com.example.saltpepper.data.recipe.model.Ingredient
import com.example.saltpepper.data.recipe.model.RecipeDetails
import com.example.saltpepper.recipes.component.RecipeIngredientsSection
import com.example.saltpepper.recipes.viewmodel.RecipeDetailsUiState
import com.example.saltpepper.recipes.viewmodel.RecipeDetailsViewModel
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import saltpepper.core.ui.generated.resources.Res
import saltpepper.core.ui.generated.resources.profile_recipe_minutes
import saltpepper.core.ui.generated.resources.recipe_add_favorite
import saltpepper.core.ui.generated.resources.recipe_details_load_error
import saltpepper.core.ui.generated.resources.recipe_ingredients
import saltpepper.core.ui.generated.resources.recipe_notes
import saltpepper.core.ui.generated.resources.recipe_nutrients
import saltpepper.core.ui.generated.resources.recipe_nutrition
import saltpepper.core.ui.generated.resources.recipe_nutrition_partial
import saltpepper.core.ui.generated.resources.recipe_oven_temperature
import saltpepper.core.ui.generated.resources.recipe_remove_favorite
import saltpepper.core.ui.generated.resources.recipe_servings_stepper
import saltpepper.core.ui.generated.resources.recipe_step
import saltpepper.core.ui.generated.resources.recipe_steps

private const val MIN_SERVINGS = 1
private const val MAX_SERVINGS = 10

@Composable
fun RecipeDetailsScreen(
    recipeId: String,
    modifier: Modifier = Modifier,
    viewModel: RecipeDetailsViewModel = koinViewModel()
) {
    val state by viewModel.uiState.collectAsState()

    LaunchedEffect(recipeId) {
        viewModel.load(recipeId)
    }

    when (val current = state) {
        RecipeDetailsUiState.Loading -> LoadingScreen(
            modifier.fillMaxSize()
        )

        is RecipeDetailsUiState.Error -> ErrorScreen(
            modifier = modifier.fillMaxSize(),
            message = current.message ?: stringResource(Res.string.recipe_details_load_error),
            onRetry = {
                viewModel.load(recipeId)
            }
        )

        is RecipeDetailsUiState.Success -> RecipeDetailsContent(
            modifier = modifier,
            recipe = current.recipe,
            onToggleFavorite = viewModel::toggleFavorite
        )
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun RecipeDetailsContent(
    modifier: Modifier = Modifier,
    recipe: RecipeDetails,
    onToggleFavorite: () -> Unit = {}
) {
    // TODO: scale ingredient quantities using the selected servings
    var servings by rememberSaveable(recipe.id) {
        mutableStateOf((recipe.servings ?: 2).coerceIn(MIN_SERVINGS, MAX_SERVINGS))
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        recipe.imageUrl?.takeIf { it.isNotBlank() }?.let { imageUrl ->
            item(key = "recipe_image") {
                SubcomposeAsyncImage(
                    model = imageUrl,
                    contentDescription = recipe.title,
                    contentScale = ContentScale.Crop,
                    modifier = modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 9f)
                        .clip(MaterialTheme.shapes.large),
                    loading = {
                        Box(
                            modifier = modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(Modifier.size(32.dp))
                        }
                    },
                    error = {
                        Box(
                            modifier = modifier
                                .fillMaxSize()
                                .padding(16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                painter = painterResource(SaltPepperIcons.ImagePlace),
                                contentDescription = null
                            )
                        }
                    }
                )
            }
        }
        item(key = "recipe_details") {
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = recipe.title,
                        style = MaterialTheme.typography.headlineSmallEmphasized,
                        modifier = Modifier
                            .weight(1f)
                            .semantics { heading() }
                    )
                    IconButton(onClick = onToggleFavorite) {
                        Icon(
                            painter = painterResource(
                                if (recipe.isFavorite) SaltPepperIcons.HeartFilled else SaltPepperIcons.Heart
                            ),
                            contentDescription = stringResource(
                                if (recipe.isFavorite) Res.string.recipe_remove_favorite
                                else Res.string.recipe_add_favorite
                            ),
                            tint = if (recipe.isFavorite) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                if (recipe.description.isNotBlank()) {
                    Text(
                        text = recipe.description,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
                RecipeBadges(
                    time = recipe.totalTimeMinutes,
                    difficulty = recipe.difficulty,
                    cuisine = recipe.cuisine
                )
            }
        }
        item(key = "recipe_ingredients") {
            RecipeSection(
                title = stringResource(Res.string.recipe_ingredients),
                content = {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Stepper(
                            value = servings,
                            minimum = MIN_SERVINGS,
                            maximum = MAX_SERVINGS,
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            valueLabel = stringResource(Res.string.recipe_servings_stepper, servings),
                            onChange = { increase ->
                                servings = (servings + if (increase) 1 else -1)
                                    .coerceIn(MIN_SERVINGS, MAX_SERVINGS)
                            }
                        )
                        RecipeIngredientsSection(
                            ingredients = recipe.ingredients,
                            onCheck = {
                                // TODO: handle checkbox change for ingredients
                            }
                        )
                    }
                }
            )
        }
        item(key = "recipe_steps") {
            RecipeSection(
                title = stringResource(Res.string.recipe_steps),
                content = {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        recipe.steps.forEach { step ->
                            Column(
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = stringResource(Res.string.recipe_step, step.index),
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Text( text = step.text )
                                if (step.durationMinutes > 0) {
                                    Text(
                                        text = stringResource(Res.string.profile_recipe_minutes, step.durationMinutes)
                                    )
                                }
                                step.ovenTemperatureCelsius?.let {
                                    Text(
                                        text = stringResource(Res.string.recipe_oven_temperature, it)
                                    )
                                }
                                step.tip?.takeIf { it.isNotBlank() }?.let { Text(it) }
                            }
                        }
                    }
                }
            )
        }
        recipe.notes?.takeIf { it.isNotBlank() }?.let { notes ->
            item {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    RecipeSection(
                        title = stringResource(Res.string.recipe_notes),
                        content = {
                            Text( text = notes )
                        }
                    )
                }
            }
        }
        recipe.nutrition?.let { nutrition ->
            item {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    RecipeSection(
                        title = stringResource(Res.string.recipe_nutrition),
                        content = {
                            Text(
                                text = stringResource(
                                    Res.string.recipe_nutrients,
                                    nutrition.calories.toString(),
                                    nutrition.proteinGrams.toString(),
                                    nutrition.carbsGrams.toString(),
                                    nutrition.fatGrams.toString()
                                )
                            )
                            if (nutrition.isPartial) {
                                Text(
                                    text = stringResource(Res.string.recipe_nutrition_partial)
                                )
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun RecipeSection(
    title: String,
    content: @Composable () -> Unit,
) {
    var expanded by rememberSaveable { mutableStateOf(true) }

    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = { expanded = !expanded }),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier
                    .weight(1f)
                    .semantics { heading() }
            )
            Icon(
                painter = painterResource(
                    if (expanded) SaltPepperIcons.ArrowDown else SaltPepperIcons.ArrowLeft
                ),
                contentDescription = null
            )
        }
        if (expanded) {
            Spacer(modifier = Modifier.size(8.dp))
            content()
        }
    }
}

@Composable
private fun RecipeBadges(
    time: Int?,
    difficulty: String?,
    cuisine: String?
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        time?.let {
            FilledBadge(
                text = stringResource(Res.string.profile_recipe_minutes, it),
                leftIcon = SaltPepperIcons.Clock,
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }
        difficulty?.let {
            FilledBadge(
                text = it.replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() },
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }
        cuisine?.let {
            FilledBadge(
                text = it.replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() },
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }
    }
}

@Preview
@Composable
private fun RecipeDetailsContentPreview() {
    SaltPepperTheme {
        RecipeDetailsContent(
            recipe = RecipeDetails(
                id = "preview",
                title = "Roasted carrots",
                description = "An easy vegetable side.",
                servings = 2,
                totalTimeMinutes = 30,
                difficulty = null,
                cuisine = null,
                ingredients = listOf(
                    Ingredient(
                        rawText = "300 g carrots",
                        name = "carottes",
                        nameEn = "carrots",
                        quantity = 300.0,
                        unit = MeasuringUnit.GRAM,
                        preparation = "sliced",
                        isOptional = false
                    ),
                    Ingredient(
                        rawText = "1 tbsp olive oil",
                        name = "huile d'olive",
                        nameEn = "olive oil",
                        quantity = 1.0,
                        unit = MeasuringUnit.TABLESPOON,
                        preparation = null,
                        isOptional = false
                    )
                ),
                steps = emptyList(),
                notes = "Serve warm.",
                nutrition = null
            )
        )
    }
}