package com.example.saltpepper.recipes.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.saltpepper.core.ui.component.screen.ErrorScreen
import com.example.saltpepper.core.ui.component.screen.LoadingScreen
import com.example.saltpepper.data.recipe.model.RecipeDetails
import com.example.saltpepper.recipes.viewmodel.RecipeDetailsUiState
import com.example.saltpepper.recipes.viewmodel.RecipeDetailsViewModel
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import saltpepper.core.ui.generated.resources.Res
import saltpepper.core.ui.generated.resources.profile_recipe_minutes
import saltpepper.core.ui.generated.resources.recipe_details_load_error
import saltpepper.core.ui.generated.resources.recipe_ingredients
import saltpepper.core.ui.generated.resources.recipe_notes
import saltpepper.core.ui.generated.resources.recipe_nutrients
import saltpepper.core.ui.generated.resources.recipe_nutrition
import saltpepper.core.ui.generated.resources.recipe_nutrition_partial
import saltpepper.core.ui.generated.resources.recipe_oven_temperature
import saltpepper.core.ui.generated.resources.recipe_servings
import saltpepper.core.ui.generated.resources.recipe_step
import saltpepper.core.ui.generated.resources.recipe_steps

@Composable
fun RecipeDetailsScreen(
    recipeId: String,
    modifier: Modifier = Modifier,
    viewModel: RecipeDetailsViewModel = koinViewModel()
) {
    val state by viewModel.uiState.collectAsState()
    LaunchedEffect(recipeId) { viewModel.load(recipeId) }

    when (val current = state) {
        RecipeDetailsUiState.Loading -> LoadingScreen(modifier.fillMaxSize())
        is RecipeDetailsUiState.Error -> ErrorScreen(
            modifier = modifier.fillMaxSize(),
            message = current.message ?: stringResource(Res.string.recipe_details_load_error),
            onRetry = { viewModel.load(recipeId) }
        )
        is RecipeDetailsUiState.Success -> RecipeDetailsContent(current.recipe, modifier)
    }
}

@Composable
private fun RecipeDetailsContent(recipe: RecipeDetails, modifier: Modifier = Modifier) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = recipe.title,
                    style = MaterialTheme.typography.headlineLarge,
                    modifier = Modifier.semantics { heading() }
                )
                if (recipe.description.isNotBlank()) Text(recipe.description)
                recipe.totalTimeMinutes?.let {
                    Text(stringResource(Res.string.profile_recipe_minutes, it))
                }
                recipe.servings?.let {
                    Text(stringResource(Res.string.recipe_servings, it))
                }
                recipe.difficulty?.let { Text(it) }
                recipe.cuisine?.let { Text(it) }
            }
        }
        item { RecipeSectionTitle(stringResource(Res.string.recipe_ingredients)) }
        items(recipe.ingredients) { Text(it) }
        item { RecipeSectionTitle(stringResource(Res.string.recipe_steps)) }
        items(recipe.steps) { step ->
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    stringResource(Res.string.recipe_step, step.index),
                    style = MaterialTheme.typography.titleMedium
                )
                Text(step.text)
                if (step.durationMinutes > 0) {
                    Text(stringResource(Res.string.profile_recipe_minutes, step.durationMinutes))
                }
                step.ovenTemperatureCelsius?.let {
                    Text(stringResource(Res.string.recipe_oven_temperature, it))
                }
                step.tip?.takeIf { it.isNotBlank() }?.let { Text(it) }
            }
        }
        recipe.notes?.takeIf { it.isNotBlank() }?.let { notes ->
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    RecipeSectionTitle(stringResource(Res.string.recipe_notes))
                    Text(notes)
                }
            }
        }
        recipe.nutrition?.let { nutrition ->
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    RecipeSectionTitle(stringResource(Res.string.recipe_nutrition))
                    Text(
                        stringResource(
                            Res.string.recipe_nutrients,
                            nutrition.calories.toString(),
                            nutrition.proteinGrams.toString(),
                            nutrition.carbsGrams.toString(),
                            nutrition.fatGrams.toString()
                        )
                    )
                    if (nutrition.isPartial) {
                        Text(stringResource(Res.string.recipe_nutrition_partial))
                    }
                }
            }
        }
    }
}

@Composable
private fun RecipeSectionTitle(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleLarge,
        modifier = Modifier.semantics { heading() }
    )
}
