package com.example.saltpepper.menu.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil3.compose.SubcomposeAsyncImage
import com.example.saltpepper.core.common.model.MealSlot
import com.example.saltpepper.core.common.model.MealType
import com.example.saltpepper.core.common.model.WeekDay
import com.example.saltpepper.core.ui.component.badge.Badge
import com.example.saltpepper.core.ui.component.badge.BadgeVariant
import com.example.saltpepper.core.ui.icon.SaltPepperIcons
import com.example.saltpepper.core.ui.theme.SaltPepperTheme
import com.example.saltpepper.core.ui.util.label
import com.example.saltpepper.data.menu.model.MenuItem
import com.example.saltpepper.data.recipe.model.Recipe
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import saltpepper.core.ui.generated.resources.Res
import saltpepper.core.ui.generated.resources.calories_kcal
import saltpepper.core.ui.generated.resources.duration_hours
import saltpepper.core.ui.generated.resources.duration_hours_minutes
import saltpepper.core.ui.generated.resources.household_minutes
import saltpepper.core.ui.generated.resources.keep
import saltpepper.core.ui.generated.resources.kept
import saltpepper.core.ui.generated.resources.menu_empty_meal
import saltpepper.core.ui.generated.resources.menu_slot_and_serving
import saltpepper.core.ui.generated.resources.replace
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun MenuMealCard(
    modifier: Modifier = Modifier,
    meal: MenuItem,
    isEditMode: Boolean = false,
    onRecipeClick: (String) -> Unit,
    onToggleKeep: () -> Unit
) {
    val minutes = meal.recipe?.totalTimeMinutes
    val calories = meal.recipe?.caloriesPerServing

    Card(
        onClick = { (meal.recipe ?: meal.side)?.let { onRecipeClick(it.id) } },
        enabled = meal.recipe != null || meal.side != null,
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
            contentColor = MaterialTheme.colorScheme.onSurface
        ),
        border = if (meal.locked && isEditMode) BorderStroke(
            width = 1.5.dp,
            color = MaterialTheme.colorScheme.primary
        ) else null
    ) {
        Row(
            modifier = modifier
                .padding(vertical = 12.dp, horizontal = 14.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            (meal.recipe ?: meal.side)?.let { shown ->
                shown.imageUrl?.takeIf { it.isNotBlank() }?.let { imageUrl ->
                    SubcomposeAsyncImage(
                        model = imageUrl,
                        contentDescription = shown.title,
                        contentScale = ContentScale.Crop,
                        modifier = modifier
                            .size(88.dp)
                            .clip(RoundedCornerShape(16.dp)),
                        loading = {
                            Box(
                                modifier = modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(modifier = modifier.size(24.dp))
                            }
                        },
                        error = {
                            Box(
                                modifier = modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    painter = painterResource(SaltPepperIcons.ImagePlace),
                                    contentDescription = null
                                )
                            }
                        }
                    )
                }
            }
            Column(
                modifier = modifier.weight(1f),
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
                    style = MaterialTheme.typography.titleMediumEmphasized
                )
                meal.side?.let {
                    Text(
                        modifier = Modifier.clickable { onRecipeClick(it.id) },
                        text = it.title,
                        style = MaterialTheme.typography.titleMediumEmphasized
                    )
                }

                if (minutes != null || calories != null) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        minutes?.let {
                            Badge(
                                text = formatDuration(it),
                                leftIcon = SaltPepperIcons.Clock,
                                badgeVariant = BadgeVariant.SMALL
                            )
                        }
                        calories?.let {
                            Badge(
                                text = stringResource(Res.string.calories_kcal, it.roundToInt()),
                                leftIcon = SaltPepperIcons.Calories,
                                badgeVariant = BadgeVariant.SMALL
                            )
                        }
                    }
                }
                if (isEditMode) {
                    Row(
                        modifier = modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                    ) {
                        Spacer(modifier = modifier.height(10.dp))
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
    }
}

@Composable
private fun formatDuration(totalMinutes: Int): String {
    val hours = totalMinutes / 60
    val minutes = totalMinutes % 60
    return when {
        hours == 0 -> stringResource(Res.string.household_minutes, minutes)
        minutes == 0 -> stringResource(Res.string.duration_hours, hours)
        else -> stringResource(Res.string.duration_hours_minutes, hours, minutes)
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