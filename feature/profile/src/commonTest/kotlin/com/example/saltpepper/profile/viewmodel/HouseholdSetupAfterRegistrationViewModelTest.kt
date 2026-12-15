package com.example.saltpepper.profile.viewmodel

import com.example.saltpepper.core.common.model.MealSlot
import com.example.saltpepper.core.common.model.MealType
import com.example.saltpepper.core.common.model.WeekDay
import com.example.saltpepper.profile.model.WeekdayCookingTime
import com.example.saltpepper.profile.model.WeeklyBudget
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class HouseholdSetupAfterRegistrationViewModelTest {
    @Test
    fun householdCountsHaveSafeMinimums() {
        val viewModel = HouseholdSetupAfterRegistrationViewModel()
        repeat(3) {
            viewModel.changeAdults(false)
            viewModel.changeChildren(false)
        }
        assertEquals(1, viewModel.uiState.value.adults)
        assertEquals(0, viewModel.uiState.value.children)
        viewModel.changeAdults(true)
        viewModel.changeChildren(true)
        assertEquals(2, viewModel.uiState.value.adults)
        assertEquals(1, viewModel.uiState.value.children)
    }

    @Test
    fun navigationPreservesSelectionsAndReopeningStartsAtHousehold() {
        val viewModel = HouseholdSetupAfterRegistrationViewModel()
        viewModel.changeChildren(true)
        viewModel.next()
        viewModel.toggle(SetupOption.VEGAN)
        viewModel.toggle(SetupOption.MILK)
        viewModel.next()
        viewModel.toggle(SetupOption.JAPANESE)
        viewModel.next()
        assertEquals(2, viewModel.uiState.value.step)
        viewModel.back()
        assertEquals(1, viewModel.uiState.value.step)
        viewModel.start()
        assertEquals(0, viewModel.uiState.value.step)
        assertEquals(1, viewModel.uiState.value.children)
        assertEquals(
            setOf(SetupOption.VEGAN, SetupOption.MILK, SetupOption.JAPANESE),
            viewModel.uiState.value.selections
        )
        viewModel.toggle(SetupOption.MILK)
        assertTrue(SetupOption.MILK !in viewModel.uiState.value.selections)
        repeat(3) { viewModel.back() }
        assertEquals(0, viewModel.uiState.value.step)
    }

    @Test
    fun resetClearsSessionPreferences() {
        val viewModel = HouseholdSetupAfterRegistrationViewModel()
        viewModel.next()
        viewModel.changeAdults(true)
        viewModel.toggle(SetupOption.PEANUTS)
        viewModel.toggle(SetupOption.OVEN)
        viewModel.toggle(SetupOption.NO_PORK)
        viewModel.toggle(SetupOption.LESS_WASTE)
        viewModel.toggleMealSlot(MealSlot(WeekDay.SUNDAY, MealType.DINNER))
        viewModel.selectCookingTime(WeekdayCookingTime.THIRTY)
        viewModel.selectBudget(WeeklyBudget.OTHER)
        viewModel.changeCustomBudget("75")
        viewModel.reset()
        assertEquals(HouseholdSetupAfterRegistrationUiState(), viewModel.uiState.value)
    }

    @Test
    fun allTwentyOneMealSlotsCanBeSelectedAndUnselectedIndependently() {
        val viewModel = HouseholdSetupAfterRegistrationViewModel()
        val slots = WeekDay.entries.flatMap { day -> MealType.entries.map { MealSlot(day, it) } }
        slots.forEach(viewModel::toggleMealSlot)
        assertEquals(21, viewModel.uiState.value.mealSlots.size)
        viewModel.toggleMealSlot(slots.first())
        assertEquals(slots.drop(1).toSet(), viewModel.uiState.value.mealSlots)
        slots.drop(1).forEach(viewModel::toggleMealSlot)
        assertTrue(viewModel.uiState.value.mealSlots.isEmpty())
    }

    @Test
    fun profilePreferencesSurviveReopeningAndCarouselNavigation() {
        val viewModel = HouseholdSetupAfterRegistrationViewModel()
        val slot = MealSlot(WeekDay.MONDAY, MealType.LUNCH)
        viewModel.toggleMealSlot(slot)
        viewModel.selectCookingTime(WeekdayCookingTime.FORTY_FIVE)
        viewModel.selectBudget(WeeklyBudget.OTHER)
        viewModel.changeCustomBudget("90")
        val selections = setOf(SetupOption.NO_PORK, SetupOption.AIR_FRYER, SetupOption.BALANCED_DIET)
        selections.forEach(viewModel::toggle)
        viewModel.next()
        viewModel.back()
        viewModel.start()
        with(viewModel.uiState.value) {
            assertEquals(setOf(slot), mealSlots)
            assertEquals(WeekdayCookingTime.FORTY_FIVE, weekdayCookingTime)
            assertEquals(WeeklyBudget.OTHER, weeklyBudget)
            assertEquals(90, weeklyBudgetEuros)
            assertEquals(selections, this.selections)
        }
    }

    @Test
    fun cookingTimeAndBudgetAreSingleSelectionsWithUnlimitedOptions() {
        val viewModel = HouseholdSetupAfterRegistrationViewModel()
        WeekdayCookingTime.entries.forEach {
            viewModel.selectCookingTime(it)
            assertEquals(it, viewModel.uiState.value.weekdayCookingTime)
        }
        assertNull(viewModel.uiState.value.weekdayCookingTime.minutes)
        WeeklyBudget.entries.filter { it != WeeklyBudget.OTHER }.forEach {
            viewModel.selectBudget(it)
            assertEquals(it.euros, viewModel.uiState.value.weeklyBudgetEuros)
            assertTrue(viewModel.uiState.value.isBudgetValid)
        }
        assertNull(viewModel.uiState.value.weeklyBudgetEuros)
    }

    @Test
    fun customBudgetValidatesApiBoundsAndRejectsMalformedAmounts() {
        val viewModel = HouseholdSetupAfterRegistrationViewModel()
        viewModel.selectBudget(WeeklyBudget.OTHER)
        listOf("", "0", "9", "1001", "-40", "40.5", "abc", "999999999999").forEach {
            viewModel.changeCustomBudget(it)
            assertFalse(viewModel.uiState.value.isBudgetValid, "Should reject '$it'")
        }
        listOf("10", "75", "1000").forEach {
            viewModel.changeCustomBudget(it)
            assertTrue(viewModel.uiState.value.isBudgetValid, "Should accept '$it'")
            assertEquals(it.toInt(), viewModel.uiState.value.weeklyBudgetEuros)
        }
        viewModel.selectBudget(WeeklyBudget.SIXTY)
        assertEquals(60, viewModel.uiState.value.weeklyBudgetEuros)
        viewModel.selectBudget(WeeklyBudget.NO_BUDGET)
        assertNull(viewModel.uiState.value.weeklyBudgetEuros)
        viewModel.selectBudget(WeeklyBudget.OTHER)
        assertEquals(1000, viewModel.uiState.value.weeklyBudgetEuros)
    }
}
