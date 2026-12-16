package com.example.saltpepper.core.network.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class RecipeDetailsApiModel(
    val id: String,
    val recipe: ExtractedRecipeApiModel,
    val nutrition: RecipeNutritionApiModel? = null,
    @SerialName("image_url") val imageUrl: String? = null
)

@Serializable
data class ExtractedRecipeApiModel(
    val title: String,
    val description: String,
    val servings: Int? = null,
    @SerialName("total_time_min") val totalTimeMinutes: Int? = null,
    val difficulty: String? = null,
    val cuisine: String? = null,
    val ingredients: List<RecipeIngredientApiModel> = emptyList(),
    val steps: List<RecipeStepApiModel> = emptyList(),
    val notes: String? = null
)

@Serializable
data class RecipeIngredientApiModel(
    @SerialName("raw_text") val rawText: String
)

@Serializable
data class RecipeStepApiModel(
    val index: Int,
    val text: String,
    @SerialName("duration_min") val durationMinutes: Int,
    @SerialName("oven_temp_c") val ovenTemperatureCelsius: Int? = null,
    val tip: String? = null
)

@Serializable
data class RecipeNutritionApiModel(
    @SerialName("per_serving") val perServing: RecipeNutrientsApiModel,
    val coverage: Double
)

@Serializable
data class RecipeNutrientsApiModel(
    val kcal: Double,
    @SerialName("protein_g") val proteinGrams: Double,
    @SerialName("carbs_g") val carbsGrams: Double,
    @SerialName("fat_g") val fatGrams: Double
)
