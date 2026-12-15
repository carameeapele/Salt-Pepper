package com.example.saltpepper.menu.component

import androidx.compose.foundation.layout.Box
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.example.saltpepper.core.ui.component.dropdown.SaltPepperDropdownMenu
import com.example.saltpepper.core.ui.component.dropdown.SaltPepperDropdownMenuItem
import com.example.saltpepper.core.ui.icon.SaltPepperIcons
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import saltpepper.core.ui.generated.resources.Res
import saltpepper.core.ui.generated.resources.household_settings
import saltpepper.core.ui.generated.resources.menu_more_actions
import saltpepper.core.ui.generated.resources.plan_menu_again

@Composable
fun MenuActionsDropdownMenu(
    onGenerate: () -> Unit,
    onEditMenuPlan: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    var expanded by remember { mutableStateOf(false) }

    Box(modifier) {
        IconButton(onClick = { expanded = true }, enabled = enabled) {
            Icon(
                painter = painterResource(SaltPepperIcons.More),
                contentDescription = stringResource(Res.string.menu_more_actions)
            )
        }
        SaltPepperDropdownMenu(
            expanded = expanded && enabled,
            onDismissRequest = { expanded = false }
        ) {
            SaltPepperDropdownMenuItem(
                text = stringResource(Res.string.plan_menu_again),
                icon = SaltPepperIcons.Regenerate,
                onClick = {
                    expanded = false
                    onGenerate()
                }
            )
            SaltPepperDropdownMenuItem(
                text = stringResource(Res.string.household_settings),
                icon = SaltPepperIcons.Home,
                onClick = {
                    expanded = false
                    onEditMenuPlan()
                }
            )
        }
    }
}
