package com.example.saltpepper

import android.app.Application
import com.example.saltpepper.core.session.initializeSessionStorage
import com.example.saltpepper.core.ui.theme.initializeThemePreferenceStorage
import com.example.saltpepper.di.initKoin

class MainApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        initializeSessionStorage(this)
        initializeThemePreferenceStorage(this)
        initKoin()
    }
}