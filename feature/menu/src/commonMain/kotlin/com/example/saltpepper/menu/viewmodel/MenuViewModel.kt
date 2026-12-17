package com.example.saltpepper.menu.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.saltpepper.core.common.model.MealSlot
import com.example.saltpepper.data.menu.model.Menu
import com.example.saltpepper.data.menu.repository.MenuRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.minus
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Clock

class MenuViewModel(
    private val repository: MenuRepository
): ViewModel() {
    private val _uiState = MutableStateFlow<MenuScreenUiState>(
        MenuScreenUiState.Loading(currentWeekStart().toString())
    )
    val uiState = _uiState.asStateFlow()
    private val _editState = MutableStateFlow(MenuEditState())
    val editState = _editState.asStateFlow()
    private var requestJob: Job? = null

    fun refresh() {
        if (requestJob?.isActive == true)
            return

        val week = currentWeekStart().toString()
        val previousMenu = _uiState.value.menuOrNull()?.takeIf {
            it.weekStart == week
        }

        _uiState.value = MenuScreenUiState.Loading(week)

        requestJob = viewModelScope.launch {
            repository.getMenu(week).fold(
                onSuccess = { menu ->
                    _uiState.value = menu.toUiState(week)
                },
                onFailure = {
                    _uiState.value = MenuScreenUiState.Error(
                        message = it.message ?: "Could not load your menu",
                        weekStart = week,
                        previousMenu = previousMenu
                    )
                }
            )
        }
    }

    fun generate() = updateMenu(showLoadingScreen = true) {
        repository.generateMenu(it)
    }

    fun startEditing() {
        val state = _uiState.value
        if (state is MenuScreenUiState.Success && !state.isUpdating)
            _editState.value = MenuEditState(isEditing = true)
    }

    fun toggleKeep(slot: MealSlot) {
        val edit = _editState.value
        if (!edit.isEditing)
            return

        val item = _uiState.value.menuOrNull()?.items?.find { it.slot == slot } ?: return
        if (item.recipe == null && item.side == null)
            return

        val locked = !(edit.pendingLocks[slot] ?: item.locked)
        _editState.value = edit.copy(
            pendingLocks = if (locked == item.locked) edit.pendingLocks - slot
            else edit.pendingLocks + (slot to locked)
        )
    }

    fun requestClose() {
        val edit = _editState.value
        if (!edit.isEditing)
            return

        if (edit.pendingLocks.isEmpty()) discardChanges()
        else _editState.value = edit.copy(showDiscardDialog = true)
    }

    fun dismissDiscardDialog() {
        _editState.value = _editState.value.copy(showDiscardDialog = false)
    }

    fun discardChanges() {
        _editState.value = MenuEditState()
    }

    fun saveChanges() {
        val edit = _editState.value
        if (!edit.isEditing)
            return

        val changes = edit.pendingLocks
        _editState.value = edit.copy(showDiscardDialog = false)
        if (changes.isEmpty()) {
            discardChanges()
            return
        }

        updateMenu(onSuccess = ::discardChanges) { week ->
            requireNotNull(applyLocks(week, changes))
        }
    }

    fun regenerate() {
        val edit = _editState.value
        if (!edit.isEditing)
            return

        val changes = edit.pendingLocks
        updateMenu(
            showLoadingScreen = true,
            onSuccess = { _editState.value = _editState.value.copy(pendingLocks = emptyMap()) }
        ) { week ->
            applyLocks(week, changes)?.takeIf { it.isFailure } ?: repository.generateMenu(week)
        }
    }

    private suspend fun applyLocks(week: String, locks: Map<MealSlot, Boolean>): Result<Menu>? {
        var latest: Result<Menu>? = null
        for ((slot, locked) in locks) {
            latest = repository.setItemLocked(week, slot, locked)
            if (latest.isFailure) break
        }
        return latest
    }

    private fun updateMenu(
        showLoadingScreen: Boolean = false,
        onSuccess: () -> Unit = {},
        request: suspend (String) -> Result<Menu>
    ) {
        if (_uiState.value is MenuScreenUiState.Loading || requestJob?.isActive == true)
            return

        val week = _uiState.value.weekStart
        val previousMenu = _uiState.value.menuOrNull()

        _uiState.value = if (showLoadingScreen) {
            MenuScreenUiState.Loading(week)
        } else {
            previousMenu.toUiState(week, isUpdating = true)
        }

        requestJob = viewModelScope.launch {
            request(week).fold(
                onSuccess = {
                    _uiState.value = it.toUiState(week)
                    onSuccess()
                },
                onFailure = {
                    _uiState.value = MenuScreenUiState.Error(
                        message = it.message ?: "Could not update your menu",
                        weekStart = week,
                        previousMenu = previousMenu
                    )
                }
            )
        }
    }

    private fun Menu?.toUiState(
        week: String,
        isUpdating: Boolean = false
    ): MenuScreenUiState =
        if (this == null || isEmpty) {
            MenuScreenUiState.Empty(
                weekStart = this?.weekStart ?: week,
                menu = this,
                isUpdating = isUpdating
            )
        } else {
            MenuScreenUiState.Success(
                menu = this,
                isUpdating = isUpdating
            )
        }

    private fun MenuScreenUiState.menuOrNull(): Menu? = when (this) {
        is MenuScreenUiState.Success -> menu
        is MenuScreenUiState.Empty -> menu
        is MenuScreenUiState.Error -> previousMenu
        is MenuScreenUiState.Loading -> null
    }
}

internal fun currentWeekStart(
    today: LocalDate = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()).date
): LocalDate = today.minus(today.dayOfWeek.ordinal, DateTimeUnit.DAY)

data class MenuEditState(
    val isEditing: Boolean = false,
    val pendingLocks: Map<MealSlot, Boolean> = emptyMap(),
    val showDiscardDialog: Boolean = false
)

sealed interface MenuScreenUiState {
    val weekStart: String

    data class Loading(override val weekStart: String) : MenuScreenUiState
    data class Success(
        val menu: Menu,
        val isUpdating: Boolean = false
    ) : MenuScreenUiState {
        override val weekStart: String get() = menu.weekStart
    }
    data class Empty(
        override val weekStart: String,
        val menu: Menu? = null,
        val isUpdating: Boolean = false
    ) : MenuScreenUiState
    data class Error(
        val message: String,
        override val weekStart: String,
        val previousMenu: Menu? = null
    ) : MenuScreenUiState
}
