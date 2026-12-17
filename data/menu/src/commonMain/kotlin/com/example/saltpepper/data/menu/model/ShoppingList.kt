package com.example.saltpepper.data.menu.model

data class ShoppingList(
    val weekStart: String,
    val items: List<ShoppingItem>,
    val storeChain: String? = null,
    val totalEur: Double? = null
)

data class ShoppingItem(
    val key: String,
    val name: String,
    val aisle: String,
    val quantity: Double?,
    val unit: String?,
    val recipes: List<String>,
    val checked: Boolean,
    val have: Boolean,
    val priceEur: Double? = null
)
