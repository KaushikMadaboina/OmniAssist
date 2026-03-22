package com.omniassist.shared.domain.repository

import com.omniassist.shared.domain.model.Transaction
import kotlinx.coroutines.flow.Flow

interface FinanceRepository {
    fun observeTransactions(): Flow<List<Transaction>>
    suspend fun upsertTransaction(transaction: Transaction)
    suspend fun deleteTransaction(id: String)
    suspend fun getMonthlySummary(year: Int, month: Int): Pair<Double, Double>
}
