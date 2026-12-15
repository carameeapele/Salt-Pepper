package com.example.saltpepper.menu.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.example.saltpepper.menu.screen.MenuScreen

fun NavGraphBuilder.menuNavigation(
    onEditMenuPlan: () -> Unit,
    onRecipeClick: (String) -> Unit
) {
    composable<MenuDestinations.Menu> {
        MenuScreen(onEditMenuPlan = onEditMenuPlan, onRecipeClick = onRecipeClick)
    }
}