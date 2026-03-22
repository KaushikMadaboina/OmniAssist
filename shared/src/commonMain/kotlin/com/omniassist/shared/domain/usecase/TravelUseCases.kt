package com.omniassist.shared.domain.usecase

import com.omniassist.shared.domain.model.Trip
import com.omniassist.shared.domain.repository.TravelRepository
import kotlinx.coroutines.flow.Flow

class ObserveTripsUseCase(private val repository: TravelRepository) {
    operator fun invoke(): Flow<List<Trip>> = repository.observeTrips()
}

class UpsertTripUseCase(private val repository: TravelRepository) {
    suspend operator fun invoke(trip: Trip) = repository.upsertTrip(trip)
}

class DeleteTripUseCase(private val repository: TravelRepository) {
    suspend operator fun invoke(id: String) = repository.deleteTrip(id)
}
