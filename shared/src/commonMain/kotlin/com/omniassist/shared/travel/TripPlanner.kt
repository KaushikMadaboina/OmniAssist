package com.omniassist.shared.travel

import kotlin.math.ceil
import kotlin.math.roundToInt

object TripPlanner {
    fun generateTripPlans(destination: Destination, days: Int, budget: Int): List<TripPlan> {
        val baseCost = destination.averageDailyCost * days
        val sortedAttractions = destination.attractions.sortedWith(
            compareBy<Attraction> { it.category }.thenBy { it.estimatedCost }
        )

        val budgetPlans = buildPlan(PlanType.Budget, sortedAttractions, days, budget, baseCost, 0.7)
        val balancedPlans = buildPlan(PlanType.Balanced, sortedAttractions, days, budget, baseCost, 1.0)
        val premiumPlans = buildPlan(PlanType.Premium, sortedAttractions, days, budget, baseCost, 1.3)

        return listOf(budgetPlans, balancedPlans, premiumPlans)
    }

    private fun buildPlan(
        type: PlanType,
        attractions: List<Attraction>,
        days: Int,
        budget: Int,
        baseCost: Int,
        multiplier: Double
    ): TripPlan {
        val maxCost = (budget * 1.05).roundToInt()
        val minCost = (budget * 0.6).roundToInt()
        val filtered = when (type) {
            PlanType.Budget -> attractions.filter { it.estimatedCost <= 800 }
            PlanType.Balanced -> attractions.filter { it.estimatedCost <= 1800 }
            PlanType.Premium -> attractions
        }.ifEmpty { attractions }

        val selected = filtered.toMutableList()
        var total = (baseCost * multiplier).roundToInt() + selected.sumOf { it.estimatedCost }

        while (total > maxCost && selected.isNotEmpty()) {
            selected.removeAt(selected.lastIndex)
            total = (baseCost * multiplier).roundToInt() + selected.sumOf { it.estimatedCost }
        }

        if (total < minCost) {
            val extra = attractions.filterNot { selected.contains(it) }.sortedBy { it.estimatedCost }
            for (item in extra) {
                val nextTotal = total + item.estimatedCost
                if (nextTotal <= maxCost) {
                    selected.add(item)
                    total = nextTotal
                }
            }
        }

        val dayBuckets = distribute(selected, days)
        val tripDays = dayBuckets.mapIndexed { index, dayAttractions ->
            TripDay(
                dayNumber = index + 1,
                attractions = dayAttractions,
                estimatedCost = dayAttractions.sumOf { it.estimatedCost }
            )
        }

        return TripPlan(
            planType = type,
            estimatedTotalCost = (baseCost * multiplier).roundToInt() + selected.sumOf { it.estimatedCost },
            days = tripDays,
            attractions = selected
        )
    }

    private fun distribute(attractions: List<Attraction>, days: Int): List<List<Attraction>> {
        if (attractions.isEmpty()) return List(days) { emptyList() }
        val perDay = ceil(attractions.size / days.toDouble()).toInt().coerceAtLeast(1)
        val buckets = mutableListOf<List<Attraction>>()
        var index = 0
        repeat(days) {
            val slice = attractions.drop(index).take(perDay)
            buckets.add(slice)
            index += perDay
        }
        return buckets
    }
}
