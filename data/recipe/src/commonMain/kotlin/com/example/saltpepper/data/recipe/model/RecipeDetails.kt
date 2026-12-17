package com.example.saltpepper.data.recipe.model

data class RecipeDetails(
    val id: String,
    val title: String,
    val description: String,
    val servings: Int?,
    val totalTimeMinutes: Int?,
    val difficulty: String?,
    val cuisine: String?,
    val ingredients: List<Ingredient>,
    val steps: List<RecipeStep>,
    val notes: String?,
    val nutrition: RecipeNutrition?,
    val imageUrl: String? = null,
    val isFavorite: Boolean = false
)

data class RecipeStep(
    val index: Int,
    val text: String,
    val durationMinutes: Int,
    val ovenTemperatureCelsius: Int?,
    val tip: String?
)

data class RecipeNutrition(
    val calories: Double,
    val proteinGrams: Double,
    val carbsGrams: Double,
    val fatGrams: Double,
    val sugarGrams: Double? = null,
    val saturatedFatGrams: Double? = null,
    val fiberGrams: Double? = null,
    val saltGrams: Double? = null,
    val isPartial: Boolean
)
