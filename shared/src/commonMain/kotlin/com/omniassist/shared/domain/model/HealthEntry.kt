package com.omniassist.shared.domain.model

data class HealthEntry(
    val id: String,
    val date: Long,
    val waterMl: Int,
    val steps: Int,
    val sleepHours: Double,
    val mood: Int
)
