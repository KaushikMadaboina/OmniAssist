package com.omniassist.shared.presentation.viewmodel

import com.omniassist.shared.domain.model.Trip
import com.omniassist.shared.domain.usecase.DeleteTripUseCase
import com.omniassist.shared.domain.usecase.ObserveTripsUseCase
import com.omniassist.shared.domain.usecase.UpsertTripUseCase
import com.omniassist.shared.presentation.SharedViewModel
import com.omniassist.shared.travel.Destination
import com.omniassist.shared.travel.PlanType
import com.omniassist.shared.travel.TripPlan
import com.omniassist.shared.travel.TripPlanner
import com.omniassist.shared.travel.TravelDatasetLoader
import com.omniassist.shared.util.TimeProvider
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.random.Random

data class TravelPlannerState(
    val destinations: List<Destination> = emptyList(),
    val selectedDestination: Destination? = null,
    val days: Int = 4,
    val budget: Int = 12000,
    val plans: List<TripPlan> = emptyList(),
    val isOpen: Boolean = false,
    val errorMessage: String? = null
)

data class TravelUiState(
    val trips: List<Trip> = emptyList(),
    val planner: TravelPlannerState = TravelPlannerState()
)

class TravelViewModel(
    private val observeTrips: ObserveTripsUseCase,
    private val upsertTrip: UpsertTripUseCase,
    private val deleteTrip: DeleteTripUseCase
) : SharedViewModel() {
    private val _state = MutableStateFlow(TravelUiState())
    val state: StateFlow<TravelUiState> = _state

    init {
        viewModelScope.launch {
            val destinations = runCatching { TravelDatasetLoader.loadDestinations() }
                .getOrElse { emptyList() }
            _state.update {
                it.copy(
                    planner = it.planner.copy(
                        destinations = destinations,
                        selectedDestination = destinations.firstOrNull(),
                        errorMessage = if (destinations.isEmpty()) "Trip dataset unavailable" else null
                    )
                )
            }
        }
        viewModelScope.launch {
            observeTrips().collect { trips ->
                _state.update { it.copy(trips = trips) }
            }
        }
    }

    fun addQuickTrip() {
        val id = "trip-${Random.nextInt(100000)}"
        val now = TimeProvider.nowMillis()
        val trip = Trip(
            id = id,
            title = "Weekend Getaway",
            startDate = now + 172_800_000L,
            endDate = now + 259_200_000L,
            location = "Coastal City",
            itinerary = "Day 1: Explore | Day 2: Relax",
            packingList = "Sunglasses, Chargers, Sneakers"
        )
        viewModelScope.launch { upsertTrip(trip) }
    }

    fun openPlanner() {
        _state.update { it.copy(planner = it.planner.copy(isOpen = true)) }
    }

    fun closePlanner() {
        _state.update { it.copy(planner = it.planner.copy(isOpen = false)) }
    }

    fun updateDestination(destination: Destination) {
        _state.update {
            it.copy(planner = it.planner.copy(selectedDestination = destination, plans = emptyList()))
        }
    }

    fun updateDays(days: Int) {
        val clamped = days.coerceIn(2, 10)
        _state.update { it.copy(planner = it.planner.copy(days = clamped, plans = emptyList())) }
    }

    fun updateBudget(budget: Int) {
        val clamped = budget.coerceIn(5000, 40000)
        _state.update { it.copy(planner = it.planner.copy(budget = clamped, plans = emptyList())) }
    }

    fun generatePlans() {
        val planner = _state.value.planner
        val destination = planner.selectedDestination ?: return
        val plans = TripPlanner.generateTripPlans(destination, planner.days, planner.budget)
        _state.update { it.copy(planner = it.planner.copy(plans = plans, errorMessage = null)) }
    }

    fun savePlan(plan: TripPlan) {
        val destination = _state.value.planner.selectedDestination ?: return
        val id = "trip-${Random.nextInt(100000)}"
        val startDate = TimeProvider.nowMillis() + 604_800_000L
        val endDate = startDate + _state.value.planner.days * 86_400_000L
        val itinerary = buildItinerary(plan)
        val packing = buildPackingList(destination, plan.planType)
        val trip = Trip(
            id = id,
            title = "${destination.destinationName} ${plan.planType.name.lowercase().replaceFirstChar { it.uppercase() }}",
            startDate = startDate,
            endDate = endDate,
            location = destination.destinationName,
            itinerary = itinerary,
            packingList = packing
        )
        viewModelScope.launch { upsertTrip(trip) }
    }

    fun removeTrip(trip: Trip) {
        viewModelScope.launch { deleteTrip(trip.id) }
    }

    private fun buildItinerary(plan: TripPlan): String {
        return plan.days.joinToString(" | ") { day ->
            val stops = day.attractions.joinToString { it.name }
            "Day ${day.dayNumber}: $stops"
        }
    }

    private fun buildPackingList(destination: Destination, planType: PlanType): String {
        val base = mutableListOf("ID", "Chargers", "Comfy Shoes")
        if (destination.categories.contains("beach")) base.add("Swimwear")
        if (destination.categories.contains("nature")) base.add("Sunscreen")
        if (planType == PlanType.Premium) base.add("Camera")
        return base.distinct().joinToString(", ")
    }
}
