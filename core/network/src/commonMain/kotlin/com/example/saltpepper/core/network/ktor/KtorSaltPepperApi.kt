package com.example.saltpepper.core.network.ktor

import com.example.saltpepper.core.network.BackendRequestException
import com.example.saltpepper.core.network.SaltPepperApi
import com.example.saltpepper.core.network.model.MenuApiModel
import com.example.saltpepper.core.network.model.MenuItemApiModel
import com.example.saltpepper.core.network.model.ProfileApiModel
import com.example.saltpepper.core.network.model.RecipeApiModel
import com.example.saltpepper.core.network.model.RecipeDetailsApiModel
import com.example.saltpepper.core.network.model.ShoppingItemApiModel
import com.example.saltpepper.core.network.model.ShoppingListApiModel
import com.example.saltpepper.core.network.model.UserApiModel
import com.example.saltpepper.core.session.SessionCredentials
import com.example.saltpepper.core.session.SessionManager
import com.example.saltpepper.core.session.SessionUser
import io.ktor.client.HttpClient
import io.ktor.client.request.HttpRequestBuilder
import io.ktor.client.request.delete
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.request.patch
import io.ktor.client.request.post
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.URLBuilder
import io.ktor.http.appendPathSegments
import io.ktor.http.contentType
import io.ktor.http.parseServerSetCookieHeader
import io.ktor.http.takeFrom
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.decodeFromJsonElement
import kotlinx.serialization.json.doubleOrNull
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.put
import kotlin.time.Clock

