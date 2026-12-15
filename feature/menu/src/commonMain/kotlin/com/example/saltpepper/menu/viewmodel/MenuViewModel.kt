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

    fun toggleKeep(slot: MealSlot) {
        val item = _uiState.value.menuOrNull()?.items?.find { it.slot == slot } ?: return
        if (item.recipe == null && item.side == null)
            return

        updateMenu { week ->
            repository.setItemLocked(week, slot, !item.locked)
        }
    }

    private fun updateMenu(
        showLoadingScreen: Boolean = false,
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
