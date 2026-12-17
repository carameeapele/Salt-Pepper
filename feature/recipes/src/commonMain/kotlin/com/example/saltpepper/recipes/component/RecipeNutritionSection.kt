package com.example.saltpepper.recipes.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.saltpepper.core.ui.theme.SaltPepperTheme
import com.example.saltpepper.data.recipe.model.RecipeNutrition
import org.jetbrains.compose.resources.stringResource
import saltpepper.core.ui.generated.resources.Res
import saltpepper.core.ui.generated.resources.nutrition_carbs
import saltpepper.core.ui.generated.resources.nutrition_fat
import saltpepper.core.ui.generated.resources.nutrition_fibre
import saltpepper.core.ui.generated.resources.nutrition_kcal
import saltpepper.core.ui.generated.resources.nutrition_percent_of_kcal
import saltpepper.core.ui.generated.resources.nutrition_protein
import saltpepper.core.ui.generated.resources.nutrition_salt
import saltpepper.core.ui.generated.resources.nutrition_saturates
import saltpepper.core.ui.generated.resources.nutrition_sugars
import saltpepper.core.ui.generated.resources.recipe_nutrition_partial
import kotlin.math.roundToInt

private const val KCAL_PER_GRAM_PROTEIN = 4.0
private const val KCAL_PER_GRAM_CARBS = 4.0
private const val KCAL_PER_GRAM_FAT = 9.0

@Composable
fun RecipeNutritionSection(
    nutrition: RecipeNutrition,
    modifier: Modifier = Modifier,
) {
    val proteinColor = MaterialTheme.colorScheme.primary
    val carbsColor = MaterialTheme.colorScheme.secondary
    val fatColor = MaterialTheme.colorScheme.tertiary

    val proteinKcal = nutrition.proteinGrams * KCAL_PER_GRAM_PROTEIN
    val carbsKcal = nutrition.carbsGrams * KCAL_PER_GRAM_CARBS
    val fatKcal = nutrition.fatGrams * KCAL_PER_GRAM_FAT
    val macroKcal = proteinKcal + carbsKcal + fatKcal

    fun percent(kcal: Double) = if (macroKcal > 0) (kcal / macroKcal * 100).roundToInt() else 0

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surfaceVariant
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = nutrition.calories.roundToInt().toString(),
                    style = MaterialTheme.typography.displayMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = stringResource(Res.string.nutrition_kcal),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
            }

            if (macroKcal > 0) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(12.dp)
                        .clip(RoundedCornerShape(6.dp)),
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    listOf(
                        proteinKcal to proteinColor,
                        carbsKcal to carbsColor,
                        fatKcal to fatColor
                    ).filter { it.first > 0 }.forEach { (kcal, color) ->
                        Box(
                            modifier = Modifier
                                .weight(kcal.toFloat())
                                .height(12.dp)
                                .background(color)
                        )
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MacroColumn(
                    label = stringResource(Res.string.nutrition_protein),
                    grams = nutrition.proteinGrams,
                    percent = percent(proteinKcal),
                    color = proteinColor,
                    modifier = Modifier.weight(1f)
                )
                MacroColumn(
                    label = stringResource(Res.string.nutrition_carbs),
                    grams = nutrition.carbsGrams,
                    percent = percent(carbsKcal),
                    color = carbsColor,
                    modifier = Modifier.weight(1f)
                )
                MacroColumn(
                    label = stringResource(Res.string.nutrition_fat),
                    grams = nutrition.fatGrams,
                    percent = percent(fatKcal),
                    color = fatColor,
                    modifier = Modifier.weight(1f)
                )
            }

            val details = listOf(
                stringResource(Res.string.nutrition_sugars) to nutrition.sugarGrams,
                stringResource(Res.string.nutrition_saturates) to nutrition.saturatedFatGrams,
                stringResource(Res.string.nutrition_fibre) to nutrition.fiberGrams,
                stringResource(Res.string.nutrition_salt) to nutrition.saltGrams,
            ).mapNotNull { (label, value) -> value?.let { label to it } }

            if (details.isNotEmpty()) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    details.forEach { (label, value) ->
                        DetailRow(
                            label = label,
                            grams = value,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

            }

            if (nutrition.isPartial) {
                Text(
                    text = stringResource(Res.string.recipe_nutrition_partial),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun MacroColumn(
    label: String,
    grams: Double,
    percent: Int,
    color: Color,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(color)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium
            )
        }
        Text(
            text = "${formatGrams(grams)} g",
            style = MaterialTheme.typography.titleMedium,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp
        )
        Text(
            text = stringResource(Res.string.nutrition_percent_of_kcal, percent),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun DetailRow(
    label: String,
    grams: Double,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = "${formatGrams(grams)} g",
            style = MaterialTheme.typography.bodyMedium,
            fontFamily = FontFamily.Monospace
        )
    }
}

private fun formatGrams(value: Double): String {
    val rounded = (value * 10).roundToInt() / 10.0
    return if (rounded % 1.0 == 0.0) rounded.toLong().toString() else rounded.toString()
}

@Preview
@Composable
private fun RecipeNutritionSectionPreview() {
    SaltPepperTheme {
        RecipeNutritionSection(
            nutrition = RecipeNutrition(
                calories = 585.0,
                proteinGrams = 105.6,
                carbsGrams = 5.3,
                fatGrams = 13.8,
                sugarGrams = 4.5,
                saturatedFatGrams = 3.0,
                fiberGrams = 0.2,
                saltGrams = 0.5,
                isPartial = true
            )
        )
    }
}
