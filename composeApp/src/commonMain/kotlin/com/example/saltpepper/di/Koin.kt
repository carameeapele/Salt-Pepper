package com.example.saltpepper.di

import com.example.saltpepper.HomeViewModel
import com.example.saltpepper.authentication.di.authModule
import com.example.saltpepper.core.network.di.networkModule
import com.example.saltpepper.core.session.di.sessionModule
import com.example.saltpepper.core.ui.theme.ThemeSettings
import com.example.saltpepper.core.ui.theme.createThemePreferenceStore
import com.example.saltpepper.data.authentication.di.authenticationDataModule
import com.example.saltpepper.data.menu.di.menuDataModule
import com.example.saltpepper.data.profile.di.profileDataModule
import com.example.saltpepper.data.recipe.di.recipeDataModule
import com.example.saltpepper.menu.viewmodel.MenuViewModel
import com.example.saltpepper.profile.viewmodel.ChangePasswordViewModel
import com.example.saltpepper.profile.viewmodel.FavoritesViewModel
import com.example.saltpepper.profile.viewmodel.HouseholdSetupAfterRegistrationViewModel
import com.example.saltpepper.profile.viewmodel.ProfileViewModel
import com.example.saltpepper.profile.viewmodel.SettingsViewModel
import com.example.saltpepper.recipes.viewmodel.RecipeDetailsViewModel
import com.example.saltpepper.recipes.viewmodel.RecipesViewModel
import com.example.saltpepper.shopping.viewmodel.ShoppingViewModel
import com.example.saltpepper.splash.di.splashModule
import org.koin.core.context.startKoin
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.KoinAppDeclaration
import org.koin.dsl.module

val appModule = module {
    single { ThemeSettings(createThemePreferenceStore()) }
    viewModelOf(::HomeViewModel)
    viewModelOf(::ProfileViewModel)
    viewModelOf(::SettingsViewModel)
    viewModelOf(::ChangePasswordViewModel)
    viewModelOf(::FavoritesViewModel)
    viewModelOf(::MenuViewModel)
    viewModelOf(::ShoppingViewModel)
    viewModelOf(::RecipeDetailsViewModel)
    viewModelOf(::RecipesViewModel)
    viewModelOf(::HouseholdSetupAfterRegistrationViewModel)
}

val allModules = listOf(
    sessionModule,
    networkModule,
    authenticationDataModule,
    profileDataModule,
    recipeDataModule,
    menuDataModule,
    authModule,
    splashModule,
    appModule
)

fun initKoin(appDeclaration: KoinAppDeclaration = {}) = startKoin {
    appDeclaration()
    modules(allModules)
}