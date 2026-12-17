package com.example.saltpepper.shopping.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.saltpepper.data.menu.model.ShoppingItem
import com.example.saltpepper.data.menu.model.ShoppingList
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

class ShoppingViewModel(
    private val repository: MenuRepository
) : ViewModel() {
    private val week = currentWeekStart().toString()
    private val _uiState = MutableStateFlow<ShoppingUiState>(ShoppingUiState.Loading)
    val uiState = _uiState.asStateFlow()
    private var loadJob: Job? = null
    private var sendJob: Job? = null

    fun refresh() {
        if (loadJob?.isActive == true)
            return

        val previous = _uiState.value.listOrNull()
        if (previous == null)
            _uiState.value = ShoppingUiState.Loading

        loadJob = viewModelScope.launch {
            repository.getShoppingList(week).fold(
                onSuccess = { _uiState.value = ShoppingUiState.Success(it) },
                onFailure = {
                    _uiState.value = ShoppingUiState.Error(
                        message = it.message ?: "Could not load your shopping list",
                        previousList = previous
                    )
                }
            )
        }
    }

    fun toggleChecked(item: ShoppingItem) =
        mark(item.key, checked = !item.checked, have = null)

    fun toggleHave(item: ShoppingItem) =
        mark(item.key, checked = null, have = !item.have)

    private fun mark(key: String, checked: Boolean?, have: Boolean?) {
        val state = _uiState.value as? ShoppingUiState.Success ?: return
        val original = state.list
        updateItem(key) { it.copy(checked = checked ?: it.checked, have = have ?: it.have) }

        viewModelScope.launch {
            repository.markShoppingItem(week, key, checked, have).fold(
                onSuccess = { saved -> updateItem(key) { saved } },
                onFailure = {
                    _uiState.value = ShoppingUiState.Success(
                        list = original,
                        message = it.message ?: "Could not update your shopping list"
                    )
                }
            )
        }
    }

    private fun updateItem(key: String, transform: (ShoppingItem) -> ShoppingItem) {
        val state = _uiState.value as? ShoppingUiState.Success ?: return
        _uiState.value = state.copy(
            list = state.list.copy(items = state.list.items.map { if (it.key == key) transform(it) else it }),
            message = null
        )
    }

    fun send() {
        val state = _uiState.value as? ShoppingUiState.Success ?: return
        if (state.isSending || sendJob?.isActive == true)
            return

        _uiState.value = state.copy(isSending = true, message = null, sent = false)
        sendJob = viewModelScope.launch {
            val result = repository.sendShoppingList(week)
            val current = _uiState.value as? ShoppingUiState.Success ?: return@launch
            _uiState.value = result.fold(
                onSuccess = { current.copy(isSending = false, sent = true) },
                onFailure = {
                    current.copy(isSending = false, message = it.message ?: "Could not send your shopping list")
                }
            )
        }
    }

    private fun ShoppingUiState.listOrNull(): ShoppingList? = when (this) {
        is ShoppingUiState.Success -> list
        is ShoppingUiState.Error -> previousList
        ShoppingUiState.Loading -> null
    }
}

internal fun currentWeekStart(
    today: LocalDate = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()).date
): LocalDate = today.minus(today.dayOfWeek.ordinal, DateTimeUnit.DAY)

sealed interface ShoppingUiState {
    data object Loading : ShoppingUiState
    data class Success(
        val list: ShoppingList,
        val isSending: Boolean = false,
        val sent: Boolean = false,
        val message: String? = null
    ) : ShoppingUiState
    data class Error(
        val message: String,
        val previousList: ShoppingList? = null
    ) : ShoppingUiState
}
