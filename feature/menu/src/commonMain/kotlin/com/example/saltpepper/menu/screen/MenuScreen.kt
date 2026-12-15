package com.example.saltpepper.menu.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.example.saltpepper.core.common.model.MealSlot
import com.example.saltpepper.core.common.model.MealType
import com.example.saltpepper.core.common.model.WeekDay
import com.example.saltpepper.core.ui.component.button.ButtonVariant
import com.example.saltpepper.core.ui.component.button.CustomOutlinedButton
import com.example.saltpepper.core.ui.component.button.CustomTextButton
import com.example.saltpepper.core.ui.component.screen.LoadingScreen
import com.example.saltpepper.core.ui.component.state.EmptyView
import com.example.saltpepper.core.ui.component.state.ErrorView
import com.example.saltpepper.core.ui.icon.SaltPepperIcons
import com.example.saltpepper.core.ui.theme.SaltPepperTheme
import com.example.saltpepper.core.ui.util.formatMonthDay
import com.example.saltpepper.data.menu.model.Menu
import com.example.saltpepper.data.menu.model.MenuItem
import com.example.saltpepper.data.recipe.model.Recipe
import com.example.saltpepper.menu.component.MealCard
import com.example.saltpepper.menu.viewmodel.MenuScreenUiState
import com.example.saltpepper.menu.viewmodel.MenuViewModel
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.plus
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import saltpepper.core.ui.generated.resources.Res
import saltpepper.core.ui.generated.resources.error_dialog_title
import saltpepper.core.ui.generated.resources.household_settings
import saltpepper.core.ui.generated.resources.menu_empty_message
import saltpepper.core.ui.generated.resources.menu_screen_title
import saltpepper.core.ui.generated.resources.menu_week_range
import saltpepper.core.ui.generated.resources.plan_menu_again
import saltpepper.core.ui.generated.resources.plan_my_menu
import saltpepper.core.ui.generated.resources.retry_action

@Composable
fun MenuScreen(
    modifier: Modifier = Modifier,
    onEditMenuPlan: () -> Unit,
    viewModel: MenuViewModel = koinViewModel()
) {
    val state by viewModel.uiState.collectAsState()

    // TODO: i dont like that it refresh the whole page whenever i lock a card, find a solution

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        viewModel.refresh()
    }

    MenuScreenContent(
        modifier = modifier,
        state = state,
        onEditMenuPlan = onEditMenuPlan,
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
            weekStart = weekStart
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
                onGenerate = onGenerate,
                onEditMenuPlan = onEditMenuPlan,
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
                        onGenerate = onGenerate,
                        onEditMenuPlan = onEditMenuPlan,
                        onToggleKeep = onToggleKeep
                    )
                }
            }
        }
    }
}

// TODO: add the day of week division

@Composable
private fun MenuPlanContent(
    modifier: Modifier = Modifier,
    menu: Menu,
    weekStart: LocalDate,
    isUpdating: Boolean = false,
    error: String? = null,
    onRetry: () -> Unit = {},
    onGenerate: () -> Unit,
    onEditMenuPlan: () -> Unit,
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
        item(key = "menu_actions") {
            Row {
                CustomOutlinedButton(
                    text = stringResource(Res.string.plan_menu_again),
                    leftIcon = SaltPepperIcons.Regenerate,
                    buttonVariant = ButtonVariant.SMALL,
                    borderColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    onClick = onGenerate,
                    enabled = !isUpdating,
                    isLoading = isUpdating
                )
                Spacer(modifier = Modifier.width(8.dp))
                CustomOutlinedButton(
                    text = stringResource(Res.string.household_settings),
                    leftIcon = SaltPepperIcons.Home,
                    buttonVariant = ButtonVariant.SMALL,
                    borderColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    onClick = onEditMenuPlan,
                    enabled = !isUpdating
                )
            }

        }
        items(
            items = menu.items.sortedBy { it.slot.sortOrder },
            key = { it.slot.apiValue }
        ) { item ->
            MealCard(
                meal = item,
                enabled = !isUpdating,
                onToggleKeep = { onToggleKeep(item.slot) }
            )
        }
    }
}

@Composable
private fun MenuHeader(
    state: MenuScreenUiState,
    weekStart: LocalDate
) {
    Column {
        Text(
            text = stringResource(Res.string.menu_screen_title),
            style = MaterialTheme.typography.headlineLarge
        )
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
private fun LoadingMenuPreview() {
    SaltPepperTheme {
        MenuScreenContent(state = MenuScreenUiState.Loading("2026-12-14"))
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
                        )
                    )
                )
            )
        )
    }
}