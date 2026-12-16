package com.example.saltpepper.profile.screen

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Password
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.saltpepper.core.ui.component.navigationmenu.MenuItem
import com.example.saltpepper.core.ui.component.navigationmenu.NavigationMenu
import com.example.saltpepper.core.ui.theme.SaltPepperTheme
import org.jetbrains.compose.resources.stringResource
import saltpepper.core.ui.generated.resources.Res
import saltpepper.core.ui.generated.resources.change_password_button

@Composable
fun LoginSecurityScreen(
    onNavigateToChangePassword: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxSize()) {
        NavigationMenu(
            items = listOf(
                MenuItem(
                    icon = Icons.Outlined.Password,
                    label = stringResource(Res.string.change_password_button),
                    onClick = onNavigateToChangePassword
                )
            )
        )
    }
}

@Preview
@Composable
private fun LoginSecurityScreenPreview() {
    SaltPepperTheme {
        LoginSecurityScreen(onNavigateToChangePassword = {})
    }
}
