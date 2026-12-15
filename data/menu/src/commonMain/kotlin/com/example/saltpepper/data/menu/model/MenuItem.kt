package com.example.saltpepper.data.menu.model

import com.example.saltpepper.core.common.model.MealSlot
import com.example.saltpepper.data.recipe.model.Recipe

data class MenuItem(
    val slot: MealSlot,
    val recipe: Recipe?,
    val side: Recipe?,
    val portion: Double,
    val servings: Int,
    val locked: Boolean
)
