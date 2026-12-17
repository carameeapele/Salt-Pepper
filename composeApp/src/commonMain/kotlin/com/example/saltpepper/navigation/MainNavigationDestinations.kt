package com.example.saltpepper.navigation

import com.example.saltpepper.core.ui.icon.SaltPepperIcons
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource
import saltpepper.core.ui.generated.resources.Res
import saltpepper.core.ui.generated.resources.home_tab
import saltpepper.core.ui.generated.resources.menu_tab
import saltpepper.core.ui.generated.resources.profile_tab
import saltpepper.core.ui.generated.resources.recipes_tab
import saltpepper.core.ui.generated.resources.shopping_tab

enum class MainNavigationDestinations(
    val icon: DrawableResource,
    val label: StringResource
) {
    HOME(
        icon = SaltPepperIcons.Home,
        label = Res.string.home_tab
    ),
    RECIPES(
        icon = SaltPepperIcons.ForkSpoon,
        label = Res.string.recipes_tab
    ),
    MENU(
        icon = SaltPepperIcons.MenuBook,
        label = Res.string.menu_tab
    ),
    SHOPPING(
        icon = SaltPepperIcons.ShoppingCart,
        label = Res.string.shopping_tab
    ),
    PROFILE(
        icon = SaltPepperIcons.Profile,
        label = Res.string.profile_tab
    )
}