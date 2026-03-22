package com.omniassist.shared.presentation

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AirplanemodeActive
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Money
import androidx.compose.material.icons.automirrored.filled.Note
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.omniassist.shared.di.SharedDi
import com.omniassist.shared.presentation.screen.DashboardScreen
import com.omniassist.shared.presentation.screen.FinanceScreen
import com.omniassist.shared.presentation.screen.HealthScreen
import com.omniassist.shared.presentation.screen.NotesScreen
import com.omniassist.shared.presentation.screen.TasksScreen
import com.omniassist.shared.presentation.screen.TravelScreen
import com.omniassist.shared.presentation.theme.OmniTheme

private enum class BottomTab(val label: String) {
    Home("Home"),
    Travel("Travel"),
    Tasks("Tasks"),
    Health("Health"),
    Finance("Finance"),
    Notes("Notes")
}

@Composable
fun OmniApp(darkTheme: Boolean = isSystemInDarkTheme()) {
    val dashboardViewModel = remember { SharedDi.dashboardViewModel() }
    val tasksViewModel = remember { SharedDi.tasksViewModel() }
    val healthViewModel = remember { SharedDi.healthViewModel() }
    val financeViewModel = remember { SharedDi.financeViewModel() }
    val travelViewModel = remember { SharedDi.travelViewModel() }
    val notesViewModel = remember { SharedDi.notesViewModel() }

    var currentTab by remember { mutableStateOf(BottomTab.Home) }
    var showQuickAdd by remember { mutableStateOf(false) }

    OmniTheme(darkTheme = darkTheme) {
        Scaffold(
            bottomBar = {
                NavigationBar {
                    NavigationBarItem(
                        selected = currentTab == BottomTab.Home,
                        onClick = { currentTab = BottomTab.Home },
                        icon = { Icon(Icons.Filled.Home, contentDescription = null) },
                        label = { Text(BottomTab.Home.label) }
                    )
                    NavigationBarItem(
                        selected = currentTab == BottomTab.Travel,
                        onClick = { currentTab = BottomTab.Travel },
                        icon = { Icon(Icons.Filled.AirplanemodeActive, contentDescription = null) },
                        label = { Text(BottomTab.Travel.label) }
                    )
                    NavigationBarItem(
                        selected = currentTab == BottomTab.Tasks,
                        onClick = { currentTab = BottomTab.Tasks },
                        icon = { Icon(Icons.AutoMirrored.Filled.List, contentDescription = null) },
                        label = { Text(BottomTab.Tasks.label) }
                    )
                    NavigationBarItem(
                        selected = currentTab == BottomTab.Health,
                        onClick = { currentTab = BottomTab.Health },
                        icon = { Icon(Icons.Filled.Favorite, contentDescription = null) },
                        label = { Text(BottomTab.Health.label) }
                    )
                    NavigationBarItem(
                        selected = currentTab == BottomTab.Finance,
                        onClick = { currentTab = BottomTab.Finance },
                        icon = { Icon(Icons.Filled.Money, contentDescription = null) },
                        label = { Text(BottomTab.Finance.label) }
                    )
                    NavigationBarItem(
                        selected = currentTab == BottomTab.Notes,
                        onClick = { currentTab = BottomTab.Notes },
                        icon = { Icon(Icons.AutoMirrored.Filled.Note, contentDescription = null) },
                        label = { Text(BottomTab.Notes.label) }
                    )
                }
            },
            floatingActionButton = {
                FloatingActionButton(onClick = {
                    when (currentTab) {
                        BottomTab.Home -> showQuickAdd = true
                        BottomTab.Travel -> travelViewModel.openPlanner()
                        BottomTab.Tasks -> tasksViewModel.openNewTask()
                        BottomTab.Health -> healthViewModel.openLog()
                        BottomTab.Finance -> financeViewModel.openNewTransaction()
                        BottomTab.Notes -> notesViewModel.openNewNote()
                    }
                }) {
                    Icon(Icons.Filled.Add, contentDescription = null)
                }
            }
        ) { padding ->
            Box(modifier = Modifier.fillMaxSize().padding(padding)) {
                AnimatedContent(targetState = currentTab, label = "tab") { tab ->
                    when (tab) {
                        BottomTab.Home -> DashboardScreen(
                            dashboardViewModel = dashboardViewModel,
                            travelViewModel = travelViewModel,
                            onAddTask = { tasksViewModel.openNewTask() },
                            onAddTransaction = { financeViewModel.openNewTransaction() },
                            onAddHealth = { healthViewModel.openLog() },
                            onOpenPlanner = { travelViewModel.openPlanner() }
                        )
                        BottomTab.Travel -> TravelScreen(travelViewModel)
                        BottomTab.Tasks -> TasksScreen(tasksViewModel)
                        BottomTab.Health -> HealthScreen(healthViewModel)
                        BottomTab.Finance -> FinanceScreen(financeViewModel)
                        BottomTab.Notes -> NotesScreen(notesViewModel)
                    }
                }
            }
        }

        if (showQuickAdd) {
            QuickAddDialog(
                onDismiss = { showQuickAdd = false },
                onAddTask = {
                    showQuickAdd = false
                    tasksViewModel.openNewTask()
                },
                onAddFinance = {
                    showQuickAdd = false
                    financeViewModel.openNewTransaction()
                },
                onAddHealth = {
                    showQuickAdd = false
                    healthViewModel.openLog()
                },
                onPlanTrip = {
                    showQuickAdd = false
                    travelViewModel.openPlanner()
                },
                onAddNote = {
                    showQuickAdd = false
                    notesViewModel.openNewNote()
                }
            )
        }
    }
}

@Composable
private fun QuickAddDialog(
    onDismiss: () -> Unit,
    onAddTask: () -> Unit,
    onAddFinance: () -> Unit,
    onAddHealth: () -> Unit,
    onPlanTrip: () -> Unit,
    onAddNote: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Quick Add") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                QuickAddRow(label = "Task", onClick = onAddTask)
                QuickAddRow(label = "Transaction", onClick = onAddFinance)
                QuickAddRow(label = "Health Log", onClick = onAddHealth)
                QuickAddRow(label = "Trip Plan", onClick = onPlanTrip)
                QuickAddRow(label = "Note", onClick = onAddNote)
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        }
    )
}

@Composable
private fun QuickAddRow(label: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.titleSmall)
        TextButton(onClick = onClick) { Text("Add") }
    }
}
