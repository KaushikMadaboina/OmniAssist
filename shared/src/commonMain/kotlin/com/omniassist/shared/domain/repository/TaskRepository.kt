package com.omniassist.shared.domain.repository

import com.omniassist.shared.domain.model.Task
import kotlinx.coroutines.flow.Flow

interface TaskRepository {
    fun observeTasks(): Flow<List<Task>>
    suspend fun getTask(id: String): Task?
    suspend fun upsertTask(task: Task)
    suspend fun deleteTask(id: String)
}
