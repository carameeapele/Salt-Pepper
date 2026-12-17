package com.example.saltpepper.data.recipe

import com.example.saltpepper.core.network.BackendRequestException
import com.example.saltpepper.core.network.ktor.KtorSaltPepperApi
import com.example.saltpepper.data.recipe.datasource.RecipeRemoteDataSource
import com.example.saltpepper.data.recipe.repository.RecipeRepository
import com.example.saltpepper.data.recipe.repository.RecipeRepositoryImpl
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertIs
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class RecipeDetailsRequestsTest {
    private val id = "550e8400-e29b-41d4-a716-446655440000"
    private val details = """
        {
          "id":"$id","visibility":"public","is_owner":false,
          "source":null,"created_at":"2026-12-15T12:00:00Z",
          "image_url":"https://images.example.test/carrots.jpg",
          "recipe":{
            "is_recipe":true,"title":"Roasted carrots","description":"An easy side",
            "servings":2,"total_time_min":30,"difficulty":"facile","cuisine":"francaise",
            "ingredients":[{"raw_text":"300 g carrots","name":"carrots","name_en":"carrots",
              "quantity":300,"unit":"g","preparation":"sliced"}],
            "steps":[
              {"index":2,"text":"Roast","duration_min":25,"attention":"passive",
                "oven_temp_c":180,"tip":"Turn halfway through"},
              {"index":1,"text":"Slice carrots","duration_min":5,"attention":"active"}
            ],
            "notes":"Serve warm","confidence":1.0
          },
          "nutrition":{
            "source":"ciqual","servings":2,"coverage":0.8,
            "per_serving":{"kcal":130.5,"protein_g":2.1,"carbs_g":15.0,"sugar_g":4.5,"fat_g":7.0,"saturated_fat_g":3.0,"fiber_g":0.2,"salt_g":0.5},
            "total":{},"counted":["carrots"],"estimated":[],"missing":["spice"]
          }
        }
    """.trimIndent()

    @Test
    fun authenticatedGetMapsTheNestedRecipeAndOrdersSteps() = runTest {
        withRepository { repository ->
            val recipe = repository.getRecipe(id).getOrThrow()
            assertEquals(id, recipe.id)
            assertEquals("https://images.example.test/carrots.jpg", recipe.imageUrl)
            assertEquals("Roasted carrots", recipe.title)
            assertEquals("An easy side", recipe.description)
            assertEquals(2, recipe.servings)
            assertEquals(30, recipe.totalTimeMinutes)
            assertEquals("facile", recipe.difficulty)
            assertEquals("francaise", recipe.cuisine)
            assertEquals(listOf("300 g carrots"), recipe.ingredients.map { it.rawText })
            assertEquals(listOf(1, 2), recipe.steps.map { it.index })
            assertEquals("Slice carrots", recipe.steps.first().text)
            assertEquals(5, recipe.steps.first().durationMinutes)
            assertNull(recipe.steps.first().tip)
            assertEquals(180, recipe.steps.last().ovenTemperatureCelsius)
            assertEquals("Turn halfway through", recipe.steps.last().tip)
            assertEquals("Serve warm", recipe.notes)
            val nutrition = assertNotNull(recipe.nutrition)
            assertEquals(130.5, nutrition.calories)
            assertEquals(2.1, nutrition.proteinGrams)
            assertEquals(15.0, nutrition.carbsGrams)
            assertEquals(7.0, nutrition.fatGrams)
            assertEquals(4.5, nutrition.sugarGrams)
            assertEquals(3.0, nutrition.saturatedFatGrams)
            assertEquals(0.2, nutrition.fiberGrams)
            assertEquals(0.5, nutrition.saltGrams)
            assertTrue(nutrition.isPartial)
        }
    }

    @Test
    fun nullableFieldsAndOmittedOptionalCollectionsAreSupported() = runTest {
        withRepository("""{"id":"$id","recipe":{"title":"Soup","description":""},
            "nutrition":null}""") { repository ->
            val recipe = repository.getRecipe(id).getOrThrow()
            assertEquals("Soup", recipe.title)
            assertEquals("", recipe.description)
            assertNull(recipe.servings)
            assertNull(recipe.totalTimeMinutes)
            assertNull(recipe.nutrition)
            assertNull(recipe.notes)
            assertNull(recipe.imageUrl)
            assertTrue(recipe.ingredients.isEmpty())
            assertTrue(recipe.steps.isEmpty())
        }
    }

    @Test
    fun relativeImagePathsAreResolvedAndMissingImagesRemainOptional() = runTest {
        for ((image, expected) in listOf(
            "\"/api/photos/carrot\"" to "https://getsaltpepper.fr/api/photos/carrot",
            "\"photos/carrot\"" to "https://getsaltpepper.fr/api/photos/carrot",
            "null" to null,
            "\"\"" to null,
            "\"   \"" to null
        )) {
            withRepository(
                details.replace("\"https://images.example.test/carrots.jpg\"", image)
            ) {
                assertEquals(expected, it.getRecipe(id).getOrThrow().imageUrl)
            }
        }
    }

    @Test
    fun backendErrorsAndMalformedDetailsRemainFailures() = runTest {
        for (status in listOf(401, 403, 404, 422, 500)) {
            withRepository("""{"detail":"Recipe unavailable"}""", HttpStatusCode.fromValue(status)) {
                val error = assertIs<BackendRequestException>(it.getRecipe(id).exceptionOrNull())
                assertEquals(status, error.status)
                assertEquals("Recipe unavailable", error.message)
            }
        }
        for (body in listOf(
            "", "null", "[]", "{}", """{"id":"$id","title":"Not a detail response"}""",
            """{"id":"$id","recipe":{"title":"Soup"}}""",
            details.replace("\"duration_min\":25", "\"duration_min\":\"invalid\""),
            details.replace("\"raw_text\":\"300 g carrots\"", "\"raw_text\":null")
        )) {
            withRepository(body) { assertTrue(it.getRecipe(id).isFailure, body) }
        }
    }

    @Test
    fun cancellationPropagatesInsteadOfBecomingARepositoryFailure() = runTest {
        withRepository(cancel = true) { repository ->
            assertFailsWith<CancellationException> { repository.getRecipe(id) }
        }
    }

    private suspend fun withRepository(
        body: String = details,
        status: HttpStatusCode = HttpStatusCode.OK,
        cancel: Boolean = false,
        block: suspend (RecipeRepository) -> Unit
    ) {
        val http = HttpClient(MockEngine { request ->
            if (request.url.encodedPath == "/api/auth/email/verify") {
                respond("""{"access_token":"synthetic-access","expires_in":3600,
                    "user":{"id":"1","email":"user@example.test"}}""")
            } else {
                assertEquals("/api/recipes/$id", request.url.encodedPath)
                assertEquals(HttpMethod.Get, request.method)
                assertEquals("Bearer synthetic-access", request.headers[HttpHeaders.Authorization])
                if (cancel) throw CancellationException("Recipe cancelled")
                respond(body, status)
            }
        })
        try {
            val api = KtorSaltPepperApi(http)
            api.verifyEmailCode("user@example.test", "123456")
            block(RecipeRepositoryImpl(RecipeRemoteDataSource(api)))
        } finally {
            http.close()
        }
    }
}
