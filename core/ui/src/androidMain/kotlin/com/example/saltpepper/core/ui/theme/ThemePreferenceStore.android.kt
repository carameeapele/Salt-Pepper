package com.example.saltpepper.core.ui.theme

import android.content.Context

private const val PREFERENCES_NAME = "salt_pepper_preferences"
private const val THEME_MODE_KEY = "theme_mode"
private val storageLock = Any()
private var applicationContext: Context? = null

fun initializeThemePreferenceStorage(context: Context) {
    synchronized(storageLock) {
        applicationContext = context.applicationContext
    }
}

actual fun createThemePreferenceStore(): ThemePreferenceStore = AndroidThemePreferenceStore()

private class AndroidThemePreferenceStore : ThemePreferenceStore {
    override fun read(): String? = preferences().getString(THEME_MODE_KEY, null)

    override fun write(value: String) {
        check(preferences().edit().putString(THEME_MODE_KEY, value).commit()) {
            "Unable to save theme preference"
        }
    }

    private fun preferences() = synchronized(storageLock) {
        checkNotNull(applicationContext) { "Theme preference storage has not been initialized" }
            .getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)
    }
}
