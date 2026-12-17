package com.example.saltpepper.menu.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Warning
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.backhandler.BackHandler
import androidx.compose.ui.unit.dp
import com.example.saltpepper.core.common.model.MealSlot
import com.example.saltpepper.core.ui.component.button.CustomOutlinedButton
import com.example.saltpepper.core.ui.component.button.PrimaryButton
import com.example.saltpepper.core.ui.component.popup.CustomPopUp
import com.example.saltpepper.core.ui.component.popup.PopUpVariant
import com.example.saltpepper.core.ui.component.screen.LoadingScreen
import com.example.saltpepper.core.ui.component.topbar.NavigationTopBar
import com.example.saltpepper.core.ui.icon.SaltPepperIcons
import com.example.saltpepper.data.menu.model.Menu
import com.example.saltpepper.menu.viewmodel.MenuEditState
import com.example.saltpepper.menu.viewmodel.MenuScreenUiState
import com.example.saltpepper.menu.viewmodel.MenuViewModel
import kotlinx.datetime.LocalDate
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import saltpepper.core.ui.generated.resources.Res
import saltpepper.core.ui.generated.resources.close
import saltpepper.core.ui.generated.resources.close_anyway
import saltpepper.core.ui.generated.resources.done
import saltpepper.core.ui.generated.resources.menu_discard_message
import saltpepper.core.ui.generated.resources.menu_discard_title
import saltpepper.core.ui.generated.resources.menu_edit_title
import saltpepper.core.ui.generated.resources.plan_it_myself
import saltpepper.core.ui.generated.resources.plan_menu_again
import saltpepper.core.ui.generated.resources.save_changes

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun EditMenuScreen(
    onClose: () -> Unit,
    onRecipeClick: (String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: MenuViewModel = koinViewModel()
) {
    val state by viewModel.uiState.collectAsState()
    val editState by viewModel.editState.collectAsState()

    LaunchedEffect(editState.isEditing) {
        if (!editState.isEditing) onClose()
    }

    BackHandler(onBack = viewModel::requestClose)

    EditMenuScreenContent(
        modifier = modifier,
        state = state,
        editState = editState,
        onClose = viewModel::requestClose,
        onDone = viewModel::saveChanges,
        onPlanAgain = viewModel::regenerate,
        onPlanItMyself = {
            // TODO: let the user plan the menu themselves
        },
        onRetry = viewModel::refresh,
        onRecipeClick = onRecipeClick,
        onToggleKeep = viewModel::toggleKeep
    )

    if (editState.showDiscardDialog) {
        CustomPopUp(
            popUpVariant = PopUpVariant.VERTICAL_BUTTONS,
            title = stringResource(Res.string.menu_discard_title),
            icon = Icons.Outlined.Warning,
            message = stringResource(Res.string.menu_discard_message),
            confirmButtonText = stringResource(Res.string.save_changes),
            onConfirm = viewModel::saveChanges,
            dismissButtonText = stringResource(Res.string.close_anyway),
            onDismiss = viewModel::discardChanges,
            onDismissRequest = viewModel::dismissDiscardDialog
        )
    }
}

@Composable
private fun EditMenuScreenContent(
    modifier: Modifier = Modifier,
    state: MenuScreenUiState,
    editState: MenuEditState,
    onClose: () -> Unit,
    onDone: () -> Unit,
    onPlanAgain: () -> Unit,
    onPlanItMyself: () -> Unit,
    onRetry: () -> Unit,
    onRecipeClick: (String) -> Unit,
    onToggleKeep: (MealSlot) -> Unit
) {
    val isBusy = state is MenuScreenUiState.Loading ||
        (state as? MenuScreenUiState.Success)?.isUpdating == true
    val menu: Menu? = when (state) {
        is MenuScreenUiState.Success -> state.menu
        is MenuScreenUiState.Error -> state.previousMenu
        else -> null
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            NavigationTopBar(
                title = stringResource(Res.string.menu_edit_title),
                onBack = onClose,
                navigationIcon = SaltPepperIcons.Close,
                navigationIconDescription = stringResource(Res.string.close)
            )
        },
        bottomBar = {
            Surface(color = MaterialTheme.colorScheme.background) {
                PrimaryButton(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(vertical = 12.dp),
                    onClick = onDone,
                    text = stringResource(Res.string.done),
                    enabled = !isBusy,
                    isLoading = isBusy
                )
            }
        }
    ) { contentPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(contentPadding),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                PrimaryButton(
                    modifier = Modifier.weight(1f),
                    onClick = onPlanAgain,
                    text = stringResource(Res.string.plan_menu_again),
                    leftIcon = SaltPepperIcons.Regenerate,
                    enabled = !isBusy
                )
                CustomOutlinedButton(
                    modifier = Modifier.weight(1f),
                    onClick = onPlanItMyself,
                    text = stringResource(Res.string.plan_it_myself),
                    enabled = !isBusy
                )
            }
            when {
                state is MenuScreenUiState.Loading -> LoadingScreen(Modifier.weight(1f))
                menu != null -> MenuPlanContent(
                    modifier = Modifier.weight(1f),
                    menu = menu,
                    weekStart = LocalDate.parse(state.weekStart),
                    isUpdating = isBusy,
                    editState = editState,
                    error = (state as? MenuScreenUiState.Error)?.message,
                    onRetry = onRetry,
                    onRecipeClick = onRecipeClick,
                    onToggleKeep = onToggleKeep
                )
            }
        }
    }
}
