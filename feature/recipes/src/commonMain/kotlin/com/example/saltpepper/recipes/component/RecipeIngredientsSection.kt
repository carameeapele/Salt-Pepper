package com.example.saltpepper.recipes.component

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.saltpepper.core.ui.theme.SaltPepperTheme
import com.example.saltpepper.core.ui.util.label
import com.example.saltpepper.data.recipe.model.Ingredient
import org.jetbrains.compose.resources.stringResource
import saltpepper.core.ui.generated.resources.Res
import saltpepper.core.ui.generated.resources.ingredient_use_english_name

@Composable
fun RecipeIngredientsSection(
    modifier: Modifier = Modifier,
    ingredients: List<Ingredient>,
    onCheck: (Boolean) -> Unit
) {
    val useEnglishName = stringResource(Res.string.ingredient_use_english_name).toBoolean()

    Column(modifier = modifier) {
        ingredients.forEach { ingredient ->
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Checkbox(
                    checked = false,
                    onCheckedChange = onCheck,
                )
                Text(
                    text = ingredient.displayText(useEnglishName),
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        }
    }
}

@Composable
private fun Ingredient.displayText(useEnglishName: Boolean): String {
    val unitLabel = unit?.label()
    return buildString {
        quantity?.let { append(formatQuantity(it)).append(' ') }
        unitLabel?.let { append(it).append(' ') }
        append(if (useEnglishName) nameEn else name)
        preparation?.let { append(", ").append(it) }
    }
}

private fun formatQuantity(value: Double): String =
    if (value % 1.0 == 0.0) value.toLong().toString() else value.toString()

@Preview
@Composable
private fun RecipeIngredientsSectionPreview() {
    SaltPepperTheme {
        RecipeIngredientsSection(
            ingredients = listOf(
                Ingredient(
                    rawText = "2 Tomatoes, chopped",
                    name = "Tomato",
                    nameEn = "Tomato",
                    quantity = 2.0,
                    unit = null,
                    preparation = "Chopped",
                    isOptional = false
                )
            ),
            onCheck = {}
        )
    }
}