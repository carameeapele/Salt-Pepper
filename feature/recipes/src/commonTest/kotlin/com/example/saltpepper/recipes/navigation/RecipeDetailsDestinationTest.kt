package com.example.saltpepper.recipes.navigation

import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals

class RecipeDetailsDestinationTest {
    @Test
    fun detailRoutePreservesTheSelectedRecipeId() {
        val route = RecipesDestinations.Details("550e8400-e29b-41d4-a716-446655440000")
        assertEquals(
            route,
            Json.decodeFromString<RecipesDestinations.Details>(Json.encodeToString(route))
        )
    }
}
