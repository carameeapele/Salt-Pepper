package com.example.saltpepper.core.common.model

enum class MeasuringUnit(
    val apiValue: String,
) {
    GRAM(
        apiValue = "g"
    ),
    KILOGRAM(
        apiValue = "kg"
    ),
    MILLILITER(
        apiValue = "ml"
    ),
    CENTILITER(
        apiValue = "cl"
    ),
    LITER(
        apiValue = "l"
    ),
    TABLESPOON(
        apiValue = "cuillere_a_soupe"
    ),
    TEASPOON(
        apiValue = "cuillere_a_cafe"
    ),
    PIECE(
        apiValue = "piece"
    ),
    CLOVE(
        apiValue = "gousse"
    ),
    SLICE(
        apiValue = "tranche"
    ),
    PINCH(
        apiValue = "pincee"
    ),
    BUNCH(
        apiValue = "botte"
    ),
    SACHET(
        apiValue = "sachet"
    ),
    CAN(
        apiValue = "boite"
    ),
    TO_TASTE(
        apiValue = "au_gout"
    );

    companion object {
        fun fromApiValue(value: String?): MeasuringUnit? =
            entries.firstOrNull { it.apiValue == value }
    }
}