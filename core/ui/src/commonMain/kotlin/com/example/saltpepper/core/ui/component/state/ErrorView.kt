package com.example.saltpepper.core.ui.component.state

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import org.jetbrains.compose.resources.DrawableResource

@Composable
fun ErrorView(
    modifier: Modifier = Modifier,
    title: String,
    message: String,
    imageId: DrawableResource? = null,
    isFullSize: Boolean = true,
    textButton: String? = null,
    buttonAction: () -> Unit = {},
) {
    StateView(
        title = title,
        message = message,
        imageId = imageId,
        modifier = modifier,
        isFullSize = isFullSize,
        textButton = textButton,
        buttonAction = buttonAction
    )
}