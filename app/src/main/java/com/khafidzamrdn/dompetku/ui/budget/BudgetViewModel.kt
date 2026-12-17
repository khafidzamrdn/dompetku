package com.khafidzamrdn.dompetku.ui.budget

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.khafidzamrdn.dompetku.data.TransactionRepository
import com.khafidzamrdn.dompetku.data.settings.SettingsRepository
import com.khafidzamrdn.dompetku.domain.BudgetStatus
import com.khafidzamrdn.dompetku.domain.DateUtils
import com.khafidzamrdn.dompetku.domain.FinanceCalculator
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.YearMonth

data class BudgetUiState(
    val isLoading: Boolean = true,
    val budget: Long = 0L,
    val status: BudgetStatus = BudgetStatus(budget = 0L, used = 0L),
    val monthLabel: String = "",
)

class BudgetViewModel(
    transactionRepository: TransactionRepository,
    private val settingsRepository: SettingsRepository,
) : ViewModel() {

    val uiState: StateFlow<BudgetUiState> = combine(
        transactionRepository.observeAll(),
        settingsRepository.settings,
    ) { transactions, settings ->
        val currentMonth = YearMonth.now()
        val expenseThisMonth = FinanceCalculator.totals(
            transactions,
            FinanceCalculator.monthRange(currentMonth),
        ).expense
        BudgetUiState(
            isLoading = false,
            budget = settings.monthlyBudget,
            status = FinanceCalculator.budgetStatus(settings.monthlyBudget, expenseThisMonth),
            monthLabel = DateUtils.formatMonthYear(currentMonth),
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = BudgetUiState(),
    )

    fun setBudget(amount: Long) {
        viewModelScope.launch {
            settingsRepository.setMonthlyBudget(amount)
        }
    }

    fun clearBudget() {
        viewModelScope.launch {
            settingsRepository.setMonthlyBudget(0L)
        }
    }
}
