package com.example.saltpepper.menu.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.example.saltpepper.core.common.model.MealSlot
import com.example.saltpepper.core.common.model.MealType
import com.example.saltpepper.core.common.model.WeekDay
import com.example.saltpepper.core.ui.component.button.ButtonVariant
import com.example.saltpepper.core.ui.component.button.CustomTextButton
import com.example.saltpepper.core.ui.component.screen.LoadingScreen
import com.example.saltpepper.core.ui.component.state.EmptyView
import com.example.saltpepper.core.ui.component.state.ErrorView
import com.example.saltpepper.core.ui.icon.SaltPepperIcons
import com.example.saltpepper.core.ui.theme.SaltPepperTheme
import com.example.saltpepper.core.ui.util.formatMonthDay
import com.example.saltpepper.core.ui.util.fullLabel
import com.example.saltpepper.data.menu.model.Menu
import com.example.saltpepper.data.menu.model.MenuItem
import com.example.saltpepper.data.recipe.model.Recipe
import com.example.saltpepper.menu.component.MenuActionsDropdownMenu
import com.example.saltpepper.menu.component.MenuMealCard
import com.example.saltpepper.menu.viewmodel.MenuEditState
import com.example.saltpepper.menu.viewmodel.MenuScreenUiState
import com.example.saltpepper.menu.viewmodel.MenuViewModel
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.plus
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import saltpepper.core.ui.generated.resources.Res
import saltpepper.core.ui.generated.resources.calories_kcal
import saltpepper.core.ui.generated.resources.error_dialog_title
import saltpepper.core.ui.generated.resources.menu_empty_message
import saltpepper.core.ui.generated.resources.menu_screen_title
import saltpepper.core.ui.generated.resources.menu_week_range
import saltpepper.core.ui.generated.resources.plan_my_menu
import saltpepper.core.ui.generated.resources.retry_action
import kotlin.math.roundToInt

@Composable
fun MenuScreen(
    modifier: Modifier = Modifier,
    onEditMenu: () -> Unit,
    onEditMenuPlan: () -> Unit,
    onRecipeClick: (String) -> Unit,
    viewModel: MenuViewModel = koinViewModel()
) {
    val state by viewModel.uiState.collectAsState()

    // TODO: save menu to local data storage

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        viewModel.refresh()
    }

    MenuScreenContent(
        modifier = modifier,
        state = state,
        onEditMenuPlan = onEditMenuPlan,
        onEditMenu = {
            viewModel.startEditing()
            onEditMenu()
        },
        onRecipeClick = onRecipeClick,
        onRetry = viewModel::refresh,
        onGenerate = viewModel::generate,
        onToggleKeep = viewModel::toggleKeep
    )
}

