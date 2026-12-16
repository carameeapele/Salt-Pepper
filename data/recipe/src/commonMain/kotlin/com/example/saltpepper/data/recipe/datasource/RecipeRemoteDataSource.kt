package com.example.saltpepper.data.recipe.datasource

import com.example.saltpepper.core.network.SaltPepperApi

class RecipeRemoteDataSource(private val api: SaltPepperApi) {
    suspend fun getMyRecipes() = api.getMyRecipes()
    suspend fun getExplore() = api.getExploreRecipes()
    suspend fun getFavorites() = api.getFavoriteRecipes()
    suspend fun getRecipe(recipeId: String) = api.getRecipe(recipeId)
    suspend fun setFavorite(recipeId: String, favorite: Boolean) = api.setRecipeFavorite(recipeId, favorite)
}