class KtorSaltPepperApi(
    private val httpClient: HttpClient,
    config: ApiConfig = ApiConfig(),
    private val session: SessionManager = SessionManager(),
    private val nowMillis: () -> Long = { Clock.System.now().toEpochMilliseconds() }
) : SaltPepperApi {
    private val apiUrl = config.baseUrl.trimEnd('/')
    private val json = Json { ignoreUnknownKeys = true }

    override suspend fun requestEmailCode(email: String) {
        authRequest("email/start", buildJsonObject { put("email", email) })
    }

    override suspend fun register(email: String, password: String) {
        authRequest("register", buildJsonObject {
            put("email", email)
            put("password", password)
        })
    }

    override suspend fun verifyEmailCode(email: String, code: String): UserApiModel =
        verify("email/verify", email, code)

    override suspend fun verifyRegistrationCode(email: String, code: String): UserApiModel =
        verify("register/verify", email, code)

    private suspend fun verify(endpoint: String, email: String, code: String): UserApiModel =
        session.withSession {
            withContext(NonCancellable) {
                session.accept(readCredentials(authRequest(endpoint, buildJsonObject {
                    put("email", email)
                    put("code", code)
                }))).asApiModel()
            }
        }

    override suspend fun restoreSession(): UserApiModel? = session.withSession {
        try {
            session.restore { readCredentials(authRequest("refresh")) }?.asApiModel()
        } catch (error: BackendRequestException) {
            if (error.status == 401) {
                session.clear()
                null
            } else {
                throw error
            }
        }
    }

    override suspend fun logout() = session.withSession {
        try {
            if (session.refreshToken() != null) authRequest("logout")
        } finally {
            session.clear()
        }
        Unit
    }

    override suspend fun getProfile(): ProfileApiModel = authenticated {
        val profile = readJsonResponse(httpClient.get("$apiUrl/me") { authorize() }) as? JsonObject
            ?: error("The backend returned an invalid profile")
        ProfileApiModel(
            displayName = profile.stringValue("display_name"),
            email = requireNotNull(profile.stringValue("email")) { "The backend returned no user email" },
            createdAt = requireNotNull(profile.stringValue("created_at")) {
                "The backend returned no membership date"
            },
            hasPassword = (profile["has_password"] as? JsonPrimitive)?.booleanOrNull ?: false
        )
    }

    override suspend fun updateDisplayName(displayName: String): Unit = authenticated {
        readJsonResponse(httpClient.patch("$apiUrl/me") {
            authorize()
            jsonBody(buildJsonObject { put("display_name", displayName) })
        })
        Unit
    }

    override suspend fun requestPasswordCode(): Unit = authenticated {
        authenticatedPost("me/password/code")
    }

    override suspend fun changePassword(
        password: String,
        currentPassword: String?,
        code: String?
    ): Unit = authenticated {
        withContext(NonCancellable) {
            val response = readJsonResponse(httpClient.put("$apiUrl/me/password") {
                authorize()
                session.refreshToken()?.let { headers.append(HttpHeaders.Cookie, "sp_refresh=$it") }
                jsonBody(buildJsonObject {
                    put("password", password)
                    currentPassword?.let { put("current_password", it) }
                    code?.let { put("code", it) }
                })
            })
            session.accept(readCredentials(response))
        }
        Unit
    }

    override suspend fun requestAccountDeletionCode(): Unit = authenticated {
        authenticatedPost("me/delete/code")
    }

    override suspend fun deleteAccount(code: String, deleteCreatedRecipes: Boolean): Unit = authenticated {
        withContext(NonCancellable) {
            authenticatedPost("me/delete", buildJsonObject {
                put("code", code)
                put("delete_created_recipes", deleteCreatedRecipes)
            })
            session.clear()
        }
    }

    override suspend fun getMyRecipes(): List<RecipeApiModel> = recipes("recipes")

    override suspend fun getExploreRecipes(): List<RecipeApiModel> = recipes("recipes/explore")

    override suspend fun getFavoriteRecipes(): List<RecipeApiModel> = recipes("recipes/favorites")

    override suspend fun getRecipe(recipeId: String): RecipeDetailsApiModel = authenticated {
        require(recipeId.isNotBlank()) { "A recipe ID is required" }
        val response = readJsonResponse(httpClient.get("$apiUrl/recipes") {
            url { appendPathSegments(recipeId, encodeSlash = true) }
            authorize()
        })
        val details = json.decodeFromJsonElement<RecipeDetailsApiModel>(
            requireNotNull(response) { "The backend returned no recipe details" }
        )
        details.copy(
            imageUrl = details.imageUrl?.takeIf { it.isNotBlank() }?.let {
                URLBuilder("$apiUrl/").takeFrom(it).buildString()
            }
        )
    }

    override suspend fun setRecipeFavorite(recipeId: String, favorite: Boolean): Unit = authenticated {
        require(recipeId.isNotBlank()) { "A recipe ID is required" }
        val url = "$apiUrl/recipes"
        val request: HttpRequestBuilder.() -> Unit = {
            url { appendPathSegments(recipeId, "favorite", encodeSlash = true) }
            authorize()
        }
        readJsonResponse(
            if (favorite) httpClient.put(url, request) else httpClient.delete(url, request)
        )
        Unit
    }

    override suspend fun getMenu(week: String): MenuApiModel? = authenticated {
        val response = readJsonResponse(httpClient.get("$apiUrl/menu") {
            authorize()
            parameter("week", week)
        })
        if (response == JsonNull) null else readMenu(response)
    }

    override suspend fun generateMenu(week: String, refresh: Boolean): MenuApiModel = authenticated {
        readMenu(readJsonResponse(httpClient.post("$apiUrl/menu/generate") {
            authorize()
            parameter("week", week)
            parameter("refresh", refresh)
        }))
    }

    override suspend fun setMenuItemLocked(
        week: String,
        slot: String,
        locked: Boolean
    ): MenuApiModel = authenticated {
        readMenu(readJsonResponse(httpClient.patch("$apiUrl/menu/items") {
            url { appendPathSegments(slot) }
            authorize()
            parameter("week", week)
            jsonBody(buildJsonObject { put("locked", locked) })
        }))
    }

    override suspend fun getShoppingList(week: String): ShoppingListApiModel = authenticated {
        val list = readJsonResponse(httpClient.get("$apiUrl/menu/shopping") {
            authorize()
            parameter("week", week)
        }) as? JsonObject ?: error("The backend returned an invalid shopping list")
        val items = list["items"] as? JsonArray ?: error("The backend returned no shopping items")
        ShoppingListApiModel(
            weekStart = requireNotNull(list.stringValue("week_start")) { "The backend returned no shopping week" },
            items = items.map(::readShoppingItem),
            storeChain = list.stringValue("store_chain"),
            totalEur = (list["total_eur"] as? JsonPrimitive)?.doubleOrNull
        )
    }

    override suspend fun markShoppingItem(
        week: String,
        key: String,
        checked: Boolean?,
        have: Boolean?
    ): ShoppingItemApiModel = authenticated {
        readShoppingItem(readJsonResponse(httpClient.patch("$apiUrl/menu/shopping") {
            url { appendPathSegments(key) }
            authorize()
            parameter("week", week)
            jsonBody(buildJsonObject {
                checked?.let { put("checked", it) }
                have?.let { put("have", it) }
            })
        }))
    }

    override suspend fun sendShoppingList(week: String) {
        authenticated {
            readJsonResponse(httpClient.post("$apiUrl/menu/shopping/send") {
                authorize()
                parameter("week", week)
            })
        }
    }

    private fun readShoppingItem(element: JsonElement?): ShoppingItemApiModel {
        val item = element as? JsonObject ?: error("The backend returned an invalid shopping item")
        return ShoppingItemApiModel(
            key = requireNotNull(item.stringValue("key")) { "The backend returned no shopping item key" },
            name = requireNotNull(item.stringValue("name")) { "The backend returned no shopping item name" },
            aisle = item.stringValue("aisle").orEmpty(),
            quantity = (item["quantity"] as? JsonPrimitive)?.doubleOrNull,
            unit = item.stringValue("unit"),
            recipes = (item["recipes"] as? JsonArray)?.mapNotNull { (it as? JsonPrimitive)?.content }.orEmpty(),
            checked = (item["checked"] as? JsonPrimitive)?.booleanOrNull ?: false,
            have = (item["have"] as? JsonPrimitive)?.booleanOrNull ?: false,
            priceEur = (item["price_eur"] as? JsonPrimitive)?.doubleOrNull
        )
    }

    private fun readMenu(element: JsonElement?): MenuApiModel {
        val menu = element as? JsonObject ?: error("The backend returned an invalid menu")
        val items = menu["items"] as? JsonArray ?: error("The backend returned no menu items")
        return MenuApiModel(
            weekStart = requireNotNull(menu.stringValue("week_start")) { "The backend returned no menu week" },
            householdCompleted = requireNotNull(
                (menu["household_completed"] as? JsonPrimitive)?.booleanOrNull
            ) { "The backend returned no household completion status" },
            items = items.map { element ->
                val item = element as? JsonObject ?: error("The backend returned an invalid menu item")
                MenuItemApiModel(
                    slot = requireNotNull(item.stringValue("slot")) { "The backend returned no meal slot" },
                    recipe = item["recipe"].let {
                        requireNotNull(it) { "The backend returned no meal recipe field" }
                        if (it == JsonNull) null else readRecipe(it)
                    },
                    side = item["side"]?.takeUnless { it == JsonNull }?.let(::readRecipe),
                    portion = item["portion"]?.let {
                        requireNotNull((it as? JsonPrimitive)?.doubleOrNull) {
                            "The backend returned an invalid meal portion"
                        }
                    } ?: 1.0,
                    servings = requireNotNull((item["servings"] as? JsonPrimitive)?.intOrNull) {
                        "The backend returned no meal servings"
                    },
                    locked = requireNotNull((item["locked"] as? JsonPrimitive)?.booleanOrNull) {
                        "The backend returned no meal lock status"
                    }
                )
            }
        )
    }

    private suspend fun recipes(endpoint: String): List<RecipeApiModel> = authenticated {
        val recipes = readJsonResponse(httpClient.get("$apiUrl/$endpoint") { authorize() }) as? JsonArray
            ?: error("The backend returned an invalid recipe list")
        recipes.map(::readRecipe)
    }

    private fun readRecipe(element: JsonElement): RecipeApiModel {
        val recipe = element as? JsonObject ?: error("The backend returned an invalid recipe")
        return RecipeApiModel(
            id = requireNotNull(recipe.stringValue("id")) { "The backend returned no recipe ID" },
            title = requireNotNull(recipe.stringValue("title")) { "The backend returned no recipe title" },
            totalTimeMinutes = (recipe["total_time_min"] as? JsonPrimitive)?.intOrNull,
            imageUrl = recipe.stringValue("image_url")?.takeIf { it.isNotBlank() }?.let {
                URLBuilder("$apiUrl/").takeFrom(it).buildString()
            },
            caloriesPerServing = (recipe["kcal_per_serving"] as? JsonPrimitive)?.doubleOrNull,
            sourceAuthor = recipe.stringValue("source_author"),
            isFavorite = (recipe["is_favorite"] as? JsonPrimitive)?.booleanOrNull ?: false
        )
    }

    private suspend fun <T> authenticated(block: suspend () -> T): T = session.withSession {
        try {
            session.refreshIfNeeded { readCredentials(authRequest("refresh")) }
            requireNotNull(session.accessToken) { "No authenticated session is available" }
            block()
        } catch (error: BackendRequestException) {
            if (error.status == 401) session.clear()
            throw error
        }
    }

    private suspend fun authenticatedPost(endpoint: String, payload: JsonObject? = null) {
        readJsonResponse(httpClient.post("$apiUrl/$endpoint") {
            authorize()
            payload?.let { jsonBody(it) }
        })
    }

    private fun HttpRequestBuilder.authorize() {
        val token = requireNotNull(session.accessToken) { "No authenticated session is available" }
        headers.append(HttpHeaders.Authorization, "Bearer $token")
    }

    private fun HttpRequestBuilder.jsonBody(payload: JsonObject) {
        contentType(ContentType.Application.Json)
        setBody(payload.toString())
    }

    private suspend fun authRequest(endpoint: String, payload: JsonObject? = null): JsonElement? {
        val response = httpClient.post("$apiUrl/auth/$endpoint") {
            session.refreshToken()?.let { headers.append(HttpHeaders.Cookie, "sp_refresh=$it") }
            payload?.let { jsonBody(it) }
        }
        return readJsonResponse(response)
    }

    private fun readCredentials(body: JsonElement?): SessionCredentials {
        val response = body as? JsonObject ?: error("The backend returned no access token")
        val data = response["data"] as? JsonObject
        val profile = response["user"] as? JsonObject
            ?: data?.get("user") as? JsonObject
            ?: response.takeIf { it.stringValue("email") != null }
            ?: data?.takeIf { it.stringValue("email") != null }
        val token = response.stringValue("access_token")
            ?: response.stringValue("token")
            ?: response.stringValue("access")
            ?: data?.stringValue("access_token")
            ?: data?.stringValue("token")
        require(!token.isNullOrBlank()) { "The backend returned no access token" }
        return SessionCredentials(
            user = SessionUser(
                id = requireNotNull(profile?.stringValue("id")) { "The backend returned no user ID" },
                email = requireNotNull(profile.stringValue("email")) { "The backend returned no user email" }
            ),
            accessToken = token,
            expiresInSeconds = (response["expires_in"] as? JsonPrimitive)?.content?.toLongOrNull() ?: 0L
        )
    }

    private suspend fun readJsonResponse(response: HttpResponse): JsonElement? {
        if (response.status.value in 200..299) {
            response.headers.getAll(HttpHeaders.SetCookie)?.forEach { header ->
                val cookie = parseServerSetCookieHeader(header)
                if (cookie.name == "sp_refresh") {
                    val now = nowMillis()
                    val expiresAt = cookie.maxAge?.let { now + it.toLong() * 1000 }
                        ?: cookie.expires?.timestamp
                        ?: (now + 14L * 24 * 60 * 60 * 1000)
                    session.saveRefreshToken(cookie.value, expiresAt)
                }
            }
        }
        val body = response.bodyAsText()
        val parsed = try {
            Json.parseToJsonElement(body)
        } catch (error: SerializationException) {
            if (response.status.value in 200..299 && body.isNotBlank()) throw error
            null
        }
        if (response.status.value !in 200..299) {
            val errorBody = parsed as? JsonObject
            val message = errorBody?.get("error")?.errorMessage()
                ?: errorBody?.get("detail")?.errorMessage()
                ?: errorBody?.entries?.joinToString("\n") { (field, value) ->
                    "$field: ${value.errorMessage()}"
                }?.takeIf { it.isNotBlank() }
                ?: "Backend request failed (HTTP ${response.status.value})"
            throw BackendRequestException(response.status.value, message)
        }
        return parsed
    }

    private fun SessionUser.asApiModel() = UserApiModel(id, email)

    private fun JsonObject.stringValue(name: String): String? =
        (get(name) as? JsonPrimitive)?.takeIf { it.isString }?.content?.takeIf { it.isNotBlank() }

    private fun JsonElement.errorMessage(): String = when (this) {
        is JsonPrimitive -> content
        is JsonArray -> joinToString("; ") { it.errorMessage() }
        else -> toString()
    }
}
