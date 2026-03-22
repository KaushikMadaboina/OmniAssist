package com.omniassist.shared.presentation.screen

import androidx.compose.animation.animateContentSize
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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.omniassist.shared.presentation.viewmodel.HealthLogState
import com.omniassist.shared.presentation.viewmodel.HealthViewModel

@Composable
fun HealthScreen(viewModel: HealthViewModel) {
    val state by viewModel.state.collectAsState()

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(
                modifier = Modifier.fillMaxWidth().animateContentSize(),
                elevation = CardDefaults.cardElevation(4.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Daily Health", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Water goal: 2000 ml")
                    LinearProgressIndicator(
                        progress = state.waterProgress,
                        modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Mood: ${state.latestMoodLabel}")
                    Text("Steps: ${state.latestSteps}")
                    Text("Sleep: ${state.latestSleepHours} hrs")
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(onClick = viewModel::openLog) { Text("Log Today's Health") }
                }
            }
        }

        if (state.entries.isEmpty()) {
            item {
                EmptyStateCard(
                    title = "No health logs",
                    body = "Track your hydration, sleep, and mood daily."
                )
            }
        } else {
            items(state.entries, key = { it.id }) { entry ->
                Card(
                    modifier = Modifier.fillMaxWidth().animateContentSize(),
                    elevation = CardDefaults.cardElevation(2.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Water: ${entry.waterMl} ml", style = MaterialTheme.typography.titleMedium)
                        Text("Steps: ${entry.steps}")
                        Text("Sleep: ${entry.sleepHours} hrs")
                        Text("Mood: ${entry.mood}/5")
                    }
                }
            }
        }
    }

    if (state.logState.isOpen) {
        HealthLogDialog(
            logState = state.logState,
            onDismiss = viewModel::dismissLog,
            onSave = viewModel::saveLog,
            onWaterChange = viewModel::updateWater,
            onStepsChange = viewModel::updateSteps,
            onSleepChange = viewModel::updateSleep,
            onMoodChange = viewModel::updateMood
        )
    }
}

@Composable
private fun HealthLogDialog(
    logState: HealthLogState,
    onDismiss: () -> Unit,
    onSave: () -> Unit,
    onWaterChange: (String) -> Unit,
    onStepsChange: (String) -> Unit,
    onSleepChange: (String) -> Unit,
    onMoodChange: (Int) -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Log Today's Health") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = logState.waterMl,
                    onValueChange = onWaterChange,
                    label = { Text("Water (ml)") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = logState.steps,
                    onValueChange = onStepsChange,
                    label = { Text("Steps") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = logState.sleepHours,
                    onValueChange = onSleepChange,
                    label = { Text("Sleep hours") },
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Mood")
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(1 to "😞", 2 to "😕", 3 to "🙂", 4 to "😊", 5 to "😁").forEach { (value, emoji) ->
                        FilterChip(
                            selected = logState.mood == value,
                            onClick = { onMoodChange(value) },
                            label = { Text(emoji) }
                        )
                    }
                }
                logState.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            }
        },
        confirmButton = { Button(onClick = onSave) { Text("Save") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
private fun EmptyStateCard(title: String, body: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(6.dp))
            Text(body, style = MaterialTheme.typography.bodyMedium)
        }
    }
}
