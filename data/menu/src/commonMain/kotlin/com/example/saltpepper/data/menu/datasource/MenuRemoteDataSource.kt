package com.example.saltpepper.data.menu.datasource

import com.example.saltpepper.core.network.SaltPepperApi

class MenuRemoteDataSource(private val api: SaltPepperApi) {
    suspend fun getMenu(week: String) = api.getMenu(week)
    suspend fun generateMenu(week: String) = api.generateMenu(week, refresh = true)
    suspend fun setItemLocked(week: String, slot: String, locked: Boolean) =
        api.setMenuItemLocked(week, slot, locked)
    suspend fun getShoppingList(week: String) = api.getShoppingList(week)
    suspend fun markShoppingItem(week: String, key: String, checked: Boolean?, have: Boolean?) =
        api.markShoppingItem(week, key, checked, have)
    suspend fun sendShoppingList(week: String) = api.sendShoppingList(week)
}
