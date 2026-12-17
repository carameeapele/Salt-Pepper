package com.example.saltpepper.shopping.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.example.saltpepper.shopping.screen.ShoppingScreen

fun NavGraphBuilder.shoppingNavigation() {
    composable<ShoppingDestinations.Shopping> {
        ShoppingScreen()
    }
}