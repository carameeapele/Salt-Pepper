package com.example.saltpepper.menu.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.saltpepper.core.common.model.MealSlot
import com.example.saltpepper.core.common.model.MealType
import com.example.saltpepper.core.common.model.WeekDay
import com.example.saltpepper.core.ui.component.button.ButtonVariant
import com.example.saltpepper.core.ui.component.button.PrimaryButton
import com.example.saltpepper.core.ui.icon.SaltPepperIcons
import com.example.saltpepper.core.ui.theme.SaltPepperTheme
import com.example.saltpepper.core.ui.util.label
import com.example.saltpepper.data.menu.model.MenuItem
import com.example.saltpepper.data.recipe.model.Recipe
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import saltpepper.core.ui.generated.resources.Res
import saltpepper.core.ui.generated.resources.household_minutes
import saltpepper.core.ui.generated.resources.keep
import saltpepper.core.ui.generated.resources.kept
import saltpepper.core.ui.generated.resources.menu_empty_meal
import saltpepper.core.ui.generated.resources.menu_slot_and_serving
import saltpepper.core.ui.generated.resources.replace

// TODO: add recipe image
@Composable
fun MealCard(
    modifier: Modifier = Modifier,
    meal: MenuItem,
    enabled: Boolean,
    onToggleKeep: () -> Unit
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
            contentColor = MaterialTheme.colorScheme.onSurface
        )
    ) {
        Column(
            modifier = modifier.padding(vertical = 10.dp, horizontal = 12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = stringResource(
                    Res.string.menu_slot_and_serving,
                    stringResource(meal.slot.meal.label),
                    meal.servings
                ).uppercase(),
                style = MaterialTheme.typography.labelMedium
            )
            Text(
                text = meal.recipe?.title ?: stringResource(Res.string.menu_empty_meal),
                style = MaterialTheme.typography.titleLarge
            )
            meal.side?.let {
                Text(
                    text = it.title,
                    style = MaterialTheme.typography.titleMedium)
            }
            meal.recipe?.totalTimeMinutes?.let {
                // TODO: when >60 min change to h
                MenuCardTag(
                    text = stringResource(Res.string.household_minutes, it),
                    icon = painterResource(SaltPepperIcons.Clock)
                )
                // TODO: add calories
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                PrimaryButton(
                    buttonVariant = ButtonVariant.SMALL,
                    onClick = onToggleKeep,
                    text = stringResource(if (meal.locked) Res.string.kept else Res.string.keep),
                    leftIcon = if (meal.locked) SaltPepperIcons.Lock else SaltPepperIcons.LockOpen,
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    enabled = enabled
                )
                PrimaryButton(
                    buttonVariant = ButtonVariant.SMALL,
                    onClick = {
                        // TODO: implement replace a meal
                    },
                    text = stringResource(Res.string.replace),
                    leftIcon = SaltPepperIcons.Regenerate,
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    enabled = false
                )
            }
        }
    }
}

@Composable
private fun MenuCardTag(
    modifier: Modifier = Modifier,
    text: String,
    icon: Painter
) {
    Row(
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            painter = icon,
            contentDescription = text,
            modifier = modifier.size(16.dp),
        )
        Spacer(modifier = modifier.width(4.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium
        )
    }
}

@Preview
@Composable
private fun MealCardPreview() {
    SaltPepperTheme {
        MealCard(
            meal = MenuItem(
                slot = MealSlot(
                    day = WeekDay.MONDAY,
                    meal = MealType.LUNCH
                ),
                recipe = Recipe("1", "Vegetable curry", 35),
                side = null,
                portion = 1.0,
                servings = 2,
                locked = true
            ),
            enabled = true,
            onToggleKeep = { }
        )
    }
}