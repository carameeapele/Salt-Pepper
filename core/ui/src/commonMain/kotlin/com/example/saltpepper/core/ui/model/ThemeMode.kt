package com.example.saltpepper.core.ui.model

import org.jetbrains.compose.resources.StringResource
import saltpepper.core.ui.generated.resources.Res
import saltpepper.core.ui.generated.resources.theme_light
import saltpepper.core.ui.generated.resources.theme_system

enum class ThemeMode(
    text: StringResource
){
    SYSTEM(
        text = Res.string.theme_system
    ),
    LIGHT(
        text = Res.string.theme_light
    ),
    DARK(
        text = Res.string.theme_system
    )
}