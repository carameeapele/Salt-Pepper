package com.example.saltpepper.menu.viewmodel

import com.example.saltpepper.core.common.model.MealSlot
import com.example.saltpepper.core.common.model.MealType
import com.example.saltpepper.core.common.model.WeekDay
import com.example.saltpepper.data.menu.model.Menu
import com.example.saltpepper.data.menu.model.MenuItem
import com.example.saltpepper.data.menu.model.ShoppingItem
import com.example.saltpepper.data.menu.model.ShoppingList
import com.example.saltpepper.data.menu.repository.MenuRepository
import com.example.saltpepper.data.recipe.model.Recipe
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.plus
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class MenuViewModelTest {
    @Test
    fun weekStartsOnMondayAndEndsOnSundayAcrossMonthAndYearBoundaries() {
        for ((today, start, end) in listOf(
            Triple("2026-12-14", "2026-12-14", "2026-12-20"),
            Triple("2026-12-20", "2026-12-14", "2026-12-20"),
            Triple("2027-01-01", "2026-12-28", "2027-01-03"),
            Triple("2028-03-01", "2028-02-28", "2028-03-05")
        )) {
            val monday = currentWeekStart(LocalDate.parse(today))
            assertEquals(start, monday.toString())
            assertEquals(end, monday.plus(6, DateTimeUnit.DAY).toString())
        }
    }

    @Test
    fun emptyMenuCanBeGeneratedKeptAndGeneratedAgain() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val repository = FakeRepository()
            val viewModel = MenuViewModel(repository)
            assertIs<MenuScreenUiState.Loading>(viewModel.uiState.value)
            viewModel.refresh()
            runCurrent()
            assertIs<MenuScreenUiState.Empty>(viewModel.uiState.value)

            viewModel.generate()
            assertIs<MenuScreenUiState.Loading>(viewModel.uiState.value)
            runCurrent()
            assertEquals("Soup", assertIs<MenuScreenUiState.Success>(viewModel.uiState.value).menu.items.first().recipe?.title)

            viewModel.startEditing()
            viewModel.toggleKeep(MealSlot(WeekDay.MONDAY, MealType.LUNCH))
            assertTrue(repository.locks.isEmpty())
            viewModel.saveChanges()
            assertTrue(assertIs<MenuScreenUiState.Success>(viewModel.uiState.value).isUpdating)
            runCurrent()
            assertEquals(listOf(true), repository.locks)
            assertTrue(assertIs<MenuScreenUiState.Success>(viewModel.uiState.value).menu.items.first().locked)
            viewModel.generate()
            assertIs<MenuScreenUiState.Loading>(viewModel.uiState.value)
            runCurrent()
            val menu = assertIs<MenuScreenUiState.Success>(viewModel.uiState.value).menu
            assertTrue(menu.items.first().locked)
            assertEquals("Soup", menu.items.first().recipe?.title)
            assertEquals("Pasta", menu.items.last().recipe?.title)
            assertEquals(2, repository.generations)

            viewModel.startEditing()
            viewModel.toggleKeep(MealSlot(WeekDay.MONDAY, MealType.LUNCH))
            viewModel.saveChanges()
            runCurrent()
            assertEquals(listOf(true, false), repository.locks)
            assertFalse(assertIs<MenuScreenUiState.Success>(viewModel.uiState.value).menu.items.first().locked)
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun closingEditModeWithPendingChangesAsksBeforeDiscardingThem() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val repository = FakeRepository()
            val viewModel = MenuViewModel(repository)
            viewModel.refresh()
            runCurrent()
            viewModel.generate()
            runCurrent()

            viewModel.startEditing()
            assertTrue(viewModel.editState.value.isEditing)
            viewModel.requestClose()
            assertFalse(viewModel.editState.value.isEditing)

            viewModel.startEditing()
            viewModel.toggleKeep(MealSlot(WeekDay.MONDAY, MealType.LUNCH))
            viewModel.requestClose()
            assertTrue(viewModel.editState.value.showDiscardDialog)
            viewModel.dismissDiscardDialog()
            assertTrue(viewModel.editState.value.isEditing)
            viewModel.toggleKeep(MealSlot(WeekDay.MONDAY, MealType.LUNCH))
            assertTrue(viewModel.editState.value.pendingLocks.isEmpty())

            viewModel.toggleKeep(MealSlot(WeekDay.MONDAY, MealType.LUNCH))
            viewModel.requestClose()
            viewModel.discardChanges()
            assertFalse(viewModel.editState.value.isEditing)
            assertTrue(repository.locks.isEmpty())
            assertFalse(assertIs<MenuScreenUiState.Success>(viewModel.uiState.value).menu.items.first().locked)
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun planningAgainWhileEditingAppliesPendingLocksFirstAndStaysInEditMode() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val repository = FakeRepository()
            val viewModel = MenuViewModel(repository)
            viewModel.refresh()
            runCurrent()
            viewModel.generate()
            runCurrent()

            viewModel.startEditing()
            viewModel.toggleKeep(MealSlot(WeekDay.MONDAY, MealType.LUNCH))
            viewModel.regenerate()
            runCurrent()

            assertEquals(listOf(true), repository.locks)
            assertEquals(2, repository.generations)
            assertTrue(viewModel.editState.value.isEditing)
            assertTrue(viewModel.editState.value.pendingLocks.isEmpty())
            assertTrue(assertIs<MenuScreenUiState.Success>(viewModel.uiState.value).menu.items.first().locked)
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun errorsAreVisibleRetryableAndDoNotDiscardTheExistingMenu() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val repository = FakeRepository().apply { failure = Exception("Offline") }
            val viewModel = MenuViewModel(repository)
            viewModel.refresh()
            runCurrent()
            assertEquals("Offline", assertIs<MenuScreenUiState.Error>(viewModel.uiState.value).message)
            repository.failure = null
            viewModel.refresh()
            runCurrent()
            assertIs<MenuScreenUiState.Empty>(viewModel.uiState.value)
            viewModel.generate()
            runCurrent()
            val menu = assertIs<MenuScreenUiState.Success>(viewModel.uiState.value).menu
            repository.failure = Exception("Could not save")
            viewModel.startEditing()
            viewModel.toggleKeep(MealSlot(WeekDay.MONDAY, MealType.LUNCH))
            viewModel.saveChanges()
            runCurrent()
            val error = assertIs<MenuScreenUiState.Error>(viewModel.uiState.value)
            assertEquals("Could not save", error.message)
            assertEquals(menu, error.previousMenu)
            viewModel.generate()
            runCurrent()
            assertEquals(menu, assertIs<MenuScreenUiState.Error>(viewModel.uiState.value).previousMenu)
            repository.failure = null
            viewModel.generate()
            runCurrent()
            assertIs<MenuScreenUiState.Success>(viewModel.uiState.value)
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun duplicateRequestsAndCompetingUpdatesAreIgnoredWhileBusy() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val repository = FakeRepository().apply { gate = CompletableDeferred() }
            val viewModel = MenuViewModel(repository)
            viewModel.refresh()
            viewModel.refresh()
            viewModel.generate()
            runCurrent()
            assertEquals(1, repository.loads)
            assertEquals(0, repository.generations)
            repository.gate?.complete(Unit)
            runCurrent()
            repository.gate = CompletableDeferred()
            viewModel.generate()
            viewModel.generate()
            viewModel.refresh()
            runCurrent()
            assertEquals(1, repository.loads)
            assertEquals(1, repository.generations)
            repository.gate?.complete(Unit)
            runCurrent()
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun existingMenusWithoutDishesUseTheEmptyState() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val repository = FakeRepository()
            val viewModel = MenuViewModel(repository)
            val menu = Menu(viewModel.uiState.value.weekStart, emptyList(), true)
            repository.menu = menu
            viewModel.refresh()
            assertIs<MenuScreenUiState.Loading>(viewModel.uiState.value)
            runCurrent()
            assertEquals(menu, assertIs<MenuScreenUiState.Empty>(viewModel.uiState.value).menu)
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun menuWithNoRecipesIsEmptyIncludingAnEmptyItemList() {
        assertTrue(Menu("2026-12-14", emptyList(), true).isEmpty)
        val item = MenuItem(MealSlot(WeekDay.MONDAY, MealType.LUNCH), null, null, 1.0, 2, false)
        assertTrue(Menu("2026-12-14", listOf(item), true).isEmpty)
        assertFalse(Menu("2026-12-14", listOf(item.copy(side = Recipe("1", "Salad", 10))), true).isEmpty)
    }

    private class FakeRepository : MenuRepository {
        var menu: Menu? = null
        var failure: Exception? = null
        var gate: CompletableDeferred<Unit>? = null
        var loads = 0
        var generations = 0
        val locks = mutableListOf<Boolean>()

        override suspend fun getMenu(week: String): Result<Menu?> {
            loads++
            gate?.await()
            return failure?.let { Result.failure(it) } ?: Result.success(menu)
        }

        override suspend fun generateMenu(week: String): Result<Menu> {
            generations++
            gate?.await()
            failure?.let { return Result.failure(it) }
            val existing = menu?.items?.firstOrNull()
            menu = Menu(week, listOf(
                existing?.takeIf { it.locked }
                    ?: MenuItem(MealSlot(WeekDay.MONDAY, MealType.LUNCH), Recipe("1", "Soup", 20), null, 1.0, 2, false),
                MenuItem(MealSlot(WeekDay.TUESDAY, MealType.DINNER), Recipe("2", if (generations > 1) "Pasta" else "Salad", 15), null, 1.0, 2, false)
            ), true)
            return Result.success(requireNotNull(menu))
        }

        override suspend fun getShoppingList(week: String): Result<ShoppingList> = error("Not used")

        override suspend fun markShoppingItem(week: String, key: String, checked: Boolean?, have: Boolean?): Result<ShoppingItem> =
            error("Not used")

        override suspend fun sendShoppingList(week: String): Result<Unit> = error("Not used")

        override suspend fun setItemLocked(week: String, slot: MealSlot, locked: Boolean): Result<Menu> {
            locks += locked
            failure?.let { return Result.failure(it) }
            assertEquals(menu?.weekStart, week)
            menu = requireNotNull(menu).let {
                it.copy(items = it.items.map { item -> if (item.slot == slot) item.copy(locked = locked) else item })
            }
            return Result.success(requireNotNull(menu))
        }
    }
}
