package com.khafidzamrdn.dompetku.domain

import com.khafidzamrdn.dompetku.domain.model.Category
import com.khafidzamrdn.dompetku.domain.model.Transaction
import com.khafidzamrdn.dompetku.domain.model.TransactionType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.YearMonth

class FinanceCalculatorTest {

    private var nextId = 1L

    private fun transaction(
        type: TransactionType,
        amount: Long,
        date: LocalDate,
        category: Category = if (type == TransactionType.INCOME) Category.SALARY else Category.FOOD,
        note: String = "",
    ): Transaction = Transaction(
        id = nextId++,
        type = type,
        category = category,
        amount = amount,
        note = note,
        dateEpochDay = date.toEpochDay(),
        createdAt = nextId,
    )

    @Test
    fun totalBalance_addsIncomeAndSubtractsExpense() {
        val transactions = listOf(
            transaction(TransactionType.INCOME, 1_000_000L, LocalDate.of(2026, 12, 1)),
            transaction(TransactionType.EXPENSE, 250_000L, LocalDate.of(2026, 12, 2)),
            transaction(TransactionType.EXPENSE, 100_000L, LocalDate.of(2026, 12, 3)),
        )
        assertEquals(650_000L, FinanceCalculator.totalBalance(transactions))
        assertEquals(0L, FinanceCalculator.totalBalance(emptyList()))
    }

    @Test
    fun monthRange_coversFirstDayUntilNextMonth() {
        val range = FinanceCalculator.monthRange(YearMonth.of(2026, 12))
        assertEquals(LocalDate.of(2026, 12, 1).toEpochDay(), range.startEpochDay)
        assertEquals(LocalDate.of(2027, 1, 1).toEpochDay(), range.endEpochDayExclusive)
        assertTrue(range.contains(LocalDate.of(2026, 12, 31).toEpochDay()))
        assertFalse(range.contains(LocalDate.of(2027, 1, 1).toEpochDay()))
        assertFalse(range.contains(LocalDate.of(2026, 11, 30).toEpochDay()))
    }

    @Test
    fun weekRange_startsOnMondayAndLastsSevenDays() {
        // 17 Desember 2026 adalah hari Kamis.
        val range = FinanceCalculator.weekRange(LocalDate.of(2026, 12, 17))
        assertEquals(LocalDate.of(2026, 12, 14).toEpochDay(), range.startEpochDay)
        assertEquals(LocalDate.of(2026, 12, 21).toEpochDay(), range.endEpochDayExclusive)
    }

    @Test
    fun totals_onlyCountsTransactionsInsideRange() {
        val transactions = listOf(
            transaction(TransactionType.INCOME, 500_000L, LocalDate.of(2026, 12, 1)),
            transaction(TransactionType.EXPENSE, 75_000L, LocalDate.of(2026, 12, 17)),
            transaction(TransactionType.EXPENSE, 40_000L, LocalDate.of(2026, 11, 30)),
            transaction(TransactionType.INCOME, 300_000L, LocalDate.of(2027, 1, 1)),
        )
        val totals = FinanceCalculator.totals(transactions, FinanceCalculator.monthRange(YearMonth.of(2026, 12)))
        assertEquals(500_000L, totals.income)
        assertEquals(75_000L, totals.expense)
        assertEquals(425_000L, totals.net)
    }

    @Test
    fun weeklyChart_returnsSevenDaysStartingMonday() {
        val transactions = listOf(
            transaction(TransactionType.INCOME, 100_000L, LocalDate.of(2026, 12, 14)),
            transaction(TransactionType.EXPENSE, 50_000L, LocalDate.of(2026, 12, 17)),
        )
        val chart = FinanceCalculator.weeklyChart(transactions, LocalDate.of(2026, 12, 17))
        assertEquals(7, chart.size)
        assertEquals(listOf("Sen", "Sel", "Rab", "Kam", "Jum", "Sab", "Min"), chart.map { it.label })
        assertEquals(100_000L, chart[0].income)
        assertEquals(0L, chart[0].expense)
        assertEquals(50_000L, chart[3].expense)
        assertEquals(0L, chart[6].income)
    }

    @Test
    fun monthlyChart_returnsLastSixMonthsEndingAtAnchor() {
        val transactions = listOf(
            transaction(TransactionType.INCOME, 900_000L, LocalDate.of(2026, 7, 10)),
            transaction(TransactionType.EXPENSE, 120_000L, LocalDate.of(2026, 12, 5)),
        )
        val chart = FinanceCalculator.monthlyChart(transactions, YearMonth.of(2026, 12), 6)
        assertEquals(6, chart.size)
        assertEquals(listOf("Jul", "Agu", "Sep", "Okt", "Nov", "Des"), chart.map { it.label })
        assertEquals(900_000L, chart.first().income)
        assertEquals(120_000L, chart.last().expense)
        assertEquals(0L, chart[2].income)
    }

    @Test
    fun categoryDistribution_filtersByTypeAndRangeAndSortsDescending() {
        val transactions = listOf(
            transaction(TransactionType.EXPENSE, 100_000L, LocalDate.of(2026, 12, 2), Category.FOOD),
            transaction(TransactionType.EXPENSE, 60_000L, LocalDate.of(2026, 12, 3), Category.TRANSPORT),
            transaction(TransactionType.EXPENSE, 50_000L, LocalDate.of(2026, 12, 4), Category.FOOD),
            transaction(TransactionType.INCOME, 2_000_000L, LocalDate.of(2026, 12, 5), Category.SALARY),
            transaction(TransactionType.EXPENSE, 200_000L, LocalDate.of(2026, 11, 30), Category.SHOPPING),
        )
        val distribution = FinanceCalculator.categoryDistribution(
            transactions = transactions,
            type = TransactionType.EXPENSE,
            range = FinanceCalculator.monthRange(YearMonth.of(2026, 12)),
        )
        assertEquals(2, distribution.size)
        assertEquals(Category.FOOD, distribution[0].category)
        assertEquals(150_000L, distribution[0].amount)
        assertEquals(Category.TRANSPORT, distribution[1].category)
        assertEquals(60_000L, distribution[1].amount)
        assertEquals(210_000L, distribution.sumOf { it.amount })
    }

    @Test
    fun budgetStatus_reportsSafeWarningAndOverLevels() {
        val safe = FinanceCalculator.budgetStatus(1_000_000L, 799_999L)
        assertEquals(BudgetLevel.SAFE, safe.level)
        assertEquals(200_001L, safe.remaining)

        val warning = FinanceCalculator.budgetStatus(1_000_000L, 800_000L)
        assertEquals(BudgetLevel.WARNING, warning.level)
        assertEquals(200_000L, warning.remaining)

        val over = FinanceCalculator.budgetStatus(1_000_000L, 1_000_001L)
        assertEquals(BudgetLevel.OVER, over.level)
        assertEquals(-1L, over.remaining)

        val none = FinanceCalculator.budgetStatus(0L, 500_000L)
        assertEquals(BudgetLevel.NONE, none.level)
        assertEquals(0f, none.ratio)
    }
}
