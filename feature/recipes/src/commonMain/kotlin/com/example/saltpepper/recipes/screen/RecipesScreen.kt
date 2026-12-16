package com.example.saltpepper.recipes.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.saltpepper.core.ui.component.screen.ErrorScreen
import com.example.saltpepper.core.ui.component.screen.LoadingScreen
import com.example.saltpepper.core.ui.icon.SaltPepperIcons
import com.example.saltpepper.core.ui.theme.SaltPepperTheme
import com.example.saltpepper.data.recipe.model.Recipe
import com.example.saltpepper.recipes.component.RecipeCard
import com.example.saltpepper.recipes.viewmodel.RecipesUiState
import com.example.saltpepper.recipes.viewmodel.RecipesViewModel
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import saltpepper.core.ui.generated.resources.Res
import saltpepper.core.ui.generated.resources.recipes_empty_message
import saltpepper.core.ui.generated.resources.recipes_load_error
import saltpepper.core.ui.generated.resources.recipes_screen_title
import saltpepper.core.ui.generated.resources.recipes_search

@Composable
fun RecipesScreen(
    modifier: Modifier = Modifier,
    onRecipeClick: (String) -> Unit = {},
    viewModel: RecipesViewModel = koinViewModel()
) {
    val state by viewModel.uiState.collectAsState()

    RecipesScreenContent(
        modifier = modifier,
        state = state,
        onRecipeClick = onRecipeClick,
        onRetry = viewModel::load,
        onToggleFavorite = viewModel::toggleFavorite
    )
}

@Composable
private fun RecipesScreenContent(
    modifier: Modifier = Modifier,
    state: RecipesUiState,
    onRecipeClick: (String) -> Unit = {},
    onRetry: () -> Unit = {},
    onToggleFavorite: (Recipe) -> Unit = {},
    onSearchClick: () -> Unit = {}
) {
    Column(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        RecipesHeader(onSearchClick = onSearchClick)
        when (state) {
            RecipesUiState.Loading -> LoadingScreen(Modifier.weight(1f))

            is RecipesUiState.Error -> ErrorScreen(
                modifier = Modifier.weight(1f),
                message = state.message ?: stringResource(Res.string.recipes_load_error),
                onRetry = onRetry
            )

            is RecipesUiState.Success -> if (state.recipes.isEmpty()) {
                Text(
                    text = stringResource(Res.string.recipes_empty_message),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(state.recipes, key = { it.id }) { recipe ->
                        RecipeCard(
                            recipe = recipe,
                            onRecipeClick = onRecipeClick,
                            onToggleFavorite = onToggleFavorite
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RecipesHeader(onSearchClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = stringResource(Res.string.recipes_screen_title),
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.weight(1f)
        )
        IconButton(onClick = onSearchClick) {
            Icon(
                painter = painterResource(SaltPepperIcons.Search),
                contentDescription = stringResource(Res.string.recipes_search)
            )
        }
    }
}

@Preview
@Composable
private fun RecipesScreenPreview() {
    SaltPepperTheme {
        RecipesScreenContent(
            state = RecipesUiState.Success(
                listOf(
                    Recipe(
                        id = "1",
                        title = "Vegetable curry",
                        totalTimeMinutes = 80,
                        caloriesPerServing = 420.0,
                        sourceAuthor = "Chef Camille"
                    )
                )
            )
        )
    }
}
