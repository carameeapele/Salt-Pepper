package com.example.saltpepper.profile.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.saltpepper.core.ui.component.button.ButtonVariant
import com.example.saltpepper.core.ui.component.button.CustomOutlinedButton
import com.example.saltpepper.core.ui.component.button.PrimaryButton
import com.example.saltpepper.core.ui.component.navigationmenu.MenuItem
import com.example.saltpepper.core.ui.component.navigationmenu.NavigationMenu
import com.example.saltpepper.core.ui.model.ThemeMode
import com.example.saltpepper.core.ui.theme.SaltPepperTheme
import com.example.saltpepper.core.ui.theme.ThemeSettings
import com.example.saltpepper.profile.components.SendCodeToDeleteAccountPopUp
import com.example.saltpepper.profile.viewmodel.SettingsViewModel
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel
import saltpepper.core.ui.generated.resources.Res
import saltpepper.core.ui.generated.resources.change_password_button
import saltpepper.core.ui.generated.resources.delete_account_button
import saltpepper.core.ui.generated.resources.login_settings_seciton_title
import saltpepper.core.ui.generated.resources.logout_button_text
import saltpepper.core.ui.generated.resources.theme_dark
import saltpepper.core.ui.generated.resources.theme_light
import saltpepper.core.ui.generated.resources.theme_mode
import saltpepper.core.ui.generated.resources.theme_system

@Composable
fun SettingsScreen(
    onLogout: () -> Unit,
    onAccountDeleted: () -> Unit,
    onNavigateToChangePassword: () -> Unit,
    viewModel: SettingsViewModel = koinViewModel(),
    themeSettings: ThemeSettings = koinInject()
) {
    val state by viewModel.uiState.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val themeMode by themeSettings.themeMode.collectAsState()

    LaunchedEffect(state.accountDeleted) {
        if (state.accountDeleted) onAccountDeleted()
    }

    SettingsScreenContent(
        isLoading = isLoading,
        themeMode = themeMode,
        onThemeModeChange = themeSettings::setThemeMode,
        onLogout = onLogout,
        onChangePasswordClick = onNavigateToChangePassword,
        onDeleteClick = viewModel::openDeletionDialog
    )
    if (state.showDeletionDialog) {
        SendCodeToDeleteAccountPopUp(
            state = state,
            isLoading = isLoading,
            onDismissDeletion = viewModel::dismissDeletionDialog,
            onRequestCode = viewModel::requestDeletionCode,
            onConfirmDeletion = viewModel::deleteAccount,
            onCodeChange = viewModel::onCodeChange,
            onDeleteRecipesChange = viewModel::onDeleteCreatedRecipesChange
        )
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun SettingsScreenContent(
    modifier: Modifier = Modifier,
    isLoading: Boolean = false,
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    onThemeModeChange: (ThemeMode) -> Unit = {},
    onLogout: () -> Unit = {},
    onChangePasswordClick: () -> Unit = {},
    onDeleteClick: () -> Unit = {}
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                modifier = modifier.weight(1f),
                text = stringResource(Res.string.theme_mode),
                style = MaterialTheme.typography.titleMediumEmphasized
            )
            Row(
                modifier = Modifier
                    .background(
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(12.dp)
                    )
                    .padding(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                listOf(ThemeMode.LIGHT, ThemeMode.DARK, ThemeMode.SYSTEM).forEach { mode ->
                    val selected = themeMode == mode
                    Text(
                        text = stringResource(
                            when (mode) {
                                ThemeMode.SYSTEM -> Res.string.theme_system
                                ThemeMode.LIGHT -> Res.string.theme_light
                                ThemeMode.DARK -> Res.string.theme_dark
                            }
                        ),
                        modifier = Modifier
                            .background(
                                color = if (selected) MaterialTheme.colorScheme.surface else Color.Transparent,
                                shape = RoundedCornerShape(10.dp)
                            )
                            .selectable(
                                selected = selected,
                                onClick = { onThemeModeChange(mode) },
                                role = Role.RadioButton
                            )
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        color = if (selected) {
                            MaterialTheme.colorScheme.onSurface
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }
        Spacer(modifier = modifier.height(4.dp))
        Text(
            text = stringResource(Res.string.login_settings_seciton_title),
            style = MaterialTheme.typography.titleMediumEmphasized
        )
        NavigationMenu(
            items = listOf(
                MenuItem(
                    label = stringResource(Res.string.change_password_button),
                    onClick = onChangePasswordClick,
                    enabled = !isLoading
                )
            )
        )
        CustomOutlinedButton(
            modifier = modifier.fillMaxWidth(),
            buttonVariant = ButtonVariant.MEDIUM,
            text = stringResource(Res.string.logout_button_text),
            borderColor = MaterialTheme.colorScheme.error,
            rightIcon = Icons.AutoMirrored.Filled.Logout,
            onClick = onLogout,
            enabled = !isLoading
        )
        PrimaryButton(
            modifier = modifier.fillMaxWidth(),
            buttonVariant = ButtonVariant.MEDIUM,
            text = stringResource(Res.string.delete_account_button),
            containerColor = MaterialTheme.colorScheme.error,
            onClick = onDeleteClick,
            enabled = !isLoading
        )
    }
}

@Preview
@Composable
private fun SettingsScreenPreview() {
    SaltPepperTheme {
        SettingsScreenContent()
    }
}
