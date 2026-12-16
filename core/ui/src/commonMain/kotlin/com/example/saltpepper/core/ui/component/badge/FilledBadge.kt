package com.example.saltpepper.core.ui.component.badge

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import org.jetbrains.compose.resources.DrawableResource

@Composable
fun FilledBadge(
    modifier: Modifier = Modifier,
    text: String,
    leftIcon: DrawableResource? = null,
    rightIcon: DrawableResource? = null,
    containerColor: Color,
    contentColor: Color,
    badgeVariant: BadgeVariant = BadgeVariant.MEDIUM
) {
    Box(
        modifier = modifier
            .background(
                color = containerColor,
                shape = RoundedCornerShape(badgeVariant.cornerRadius)
            )
            .padding(
                horizontal = badgeVariant.horizontalPadding,
                vertical = badgeVariant.verticalPadding
            )
    ) {
        Badge(
            modifier = modifier,
            text = text,
            contentColor = contentColor,
            leftIcon = leftIcon,
            rightIcon = rightIcon,
            badgeVariant = badgeVariant
        )
    }
}