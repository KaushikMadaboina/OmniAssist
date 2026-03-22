package com.omniassist.shared.domain.usecase

import com.omniassist.shared.domain.model.Transaction
import com.omniassist.shared.domain.repository.FinanceRepository
import kotlinx.coroutines.flow.Flow

class ObserveTransactionsUseCase(private val repository: FinanceRepository) {
    operator fun invoke(): Flow<List<Transaction>> = repository.observeTransactions()
}

class UpsertTransactionUseCase(private val repository: FinanceRepository) {
    suspend operator fun invoke(transaction: Transaction) = repository.upsertTransaction(transaction)
}

class DeleteTransactionUseCase(private val repository: FinanceRepository) {
    suspend operator fun invoke(id: String) = repository.deleteTransaction(id)
}

class GetMonthlySummaryUseCase(private val repository: FinanceRepository) {
    suspend operator fun invoke(year: Int, month: Int): Pair<Double, Double> =
        repository.getMonthlySummary(year, month)
}
