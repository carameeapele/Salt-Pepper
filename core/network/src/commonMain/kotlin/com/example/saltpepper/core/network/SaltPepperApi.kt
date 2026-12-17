package com.example.saltpepper.core.network

import com.example.saltpepper.core.network.model.MenuApiModel
import com.example.saltpepper.core.network.model.ProfileApiModel
import com.example.saltpepper.core.network.model.RecipeApiModel
import com.example.saltpepper.core.network.model.RecipeDetailsApiModel
import com.example.saltpepper.core.network.model.ShoppingItemApiModel
import com.example.saltpepper.core.network.model.ShoppingListApiModel
import com.example.saltpepper.core.network.model.UserApiModel

interface SaltPepperApi {
    suspend fun requestEmailCode(email: String)
    suspend fun register(email: String, password: String)
    suspend fun verifyEmailCode(email: String, code: String): UserApiModel
    suspend fun verifyRegistrationCode(email: String, code: String): UserApiModel
    suspend fun restoreSession(): UserApiModel?
    suspend fun logout()
    suspend fun getProfile(): ProfileApiModel
    suspend fun updateDisplayName(displayName: String)
    suspend fun requestPasswordCode()
    suspend fun changePassword(password: String, currentPassword: String?, code: String?)
    suspend fun requestAccountDeletionCode()
    suspend fun deleteAccount(code: String, deleteCreatedRecipes: Boolean)
    suspend fun getMyRecipes(): List<RecipeApiModel>
    suspend fun getExploreRecipes(): List<RecipeApiModel>
    suspend fun getFavoriteRecipes(): List<RecipeApiModel>
    suspend fun getRecipe(recipeId: String): RecipeDetailsApiModel
    suspend fun setRecipeFavorite(recipeId: String, favorite: Boolean)
    suspend fun getMenu(week: String): MenuApiModel?
    suspend fun generateMenu(week: String, refresh: Boolean = true): MenuApiModel
    suspend fun setMenuItemLocked(week: String, slot: String, locked: Boolean): MenuApiModel
    suspend fun getShoppingList(week: String): ShoppingListApiModel
    suspend fun markShoppingItem(week: String, key: String, checked: Boolean?, have: Boolean?): ShoppingItemApiModel
    suspend fun sendShoppingList(week: String)
}
