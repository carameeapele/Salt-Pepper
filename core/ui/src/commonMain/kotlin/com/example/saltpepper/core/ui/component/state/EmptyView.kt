package com.example.saltpepper.core.ui.component.state

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import org.jetbrains.compose.resources.DrawableResource

@Composable
fun EmptyView(
    modifier: Modifier = Modifier,
    title: String,
    imageId: DrawableResource,
    isFullSize: Boolean = true,
    message: String? = null,
    textButton: String? = null,
    buttonAction: () -> Unit = {}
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