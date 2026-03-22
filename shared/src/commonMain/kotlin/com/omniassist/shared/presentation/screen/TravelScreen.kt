package com.omniassist.shared.presentation.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AirplanemodeActive
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.omniassist.shared.presentation.viewmodel.TravelViewModel

@Composable
fun TravelScreen(viewModel: TravelViewModel) {
    val state by viewModel.state.collectAsState()

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Icon(Icons.Filled.AirplanemodeActive, contentDescription = null)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Plan My Trip", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(8.dp))
                    PlanMyTripContent(travelViewModel = viewModel)
                }
            }
        }

        item {
            Text("Saved Trips", style = MaterialTheme.typography.titleMedium)
        }

        if (state.trips.isEmpty()) {
            item {
                Text(
                    "No trips saved yet. Generate a plan and save it to see it here.",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        } else {
            items(state.trips, key = { it.id }) { trip ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(trip.title, style = MaterialTheme.typography.titleSmall)
                        Text(trip.location, style = MaterialTheme.typography.bodySmall)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text("Itinerary: ${trip.itinerary}")
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("Packing: ${trip.packingList}")
                    }
                }
            }
        }
    }
}
