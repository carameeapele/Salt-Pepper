package com.example.saltpepper.data.recipe.model

data class Recipe(
    val id: String,
    val title: String,
    val totalTimeMinutes: Int?,
    val imageUrl: String? = null,
    val caloriesPerServing: Double? = null,
    val sourceAuthor: String? = null,
    val isFavorite: Boolean = false
)
