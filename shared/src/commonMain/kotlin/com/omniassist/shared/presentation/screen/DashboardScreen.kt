package com.omniassist.shared.presentation.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.omniassist.shared.presentation.viewmodel.DashboardViewModel
import com.omniassist.shared.presentation.viewmodel.TravelViewModel
import com.omniassist.shared.util.formatMoney
import com.omniassist.shared.presentation.screen.PlanMyTripDialog

@Composable
fun DashboardScreen(
    dashboardViewModel: DashboardViewModel,
    travelViewModel: TravelViewModel,
    onAddTask: () -> Unit,
    onAddTransaction: () -> Unit,
    onAddHealth: () -> Unit,
    onOpenPlanner: () -> Unit
) {
    val dashboardState by dashboardViewModel.state.collectAsState()
    val travelState by travelViewModel.state.collectAsState()

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            DashboardSectionCard(
                title = "Tasks",
                actionLabel = "Add",
                onAction = onAddTask
            ) {
                if (dashboardState.pendingTasks.isEmpty()) {
                    Text("No tasks scheduled", style = MaterialTheme.typography.bodyMedium)
                } else {
                    dashboardState.pendingTasks.forEach { task ->
                        Text("• ${task.title}", style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }
        item {
            DashboardSectionCard(
                title = "Finance",
                actionLabel = "Add",
                onAction = onAddTransaction
            ) {
                Text("Income: ${formatMoney(dashboardState.totalIncome)}")
                Text("Expenses: ${formatMoney(dashboardState.totalExpense)}")
                Text("Balance: ${formatMoney(dashboardState.balance)}")
            }
        }
        item {
            DashboardSectionCard(
                title = "Health",
                actionLabel = "Log",
                onAction = onAddHealth
            ) {
                Text("Water: ${dashboardState.waterProgress} ml")
                Text("Latest Mood: ${dashboardState.latestMoodLabel}")
            }
        }
        item {
            Text(
                "Trip Planner",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(start = 4.dp)
            )
        }
        item {
            DashboardSectionCard(
                title = "Plan My Trip",
                actionLabel = "Start",
                onAction = onOpenPlanner
            ) {
                val nextTrip = dashboardState.upcomingTrips.firstOrNull()
                if (nextTrip == null) {
                    Text("No trips saved yet. Build a plan to get started.")
                } else {
                    Text("Next: ${nextTrip.title}", style = MaterialTheme.typography.titleSmall)
                    Text("${nextTrip.location} · ${nextTrip.itinerary}")
                }
            }
        }
        items(dashboardState.upcomingTrips) { trip ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(trip.title, style = MaterialTheme.typography.titleSmall)
                        Text(trip.location)
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text("Itinerary: ${trip.itinerary}")
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Packing: ${trip.packingList}")
                }
            }
        }
    }

    if (travelState.planner.isOpen) {
        PlanMyTripDialog(
            travelViewModel = travelViewModel,
            onDismiss = { travelViewModel.closePlanner() }
        )
    }
}

@Composable
private fun DashboardSectionCard(
    title: String,
    actionLabel: String,
    onAction: () -> Unit,
    content: @Composable () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(title, style = MaterialTheme.typography.titleMedium)
                Button(onClick = onAction) { Text(actionLabel) }
            }
            Spacer(modifier = Modifier.height(12.dp))
            content()
        }
    }
}
