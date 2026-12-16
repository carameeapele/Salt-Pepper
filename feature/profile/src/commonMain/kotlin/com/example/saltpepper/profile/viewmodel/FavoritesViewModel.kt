package com.example.saltpepper.profile.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.saltpepper.data.recipe.model.Recipe
import com.example.saltpepper.data.recipe.repository.RecipeRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class FavoritesViewModel(private val repository: RecipeRepository) : ViewModel() {
    private val _uiState = MutableStateFlow<FavoritesUiState>(FavoritesUiState.Loading)
    val uiState = _uiState.asStateFlow()
    private var refreshJob: Job? = null

    fun refresh() {
        if (refreshJob?.isActive == true) return
        _uiState.value = FavoritesUiState.Loading
        refreshJob = viewModelScope.launch {
            _uiState.value = repository.getFavorites().fold(
                onSuccess = { FavoritesUiState.Success(it) },
                onFailure = { FavoritesUiState.Error(it.message ?: "Could not load favorites") }
            )
        }
    }
}

sealed interface FavoritesUiState {
    data object Loading : FavoritesUiState
    data class Success(
        val recipes: List<Recipe>
    ) : FavoritesUiState
    data object Empty : FavoritesUiState
    data class Error(
        val message: String
    ) : FavoritesUiState
}
