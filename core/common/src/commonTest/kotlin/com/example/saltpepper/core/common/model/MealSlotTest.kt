package com.example.saltpepper.core.common.model

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class MealSlotTest {
    @Test
    fun allSlotsRoundTripInMondayToSundayMealOrder() {
        val slots = WeekDay.entries.flatMap { day ->
            MealType.entries.map { meal -> MealSlot(day, meal) }
        }
        assertEquals(21, slots.map { it.apiValue }.toSet().size)
        assertEquals((0..20).toList(), slots.map { it.sortOrder })
        slots.forEach { assertEquals(it, MealSlot.fromApiValue(it.apiValue)) }
        assertEquals("lun_matin", slots.first().apiValue)
        assertEquals("dim_soir", slots.last().apiValue)
        assertEquals((0..6).toList(), WeekDay.entries.map { it.daysFromMonday })
    }

    @Test
    fun backendValuesMapToTheExpectedDayAndMeal() {
        assertEquals(
            MealSlot(WeekDay.WEDNESDAY, MealType.LUNCH),
            MealSlot.fromApiValue("mer_midi")
        )
    }

    @Test
    fun unknownOrMalformedSlotsAreNotParsed() {
        listOf("", "lun", "lun_", "_midi", "mon_midi", "lun_dinner", "lun_midi_extra").forEach {
            assertNull(MealSlot.fromApiValue(it), it)
        }
    }
}
