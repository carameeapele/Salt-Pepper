package com.example.saltpepper.data.menu.di

import com.example.saltpepper.data.menu.datasource.MenuRemoteDataSource
import com.example.saltpepper.data.menu.repository.MenuRepository
import com.example.saltpepper.data.menu.repository.MenuRepositoryImpl
import org.koin.dsl.module

val menuDataModule = module {
    single { MenuRemoteDataSource(get()) }
    single<MenuRepository> { MenuRepositoryImpl(get()) }
}
