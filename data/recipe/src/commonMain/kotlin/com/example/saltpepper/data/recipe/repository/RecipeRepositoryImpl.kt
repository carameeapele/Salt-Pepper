package com.example.saltpepper.data.recipe.repository

import com.example.saltpepper.core.network.model.RecipeApiModel
import com.example.saltpepper.data.recipe.datasource.RecipeRemoteDataSource
import com.example.saltpepper.data.recipe.model.Ingredient
import com.example.saltpepper.data.recipe.model.Recipe
import com.example.saltpepper.data.recipe.model.RecipeDetails
import com.example.saltpepper.data.recipe.model.RecipeNutrition
import com.example.saltpepper.data.recipe.model.RecipeStep
import kotlinx.coroutines.CancellationException

class RecipeRepositoryImpl(private val remoteDataSource: RecipeRemoteDataSource) : RecipeRepository {
    override suspend fun getMyRecipes(): Result<List<Recipe>> =
        request { remoteDataSource.getMyRecipes() }

    override suspend fun getExploreRecipes(): Result<List<Recipe>> =
        request { remoteDataSource.getExplore() }

    override suspend fun getFavorites(): Result<List<Recipe>> =
        request { remoteDataSource.getFavorites() }

    override suspend fun getRecipe(recipeId: String): Result<RecipeDetails> = try {
        val response = remoteDataSource.getRecipe(recipeId)
        val recipe = response.recipe
        Result.success(
            RecipeDetails(
                id = response.id,
                title = recipe.title,
                description = recipe.description,
                servings = recipe.servings,
                totalTimeMinutes = recipe.totalTimeMinutes,
                difficulty = recipe.difficulty,
                cuisine = recipe.cuisine,
                ingredients = recipe.ingredients.map {
                    Ingredient(
                        rawText = it.rawText,
                        name = it.name,
                        nameEn = it.nameEn,
                        quantity = it.quantity,
                        unit = it.unit,
                        preparation = it.preparation,
                        isOptional = it.optional
                    )
                },
                steps = recipe.steps.sortedBy { it.index }.map {
                    RecipeStep(it.index, it.text, it.durationMinutes, it.ovenTemperatureCelsius, it.tip)
                },
                notes = recipe.notes,
                imageUrl = response.imageUrl,
                isFavorite = response.isFavorite,
                nutrition = response.nutrition?.let {
                    RecipeNutrition(
                        calories = it.perServing.kcal,
                        proteinGrams = it.perServing.proteinGrams,
                        carbsGrams = it.perServing.carbsGrams,
                        fatGrams = it.perServing.fatGrams,
                        sugarGrams = it.perServing.sugarGrams,
                        saturatedFatGrams = it.perServing.saturatedFatGrams,
                        fiberGrams = it.perServing.fiberGrams,
                        saltGrams = it.perServing.saltGrams,
                        isPartial = it.coverage < 1.0
                    )
                }
            )
        )
    } catch (error: CancellationException) {
        throw error
    } catch (error: Exception) {
        Result.failure(error)
    }

    override suspend fun setFavorite(recipeId: String, favorite: Boolean): Result<Unit> = try {
        remoteDataSource.setFavorite(recipeId, favorite)
        Result.success(Unit)
    } catch (error: CancellationException) {
        throw error
    } catch (error: Exception) {
        Result.failure(error)
    }

    private suspend fun request(block: suspend () -> List<RecipeApiModel>): Result<List<Recipe>> = try {
        Result.success(block().map { Recipe(it.id, it.title, it.totalTimeMinutes, it.imageUrl, it.caloriesPerServing, it.sourceAuthor, it.isFavorite) })
    } catch (error: CancellationException) {
        throw error
    } catch (error: Exception) {
        Result.failure(error)
    }
}
