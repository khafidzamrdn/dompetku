package com.khafidzamrdn.dompetku.ui.transactions

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.khafidzamrdn.dompetku.data.TransactionRepository
import com.khafidzamrdn.dompetku.domain.model.Transaction
import com.khafidzamrdn.dompetku.domain.model.TransactionType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

enum class TransactionFilter(val label: String) {
    ALL("Semua"),
    INCOME("Pemasukan"),
    EXPENSE("Pengeluaran"),
}

data class TransactionsUiState(
    val isLoading: Boolean = true,
    val filter: TransactionFilter = TransactionFilter.ALL,
    val transactions: List<Transaction> = emptyList(),
    val totalCount: Int = 0,
    val incomeCount: Int = 0,
    val expenseCount: Int = 0,
)

class TransactionsViewModel(
    transactionRepository: TransactionRepository,
) : ViewModel() {

    private val filter = MutableStateFlow(TransactionFilter.ALL)

    val uiState: StateFlow<TransactionsUiState> = combine(
        transactionRepository.observeAll(),
        filter,
    ) { transactions, selectedFilter ->
        val filtered = when (selectedFilter) {
            TransactionFilter.ALL -> transactions
            TransactionFilter.INCOME -> transactions.filter { it.type == TransactionType.INCOME }
            TransactionFilter.EXPENSE -> transactions.filter { it.type == TransactionType.EXPENSE }
        }
        TransactionsUiState(
            isLoading = false,
            filter = selectedFilter,
            transactions = filtered,
            totalCount = transactions.size,
            incomeCount = transactions.count { it.type == TransactionType.INCOME },
            expenseCount = transactions.count { it.type == TransactionType.EXPENSE },
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = TransactionsUiState(),
    )

    fun setFilter(selectedFilter: TransactionFilter) {
        filter.value = selectedFilter
    }
}
