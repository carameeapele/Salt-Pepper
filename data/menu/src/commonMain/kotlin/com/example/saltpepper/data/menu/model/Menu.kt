package com.example.saltpepper.data.menu.model

data class Menu(
    val weekStart: String,
    val items: List<MenuItem>,
    val householdCompleted: Boolean
) {
    val isEmpty: Boolean get() = items.none { it.recipe != null || it.side != null }
}
