package com.example.saltpepper.profile.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.saltpepper.core.ui.component.button.ButtonVariant
import com.example.saltpepper.core.ui.component.button.CustomTextButton
import com.example.saltpepper.core.ui.component.button.PrimaryButton
import com.example.saltpepper.core.ui.component.textfield.CustomOutlinedTextField
import com.example.saltpepper.profile.viewmodel.ChangePasswordViewModel
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import saltpepper.core.ui.generated.resources.Res
import saltpepper.core.ui.generated.resources.confirm_new_password_label
import saltpepper.core.ui.generated.resources.new_password_label
import saltpepper.core.ui.generated.resources.password_change_settings_send_code
import saltpepper.core.ui.generated.resources.password_code_label
import saltpepper.core.ui.generated.resources.password_code_sent
import saltpepper.core.ui.generated.resources.password_method_current
import saltpepper.core.ui.generated.resources.password_save
import saltpepper.core.ui.generated.resources.resend_code_button_text

@Composable
fun ChangePasswordScreen(
    onPasswordChanged: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ChangePasswordViewModel = koinViewModel()
) {
    val state by viewModel.uiState.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()

    LaunchedEffect(state.changed) {
        if (state.changed) onPasswordChanged()
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (state.useCode) {
            TextButton(onClick = viewModel::requestPasswordCode, enabled = !isLoading) {
                Text(
                    stringResource(
                        if (state.codeSent) Res.string.resend_code_button_text
                        else Res.string.password_change_settings_send_code
                    )
                )
            }
            if (state.codeSent) {
                Text(
                    text = stringResource(Res.string.password_code_sent),
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            CustomOutlinedTextField(
                modifier = Modifier.fillMaxWidth(),
                value = state.code,
                onValueChange = viewModel::onPasswordCodeChange,
                label = stringResource(Res.string.password_code_label),
                keyboardType = KeyboardType.Number,
                enabled = !isLoading
            )
        } else {
            CustomOutlinedTextField(
                modifier = Modifier.fillMaxWidth(),
                value = state.currentPassword,
                onValueChange = viewModel::onCurrentPasswordChange,
                label = stringResource(Res.string.password_method_current),
                visibilityToggle = true,
                keyboardType = KeyboardType.Password,
                enabled = !isLoading
            )

            CustomTextButton(
                modifier = modifier,
                buttonVariant = ButtonVariant.SMALL,
                onClick = { viewModel.onPasswordMethodChange(true) },
                text = stringResource(Res.string.password_change_settings_send_code),
                color = MaterialTheme.colorScheme.primary,
                enabled = !isLoading
            )
        }
        CustomOutlinedTextField(
            modifier = Modifier.fillMaxWidth(),
            value = state.newPassword,
            onValueChange = viewModel::onNewPasswordChange,
            label = stringResource(Res.string.new_password_label),
            visibilityToggle = true,
            keyboardType = KeyboardType.Password,
            enabled = !isLoading
        )
        CustomOutlinedTextField(
            modifier = Modifier.fillMaxWidth(),
            value = state.confirmPassword,
            onValueChange = viewModel::onConfirmPasswordChange,
            label = stringResource(Res.string.confirm_new_password_label),
            visibilityToggle = true,
            keyboardType = KeyboardType.Password,
            enabled = !isLoading
        )
        state.errorMessage?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        PrimaryButton(
            modifier = Modifier.fillMaxWidth(),
            buttonVariant = ButtonVariant.MEDIUM,
            text = stringResource(Res.string.password_save),
            onClick = viewModel::changePassword,
            enabled = !isLoading
        )
    }
}
