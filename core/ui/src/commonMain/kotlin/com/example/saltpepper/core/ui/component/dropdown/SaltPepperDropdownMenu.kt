package com.example.saltpepper.core.ui.component.dropdown

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@Composable
fun SaltPepperDropdownMenu(
    modifier: Modifier = Modifier,
    expanded: Boolean,
    onDismissRequest: () -> Unit,
    content: @Composable ColumnScope.() -> Unit
) {
    DropdownMenu(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.surface,
        expanded = expanded,
        onDismissRequest = onDismissRequest,
        content = content
    )
}
