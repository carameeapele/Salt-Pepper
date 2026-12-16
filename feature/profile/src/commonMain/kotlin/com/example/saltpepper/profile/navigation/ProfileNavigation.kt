package com.example.saltpepper.profile.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.example.saltpepper.profile.screen.ChangePasswordScreen
import com.example.saltpepper.profile.screen.FavoritesScreen
import com.example.saltpepper.profile.screen.HouseholdEditScreen
import com.example.saltpepper.profile.screen.ProfileScreen
import com.example.saltpepper.profile.screen.SettingsScreen
import com.example.saltpepper.profile.viewmodel.HouseholdSetupAfterRegistrationViewModel

fun NavGraphBuilder.profileNavigation(
    onLogout: () -> Unit,
    onAccountDeleted: () -> Unit,
    onHouseholdEdit: () -> Unit,
    householdSetupViewModel: HouseholdSetupAfterRegistrationViewModel,
    onHouseholdEditFinished: () -> Unit,
    onNavigateToBrowseRecipes: () -> Unit,
    onNavigateToSettings: () -> Unit,
    onNavigateToChangePassword: () -> Unit,
    onPasswordChanged: () -> Unit,
    onNavigateToFavoriteRecipes: () -> Unit,
    onRecipeClick: (String) -> Unit
) {
    composable<ProfileDestinations.Profile> {
        ProfileScreen(
            onNavigateToSettings = onNavigateToSettings,
            onHouseholdEdit = onHouseholdEdit,
            onNavigateToFavoriteRecipes = onNavigateToFavoriteRecipes
        )
    }
    composable<ProfileDestinations.Settings> {
        SettingsScreen(
            onLogout = onLogout,
            onAccountDeleted = onAccountDeleted,
            onNavigateToChangePassword = onNavigateToChangePassword
        )
    }
    composable<ProfileDestinations.ChangePassword> {
        ChangePasswordScreen(onPasswordChanged = onPasswordChanged)
    }
    composable<ProfileDestinations.Favorites> {
        FavoritesScreen(
            onNavigateToBrowseRecipes = onNavigateToBrowseRecipes,
            onRecipeClick = onRecipeClick
        )
    }
    composable<ProfileDestinations.HouseholdEdit> {
        HouseholdEditScreen(
            viewModel = householdSetupViewModel,
            onExit = onHouseholdEditFinished
        )
    }
}