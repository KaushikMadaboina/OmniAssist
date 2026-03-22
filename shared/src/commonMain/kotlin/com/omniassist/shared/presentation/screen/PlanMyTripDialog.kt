package com.omniassist.shared.presentation.screen

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.AirplanemodeActive
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.omniassist.shared.presentation.viewmodel.TravelViewModel
import com.omniassist.shared.travel.PlanType
import com.omniassist.shared.travel.TripPlan
import com.omniassist.shared.util.formatMoney

@Composable
fun PlanMyTripDialog(
    travelViewModel: TravelViewModel,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.AirplanemodeActive, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Plan My Trip", style = MaterialTheme.typography.titleMedium)
            }
        },
        text = {
            PlanMyTripContent(travelViewModel = travelViewModel)
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        }
    )
}

@Composable
fun PlanMyTripContent(travelViewModel: TravelViewModel) {
    val state = travelViewModel.state.collectAsState().value
    val planner = state.planner
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier.fillMaxWidth().verticalScroll(scrollState),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        planner.errorMessage?.let {
            Text(it, color = MaterialTheme.colorScheme.error)
        }
        PlannerDropdown(
            label = "Destination",
            selected = planner.selectedDestination?.destinationName ?: "Select",
            options = planner.destinations.map { it.destinationName },
            onSelect = { selected ->
                planner.destinations.firstOrNull { it.destinationName == selected }
                    ?.let { travelViewModel.updateDestination(it) }
            }
        )

        StepperRow(
            label = "Days",
            value = planner.days,
            onDecrease = { travelViewModel.updateDays(planner.days - 1) },
            onIncrease = { travelViewModel.updateDays(planner.days + 1) }
        )

        Column {
            Text("Budget", style = MaterialTheme.typography.titleSmall)
            Spacer(modifier = Modifier.height(4.dp))
            Text(formatMoney(planner.budget.toDouble()))
            Slider(
                value = planner.budget.toFloat(),
                onValueChange = { travelViewModel.updateBudget(it.toInt()) },
                valueRange = 5000f..40000f
            )
        }

        Button(
            onClick = { travelViewModel.generatePlans() },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Generate Plans")
        }

        if (planner.plans.isEmpty()) {
            Text(
                "Generate a plan to see day-wise itineraries.",
                style = MaterialTheme.typography.bodyMedium
            )
        } else {
            planner.plans.forEach { plan ->
                TripPlanCard(
                    plan = plan,
                    days = planner.days,
                    budget = planner.budget,
                    onSave = { travelViewModel.savePlan(plan) }
                )
            }
        }
    }
}

@Composable
private fun PlannerDropdown(
    label: String,
    selected: String,
    options: List<String>,
    onSelect: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Column {
        Text(label, style = MaterialTheme.typography.titleSmall)
        Spacer(modifier = Modifier.height(4.dp))
        OutlinedButton(
            onClick = { expanded = true },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(selected, modifier = Modifier.weight(1f))
            Icon(Icons.Filled.ArrowDropDown, contentDescription = null)
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(option) },
                    onClick = {
                        expanded = false
                        onSelect(option)
                    }
                )
            }
        }
    }
}

@Composable
private fun StepperRow(
    label: String,
    value: Int,
    onDecrease: () -> Unit,
    onIncrease: () -> Unit
) {
    Column {
        Text(label, style = MaterialTheme.typography.titleSmall)
        Spacer(modifier = Modifier.height(4.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onDecrease) { Icon(Icons.Filled.Remove, contentDescription = null) }
            Text(value.toString(), style = MaterialTheme.typography.titleMedium)
            IconButton(onClick = onIncrease) { Icon(Icons.Filled.Add, contentDescription = null) }
        }
    }
}

@Composable
private fun TripPlanCard(
    plan: TripPlan,
    days: Int,
    budget: Int,
    onSave: () -> Unit
) {
    var expanded by remember(plan.planType) { mutableStateOf(false) }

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
                Column {
                    Text(plan.planType.name, style = MaterialTheme.typography.titleSmall)
                    Text(
                        "Est. ${formatMoney(plan.estimatedTotalCost.toDouble())} / Budget ${formatMoney(budget.toDouble())}",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                Row {
                    TextButton(onClick = { expanded = !expanded }) {
                        Text(if (expanded) "Hide" else "View")
                    }
                    TextButton(onClick = onSave) { Text("Save") }
                }
            }
            AnimatedVisibility(visible = expanded) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Spacer(modifier = Modifier.height(6.dp))
                    plan.days.forEach { day ->
                        Text(
                            "Day ${day.dayNumber}: ${day.attractions.joinToString { it.name }}",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                    if (plan.days.size < days) {
                        Text("Rest or buffer days included.", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }
}
