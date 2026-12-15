package com.example.saltpepper.core.common.model

enum class WeekDay(val apiValue: String) {
    MONDAY("lun"),
    TUESDAY("mar"),
    WEDNESDAY("mer"),
    THURSDAY("jeu"),
    FRIDAY("ven"),
    SATURDAY("sam"),
    SUNDAY("dim");

    val daysFromMonday: Int get() = ordinal
}