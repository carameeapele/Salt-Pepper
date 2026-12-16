package com.example.saltpepper.core.ui.util

import androidx.compose.runtime.Composable
import com.example.saltpepper.core.common.model.MeasuringUnit
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import saltpepper.core.ui.generated.resources.Res
import saltpepper.core.ui.generated.resources.unit_bunch
import saltpepper.core.ui.generated.resources.unit_can
import saltpepper.core.ui.generated.resources.unit_cl
import saltpepper.core.ui.generated.resources.unit_clove
import saltpepper.core.ui.generated.resources.unit_g
import saltpepper.core.ui.generated.resources.unit_kg
import saltpepper.core.ui.generated.resources.unit_l
import saltpepper.core.ui.generated.resources.unit_ml
import saltpepper.core.ui.generated.resources.unit_piece
import saltpepper.core.ui.generated.resources.unit_pinch
import saltpepper.core.ui.generated.resources.unit_sachet
import saltpepper.core.ui.generated.resources.unit_slice
import saltpepper.core.ui.generated.resources.unit_tbsp
import saltpepper.core.ui.generated.resources.unit_to_taste
import saltpepper.core.ui.generated.resources.unit_tsp

val MeasuringUnit.labelResource: StringResource
    get() = when (this) {
        MeasuringUnit.GRAM -> Res.string.unit_g
        MeasuringUnit.KILOGRAM -> Res.string.unit_kg
        MeasuringUnit.MILLILITER -> Res.string.unit_ml
        MeasuringUnit.CENTILITER -> Res.string.unit_cl
        MeasuringUnit.LITER -> Res.string.unit_l
        MeasuringUnit.TABLESPOON -> Res.string.unit_tbsp
        MeasuringUnit.TEASPOON -> Res.string.unit_tsp
        MeasuringUnit.PIECE -> Res.string.unit_piece
        MeasuringUnit.CLOVE -> Res.string.unit_clove
        MeasuringUnit.SLICE -> Res.string.unit_slice
        MeasuringUnit.PINCH -> Res.string.unit_pinch
        MeasuringUnit.BUNCH -> Res.string.unit_bunch
        MeasuringUnit.SACHET -> Res.string.unit_sachet
        MeasuringUnit.CAN -> Res.string.unit_can
        MeasuringUnit.TO_TASTE -> Res.string.unit_to_taste
    }

@Composable
fun MeasuringUnit.label(): String = stringResource(labelResource)
