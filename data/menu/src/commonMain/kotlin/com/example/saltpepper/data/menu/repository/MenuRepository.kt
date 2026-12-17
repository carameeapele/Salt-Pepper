package com.example.saltpepper.data.menu.repository

import com.example.saltpepper.core.common.model.MealSlot
import com.example.saltpepper.data.menu.model.Menu
import com.example.saltpepper.data.menu.model.ShoppingItem
import com.example.saltpepper.data.menu.model.ShoppingList

interface MenuRepository {
    suspend fun getMenu(week: String): Result<Menu?>
    suspend fun generateMenu(week: String): Result<Menu>
    suspend fun setItemLocked(week: String, slot: MealSlot, locked: Boolean): Result<Menu>
    suspend fun getShoppingList(week: String): Result<ShoppingList>
    suspend fun markShoppingItem(week: String, key: String, checked: Boolean? = null, have: Boolean? = null): Result<ShoppingItem>
    suspend fun sendShoppingList(week: String): Result<Unit>
}
