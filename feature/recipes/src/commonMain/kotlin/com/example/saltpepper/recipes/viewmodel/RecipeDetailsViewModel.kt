package com.example.saltpepper.recipes.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.saltpepper.data.recipe.model.RecipeDetails
import com.example.saltpepper.data.recipe.repository.RecipeRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class RecipeDetailsViewModel(private val repository: RecipeRepository) : ViewModel() {
    private val _uiState = MutableStateFlow<RecipeDetailsUiState>(RecipeDetailsUiState.Loading)
    val uiState = _uiState.asStateFlow()
    private var recipeId: String? = null
    private var requestJob: Job? = null
    private var favoriteJob: Job? = null

    fun load(id: String) {
        if (recipeId == id &&
            (requestJob?.isActive == true || _uiState.value is RecipeDetailsUiState.Success)
        ) return
        requestJob?.cancel()
        favoriteJob?.cancel()
        recipeId = id
        _uiState.value = RecipeDetailsUiState.Loading
        requestJob = viewModelScope.launch {
            _uiState.value = repository.getRecipe(id).fold(
                onSuccess = { RecipeDetailsUiState.Success(it) },
                onFailure = { RecipeDetailsUiState.Error(it.message) }
            )
        }
    }

    fun toggleFavorite() {
        val current = (_uiState.value as? RecipeDetailsUiState.Success)?.recipe ?: return
        if (favoriteJob?.isActive == true) return
        val target = !current.isFavorite
        _uiState.value = RecipeDetailsUiState.Success(current.copy(isFavorite = target))
        favoriteJob = viewModelScope.launch {
            repository.setFavorite(current.id, target).onFailure {
                val latest = (_uiState.value as? RecipeDetailsUiState.Success)?.recipe
                if (latest?.id == current.id) {
                    _uiState.value = RecipeDetailsUiState.Success(latest.copy(isFavorite = !target))
                }
            }
        }
    }
}

sealed interface RecipeDetailsUiState {
    data object Loading : RecipeDetailsUiState
    data class Success(val recipe: RecipeDetails) : RecipeDetailsUiState
    data class Error(val message: String?) : RecipeDetailsUiState
}