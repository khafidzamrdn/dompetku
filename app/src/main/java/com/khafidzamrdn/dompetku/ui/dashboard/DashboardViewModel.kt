package com.khafidzamrdn.dompetku.ui.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.khafidzamrdn.dompetku.data.TransactionRepository
import com.khafidzamrdn.dompetku.data.settings.SettingsRepository
import com.khafidzamrdn.dompetku.domain.BudgetStatus
import com.khafidzamrdn.dompetku.domain.ChartPoint
import com.khafidzamrdn.dompetku.domain.FinanceCalculator
import com.khafidzamrdn.dompetku.domain.model.Transaction
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import java.time.LocalDate
import java.time.YearMonth

data class DashboardUiState(
    val isLoading: Boolean = true,
    val totalBalance: Long = 0L,
    val monthIncome: Long = 0L,
    val monthExpense: Long = 0L,
    val weeklyChart: List<ChartPoint> = emptyList(),
    val recentTransactions: List<Transaction> = emptyList(),
    val budgetStatus: BudgetStatus = BudgetStatus(budget = 0L, used = 0L),
    val hasTransactions: Boolean = false,
)

class DashboardViewModel(
    private val transactionRepository: TransactionRepository,
    settingsRepository: SettingsRepository,
) : ViewModel() {

    val uiState: StateFlow<DashboardUiState> = combine(
        transactionRepository.observeAll(),
        settingsRepository.settings,
    ) { transactions, settings ->
        val today = LocalDate.now()
        val currentMonth = YearMonth.from(today)
        val monthTotals = FinanceCalculator.totals(
            transactions,
            FinanceCalculator.monthRange(currentMonth),
        )
        DashboardUiState(
            isLoading = false,
            totalBalance = FinanceCalculator.totalBalance(transactions),
            monthIncome = monthTotals.income,
            monthExpense = monthTotals.expense,
            weeklyChart = FinanceCalculator.weeklyChart(transactions, today),
            recentTransactions = transactions.take(5),
            budgetStatus = FinanceCalculator.budgetStatus(settings.monthlyBudget, monthTotals.expense),
            hasTransactions = transactions.isNotEmpty(),
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = DashboardUiState(),
    )
}
