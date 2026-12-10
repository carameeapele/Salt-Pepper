package com.example.saltpepper.core.ui.component.navigationmenu

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.saltpepper.core.ui.theme.SaltPepperTheme

@Composable
fun NavigationMenu(
    items: List<MenuItem>,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .background(
                color = MaterialTheme.colorScheme.surfaceVariant,
                shape = RoundedCornerShape(12.dp)
            )
            .fillMaxWidth()
    ) {
        items.forEach { NavigationMenuItem(it) }
    }
}

@Composable
private fun NavigationMenuItem(
    item: MenuItem
) {
    val contentColor = if (item.enabled) {
        MaterialTheme.colorScheme.onSurface
    } else {
        MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f)
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(
                enabled = item.enabled,
                role = Role.Button,
                onClick = item.onClick
            )
            .padding(vertical = 12.dp, horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (item.icon != null) {
            Icon(
                modifier = Modifier.size(20.dp),
                imageVector = item.icon,
                contentDescription = null,
                tint = contentColor
            )
        }
        Spacer(Modifier.width(8.dp))
        Text(
            modifier = Modifier.weight(1f),
            text = item.label,
            style = MaterialTheme.typography.bodyMedium,
            color = contentColor
        )
        Icon(
            imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Preview
@Composable
private fun NavigationMenuPreview() {
    SaltPepperTheme {
        NavigationMenu(
            items = listOf(
                MenuItem(
                    icon = Icons.Outlined.Lock,
                    label = "Security",
                    onClick = {}
                ),
                MenuItem(
                    icon = Icons.Outlined.Security,
                    label = "Sessions",
                    onClick = {}
                )
            )
        )
    }
}
