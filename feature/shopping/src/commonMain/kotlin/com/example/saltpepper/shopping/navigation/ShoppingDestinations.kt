package com.example.saltpepper.shopping.navigation

import kotlinx.serialization.Serializable

sealed class ShoppingDestinations {
    @Serializable
    data object Shopping : ShoppingDestinations()
}