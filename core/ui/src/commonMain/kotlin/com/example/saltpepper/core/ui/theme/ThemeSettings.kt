package com.example.saltpepper.core.ui.theme

import com.example.saltpepper.core.ui.model.ThemeMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

interface ThemePreferenceStore {
    fun read(): String?
    fun write(value: String)
}

expect fun createThemePreferenceStore(): ThemePreferenceStore

class ThemeSettings(
    private val store: ThemePreferenceStore
) {
    private val _themeMode = MutableStateFlow(
        store.read()?.let { savedMode ->
            ThemeMode.entries.firstOrNull { it.name == savedMode }
        } ?: ThemeMode.SYSTEM
    )
    val themeMode = _themeMode.asStateFlow()

    fun setThemeMode(mode: ThemeMode) {
        store.write(mode.name)
        _themeMode.value = mode
    }
}
