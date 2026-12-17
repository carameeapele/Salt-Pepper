package com.example.saltpepper.core.network.model

data class ShoppingListApiModel(
    val weekStart: String,
    val items: List<ShoppingItemApiModel>,
    val storeChain: String?,
    val totalEur: Double?
)

data class ShoppingItemApiModel(
    val key: String,
    val name: String,
    val aisle: String,
    val quantity: Double?,
    val unit: String?,
    val recipes: List<String>,
    val checked: Boolean,
    val have: Boolean,
    val priceEur: Double?
)
