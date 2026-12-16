package com.example.saltpepper.recipes.viewmodel

import com.example.saltpepper.data.recipe.model.Recipe
import com.example.saltpepper.data.recipe.model.RecipeDetails
import com.example.saltpepper.data.recipe.repository.RecipeRepository
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

@OptIn(ExperimentalCoroutinesApi::class)
class RecipeDetailsViewModelTest {
    @Test
    fun failedLoadsCanBeRetriedToSuccess() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val repository = FakeRepository().apply { failure = Exception("Recipe not found") }
            val viewModel = RecipeDetailsViewModel(repository)
            viewModel.load("main")
            assertIs<RecipeDetailsUiState.Loading>(viewModel.uiState.value)
            runCurrent()
            assertEquals(RecipeDetailsUiState.Error("Recipe not found"), viewModel.uiState.value)
            repository.failure = null
            viewModel.load("main")
            assertIs<RecipeDetailsUiState.Loading>(viewModel.uiState.value)
            runCurrent()
            assertEquals("main", assertIs<RecipeDetailsUiState.Success>(viewModel.uiState.value).recipe.id)
            assertEquals(listOf("main", "main"), repository.ids)
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun recompositionDoesNotDuplicatePendingOrSuccessfulRequests() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val repository = FakeRepository().apply { gate = CompletableDeferred() }
            val viewModel = RecipeDetailsViewModel(repository)
            viewModel.load("main")
            viewModel.load("main")
            runCurrent()
            assertEquals(listOf("main"), repository.ids)
            repository.gate?.complete(Unit)
            runCurrent()
            viewModel.load("main")
            runCurrent()
            assertEquals(listOf("main"), repository.ids)
            assertIs<RecipeDetailsUiState.Success>(viewModel.uiState.value)
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun selectingAnotherRecipeCancelsTheOldLoadAndShowsTheNewDetails() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val repository = FakeRepository().apply { gate = CompletableDeferred() }
            val viewModel = RecipeDetailsViewModel(repository)
            viewModel.load("main")
            runCurrent()
            viewModel.load("side")
            runCurrent()
            repository.gate?.complete(Unit)
            runCurrent()
            assertEquals(listOf("main", "side"), repository.ids)
            assertEquals("side", assertIs<RecipeDetailsUiState.Success>(viewModel.uiState.value).recipe.id)
        } finally {
            Dispatchers.resetMain()
        }
    }

    private class FakeRepository : RecipeRepository {
        val ids = mutableListOf<String>()
        var failure: Exception? = null
        var gate: CompletableDeferred<Unit>? = null

        override suspend fun getRecipe(recipeId: String): Result<RecipeDetails> {
            ids += recipeId
            gate?.await()
            failure?.let { return Result.failure(it) }
            return Result.success(
                RecipeDetails(recipeId, "Soup", "", null, null, null, null,
                    emptyList(), emptyList(), null, null)
            )
        }

        override suspend fun setFavorite(recipeId: String, favorite: Boolean): Result<Unit> =
            error("Unexpected favorite request")
        override suspend fun getExploreRecipes(): Result<List<Recipe>> = error("Unexpected explore request")
        override suspend fun getMyRecipes(): Result<List<Recipe>> = error("Unexpected list request")
        override suspend fun getFavorites(): Result<List<Recipe>> = error("Unexpected favorites request")
    }
}
