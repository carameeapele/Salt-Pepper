package com.example.saltpepper.data.recipe.repository

import com.example.saltpepper.data.recipe.model.Recipe
import com.example.saltpepper.data.recipe.model.RecipeDetails

interface RecipeRepository {
    suspend fun getMyRecipes(): Result<List<Recipe>>
    suspend fun getExploreRecipes(): Result<List<Recipe>>
    suspend fun getFavorites(): Result<List<Recipe>>
    suspend fun getRecipe(recipeId: String): Result<RecipeDetails>
    suspend fun setFavorite(recipeId: String, favorite: Boolean): Result<Unit>
}
