package com.example.saltpepper.core.ui.component.navigationmenu

import androidx.compose.ui.graphics.vector.ImageVector

data class MenuItem(
    val icon: ImageVector? = null,
    val label: String,
    val onClick: () -> Unit,
    val enabled: Boolean = true
)
