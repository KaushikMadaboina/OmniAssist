package com.omniassist.shared.domain.model

data class Transaction(
    val id: String,
    val date: Long,
    val amount: Double,
    val type: String,
    val category: String,
    val note: String?
)
