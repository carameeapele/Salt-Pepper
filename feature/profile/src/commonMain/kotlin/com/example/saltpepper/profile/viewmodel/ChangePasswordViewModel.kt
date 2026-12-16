package com.example.saltpepper.profile.viewmodel

import androidx.lifecycle.viewModelScope
import com.example.saltpepper.core.ui.viewmodel.BaseViewModel
import com.example.saltpepper.data.profile.repository.ProfileRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class PasswordChangeUiState(
    val hasPassword: Boolean = false,
    val useCode: Boolean = true,
    val codeSent: Boolean = false,
    val currentPassword: String = "",
    val code: String = "",
    val newPassword: String = "",
    val confirmPassword: String = "",
    val errorMessage: String? = null,
    val changed: Boolean = false
)

class ChangePasswordViewModel(
    private val profileRepository: ProfileRepository
) : BaseViewModel() {
    private companion object {
        const val MIN_PASSWORD_LENGTH = 8
    }

    private val _uiState = MutableStateFlow(PasswordChangeUiState())
    val uiState = _uiState.asStateFlow()

    init {
        mIsLoading.value = true
        viewModelScope.launch {
            val hasPassword = profileRepository.getProfile().getOrNull()?.hasPassword == true
            mIsLoading.value = false
            updatePassword { it.copy(hasPassword = hasPassword, useCode = !hasPassword) }
        }
    }

    fun onPasswordFieldChange(transform: (PasswordChangeUiState) -> PasswordChangeUiState) {
        if (!mIsLoading.value) updatePassword { transform(it).copy(errorMessage = null) }
    }

    fun onCurrentPasswordChange(value: String) =
        onPasswordFieldChange { it.copy(currentPassword = value) }

    fun onPasswordCodeChange(value: String) =
        onPasswordFieldChange { it.copy(code = value.filter(Char::isDigit).take(6)) }

    fun onNewPasswordChange(value: String) = onPasswordFieldChange { it.copy(newPassword = value) }

    fun onConfirmPasswordChange(value: String) =
        onPasswordFieldChange { it.copy(confirmPassword = value) }

    fun onPasswordMethodChange(useCode: Boolean) =
        onPasswordFieldChange { it.copy(useCode = useCode, code = "", currentPassword = "") }

    fun requestPasswordCode() {
        if (mIsLoading.value) return
        mIsLoading.value = true
        updatePassword { it.copy(errorMessage = null) }
        viewModelScope.launch {
            profileRepository.requestPasswordCode().fold(
                onSuccess = {
                    mIsLoading.value = false
                    updatePassword { it.copy(codeSent = true, code = "") }
                },
                onFailure = { error ->
                    mIsLoading.value = false
                    updatePassword {
                        it.copy(errorMessage = error.message ?: "Could not send code")
                    }
                }
            )
        }
    }

    fun changePassword() {
        val state = _uiState.value
        if (mIsLoading.value) return
        validatePassword(state)?.let { message ->
            updatePassword { it.copy(errorMessage = message) }
            return
        }
        mIsLoading.value = true
        updatePassword { it.copy(errorMessage = null) }
        viewModelScope.launch {
            profileRepository.changePassword(
                password = state.newPassword,
                currentPassword = state.currentPassword.takeUnless { state.useCode },
                code = state.code.takeIf { state.useCode }
            ).fold(
                onSuccess = {
                    mIsLoading.value = false
                    updatePassword { it.copy(changed = true) }
                },
                onFailure = { error ->
                    mIsLoading.value = false
                    updatePassword {
                        it.copy(errorMessage = error.message ?: "Password change failed")
                    }
                }
            )
        }
    }

    private fun updatePassword(transform: (PasswordChangeUiState) -> PasswordChangeUiState) {
        _uiState.update(transform)
    }

    private fun validatePassword(state: PasswordChangeUiState): String? {
        val password = state.newPassword
        return when {
            state.useCode && state.code.length != 6 -> "Enter the six-digit code"
            !state.useCode && state.currentPassword.isEmpty() -> "Current password is required"
            password.length < MIN_PASSWORD_LENGTH ->
                "Password must be at least $MIN_PASSWORD_LENGTH characters"
            password.none { it.isUpperCase() } -> "Password must include at least one uppercase letter"
            password.none { it.isLowerCase() } -> "Password must include at least one lowercase letter"
            password.none { it.isDigit() } -> "Password must include at least one number"
            password != state.confirmPassword -> "Passwords must match"
            else -> null
        }
    }
}
