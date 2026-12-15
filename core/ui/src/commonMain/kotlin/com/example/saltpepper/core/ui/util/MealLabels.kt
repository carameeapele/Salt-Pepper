package com.example.saltpepper.core.ui.util

import com.example.saltpepper.core.common.model.MealType
import com.example.saltpepper.core.common.model.WeekDay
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
import saltpepper.core.ui.generated.resources.weekday_friday
import saltpepper.core.ui.generated.resources.weekday_monday
import saltpepper.core.ui.generated.resources.weekday_saturday
import saltpepper.core.ui.generated.resources.weekday_sunday
import saltpepper.core.ui.generated.resources.weekday_thursday
import saltpepper.core.ui.generated.resources.weekday_tuesday
import saltpepper.core.ui.generated.resources.weekday_wednesday

val WeekDay.fullLabel: StringResource
    get() = when (this) {
        WeekDay.MONDAY -> Res.string.weekday_monday
        WeekDay.TUESDAY -> Res.string.weekday_tuesday
        WeekDay.WEDNESDAY -> Res.string.weekday_wednesday
        WeekDay.THURSDAY -> Res.string.weekday_thursday
        WeekDay.FRIDAY -> Res.string.weekday_friday
        WeekDay.SATURDAY -> Res.string.weekday_saturday
        WeekDay.SUNDAY -> Res.string.weekday_sunday
    }

val WeekDay.label: StringResource
    get() = when (this) {
        WeekDay.MONDAY -> Res.string.household_monday
        WeekDay.TUESDAY -> Res.string.household_tuesday
        WeekDay.WEDNESDAY -> Res.string.household_wednesday
        WeekDay.THURSDAY -> Res.string.household_thursday
        WeekDay.FRIDAY -> Res.string.household_friday
        WeekDay.SATURDAY -> Res.string.household_saturday
        WeekDay.SUNDAY -> Res.string.household_sunday
    }

val MealType.label: StringResource
    get() = when (this) {
        MealType.BREAKFAST -> Res.string.household_breakfast
        MealType.LUNCH -> Res.string.household_lunch
        MealType.DINNER -> Res.string.household_dinner
    }
