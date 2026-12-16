package com.example.saltpepper.recipes.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import com.example.saltpepper.recipes.screen.RecipeDetailsScreen
import com.example.saltpepper.recipes.screen.RecipesScreen

fun NavGraphBuilder.recipesNavigation(onRecipeClick: (String) -> Unit) {
    composable<RecipesDestinations.Recipes> {
        RecipesScreen(onRecipeClick = onRecipeClick)
    }
    composable<RecipesDestinations.Details> { entry ->
        RecipeDetailsScreen(recipeId = entry.toRoute<RecipesDestinations.Details>().recipeId)
    }
}