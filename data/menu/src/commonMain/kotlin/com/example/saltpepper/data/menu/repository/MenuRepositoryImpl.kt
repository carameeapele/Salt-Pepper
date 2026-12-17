package com.example.saltpepper.data.menu.repository

import com.example.saltpepper.core.common.model.MealSlot
import com.example.saltpepper.core.network.model.MenuApiModel
import com.example.saltpepper.core.network.model.RecipeApiModel
import com.example.saltpepper.core.network.model.ShoppingItemApiModel
import com.example.saltpepper.core.network.model.ShoppingListApiModel
import com.example.saltpepper.data.menu.datasource.MenuRemoteDataSource
import com.example.saltpepper.data.menu.model.Menu
import com.example.saltpepper.data.menu.model.MenuItem
import com.example.saltpepper.data.menu.model.ShoppingItem
import com.example.saltpepper.data.menu.model.ShoppingList
import com.example.saltpepper.data.recipe.model.Recipe
import kotlinx.coroutines.CancellationException

class MenuRepositoryImpl(private val remoteDataSource: MenuRemoteDataSource) : MenuRepository {
    override suspend fun getMenu(week: String): Result<Menu?> =
        request { remoteDataSource.getMenu(week)?.toDomain() }

    override suspend fun generateMenu(week: String): Result<Menu> =
        request { remoteDataSource.generateMenu(week).toDomain() }

    override suspend fun setItemLocked(week: String, slot: MealSlot, locked: Boolean): Result<Menu> =
        request { remoteDataSource.setItemLocked(week, slot.apiValue, locked).toDomain() }

    override suspend fun getShoppingList(week: String): Result<ShoppingList> =
        request { remoteDataSource.getShoppingList(week).toDomain() }

    override suspend fun markShoppingItem(
        week: String,
        key: String,
        checked: Boolean?,
        have: Boolean?
    ): Result<ShoppingItem> =
        request { remoteDataSource.markShoppingItem(week, key, checked, have).toDomain() }

    override suspend fun sendShoppingList(week: String): Result<Unit> =
        request { remoteDataSource.sendShoppingList(week) }

    private suspend fun <T> request(block: suspend () -> T): Result<T> = try {
        Result.success(block())
    } catch (error: CancellationException) {
        throw error
    } catch (error: Exception) {
        Result.failure(error)
    }

    private fun MenuApiModel.toDomain() = Menu(
        weekStart = weekStart,
        householdCompleted = householdCompleted,
        items = items.map {
            MenuItem(
                slot = requireNotNull(MealSlot.fromApiValue(it.slot)) {
                    "The backend returned an invalid meal slot: ${it.slot}"
                },
                recipe = it.recipe?.toDomain(),
                side = it.side?.toDomain(),
                portion = it.portion,
                servings = it.servings,
                locked = it.locked
            )
        }
    )

    private fun ShoppingListApiModel.toDomain() =
        ShoppingList(weekStart, items.map { it.toDomain() }, storeChain, totalEur)

    private fun ShoppingItemApiModel.toDomain() =
        ShoppingItem(key, name, aisle, quantity, unit, recipes, checked, have, priceEur)

    private fun RecipeApiModel.toDomain() = Recipe(id, title, totalTimeMinutes, imageUrl, caloriesPerServing, sourceAuthor, isFavorite)
}
