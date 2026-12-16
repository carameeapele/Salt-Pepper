package com.example.saltpepper.data.menu.repository

import com.example.saltpepper.core.common.model.MealSlot
import com.example.saltpepper.data.menu.model.Menu

interface MenuRepository {
    suspend fun getMenu(week: String): Result<Menu?>
    suspend fun generateMenu(week: String): Result<Menu>
    suspend fun setItemLocked(week: String, slot: MealSlot, locked: Boolean): Result<Menu>
}
