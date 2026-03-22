package com.omniassist.shared.travel

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

object TravelDatasetLoader {
    private val json = Json { ignoreUnknownKeys = true }

    fun loadDestinations(): List<Destination> {
        val payload = readResource("travel_destinations.json")
        val root = json.parseToJsonElement(payload).jsonObject
        val destinations = root["destinations"]?.jsonArray ?: JsonArray(emptyList())
        return destinations.mapNotNull { element -> element.toDestinationOrNull() }
    }
}

expect fun readResource(path: String): String

private fun JsonElement.toDestinationOrNull(): Destination? {
    val obj = jsonObject
    val name = obj["destinationName"]?.jsonPrimitive?.content ?: return null
    val averageDailyCost = obj["averageDailyCost"].toIntOrZero()
    val categories = obj["categories"]?.jsonArray?.mapNotNull { it.asStringOrNull() }
        ?: emptyList()
    val attractions = obj["attractions"]?.jsonArray
        ?.mapNotNull { it.toAttractionOrNull() }
        ?: emptyList()
    return Destination(
        destinationName = name,
        averageDailyCost = averageDailyCost,
        categories = categories,
        attractions = attractions
    )
}

private fun JsonElement.toAttractionOrNull(): Attraction? {
    val obj = jsonObject
    val name = obj["name"]?.jsonPrimitive?.content ?: return null
    val category = obj["category"]?.jsonPrimitive?.content ?: ""
    val estimatedCost = obj["estimatedCost"].toIntOrZero()
    val recommendedDurationHours = obj["recommendedDurationHours"].toIntOrZero()
    return Attraction(
        name = name,
        category = category,
        estimatedCost = estimatedCost,
        recommendedDurationHours = recommendedDurationHours
    )
}

private fun JsonElement?.asStringOrNull(): String? {
    return this?.jsonPrimitive?.content
}

private fun JsonElement?.toIntOrZero(): Int {
    val raw = this?.jsonPrimitive?.content ?: return 0
    return raw.toIntOrNull() ?: 0
}
