package com.example.saltpepper.profile.viewmodel

import com.example.saltpepper.data.profile.model.MemberProfile
import com.example.saltpepper.data.profile.repository.ProfileRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class ChangePasswordViewModelTest {
    @Test
    fun passwordChangeValidatesAndSendsOnlyTheChosenProof() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val repository = FakeRepository()
            val viewModel = ChangePasswordViewModel(repository)
            runCurrent()
            assertTrue(viewModel.uiState.value.useCode)
            viewModel.onNewPasswordChange("weak")
            viewModel.changePassword()
            runCurrent()
            assertEquals(null, repository.passwordChange)
            viewModel.onPasswordCodeChange("123456")
            viewModel.onNewPasswordChange("Str0ngPass")
            viewModel.onConfirmPasswordChange("Str0ngPass")
            viewModel.changePassword()
            runCurrent()
            assertEquals(Triple("Str0ngPass", null, "123456"), repository.passwordChange)
            assertTrue(viewModel.uiState.value.changed)
        } finally {
            Dispatchers.resetMain()
        }
    }

    private class FakeRepository : ProfileRepository {
        var passwordChange: Triple<String, String?, String?>? = null

        override suspend fun requestPasswordCode(): Result<Unit> = Result.success(Unit)
        override suspend fun changePassword(
            password: String,
            currentPassword: String?,
            code: String?
        ): Result<Unit> {
            passwordChange = Triple(password, currentPassword, code)
            return Result.success(Unit)
        }
        override suspend fun getProfile(): Result<MemberProfile> =
            Result.success(MemberProfile("Camille", "user@example.test", "2026-11-10"))
        override suspend fun updateDisplayName(displayName: String): Result<Unit> = error("Unexpected call")
        override suspend fun requestAccountDeletionCode(): Result<Unit> = error("Unexpected call")
        override suspend fun deleteAccount(code: String, deleteCreatedRecipes: Boolean): Result<Unit> =
            error("Unexpected call")
    }
}
