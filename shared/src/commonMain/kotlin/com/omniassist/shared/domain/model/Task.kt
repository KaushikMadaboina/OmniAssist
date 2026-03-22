package com.omniassist.shared.domain.model

enum class TaskPriority {
    LOW,
    MEDIUM,
    HIGH
}

data class Task(
    val id: String,
    val title: String,
    val details: String?,
    val dueDate: Long?,
    val isCompleted: Boolean,
    val recurrence: String?,
    val priority: TaskPriority
)
