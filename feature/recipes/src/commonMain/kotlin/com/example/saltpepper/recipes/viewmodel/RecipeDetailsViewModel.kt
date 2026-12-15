package com.example.saltpepper.recipes.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.saltpepper.data.recipe.model.RecipeDetails
import com.example.saltpepper.data.recipe.repository.RecipeRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface RecipeDetailsUiState {
    data object Loading : RecipeDetailsUiState
    data class Success(val recipe: RecipeDetails) : RecipeDetailsUiState
    data class Error(val message: String?) : RecipeDetailsUiState
}

class RecipeDetailsViewModel(private val repository: RecipeRepository) : ViewModel() {
    private val _uiState = MutableStateFlow<RecipeDetailsUiState>(RecipeDetailsUiState.Loading)
    val uiState = _uiState.asStateFlow()
    private var recipeId: String? = null
    private var requestJob: Job? = null

    fun load(id: String) {
        if (recipeId == id &&
            (requestJob?.isActive == true || _uiState.value is RecipeDetailsUiState.Success)
        ) return
        requestJob?.cancel()
        recipeId = id
        _uiState.value = RecipeDetailsUiState.Loading
        requestJob = viewModelScope.launch {
            _uiState.value = repository.getRecipe(id).fold(
                onSuccess = { RecipeDetailsUiState.Success(it) },
                onFailure = { RecipeDetailsUiState.Error(it.message) }
            )
        }
    }
}
