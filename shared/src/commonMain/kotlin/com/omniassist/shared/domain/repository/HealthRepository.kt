package com.omniassist.shared.domain.repository

import com.omniassist.shared.domain.model.HealthEntry
import kotlinx.coroutines.flow.Flow

interface HealthRepository {
    fun observeEntries(): Flow<List<HealthEntry>>
    suspend fun addEntry(entry: HealthEntry)
    suspend fun deleteEntry(id: String)
}
