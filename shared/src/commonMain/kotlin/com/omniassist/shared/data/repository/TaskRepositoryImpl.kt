package com.omniassist.shared.data.repository

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import com.omniassist.shared.db.OmniAssistDb
import com.omniassist.shared.domain.model.Task
import com.omniassist.shared.domain.model.TaskPriority
import com.omniassist.shared.domain.repository.TaskRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class TaskRepositoryImpl(private val database: OmniAssistDb) : TaskRepository {
    override fun observeTasks(): Flow<List<Task>> {
        return database.tasksQueries.selectAll()
            .asFlow()
            .mapToList(Dispatchers.Default)
            .map { rows -> rows.map { it.toDomain() } }
    }

    override suspend fun getTask(id: String): Task? {
        return database.tasksQueries.selectById(id).executeAsOneOrNull()?.toDomain()
    }

    override suspend fun upsertTask(task: Task) {
        database.tasksQueries.upsert(
            id = task.id,
            title = task.title,
            details = task.details,
            dueDate = task.dueDate,
            isCompleted = if (task.isCompleted) 1L else 0L,
            recurrence = task.recurrence,
            priority = task.priority.name
        )
    }

    override suspend fun deleteTask(id: String) {
        database.tasksQueries.deleteById(id)
    }
}

private fun com.omniassist.shared.db.Tasks.toDomain(): Task {
    return Task(
        id = id,
        title = title,
        details = details,
        dueDate = dueDate,
        isCompleted = isCompleted == 1L,
        recurrence = recurrence,
        priority = TaskPriority.valueOf(priority)
    )
}
