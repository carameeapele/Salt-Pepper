package com.example.saltpepper.navigation

import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import com.example.saltpepper.home.navigation.HomeDestinations
import com.example.saltpepper.home.navigation.homeNavigation
import com.example.saltpepper.menu.navigation.MenuDestinations
import com.example.saltpepper.menu.navigation.menuNavigation
import com.example.saltpepper.menu.viewmodel.MenuViewModel
import com.example.saltpepper.profile.navigation.ProfileDestinations
import com.example.saltpepper.profile.navigation.profileNavigation
import com.example.saltpepper.profile.viewmodel.HouseholdSetupAfterRegistrationViewModel
import com.example.saltpepper.recipes.navigation.RecipesDestinations
import com.example.saltpepper.recipes.navigation.recipesNavigation
import com.example.saltpepper.shopping.navigation.ShoppingDestinations
import com.example.saltpepper.shopping.navigation.shoppingNavigation
import kotlinx.serialization.Serializable
import org.jetbrains.compose.resources.StringResource
import saltpepper.core.ui.generated.resources.Res
import saltpepper.core.ui.generated.resources.change_password_title
import saltpepper.core.ui.generated.resources.edit_household
import saltpepper.core.ui.generated.resources.profile_favorites_card_title
import saltpepper.core.ui.generated.resources.recipe_details_title
import saltpepper.core.ui.generated.resources.settings_title

@Serializable
object MainDestination

@Composable
fun MainNavigation(
    navController: NavHostController,
    onLogout: () -> Unit,
    onAccountDeleted: () -> Unit,
    householdSetupViewModel: HouseholdSetupAfterRegistrationViewModel,
    menuViewModel: MenuViewModel,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = HomeDestinations.Home,
        modifier = modifier,
        enterTransition = {
            val direction = sectionTransitionDirection(
                initialState.destination.mainSection(), targetState.destination.mainSection()
            )
            slideInHorizontally(initialOffsetX = { width -> width * direction })
        },
        exitTransition = {
            val direction = sectionTransitionDirection(
                initialState.destination.mainSection(), targetState.destination.mainSection()
            )
            slideOutHorizontally(targetOffsetX = { width -> -width * direction })
        },
        popEnterTransition = {
            val direction = sectionTransitionDirection(
                initialState.destination.mainSection(), targetState.destination.mainSection()
            )
            slideInHorizontally(initialOffsetX = { width -> width * direction })
        },
        popExitTransition = {
            val direction = sectionTransitionDirection(
                initialState.destination.mainSection(), targetState.destination.mainSection()
            )
            slideOutHorizontally(targetOffsetX = { width -> -width * direction })
        }
    ) {
        homeNavigation(
            onNavigateToBrowseRecipes = { navController.navigateToSection(MainNavigationDestinations.RECIPES) },
            onPlanMeals = { navController.navigateToSection(MainNavigationDestinations.MENU) }
        )
        recipesNavigation(
            onRecipeClick = { recipeId ->
                navController.navigate(RecipesDestinations.Details(recipeId)) { launchSingleTop = true }
            }
        )
        shoppingNavigation()
        menuNavigation(
            viewModel = menuViewModel,
            onEditMenu = {
                navController.navigate(MenuDestinations.EditMenu) { launchSingleTop = true }
            },
            onCloseEditMenu = { navController.popBackStack() },
            onEditMenuPlan = {
                navController.navigate(ProfileDestinations.HouseholdEdit) { launchSingleTop = true }
            },
            onRecipeClick = { recipeId ->
                navController.navigate(RecipesDestinations.Details(recipeId)) { launchSingleTop = true }
            }
        )
        profileNavigation(
            onLogout = onLogout,
            onAccountDeleted = onAccountDeleted,
            onHouseholdEdit = {
                navController.navigate(ProfileDestinations.HouseholdEdit) { launchSingleTop = true }
            },
            householdSetupViewModel = householdSetupViewModel,
            onHouseholdEditFinished = { navController.popBackStack() },
            onNavigateToBrowseRecipes = { navController.navigateToSection(MainNavigationDestinations.HOME) },
            onNavigateToSettings = { navController.navigate(ProfileDestinations.Settings) { launchSingleTop = true } },
            onNavigateToChangePassword = { navController.navigate(ProfileDestinations.ChangePassword) { launchSingleTop = true } },
            onPasswordChanged = { navController.popBackStack(ProfileDestinations.Settings, inclusive = false) },
            onNavigateToFavoriteRecipes = { navController.navigate(ProfileDestinations.Favorites) { launchSingleTop = true } },
            onRecipeClick = { recipeId ->
                navController.navigate(RecipesDestinations.Details(recipeId)) { launchSingleTop = true }
            }
        )
    }
}

internal fun NavDestination.mainSection(): MainNavigationDestinations? =
    hierarchy.firstNotNullOfOrNull { destination ->
        when {
            destination.hasRoute<HomeDestinations.Home>() -> MainNavigationDestinations.HOME
            destination.hasRoute<RecipesDestinations.Recipes>() -> MainNavigationDestinations.RECIPES
            destination.hasRoute<ShoppingDestinations.Shopping>() -> MainNavigationDestinations.SHOPPING
            destination.hasRoute<MenuDestinations.Menu>() -> MainNavigationDestinations.MENU
            destination.hasRoute<MenuDestinations.EditMenu>() -> MainNavigationDestinations.MENU
            destination.hasRoute<ProfileDestinations.Profile>() -> MainNavigationDestinations.PROFILE
            destination.hasRoute<ProfileDestinations.Settings>() -> MainNavigationDestinations.PROFILE
            destination.hasRoute<ProfileDestinations.ChangePassword>() -> MainNavigationDestinations.PROFILE
            destination.hasRoute<ProfileDestinations.Favorites>() -> MainNavigationDestinations.PROFILE
            destination.hasRoute<ProfileDestinations.HouseholdEdit>() -> MainNavigationDestinations.PROFILE
            else -> null
        }
    }

internal fun NavDestination.nestedScreenTitle(): StringResource? = when {
    hasRoute<RecipesDestinations.Details>() -> Res.string.recipe_details_title
    hasRoute<ProfileDestinations.Settings>() -> Res.string.settings_title
    hasRoute<ProfileDestinations.ChangePassword>() -> Res.string.change_password_title
    hasRoute<ProfileDestinations.Favorites>() -> Res.string.profile_favorites_card_title
    hasRoute<ProfileDestinations.HouseholdEdit>() -> Res.string.edit_household
    else -> null
}

internal fun sectionTransitionDirection(
    from: MainNavigationDestinations?,
    to: MainNavigationDestinations?
): Int {
    if (from == null || to == null) return 0
    return to.ordinal.compareTo(from.ordinal)
}

internal fun NavHostController.navigateToSection(section: MainNavigationDestinations) {
    if (currentDestination?.mainSection() == section) return

    val route = when (section) {
        MainNavigationDestinations.HOME -> HomeDestinations.Home
        MainNavigationDestinations.RECIPES -> RecipesDestinations.Recipes
        MainNavigationDestinations.SHOPPING -> ShoppingDestinations.Shopping
        MainNavigationDestinations.MENU -> MenuDestinations.Menu
        MainNavigationDestinations.PROFILE -> ProfileDestinations.Profile
    }
    navigate(route) {
        popUpTo(graph.findStartDestination().id)
        launchSingleTop = true
    }
}