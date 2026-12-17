package com.example.saltpepper.core.network

import com.example.saltpepper.core.network.ktor.KtorSaltPepperApi
import com.example.saltpepper.core.session.SessionCredentials
import com.example.saltpepper.core.session.SessionManager
import com.example.saltpepper.core.session.SessionUser
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.request.HttpRequestData
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import io.ktor.http.content.TextContent
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class MenuRequestsTest {
    private val week = "2026-12-14"
    private val menuBody = """
        {
          "week_start":"2026-12-14",
          "household_completed":true,
          "items":[
            {"slot":"lun_midi","recipe":{"id":"1","title":"Soup","total_time_min":20},
             "side":{"id":"2","title":"Salad","total_time_min":10},
             "portion":0.5,"servings":2,"locked":true,"reasons":[]},
            {"slot":"dim_soir","recipe":null,"servings":4,"locked":false,"reasons":[]}
          ]
        }
    """.trimIndent()

    @Test
    fun loadsMissingAndPopulatedMenus() = runTest {
        var calls = 0
        val http = HttpClient(MockEngine { request ->
            assertRequest(request, "/api/menu", HttpMethod.Get)
            calls++
            respond(if (calls == 1) "null" else menuBody)
        })
        try {
            val api = api(http)
            assertNull(api.getMenu(week))
            val menu = requireNotNull(api.getMenu(week))
            assertEquals(week, menu.weekStart)
            assertTrue(menu.householdCompleted)
            val item = menu.items.first()
            assertEquals("Soup", item.recipe?.title)
            assertEquals(20, item.recipe?.totalTimeMinutes)
            assertEquals("Salad", item.side?.title)
            assertEquals(0.5, item.portion)
            assertEquals(2, item.servings)
            assertTrue(item.locked)
            assertNull(menu.items.last().recipe)
            assertNull(menu.items.last().side)
            assertEquals(1.0, menu.items.last().portion)
            assertFalse(menu.items.last().locked)
        } finally {
            http.close()
        }
    }

    @Test
    fun generationSendsRefreshAndKeepCanBeEnabledAndDisabled() = runTest {
        val locks = mutableListOf<String>()
        val http = HttpClient(MockEngine { request ->
            when (request.url.encodedPath) {
                "/api/menu/generate" -> {
                    assertRequest(request, "/api/menu/generate", HttpMethod.Post)
                    assertEquals("true", request.url.parameters["refresh"])
                }
                "/api/menu/items/lun_midi" -> {
                    assertRequest(request, "/api/menu/items/lun_midi", HttpMethod.Patch)
                    val body = Json.parseToJsonElement((request.body as TextContent).text).jsonObject
                    locks += body.getValue("locked").jsonPrimitive.content
                }
                else -> error("Unexpected endpoint: ${request.url}")
            }
            respond(menuBody)
        })
        try {
            val api = api(http)
            assertEquals(week, api.generateMenu(week).weekStart)
            assertTrue(api.setMenuItemLocked(week, "lun_midi", true).items.first().locked)
            api.setMenuItemLocked(week, "lun_midi", false)
            assertEquals(listOf("true", "false"), locks)
        } finally {
            http.close()
        }
    }

    @Test
    fun backendErrorsAreNotTreatedAsEmptyMenus() = runTest {
        val http = HttpClient(MockEngine {
            respond("""{"detail":"Menu unavailable"}""", HttpStatusCode.ServiceUnavailable)
        })
        try {
            val error = assertFailsWith<BackendRequestException> { api(http).getMenu(week) }
            assertEquals(503, error.status)
            assertEquals("Menu unavailable", error.message)
        } finally {
            http.close()
        }
    }

    @Test
    fun invalidResponsesFailRatherThanShowingAnEmptyMenu() = runTest {
        for (body in listOf("", "{}")) {
            val http = HttpClient(MockEngine { respond(body) })
            try {
                assertFailsWith<IllegalStateException> { api(http).getMenu(week) }
            } finally {
                http.close()
            }
        }
        val http = HttpClient(MockEngine {
            respond(menuBody.replace("\"locked\":true", "\"locked\":null"))
        })
        try {
            assertFailsWith<IllegalArgumentException> { api(http).getMenu(week) }
        } finally {
            http.close()
        }
    }

    @Test
    fun shoppingListCanBeLoadedMarkedAndSent() = runTest {
        val item = """{"key":"tomate","name":"Tomate","aisle":"Fruits","quantity":2.0,"unit":null,
            "recipes":["Soup"],"checked":true,"have":false}"""
        var patchBody = ""
        val http = HttpClient(MockEngine { request ->
            when (request.url.encodedPath) {
                "/api/menu/shopping" -> {
                    assertRequest(request, "/api/menu/shopping", HttpMethod.Get)
                    respond("""{"week_start":"2026-12-14","items":[$item],"total_eur":3.5}""")
                }
                "/api/menu/shopping/tomate" -> {
                    assertRequest(request, "/api/menu/shopping/tomate", HttpMethod.Patch)
                    patchBody = (request.body as TextContent).text
                    respond(item)
                }
                "/api/menu/shopping/send" -> {
                    assertRequest(request, "/api/menu/shopping/send", HttpMethod.Post)
                    respond("", HttpStatusCode.Accepted)
                }
                else -> error("Unexpected endpoint: ${request.url}")
            }
        })
        try {
            val api = api(http)
            val list = api.getShoppingList(week)
            assertEquals("Tomate", list.items.single().name)
            assertEquals(3.5, list.totalEur)
            assertTrue(api.markShoppingItem(week, "tomate", true, null).checked)
            assertEquals("""{"checked":true}""", patchBody)
            api.sendShoppingList(week)
        } finally {
            http.close()
        }
    }

    private suspend fun api(http: HttpClient): KtorSaltPepperApi {
        val session = SessionManager(nowMillis = { 0L })
        session.accept(SessionCredentials(SessionUser("1", "user@example.test"), "access", 3600))
        return KtorSaltPepperApi(http, session = session)
    }

    private fun assertRequest(request: HttpRequestData, path: String, method: HttpMethod) {
        assertEquals(path, request.url.encodedPath)
        assertEquals(method, request.method)
        assertEquals(week, request.url.parameters["week"])
        assertEquals("Bearer access", request.headers[HttpHeaders.Authorization])
    }
}
