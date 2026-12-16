package com.example.saltpepper.core.ui.theme

import com.example.saltpepper.core.ui.model.ThemeMode
import kotlin.test.Test
import kotlin.test.assertEquals

class ThemeSettingsTest {
    @Test
    fun defaultsToSystemAndPersistsSelection() {
        val store = FakeThemePreferenceStore()
        val settings = ThemeSettings(store)

        assertEquals(ThemeMode.SYSTEM, settings.themeMode.value)

        settings.setThemeMode(ThemeMode.DARK)

        assertEquals("DARK", store.value)
        assertEquals(ThemeMode.DARK, settings.themeMode.value)
    }

    @Test
    fun invalidSavedValueDefaultsToSystem() {
        val settings = ThemeSettings(FakeThemePreferenceStore(value = "invalid"))

        assertEquals(ThemeMode.SYSTEM, settings.themeMode.value)
    }

    private class FakeThemePreferenceStore(var value: String? = null) : ThemePreferenceStore {
        override fun read(): String? = value

        override fun write(value: String) {
            this.value = value
        }
    }
}
