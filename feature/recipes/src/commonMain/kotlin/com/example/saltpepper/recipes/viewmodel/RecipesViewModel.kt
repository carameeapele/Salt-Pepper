package com.example.saltpepper.recipes.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.saltpepper.data.recipe.model.Recipe
import com.example.saltpepper.data.recipe.repository.RecipeRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class RecipesViewModel(private val repository: RecipeRepository) : ViewModel() {
    private val _uiState = MutableStateFlow<RecipesUiState>(RecipesUiState.Loading)
    val uiState = _uiState.asStateFlow()
    private var loadJob: Job? = null
    private val favoriteJobs = mutableMapOf<String, Job>()

    init {
        load()
    }

    fun load() {
        if (loadJob?.isActive == true) return
        _uiState.value = RecipesUiState.Loading
        loadJob = viewModelScope.launch {
            _uiState.value = repository.getExploreRecipes().fold(
                onSuccess = { RecipesUiState.Success(it) },
                onFailure = { RecipesUiState.Error(it.message) }
            )
        }
    }

    fun toggleFavorite(recipe: Recipe) {
        if (favoriteJobs[recipe.id]?.isActive == true) return
        val target = !recipe.isFavorite
        updateFavorite(recipe.id, target)
        favoriteJobs[recipe.id] = viewModelScope.launch {
            repository.setFavorite(recipe.id, target).onFailure { updateFavorite(recipe.id, !target) }
        }
    }

    private fun updateFavorite(id: String, favorite: Boolean) {
        val current = _uiState.value as? RecipesUiState.Success ?: return
        _uiState.value = RecipesUiState.Success(
            current.recipes.map { if (it.id == id) it.copy(isFavorite = favorite) else it }
        )
    }
}

sealed interface RecipesUiState {
    data object Loading : RecipesUiState
    data class Success(val recipes: List<Recipe>) : RecipesUiState
    data class Error(val message: String?) : RecipesUiState
}
