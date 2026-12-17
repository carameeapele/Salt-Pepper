package com.example.saltpepper.core.network.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

data class RecipeApiModel(
    val id: String,
    val title: String,
    val totalTimeMinutes: Int?,
    val imageUrl: String? = null,
    val caloriesPerServing: Double? = null,
    val sourceAuthor: String? = null,
    val isFavorite: Boolean = false
)

@Serializable
data class RecipeDetailsApiModel(
    val id: String,
    val recipe: ExtractedRecipeApiModel,
    val nutrition: RecipeNutritionApiModel? = null,
    @SerialName("image_url") val imageUrl: String? = null,
    @SerialName("is_favorite") val isFavorite: Boolean = false
)

@Serializable
data class ExtractedRecipeApiModel(
    @SerialName("is_recipe") val isRecipe: Boolean = true,
    val title: String,
    val description: String,
    val servings: Int? = null,
    @SerialName("total_time_min") val totalTimeMinutes: Int? = null,
    val difficulty: String? = null,
    @SerialName("meal_type") val mealType: RecipeMealType? = null,
    val cuisine: String? = null,
    @SerialName("fridge_days") val fridgeDays: Int? = null,
    val freezable: Boolean? = null,
    val ingredients: List<IngredientApiModel> = emptyList(),
    val steps: List<StepApiModel> = emptyList(),
    val confidence: Double = 1.0,
    val notes: String? = null
)

@Serializable
enum class RecipeMealType {
    @SerialName("petit_dejeuner") BREAKFAST,
    @SerialName("entree") STARTER,
    @SerialName("plat") MAIN_COURSE,
    @SerialName("accompagnement") SIDE_DISH,
    @SerialName("dessert") DESSERT,
    @SerialName("encas") SNACK,
    @SerialName("boisson") DRINK,
    @SerialName("sauce") SAUCE
}

@Serializable
data class StepApiModel(
    val index: Int,
    val text: String,
    @SerialName("duration_min") val durationMinutes: Int,
    val attention: StepAttention = StepAttention.ACTIVE,
    val resources: List<StepResource> = emptyList(),
    @SerialName("oven_temp_c") val ovenTemperatureCelsius: Int? = null,
    val tip: String? = null,
    @SerialName("timestamp_sec") val timestampSeconds: Int? = null
)

@Serializable
enum class StepAttention {
    @SerialName("active") ACTIVE,
    @SerialName("passive") PASSIVE
}

@Serializable
enum class StepResource {
    @SerialName("four") OVEN,
    @SerialName("feu") STOVE,
    @SerialName("micro_ondes") MICROWAVE,
    @SerialName("mixeur") BLENDER,
    @SerialName("frigo") FRIDGE,
    @SerialName("plan_de_travail") COUNTERTOP
}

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
    @SerialName("fat_g") val fatGrams: Double,
    @SerialName("sugar_g") val sugarGrams: Double? = null,
    @SerialName("saturated_fat_g") val saturatedFatGrams: Double? = null,
    @SerialName("fiber_g") val fiberGrams: Double? = null,
    @SerialName("salt_g") val saltGrams: Double? = null
)
