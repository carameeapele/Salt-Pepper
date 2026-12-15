package com.example.saltpepper.menu.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.material3.IconButton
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

@Composable
fun MenuMealCard(
    modifier: Modifier = Modifier,
    meal: MenuItem,
    onRecipeClick: (String) -> Unit,
    onToggleKeep: () -> Unit
) {
    Card(
        onClick = { (meal.recipe ?: meal.side)?.let { onRecipeClick(it.id) } },
        enabled = meal.recipe != null || meal.side != null,
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
            contentColor = MaterialTheme.colorScheme.onSurface
        ),
        border = if (meal.locked) BorderStroke(
            width = 1.5.dp,
            color = MaterialTheme.colorScheme.primary
        ) else null
    ) {
        // TODO: add recipe image
        Column(
            modifier = modifier
                .padding(vertical = 12.dp, horizontal = 14.dp)
                .fillMaxWidth(),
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
                style = MaterialTheme.typography.titleMedium
            )
            meal.side?.let {
                Text(
                    modifier = Modifier.clickable { onRecipeClick(it.id) },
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
                modifier = modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
            ) {
                IconButton(
                    modifier = modifier.size(24.dp),
                    onClick = {
                        // TODO: implement replace a meal
                    }
                ) {
                    Icon(
                        painter = painterResource(SaltPepperIcons.Regenerate),
                        contentDescription = stringResource(Res.string.replace),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(modifier = modifier.width(12.dp))
                IconButton(
                    modifier = modifier.size(24.dp),
                    onClick = onToggleKeep
                ) {
                    Icon(
                        painter = painterResource(if (meal.locked) SaltPepperIcons.Lock else SaltPepperIcons.LockOpen),
                        contentDescription = stringResource(if (meal.locked) Res.string.kept else Res.string.keep),
                        tint = if (meal.locked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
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
private fun MenuMealCardPreview() {
    SaltPepperTheme {
        MenuMealCard(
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
            onRecipeClick = {},
            onToggleKeep = { }
        )
    }
}