package com.omniassist.shared.domain.usecase

import com.omniassist.shared.domain.model.Task
import com.omniassist.shared.domain.repository.TaskRepository
import kotlinx.coroutines.flow.Flow

class ObserveTasksUseCase(private val repository: TaskRepository) {
    operator fun invoke(): Flow<List<Task>> = repository.observeTasks()
}

class UpsertTaskUseCase(private val repository: TaskRepository) {
    suspend operator fun invoke(task: Task) = repository.upsertTask(task)
}

class DeleteTaskUseCase(private val repository: TaskRepository) {
    suspend operator fun invoke(id: String) = repository.deleteTask(id)
}
