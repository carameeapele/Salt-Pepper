package com.example.saltpepper.menu.navigation

import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.example.saltpepper.menu.screen.EditMenuScreen
import com.example.saltpepper.menu.screen.MenuScreen
import com.example.saltpepper.menu.viewmodel.MenuViewModel

fun NavGraphBuilder.menuNavigation(
    viewModel: MenuViewModel,
    onEditMenu: () -> Unit,
    onCloseEditMenu: () -> Unit,
    onEditMenuPlan: () -> Unit,
    onRecipeClick: (String) -> Unit
) {
    composable<MenuDestinations.Menu> {
        MenuScreen(
            onEditMenu = onEditMenu,
            onEditMenuPlan = onEditMenuPlan,
            onRecipeClick = onRecipeClick,
            viewModel = viewModel
        )
    }
    composable<MenuDestinations.EditMenu>(
        enterTransition = { slideInVertically(initialOffsetY = { height -> height }) },
        exitTransition = { slideOutVertically(targetOffsetY = { height -> height }) },
        popEnterTransition = { slideInVertically(initialOffsetY = { height -> height }) },
        popExitTransition = { slideOutVertically(targetOffsetY = { height -> height }) }
    ) {
        EditMenuScreen(
            onClose = onCloseEditMenu,
            onRecipeClick = onRecipeClick,
            viewModel = viewModel
        )
    }
}
