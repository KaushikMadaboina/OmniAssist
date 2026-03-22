package com.omniassist.shared.data.repository

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import com.omniassist.shared.db.OmniAssistDb
import com.omniassist.shared.domain.model.HealthEntry
import com.omniassist.shared.domain.repository.HealthRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class HealthRepositoryImpl(private val database: OmniAssistDb) : HealthRepository {
    override fun observeEntries(): Flow<List<HealthEntry>> {
        return database.healthEntriesQueries.selectAll()
            .asFlow()
            .mapToList(Dispatchers.Default)
            .map { rows -> rows.map { it.toDomain() } }
    }

    override suspend fun addEntry(entry: HealthEntry) {
        database.healthEntriesQueries.insert(
            id = entry.id,
            date = entry.date,
            waterMl = entry.waterMl.toLong(),
            steps = entry.steps.toLong(),
            sleepHours = entry.sleepHours,
            mood = entry.mood.toLong()
        )
    }

    override suspend fun deleteEntry(id: String) {
        database.healthEntriesQueries.deleteById(id)
    }
}

private fun com.omniassist.shared.db.Health_entries.toDomain(): HealthEntry {
    return HealthEntry(
        id = id,
        date = date,
        waterMl = waterMl.toInt(),
        steps = steps.toInt(),
        sleepHours = sleepHours,
        mood = mood.toInt()
    )
}
