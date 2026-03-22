package com.omniassist.shared.presentation.viewmodel

import com.omniassist.shared.domain.model.Task
import com.omniassist.shared.domain.model.Trip
import com.omniassist.shared.domain.usecase.ObserveHealthEntriesUseCase
import com.omniassist.shared.domain.usecase.ObserveTasksUseCase
import com.omniassist.shared.domain.usecase.ObserveTransactionsUseCase
import com.omniassist.shared.domain.usecase.ObserveTripsUseCase
import com.omniassist.shared.presentation.SharedViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class DashboardUiState(
    val pendingTasks: List<Task> = emptyList(),
    val totalIncome: Double = 0.0,
    val totalExpense: Double = 0.0,
    val balance: Double = 0.0,
    val waterProgress: Int = 0,
    val latestMoodLabel: String = "-",
    val upcomingTrips: List<Trip> = emptyList()
)

class DashboardViewModel(
    private val observeTasks: ObserveTasksUseCase,
    private val observeTransactions: ObserveTransactionsUseCase,
    private val observeHealthEntries: ObserveHealthEntriesUseCase,
    private val observeTrips: ObserveTripsUseCase
) : SharedViewModel() {
    private val _state = MutableStateFlow(DashboardUiState())
    val state: StateFlow<DashboardUiState> = _state

    init {
        viewModelScope.launch {
            combine(
                observeTasks(),
                observeTransactions(),
                observeHealthEntries(),
                observeTrips()
            ) { tasks, transactions, healthEntries, trips ->
                val income = transactions.filter { it.type == "INCOME" }.sumOf { it.amount }
                val expense = transactions.filter { it.type == "EXPENSE" }.sumOf { it.amount }
                val latestHealth = healthEntries.maxByOrNull { it.date }
                val water = latestHealth?.waterMl ?: 0
                val moodLabel = latestHealth?.mood?.let { moodLabel(it) } ?: "-"
                DashboardUiState(
                    pendingTasks = tasks.filter { !it.isCompleted }.take(3),
                    totalIncome = income,
                    totalExpense = expense,
                    balance = income - expense,
                    waterProgress = water,
                    latestMoodLabel = moodLabel,
                    upcomingTrips = trips.sortedBy { it.startDate }.take(3)
                )
            }.collect { newState ->
                _state.update { newState }
            }
        }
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
