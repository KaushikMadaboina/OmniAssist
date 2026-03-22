package com.omniassist.shared.data.repository

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import com.omniassist.shared.db.OmniAssistDb
import com.omniassist.shared.domain.model.Trip
import com.omniassist.shared.domain.repository.TravelRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class TravelRepositoryImpl(private val database: OmniAssistDb) : TravelRepository {
    override fun observeTrips(): Flow<List<Trip>> {
        return database.tripsQueries.selectAll()
            .asFlow()
            .mapToList(Dispatchers.Default)
            .map { rows -> rows.map { it.toDomain() } }
    }

    override suspend fun upsertTrip(trip: Trip) {
        database.tripsQueries.upsert(
            id = trip.id,
            title = trip.title,
            startDate = trip.startDate,
            endDate = trip.endDate,
            location = trip.location,
            itinerary = trip.itinerary,
            packingList = trip.packingList
        )
    }

    override suspend fun deleteTrip(id: String) {
        database.tripsQueries.deleteById(id)
    }
}

private fun com.omniassist.shared.db.Trips.toDomain(): Trip {
    return Trip(
        id = id,
        title = title,
        startDate = startDate,
        endDate = endDate,
        location = location,
        itinerary = itinerary,
        packingList = packingList
    )
}
