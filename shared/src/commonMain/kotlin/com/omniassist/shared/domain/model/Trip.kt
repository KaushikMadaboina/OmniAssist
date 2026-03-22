package com.omniassist.shared.domain.model

data class Trip(
    val id: String,
    val title: String,
    val startDate: Long,
    val endDate: Long,
    val location: String,
    val itinerary: String,
    val packingList: String
)
