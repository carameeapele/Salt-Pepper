package com.example.saltpepper.data.menu

import com.example.saltpepper.core.common.model.MealSlot
import com.example.saltpepper.core.common.model.MealType
import com.example.saltpepper.core.common.model.WeekDay
import com.example.saltpepper.core.network.ktor.KtorSaltPepperApi
import com.example.saltpepper.core.session.SessionCredentials
import com.example.saltpepper.core.session.SessionManager
import com.example.saltpepper.core.session.SessionUser
import com.example.saltpepper.data.menu.datasource.MenuRemoteDataSource
import com.example.saltpepper.data.menu.repository.MenuRepositoryImpl
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.http.HttpMethod
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull

class MenuRepositoryTest {
    private val week = "2026-12-14"
    private val slot = MealSlot(WeekDay.MONDAY, MealType.LUNCH)

    @Test
    fun allMenuResponsesMapSlotsAndKeepRequestsSerializeThem() = runTest {
        val requests = mutableListOf<Pair<HttpMethod, String>>()
        val http = HttpClient(MockEngine { request ->
            requests += request.method to request.url.encodedPath
            assertEquals(week, request.url.parameters["week"])
            respond(menuBody("lun_midi"))
        })
        try {
            val repository = repository(http)
            val menus = listOf(
                requireNotNull(repository.getMenu(week).getOrThrow()),
                repository.generateMenu(week).getOrThrow(),
                repository.setItemLocked(week, slot, true).getOrThrow()
            )
            menus.forEach {
                assertEquals(slot, it.items.single().slot)
                assertEquals(WeekDay.MONDAY, it.items.single().slot.day)
                assertEquals(MealType.LUNCH, it.items.single().slot.meal)
                assertEquals("Soup", it.items.single().recipe?.title)
            }
            assertEquals(listOf(
                HttpMethod.Get to "/api/menu",
                HttpMethod.Post to "/api/menu/generate",
                HttpMethod.Patch to "/api/menu/items/lun_midi"
            ), requests)
        } finally {
            http.close()
        }
    }

    @Test
    fun invalidSlotsFailAllMappingPaths() = runTest {
        val http = HttpClient(MockEngine { respond(menuBody("unknown_slot")) })
        try {
            val repository = repository(http)
            val results = listOf(
                repository.getMenu(week),
                repository.generateMenu(week),
                repository.setItemLocked(week, slot, true)
            )
            results.forEach {
                val error = assertIs<IllegalArgumentException>(it.exceptionOrNull())
                assertEquals("The backend returned an invalid meal slot: unknown_slot", error.message)
            }
        } finally {
            http.close()
        }
    }

    @Test
    fun missingMenuRemainsNull() = runTest {
        val http = HttpClient(MockEngine { respond("null") })
        try {
            assertNull(repository(http).getMenu(week).getOrThrow())
        } finally {
            http.close()
        }
    }

    private fun repository(http: HttpClient): MenuRepositoryImpl {
        val session = SessionManager(nowMillis = { 0L })
        session.accept(SessionCredentials(SessionUser("1", "user@example.test"), "access", 3600))
        return MenuRepositoryImpl(MenuRemoteDataSource(KtorSaltPepperApi(http, session = session)))
    }

    private fun menuBody(slot: String) = """
        {"week_start":"$week","household_completed":true,"items":[
          {"slot":"$slot","recipe":{"id":"1","title":"Soup","total_time_min":20},
           "servings":2,"locked":true,"reasons":[]}
        ]}
    """.trimIndent()
}