@Composable
private fun MenuScreenContent(
    modifier: Modifier = Modifier,
    state: MenuScreenUiState,
    onEditMenuPlan: () -> Unit = {},
    onEditMenu: () -> Unit = {},
    onRecipeClick: (String) -> Unit = {},
    onRetry: () -> Unit = {},
    onGenerate: () -> Unit = {},
    onToggleKeep: (MealSlot) -> Unit = {}
) {
    val weekStart = LocalDate.parse(state.weekStart)

    Column(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        MenuHeader(
            state = state,
            weekStart = weekStart,
            onEditMenuPlan = onEditMenuPlan,
            onEditMenu = onEditMenu
        )
        when (state) {
            is MenuScreenUiState.Loading -> LoadingScreen(Modifier.weight(1f))

            is MenuScreenUiState.Empty -> EmptyView(
                title = stringResource(Res.string.menu_empty_message),
                // TODO: change image
                imageId = SaltPepperIcons.Calories,
                isFullSize = true,
                message = null,
                textButton = stringResource(Res.string.plan_my_menu),
                buttonAction = onGenerate
            )

            is MenuScreenUiState.Success -> MenuPlanContent(
                modifier = Modifier.weight(1f),
                menu = state.menu,
                weekStart = weekStart,
                isUpdating = state.isUpdating,
                onRecipeClick = onRecipeClick,
                onToggleKeep = onToggleKeep
            )

            is MenuScreenUiState.Error -> {
                if (state.previousMenu == null) {
                    ErrorView(
                        title = stringResource(Res.string.error_dialog_title),
                        message = state.message,
                        isFullSize = true,
                        textButton = stringResource(Res.string.retry_action),
                        buttonAction = onRetry
                    )
                } else {
                    MenuPlanContent(
                        modifier = Modifier.weight(1f),
                        menu = state.previousMenu,
                        weekStart = weekStart,
                        error = state.message,
                        onRetry = onRetry,
                        onRecipeClick = onRecipeClick,
                        onToggleKeep = onToggleKeep
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun MenuPlanContent(
    modifier: Modifier = Modifier,
    menu: Menu,
    weekStart: LocalDate,
    isUpdating: Boolean = false,
    editState: MenuEditState = MenuEditState(),
    error: String? = null,
    onRetry: () -> Unit = {},
    onRecipeClick: (String) -> Unit,
    onToggleKeep: (MealSlot) -> Unit
) {
    LazyColumn(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        error?.let { message ->
            item {
                Text(
                    text = message,
                    color = MaterialTheme.colorScheme.error
                )
                CustomTextButton(
                    text = stringResource(Res.string.retry_action),
                    buttonVariant = ButtonVariant.MEDIUM,
                    onClick = onRetry,
                    enabled = !isUpdating
                )
            }
        }
        menu.items.sortedBy { it.slot.sortOrder }.groupBy { it.slot.day }.forEach { (day, meals) ->
            val dayCalories = meals
                .flatMap { listOfNotNull(it.recipe?.caloriesPerServing, it.side?.caloriesPerServing) }
                .takeIf { it.isNotEmpty() }
                ?.sum()
                ?.roundToInt()
            item(key = "day_${day.apiValue}") {
                Column {
                    Text(
                        text = stringResource(day.fullLabel),
                        style = MaterialTheme.typography.headlineSmallEmphasized,
                        modifier = Modifier.semantics { heading() }
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = formatMonthDay(
                                weekStart.plus(day.daysFromMonday, DateTimeUnit.DAY).toString()
                            ),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        dayCalories?.let {
                            Text(
                                text = stringResource(Res.string.calories_kcal, it),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
            items(
                items = meals,
                key = { it.slot.apiValue }
            ) { item ->
                MenuMealCard(
                    meal = item.copy(locked = editState.pendingLocks[item.slot] ?: item.locked),
                    isEditMode = editState.isEditing,
                    onRecipeClick = onRecipeClick,
                    onToggleKeep = { onToggleKeep(item.slot) }
                )
            }
        }
    }
}

@Composable
private fun MenuHeader(
    state: MenuScreenUiState,
    weekStart: LocalDate,
    onEditMenuPlan: () -> Unit,
    onEditMenu: () -> Unit
) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(Res.string.menu_screen_title),
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.weight(1f)
            )
            when (state) {
                is MenuScreenUiState.Success -> MenuActionsDropdownMenu(
                    onEditMenuPlan = onEditMenuPlan,
                    onEditMenu = onEditMenu,
                    enabled = !state.isUpdating
                )
                is MenuScreenUiState.Error -> if (state.previousMenu != null) {
                    MenuActionsDropdownMenu(
                            onEditMenuPlan = onEditMenuPlan,
                        onEditMenu = onEditMenu
                    )
                }
                is MenuScreenUiState.Empty, is MenuScreenUiState.Loading -> Unit
            }
        }
        Text(
            text = stringResource(
                Res.string.menu_week_range,
                formatMonthDay(state.weekStart),
                formatMonthDay(weekStart.plus(6, DateTimeUnit.DAY).toString())
            ),
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

@Preview
@Composable
private fun ErrorMenuPreview() {
    SaltPepperTheme {
        MenuScreenContent(
            state = MenuScreenUiState.Error("Could not load your menu", "2026-12-14")
        )
    }
}

@Preview
@Composable
private fun EmptyMenuPreview() {
    SaltPepperTheme {
        MenuScreenContent(
            state = MenuScreenUiState.Empty(weekStart = "2026-12-14")
        )
    }
}

@Preview
@Composable
private fun PopulatedMenuPreview() {
    SaltPepperTheme {
        MenuScreenContent(
            state = MenuScreenUiState.Success(
                menu = Menu(
                    weekStart = "2026-12-14",
                    householdCompleted = true,
                    items = listOf(
                        MenuItem(
                            slot = MealSlot(WeekDay.MONDAY, MealType.LUNCH),
                            recipe = Recipe("1", "Vegetable curry", 35),
                            side = null,
                            portion = 1.0,
                            servings = 2,
                            locked = true
                        ),
                        MenuItem(
                            slot = MealSlot(WeekDay.MONDAY, MealType.DINNER),
                            recipe = Recipe("2", "Tomato soup", 25),
                            side = Recipe("3", "Green salad", 10),
                            portion = 1.0,
                            servings = 2,
                            locked = false
                        ),
                        MenuItem(
                            slot = MealSlot(WeekDay.TUESDAY, MealType.BREAKFAST),
                            recipe = Recipe("4", "Overnight oats", 10),
                            side = null,
                            portion = 1.0,
                            servings = 2,
                            locked = false
                        )
                    )
                )
            )
        )
    }
}