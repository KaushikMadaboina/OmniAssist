package com.omniassist.shared.domain.repository

import com.omniassist.shared.domain.model.Trip
import kotlinx.coroutines.flow.Flow

interface TravelRepository {
    fun observeTrips(): Flow<List<Trip>>
    suspend fun upsertTrip(trip: Trip)
    suspend fun deleteTrip(id: String)
}
