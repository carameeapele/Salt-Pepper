package com.example.saltpepper.profile.model

enum class WeekdayCookingTime(val minutes: Int?) {
    FIFTEEN(15),
    THIRTY(30),
    FORTY_FIVE(45),
    SIXTY(60),
    NO_LIMIT(null)
}

enum class WeeklyBudget(val euros: Int?) {
    FORTY(40),
    SIXTY(60),
    EIGHTY(80),
    HUNDRED(100),
    NO_BUDGET(null),
    OTHER(null)
}
