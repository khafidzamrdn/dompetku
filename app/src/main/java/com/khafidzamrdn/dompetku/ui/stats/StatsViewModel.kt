package com.khafidzamrdn.dompetku.ui.stats

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.khafidzamrdn.dompetku.data.TransactionRepository
import com.khafidzamrdn.dompetku.domain.CategoryTotal
import com.khafidzamrdn.dompetku.domain.ChartPoint
import com.khafidzamrdn.dompetku.domain.DateUtils
import com.khafidzamrdn.dompetku.domain.FinanceCalculator
import com.khafidzamrdn.dompetku.domain.PeriodTotals
import com.khafidzamrdn.dompetku.domain.model.TransactionType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import java.time.LocalDate
import java.time.YearMonth

enum class StatsPeriod(val label: String) {
    WEEKLY("Mingguan"),
    MONTHLY("Bulanan"),
}

data class StatsUiState(
    val isLoading: Boolean = true,
    val period: StatsPeriod = StatsPeriod.WEEKLY,
    val periodLabel: String = "",
    val totals: PeriodTotals = PeriodTotals(),
    val chartTitle: String = "",
    val chartPoints: List<ChartPoint> = emptyList(),
    val categoryTotals: List<CategoryTotal> = emptyList(),
    val hasAnyTransactions: Boolean = false,
)

class StatsViewModel(
    transactionRepository: TransactionRepository,
) : ViewModel() {

    private val period = MutableStateFlow(StatsPeriod.WEEKLY)

    val uiState: StateFlow<StatsUiState> = combine(
        transactionRepository.observeAll(),
        period,
    ) { transactions, selectedPeriod ->
        val today = LocalDate.now()
        val currentMonth = YearMonth.from(today)
        val range = when (selectedPeriod) {
            StatsPeriod.WEEKLY -> FinanceCalculator.weekRange(today)
            StatsPeriod.MONTHLY -> FinanceCalculator.monthRange(currentMonth)
        }
        val totals = FinanceCalculator.totals(transactions, range)
        val chartPoints = when (selectedPeriod) {
            StatsPeriod.WEEKLY -> FinanceCalculator.weeklyChart(transactions, today)
            StatsPeriod.MONTHLY -> FinanceCalculator.monthlyChart(transactions, currentMonth, 6)
        }
        val periodLabel = when (selectedPeriod) {
            StatsPeriod.WEEKLY -> "Minggu ini"
            StatsPeriod.MONTHLY -> "Bulan ini (${DateUtils.formatMonthYear(currentMonth)})"
        }
        val chartTitle = when (selectedPeriod) {
            StatsPeriod.WEEKLY -> "Arus kas minggu ini"
            StatsPeriod.MONTHLY -> "Tren 6 bulan terakhir"
        }
        StatsUiState(
            isLoading = false,
            period = selectedPeriod,
            periodLabel = periodLabel,
            totals = totals,
            chartTitle = chartTitle,
            chartPoints = chartPoints,
            categoryTotals = FinanceCalculator.categoryDistribution(
                transactions = transactions,
                type = TransactionType.EXPENSE,
                range = range,
            ),
            hasAnyTransactions = transactions.isNotEmpty(),
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = StatsUiState(),
    )

    fun setPeriod(selectedPeriod: StatsPeriod) {
        period.value = selectedPeriod
    }
}
