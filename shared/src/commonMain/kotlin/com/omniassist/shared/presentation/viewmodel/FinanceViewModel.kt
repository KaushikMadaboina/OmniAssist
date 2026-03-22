package com.omniassist.shared.presentation.viewmodel

import com.omniassist.shared.domain.model.Transaction
import com.omniassist.shared.domain.usecase.DeleteTransactionUseCase
import com.omniassist.shared.domain.usecase.ObserveTransactionsUseCase
import com.omniassist.shared.domain.usecase.UpsertTransactionUseCase
import com.omniassist.shared.presentation.SharedViewModel
import com.omniassist.shared.util.TimeProvider
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.random.Random

enum class TransactionType {
    INCOME,
    EXPENSE
}

data class TransactionEditorState(
    val amount: String = "",
    val category: String = "General",
    val categoryOptions: List<String> = listOf(
        "General",
        "Salary",
        "Food",
        "Shopping",
        "Travel",
        "Health"
    ),
    val type: TransactionType = TransactionType.EXPENSE,
    val note: String = "",
    val error: String? = null,
    val isOpen: Boolean = false
)

data class FinanceUiState(
    val transactions: List<Transaction> = emptyList(),
    val totalIncome: Double = 0.0,
    val totalExpense: Double = 0.0,
    val balance: Double = 0.0,
    val editor: TransactionEditorState = TransactionEditorState()
)

class FinanceViewModel(
    private val observeTransactions: ObserveTransactionsUseCase,
    private val upsertTransaction: UpsertTransactionUseCase,
    private val deleteTransaction: DeleteTransactionUseCase
) : SharedViewModel() {
    private val _state = MutableStateFlow(FinanceUiState())
    val state: StateFlow<FinanceUiState> = _state

    init {
        viewModelScope.launch {
            observeTransactions().collect { transactions ->
                val sorted = transactions.sortedByDescending { it.date }
                val income = sorted.filter { it.type == "INCOME" }.sumOf { it.amount }
                val expense = sorted.filter { it.type == "EXPENSE" }.sumOf { it.amount }
                _state.update {
                    it.copy(
                        transactions = sorted,
                        totalIncome = income,
                        totalExpense = expense,
                        balance = income - expense
                    )
                }
            }
        }
    }

    fun openNewTransaction() {
        _state.update { it.copy(editor = TransactionEditorState(isOpen = true)) }
    }

    fun dismissEditor() {
        _state.update { it.copy(editor = TransactionEditorState()) }
    }

    fun updateAmount(value: String) {
        _state.update { it.copy(editor = it.editor.copy(amount = value, error = null)) }
    }

    fun updateCategory(value: String) {
        _state.update { it.copy(editor = it.editor.copy(category = value, error = null)) }
    }

    fun updateType(value: TransactionType) {
        _state.update { it.copy(editor = it.editor.copy(type = value, error = null)) }
    }

    fun updateNote(value: String) {
        _state.update { it.copy(editor = it.editor.copy(note = value, error = null)) }
    }

    fun saveTransaction() {
        val editor = _state.value.editor
        val amountValue = editor.amount.toDoubleOrNull()
        if (amountValue == null || amountValue <= 0.0) {
            _state.update { it.copy(editor = editor.copy(error = "Enter a valid amount.")) }
            return
        }
        val transaction = Transaction(
            id = "txn-${Random.nextInt(100000)}",
            date = TimeProvider.nowMillis(),
            amount = amountValue,
            type = editor.type.name,
            category = editor.category,
            note = editor.note.ifBlank { null }
        )
        viewModelScope.launch {
            upsertTransaction(transaction)
            dismissEditor()
        }
    }

    fun removeTransaction(transaction: Transaction) {
        viewModelScope.launch { deleteTransaction(transaction.id) }
    }
}
