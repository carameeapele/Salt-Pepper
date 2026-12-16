package com.example.saltpepper.core.network.model

data class MenuApiModel(
    val weekStart: String,
    val items: List<MenuItemApiModel>,
    val householdCompleted: Boolean
)

data class MenuItemApiModel(
    val slot: String,
    val recipe: RecipeApiModel?,
    val side: RecipeApiModel?,
    val portion: Double,
    val servings: Int,
    val locked: Boolean
)
