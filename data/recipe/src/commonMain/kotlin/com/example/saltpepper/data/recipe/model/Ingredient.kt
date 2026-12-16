package com.example.saltpepper.data.recipe.model

import com.example.saltpepper.core.common.model.MeasuringUnit

data class Ingredient(
    val rawText: String,
    val name: String,
    val nameEn: String,
    val quantity: Double?,
    val unit: MeasuringUnit?,
    val preparation: String?,
    val isOptional: Boolean
)
