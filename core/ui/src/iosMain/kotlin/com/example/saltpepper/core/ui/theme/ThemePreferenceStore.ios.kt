package com.example.saltpepper.core.ui.theme

import platform.Foundation.NSUserDefaults

private const val THEME_MODE_KEY = "theme_mode"

actual fun createThemePreferenceStore(): ThemePreferenceStore = IosThemePreferenceStore()

private class IosThemePreferenceStore : ThemePreferenceStore {
    override fun read(): String? = NSUserDefaults.standardUserDefaults.stringForKey(THEME_MODE_KEY)

    override fun write(value: String) {
        NSUserDefaults.standardUserDefaults.setObject(value, forKey = THEME_MODE_KEY)
    }
}
