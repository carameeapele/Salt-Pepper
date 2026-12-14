package com.example.saltpepper.profile.model

import org.jetbrains.compose.resources.StringResource
import saltpepper.core.ui.generated.resources.Res
import saltpepper.core.ui.generated.resources.household_breakfast
import saltpepper.core.ui.generated.resources.household_dinner
import saltpepper.core.ui.generated.resources.household_friday
import saltpepper.core.ui.generated.resources.household_lunch
import saltpepper.core.ui.generated.resources.household_monday
import saltpepper.core.ui.generated.resources.household_saturday
import saltpepper.core.ui.generated.resources.household_sunday
import saltpepper.core.ui.generated.resources.household_thursday
import saltpepper.core.ui.generated.resources.household_tuesday
import saltpepper.core.ui.generated.resources.household_wednesday

enum class MealDay(val label: StringResource) {
    MONDAY(Res.string.household_monday),
    TUESDAY(Res.string.household_tuesday),
    WEDNESDAY(Res.string.household_wednesday),
    THURSDAY(Res.string.household_thursday),
    FRIDAY(Res.string.household_friday),
    SATURDAY(Res.string.household_saturday),
    SUNDAY(Res.string.household_sunday)
}

enum class MealType(val label: StringResource) {
    BREAKFAST(Res.string.household_breakfast),
    LUNCH(Res.string.household_lunch),
    DINNER(Res.string.household_dinner)
}

data class MealSlot(val day: MealDay, val meal: MealType)

enum class WeekdayCookingTime(val minutes: Int?) {
    FIFTEEN(15), THIRTY(30), FORTY_FIVE(45), SIXTY(60), NO_LIMIT(null)
}

enum class WeeklyBudget(val euros: Int?) {
    FORTY(40), SIXTY(60), EIGHTY(80), HUNDRED(100), NO_BUDGET(null), OTHER(null)
}
