package com.omniassist.shared.data.repository

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import com.omniassist.shared.db.OmniAssistDb
import com.omniassist.shared.domain.model.Transaction
import com.omniassist.shared.domain.repository.FinanceRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class FinanceRepositoryImpl(private val database: OmniAssistDb) : FinanceRepository {
    override fun observeTransactions(): Flow<List<Transaction>> {
        return database.transactionsQueries.selectAll()
            .asFlow()
            .mapToList(Dispatchers.Default)
            .map { rows -> rows.map { it.toDomain() } }
    }

    override suspend fun upsertTransaction(transaction: Transaction) {
        database.transactionsQueries.upsert(
            id = transaction.id,
            date = transaction.date,
            amount = transaction.amount,
            type = transaction.type,
            category = transaction.category,
            note = transaction.note
        )
    }

    override suspend fun deleteTransaction(id: String) {
        database.transactionsQueries.deleteById(id)
    }

    override suspend fun getMonthlySummary(year: Int, month: Int): Pair<Double, Double> {
        val monthKey = monthKey(year, month)
        val rows = database.transactionsQueries.selectAll().executeAsList()
        var income = 0.0
        var expense = 0.0
        rows.forEach { row ->
            val rowMonth = epochMonthKey(row.date)
            if (rowMonth == monthKey) {
                if (row.type == "INCOME") income += row.amount else expense += row.amount
            }
        }
        return income to expense
    }

    private fun epochMonthKey(epochMillis: Long): String {
        val totalSeconds = epochMillis / 1000
        val totalDays = totalSeconds / 86400
        val epochYear = 1970
        val daysPerYear = 365
        val year = epochYear + (totalDays / daysPerYear).toInt()
        val dayOfYear = (totalDays % daysPerYear).toInt()
        val month = (dayOfYear / 30) + 1
        return monthKey(year, month)
    }

    private fun monthKey(year: Int, month: Int): String {
        val yearStr = year.toString().padStart(4, '0')
        val monthStr = month.toString().padStart(2, '0')
        return "$yearStr-$monthStr"
    }
}

private fun com.omniassist.shared.db.Transactions.toDomain(): Transaction {
    return Transaction(
        id = id,
        date = date,
        amount = amount,
        type = type,
        category = category,
        note = note
    )
}
