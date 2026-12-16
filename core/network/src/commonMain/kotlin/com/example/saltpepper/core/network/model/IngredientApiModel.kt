package com.example.saltpepper.core.network.model

import com.example.saltpepper.core.common.model.MeasuringUnit
import kotlinx.serialization.KSerializer
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.SerializationException
import kotlinx.serialization.descriptors.PrimitiveKind
import kotlinx.serialization.descriptors.PrimitiveSerialDescriptor
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder

object MeasuringUnitSerializer : KSerializer<MeasuringUnit> {
    override val descriptor = PrimitiveSerialDescriptor("MeasuringUnit", PrimitiveKind.STRING)

    override fun deserialize(decoder: Decoder): MeasuringUnit {
        val value = decoder.decodeString()
        return MeasuringUnit.fromApiValue(value)
            ?: throw SerializationException("Unknown unit: $value")
    }

    override fun serialize(encoder: Encoder, value: MeasuringUnit) =
        encoder.encodeString(value.apiValue)
}

@Serializable
data class IngredientApiModel(
    @SerialName("raw_text") val rawText: String,
    val name: String,
    @SerialName("name_en") val nameEn: String,
    val quantity: Double? = null,
    @Serializable(with = MeasuringUnitSerializer::class) val unit: MeasuringUnit? = null,
    @SerialName("quantity_estimated") val quantityEstimated: Boolean = false,
    val preparation: String? = null,
    val optional: Boolean = false,
    val ingredient: IngredientMatchApiModel? = null,
    val grams: Double? = null
)

@Serializable
data class IngredientMatchApiModel(
    @SerialName("ingredient_id") val ingredientId: Int,
    val slug: String,
    @SerialName("name_fr") val nameFr: String,
    val confidence: Double,
    val method: IngredientMatchMethod
)

@Serializable
enum class IngredientMatchMethod {
    @SerialName("exact") EXACT,
    @SerialName("partial") PARTIAL,
    @SerialName("fuzzy") FUZZY
}

@Serializable
data class IngredientOptionApiModel(
    val slug: String,
    @SerialName("name_fr") val nameFr: String
)