package com.example.saltpepper.recipes.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.saltpepper.core.ui.component.badge.Badge
import com.example.saltpepper.core.ui.component.badge.BadgeVariant
import com.example.saltpepper.core.ui.theme.SaltPepperTheme
import com.example.saltpepper.data.recipe.model.RecipeStep
import org.jetbrains.compose.resources.stringResource
import saltpepper.core.ui.generated.resources.Res
import saltpepper.core.ui.generated.resources.profile_recipe_minutes
import saltpepper.core.ui.generated.resources.recipe_oven_temperature

@Composable
fun RecipeStepsSection(
    modifier: Modifier = Modifier,
    steps: List<RecipeStep>
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        steps.forEach { step ->
            var checked by rememberSaveable(step.index) { mutableStateOf(false) }

            Row(
                verticalAlignment = Alignment.Top
            ) {
                Box(
                    modifier = Modifier
                        .padding(end = 12.dp)
                        .size(38.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(
                            if (checked) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.primaryContainer
                        )
                        .toggleable(
                            value = checked,
                            role = Role.Checkbox,
                            onValueChange = { checked = it }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    if (checked) {
                        Icon(
                            imageVector = Icons.Filled.Check,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                    } else {
                        Text(
                            text = step.index.toString().padStart(2, '0'),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = step.text,
                        modifier = Modifier.alpha(if (checked) 0.5f else 1f)
                    )
                    Row(
                        modifier = Modifier.alpha(if (checked) 0.5f else 1f),
                        horizontalArrangement = Arrangement.spacedBy(18.dp)
                    ) {
                        if (step.durationMinutes > 0) {
                            Badge(
                                text = stringResource(Res.string.profile_recipe_minutes, step.durationMinutes),
                                badgeVariant = BadgeVariant.SMALL,
                                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                        step.ovenTemperatureCelsius?.let {
                            Badge(
                                text = stringResource(Res.string.recipe_oven_temperature, it),
                                badgeVariant = BadgeVariant.SMALL,
                                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }

                    step.tip?.takeIf { it.isNotBlank() }?.let { Text(it) }
                }
            }
        }
    }
}

@Preview
@Composable
private fun RecipeStepsSectionPreview() {
    SaltPepperTheme {
        RecipeStepsSection(
            steps = listOf(
                RecipeStep(
                    index = 1,
                    text = "Preheat the oven to 180°C",
                    durationMinutes = 10,
                    ovenTemperatureCelsius = 180,
                    tip = "Use a fan oven for even heating"
                )
            )
        )
    }
}