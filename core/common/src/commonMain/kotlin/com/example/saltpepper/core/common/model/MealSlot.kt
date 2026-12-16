package com.example.saltpepper.core.common.model

data class MealSlot(
    val day: WeekDay,
    val meal: MealType
) {
    val apiValue: String get() = "${day.apiValue}_${meal.apiValue}"
    val sortOrder: Int get() = day.daysFromMonday * MealType.entries.size + meal.ordinal

    companion object {
        fun fromApiValue(value: String): MealSlot? {
            val day = WeekDay.entries.find { it.apiValue == value.substringBefore('_') } ?: return null
            val meal = MealType.entries.find { it.apiValue == value.substringAfter('_') } ?: return null
            return MealSlot(day, meal)
        }
    }
}
