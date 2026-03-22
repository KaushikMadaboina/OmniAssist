package com.omniassist.shared.presentation.viewmodel

import com.omniassist.shared.domain.model.Task
import com.omniassist.shared.domain.model.TaskPriority
import com.omniassist.shared.domain.usecase.DeleteTaskUseCase
import com.omniassist.shared.domain.usecase.ObserveTasksUseCase
import com.omniassist.shared.domain.usecase.UpsertTaskUseCase
import com.omniassist.shared.presentation.SharedViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.random.Random

data class TaskEditorState(
    val id: String? = null,
    val title: String = "",
    val details: String = "",
    val dueDate: Long? = null,
    val priority: TaskPriority = TaskPriority.MEDIUM,
    val isCompleted: Boolean = false,
    val error: String? = null,
    val isOpen: Boolean = false
)

data class TasksUiState(
    val tasks: List<Task> = emptyList(),
    val editor: TaskEditorState = TaskEditorState()
)

class TasksViewModel(
    private val observeTasks: ObserveTasksUseCase,
    private val upsertTask: UpsertTaskUseCase,
    private val deleteTask: DeleteTaskUseCase
) : SharedViewModel() {
    private val _state = MutableStateFlow(TasksUiState())
    val state: StateFlow<TasksUiState> = _state

    init {
        viewModelScope.launch {
            observeTasks().collect { tasks ->
                _state.update { it.copy(tasks = tasks.sortedBy { task -> task.dueDate ?: Long.MAX_VALUE }) }
            }
        }
    }

    fun openNewTask() {
        _state.update { it.copy(editor = TaskEditorState(isOpen = true)) }
    }

    fun openEditTask(task: Task) {
        _state.update {
            it.copy(
                editor = TaskEditorState(
                    id = task.id,
                    title = task.title,
                    details = task.details.orEmpty(),
                    dueDate = task.dueDate,
                    priority = task.priority,
                    isCompleted = task.isCompleted,
                    isOpen = true
                )
            )
        }
    }

    fun dismissEditor() {
        _state.update { it.copy(editor = TaskEditorState()) }
    }

    fun updateTitle(value: String) {
        _state.update { it.copy(editor = it.editor.copy(title = value, error = null)) }
    }

    fun updateDetails(value: String) {
        _state.update { it.copy(editor = it.editor.copy(details = value, error = null)) }
    }

    fun updatePriority(value: TaskPriority) {
        _state.update { it.copy(editor = it.editor.copy(priority = value, error = null)) }
    }

    fun updateDueDate(value: Long?) {
        _state.update { it.copy(editor = it.editor.copy(dueDate = value, error = null)) }
    }

    fun saveTask() {
        val editor = _state.value.editor
        val title = editor.title.trim()
        if (title.isBlank()) {
            _state.update { it.copy(editor = editor.copy(error = "Title is required.")) }
            return
        }
        if (editor.dueDate == null) {
            _state.update { it.copy(editor = editor.copy(error = "Please choose a due date.")) }
            return
        }
        val id = editor.id ?: "task-${Random.nextInt(100000)}"
        val task = Task(
            id = id,
            title = title,
            details = editor.details.trim().ifBlank { null },
            dueDate = editor.dueDate,
            isCompleted = editor.isCompleted,
            recurrence = "NONE",
            priority = editor.priority
        )
        viewModelScope.launch {
            upsertTask(task)
            dismissEditor()
        }
    }

    fun toggleComplete(task: Task) {
        viewModelScope.launch {
            upsertTask(task.copy(isCompleted = !task.isCompleted))
        }
    }

    fun removeTask(task: Task) {
        viewModelScope.launch { deleteTask(task.id) }
    }
}
