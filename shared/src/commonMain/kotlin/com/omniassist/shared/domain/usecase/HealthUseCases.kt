package com.omniassist.shared.domain.usecase

import com.omniassist.shared.domain.model.HealthEntry
import com.omniassist.shared.domain.repository.HealthRepository
import kotlinx.coroutines.flow.Flow

class ObserveHealthEntriesUseCase(private val repository: HealthRepository) {
    operator fun invoke(): Flow<List<HealthEntry>> = repository.observeEntries()
}

class AddHealthEntryUseCase(private val repository: HealthRepository) {
    suspend operator fun invoke(entry: HealthEntry) = repository.addEntry(entry)
}

class DeleteHealthEntryUseCase(private val repository: HealthRepository) {
    suspend operator fun invoke(id: String) = repository.deleteEntry(id)
}
