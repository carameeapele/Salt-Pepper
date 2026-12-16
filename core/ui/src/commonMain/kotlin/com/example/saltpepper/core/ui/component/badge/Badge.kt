package com.example.saltpepper.core.ui.component.badge

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource

@Composable
fun Badge(
    modifier: Modifier = Modifier,
    text: String,
    contentColor: Color = MaterialTheme.colorScheme.onBackground,
    leftIcon: DrawableResource? = null,
    rightIcon: DrawableResource? = null,
    badgeVariant: BadgeVariant = BadgeVariant.MEDIUM
) {
    Row(
        verticalAlignment = Alignment.CenterVertically
    ) {
        leftIcon?.let {
            Icon(
                painter = painterResource(it),
                contentDescription = text,
                tint = contentColor,
                modifier = modifier.size(badgeVariant.iconSize),
            )
            Spacer(modifier = modifier.width(4.dp))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium.copy(
                fontSize = badgeVariant.textSize
            ),
            color = contentColor
        )
        rightIcon?.let {
            Spacer(modifier = modifier.width(4.dp))
            Icon(
                painter = painterResource(it),
                contentDescription = text,
                tint = contentColor,
                modifier = modifier.size(badgeVariant.iconSize),
            )
        }
    }
}