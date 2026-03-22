package com.omniassist.shared.travel

data class Destination(
    val destinationName: String,
    val averageDailyCost: Int,
    val categories: List<String>,
    val attractions: List<Attraction>
)

data class Attraction(
    val name: String,
    val category: String,
    val estimatedCost: Int,
    val recommendedDurationHours: Int
)

enum class PlanType {
    Budget,
    Balanced,
    Premium
}

data class TripDay(
    val dayNumber: Int,
    val attractions: List<Attraction>,
    val estimatedCost: Int
)

data class TripPlan(
    val planType: PlanType,
    val estimatedTotalCost: Int,
    val days: List<TripDay>,
    val attractions: List<Attraction>
)
