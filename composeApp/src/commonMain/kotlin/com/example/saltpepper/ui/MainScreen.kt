package com.example.saltpepper.ui

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.saltpepper.core.ui.component.topbar.NavigationTopBar
import com.example.saltpepper.core.ui.theme.SaltPepperTheme
import com.example.saltpepper.menu.navigation.MenuDestinations
import com.example.saltpepper.menu.viewmodel.MenuViewModel
import com.example.saltpepper.navigation.AppScreenPadding
import com.example.saltpepper.navigation.MainNavigation
import com.example.saltpepper.navigation.MainNavigationDestinations
import com.example.saltpepper.navigation.mainSection
import com.example.saltpepper.navigation.navigateToSection
import com.example.saltpepper.navigation.nestedScreenTitle
import com.example.saltpepper.profile.navigation.ProfileDestinations
import com.example.saltpepper.profile.viewmodel.HouseholdSetupAfterRegistrationViewModel
import com.example.saltpepper.recipes.navigation.RecipesDestinations
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun MainScreen(
    onLogout: () -> Unit,
    onAccountDeleted: () -> Unit,
    householdSetupViewModel: HouseholdSetupAfterRegistrationViewModel,
    modifier: Modifier = Modifier
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()

    val menuViewModel: MenuViewModel = koinViewModel()
    val isEditingMenu = backStackEntry?.destination?.hasRoute<MenuDestinations.EditMenu>() == true

    val nestedTitle = backStackEntry?.destination?.nestedScreenTitle()
    val hasTopBar = nestedTitle != null || isEditingMenu

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            if (nestedTitle != null) {
                NavigationTopBar(
                    title = stringResource(nestedTitle),
                    onBack = { navController.popBackStack() }
                )
            }
        },
        bottomBar = {
            if (!isEditingMenu &&
                backStackEntry?.destination?.hasRoute<ProfileDestinations.HouseholdEdit>() != true &&
                backStackEntry?.destination?.hasRoute<RecipesDestinations.Details>() != true &&
                backStackEntry?.destination?.hasRoute<ProfileDestinations.Favorites>() != true
            ) {
                MainNavigationBottomBar(
                    selectedSection = backStackEntry?.destination?.mainSection(),
                    onSectionSelected = { navController.navigateToSection(it) }
                )
            }
        }
    ) { contentPadding ->
        MainNavigation(
            navController = navController,
            onLogout = onLogout,
            onAccountDeleted = onAccountDeleted,
            householdSetupViewModel = householdSetupViewModel,
            menuViewModel = menuViewModel,
            modifier = Modifier.fillMaxSize()
                .padding(contentPadding)
                .padding(
                    if (hasTopBar) {
                        PaddingValues(
                            start = AppScreenPadding.calculateStartPadding(LayoutDirection.Ltr),
                            end = AppScreenPadding.calculateEndPadding(LayoutDirection.Ltr)
                        )
                    } else PaddingValues(
                        start = AppScreenPadding.calculateStartPadding(LayoutDirection.Ltr),
                        end = AppScreenPadding.calculateEndPadding(LayoutDirection.Ltr),
                        top = AppScreenPadding.calculateTopPadding()
                    )
                )
                .consumeWindowInsets(contentPadding)
        )
    }
}

@Composable
fun MainNavigationBottomBar(
    selectedSection: MainNavigationDestinations?,
    onSectionSelected: (MainNavigationDestinations) -> Unit,
    modifier: Modifier = Modifier
) {
    NavigationBar(
        modifier = modifier,
        containerColor = Color.White,
        tonalElevation = 0.dp
    ) {
        MainNavigationDestinations.entries.forEach { destination ->
            val label = destination.label
            NavigationBarItem(
                selected = selectedSection == destination,
                onClick = { onSectionSelected(destination) },
                icon = { Icon(
                    painter = painterResource(destination.icon),
                    contentDescription = label.toString(),
                    modifier = Modifier.size(28.dp)
                ) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.primary,
                    selectedTextColor = MaterialTheme.colorScheme.primary,
                    unselectedIconColor = MaterialTheme.colorScheme.onBackground,
                    unselectedTextColor = MaterialTheme.colorScheme.onBackground,
                    indicatorColor = Color.Transparent
                )
            )
        }
    }
}

@Preview
@Composable
private fun MainNavigationBottomBarPreview() {
    SaltPepperTheme {
        MainNavigationBottomBar(
            selectedSection = MainNavigationDestinations.HOME,
            onSectionSelected = {}
        )
    }
}