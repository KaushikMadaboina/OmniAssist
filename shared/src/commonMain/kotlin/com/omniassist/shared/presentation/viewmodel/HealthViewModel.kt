package com.omniassist.shared.presentation.viewmodel

import com.omniassist.shared.domain.model.HealthEntry
import com.omniassist.shared.domain.usecase.AddHealthEntryUseCase
import com.omniassist.shared.domain.usecase.DeleteHealthEntryUseCase
import com.omniassist.shared.domain.usecase.ObserveHealthEntriesUseCase
import com.omniassist.shared.presentation.SharedViewModel
import com.omniassist.shared.util.TimeProvider
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class HealthLogState(
    val waterMl: String = "",
    val steps: String = "",
    val sleepHours: String = "",
    val mood: Int = 3,
    val error: String? = null,
    val isOpen: Boolean = false
)

data class HealthUiState(
    val entries: List<HealthEntry> = emptyList(),
    val waterProgress: Float = 0f,
    val latestMoodLabel: String = "-",
    val latestSteps: Int = 0,
    val latestSleepHours: Double = 0.0,
    val logState: HealthLogState = HealthLogState()
)

class HealthViewModel(
    private val observeEntries: ObserveHealthEntriesUseCase,
    private val addEntry: AddHealthEntryUseCase,
    private val deleteEntry: DeleteHealthEntryUseCase
) : SharedViewModel() {
    private val _state = MutableStateFlow(HealthUiState())
    val state: StateFlow<HealthUiState> = _state

    init {
        viewModelScope.launch {
            observeEntries().collect { entries ->
                val sorted = entries.sortedByDescending { it.date }
                val latest = sorted.firstOrNull()
                val waterProgress = ((latest?.waterMl ?: 0) / 2000f).coerceIn(0f, 1f)
                _state.update {
                    it.copy(
                        entries = sorted,
                        waterProgress = waterProgress,
                        latestMoodLabel = latest?.mood?.let(::moodLabel) ?: "-",
                        latestSteps = latest?.steps ?: 0,
                        latestSleepHours = latest?.sleepHours ?: 0.0
                    )
                }
            }
        }
    }

    fun openLog() {
        _state.update { it.copy(logState = HealthLogState(isOpen = true)) }
    }

    fun dismissLog() {
        _state.update { it.copy(logState = HealthLogState()) }
    }

    fun updateWater(value: String) {
        _state.update { it.copy(logState = it.logState.copy(waterMl = value, error = null)) }
    }

    fun updateSteps(value: String) {
        _state.update { it.copy(logState = it.logState.copy(steps = value, error = null)) }
    }

    fun updateSleep(value: String) {
        _state.update { it.copy(logState = it.logState.copy(sleepHours = value, error = null)) }
    }

    fun updateMood(value: Int) {
        _state.update { it.copy(logState = it.logState.copy(mood = value, error = null)) }
    }

    fun saveLog() {
        val log = _state.value.logState
        val water = log.waterMl.toIntOrNull()
        val steps = log.steps.toIntOrNull()
        val sleep = log.sleepHours.toDoubleOrNull()
        if (water == null || steps == null || sleep == null) {
            _state.update { it.copy(logState = log.copy(error = "Fill out all fields.")) }
            return
        }
        val entry = HealthEntry(
            id = "health-${TimeProvider.nowMillis()}",
            date = TimeProvider.nowMillis(),
            waterMl = water,
            steps = steps,
            sleepHours = sleep,
            mood = log.mood
        )
        viewModelScope.launch {
            addEntry(entry)
            dismissLog()
        }
    }

    fun removeEntry(entry: HealthEntry) {
        viewModelScope.launch { deleteEntry(entry.id) }
    }

    private fun moodLabel(value: Int): String {
        return when (value) {
            1 -> "Tough"
            2 -> "Low"
            3 -> "Okay"
            4 -> "Good"
            else -> "Great"
        }
    }
}
