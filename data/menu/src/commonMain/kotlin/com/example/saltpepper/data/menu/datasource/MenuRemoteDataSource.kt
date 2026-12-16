package com.example.saltpepper.data.menu.datasource

import com.example.saltpepper.core.network.SaltPepperApi

class MenuRemoteDataSource(private val api: SaltPepperApi) {
    suspend fun getMenu(week: String) = api.getMenu(week)
    suspend fun generateMenu(week: String) = api.generateMenu(week, refresh = true)
    suspend fun setItemLocked(week: String, slot: String, locked: Boolean) =
        api.setMenuItemLocked(week, slot, locked)
}
