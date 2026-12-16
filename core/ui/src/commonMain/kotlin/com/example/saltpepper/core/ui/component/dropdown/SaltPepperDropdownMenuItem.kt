package com.example.saltpepper.core.ui.component.dropdown

import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource

@Composable
fun SaltPepperDropdownMenuItem(
    modifier: Modifier = Modifier,
    text: String,
    onClick: () -> Unit,
    icon: DrawableResource? = null,
    enabled: Boolean = true,
    trailingIcon: @Composable (() -> Unit)? = null
) {
    DropdownMenuItem(
        modifier = modifier,
        text = {
            Text(
                text = text
            )
        },
        onClick = onClick,
        enabled = enabled,
        leadingIcon = icon?.let { resource ->
            {
                Icon(
                    painter = painterResource(resource),
                    contentDescription = null
                )
            }
        },
        trailingIcon = trailingIcon
    )
}
