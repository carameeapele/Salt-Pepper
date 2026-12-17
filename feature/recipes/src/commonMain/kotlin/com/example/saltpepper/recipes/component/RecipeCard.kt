package com.example.saltpepper.recipes.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil3.compose.SubcomposeAsyncImage
import com.example.saltpepper.core.ui.component.badge.Badge
import com.example.saltpepper.core.ui.component.badge.BadgeVariant
import com.example.saltpepper.core.ui.icon.SaltPepperIcons
import com.example.saltpepper.core.ui.theme.SaltPepperTheme
import com.example.saltpepper.data.recipe.model.Recipe
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import saltpepper.core.ui.generated.resources.Res
import saltpepper.core.ui.generated.resources.calories_kcal
import saltpepper.core.ui.generated.resources.duration_hours
import saltpepper.core.ui.generated.resources.duration_hours_minutes
import saltpepper.core.ui.generated.resources.household_minutes
import saltpepper.core.ui.generated.resources.recipe_add_favorite
import saltpepper.core.ui.generated.resources.recipe_remove_favorite
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun RecipeCard(
    modifier: Modifier = Modifier,
    recipe: Recipe,
    onRecipeClick: (String) -> Unit,
    onToggleFavorite: (Recipe) -> Unit
) {
    val minutes = recipe.totalTimeMinutes
    val calories = recipe.caloriesPerServing

    Card(
        onClick = { onRecipeClick(recipe.id) },
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
            contentColor = MaterialTheme.colorScheme.onSurface
        )
    ) {
        Row(
            modifier = Modifier
                .padding(vertical = 12.dp, horizontal = 14.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            recipe.imageUrl?.takeIf { it.isNotBlank() }?.let { imageUrl ->
                SubcomposeAsyncImage(
                    model = imageUrl,
                    contentDescription = recipe.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(88.dp)
                        .clip(RoundedCornerShape(16.dp)),
                    loading = {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(Modifier.size(24.dp))
                        }
                    },
                    error = {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Icon(
                                painter = painterResource(SaltPepperIcons.ImagePlace),
                                contentDescription = null
                            )
                        }
                    }
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = recipe.title,
                    style = MaterialTheme.typography.titleMediumEmphasized,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                recipe.sourceAuthor?.let {
                    Text(
                        text = it,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Bottom
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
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
                    IconButton(
                        modifier = Modifier.size(24.dp),
                        onClick = { onToggleFavorite(recipe) }
                    ) {
                        Icon(
                            painter = painterResource(
                                if (recipe.isFavorite) SaltPepperIcons.HeartFilled else SaltPepperIcons.Heart
                            ),
                            contentDescription = stringResource(
                                if (recipe.isFavorite) Res.string.recipe_remove_favorite
                                else Res.string.recipe_add_favorite
                            ),
                            tint = if (recipe.isFavorite) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.onSurfaceVariant
                        )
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
private fun RecipeCardPreview() {
    SaltPepperTheme {
        RecipeCard(
            recipe = Recipe(
                id = "1",
                title = "Vegetable curry",
                totalTimeMinutes = 80,
                caloriesPerServing = 420.0,
                sourceAuthor = "Chef Camille"
            ),
            onRecipeClick = {},
            onToggleFavorite = {}
        )
    }
}
