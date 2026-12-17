package com.khafidzamrdn.dompetku.domain

import com.khafidzamrdn.dompetku.domain.model.Category
import com.khafidzamrdn.dompetku.domain.model.Transaction
import com.khafidzamrdn.dompetku.domain.model.TransactionType
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.temporal.TemporalAdjusters

data class PeriodRange(
    val startEpochDay: Long,
    val endEpochDayExclusive: Long,
) {
    fun contains(epochDay: Long): Boolean =
        epochDay >= startEpochDay && epochDay < endEpochDayExclusive
}

data class PeriodTotals(
    val income: Long = 0L,
    val expense: Long = 0L,
) {
    val net: Long get() = income - expense
}

data class CategoryTotal(
    val category: Category,
    val amount: Long,
)

data class ChartPoint(
    val label: String,
    val income: Long,
    val expense: Long,
)

enum class BudgetLevel { NONE, SAFE, WARNING, OVER }

data class BudgetStatus(
    val budget: Long,
    val used: Long,
) {
    val remaining: Long get() = budget - used
    val ratio: Float get() = if (budget <= 0L) 0f else used.toDouble().div(budget.toDouble()).toFloat()
    val level: BudgetLevel
        get() = when {
            budget <= 0L -> BudgetLevel.NONE
            used > budget -> BudgetLevel.OVER
            used * 100L >= budget * 80L -> BudgetLevel.WARNING
            else -> BudgetLevel.SAFE
        }
}

object FinanceCalculator {

    fun totalBalance(transactions: List<Transaction>): Long {
        var balance = 0L
        for (transaction in transactions) {
            balance += when (transaction.type) {
                TransactionType.INCOME -> transaction.amount
                TransactionType.EXPENSE -> -transaction.amount
            }
        }
        return balance
    }

    fun monthRange(yearMonth: YearMonth): PeriodRange = PeriodRange(
        startEpochDay = yearMonth.atDay(1).toEpochDay(),
        endEpochDayExclusive = yearMonth.plusMonths(1).atDay(1).toEpochDay(),
    )

    fun weekRange(date: LocalDate): PeriodRange {
        val monday = date.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
        return PeriodRange(
            startEpochDay = monday.toEpochDay(),
            endEpochDayExclusive = monday.plusDays(7).toEpochDay(),
        )
    }

    fun totals(transactions: List<Transaction>, range: PeriodRange): PeriodTotals {
        var income = 0L
        var expense = 0L
        for (transaction in transactions) {
            if (!range.contains(transaction.dateEpochDay)) continue
            when (transaction.type) {
                TransactionType.INCOME -> income += transaction.amount
                TransactionType.EXPENSE -> expense += transaction.amount
            }
        }
        return PeriodTotals(income = income, expense = expense)
    }

    fun weeklyChart(transactions: List<Transaction>, date: LocalDate): List<ChartPoint> {
        val monday = date.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
        return (0L..6L).map { offset ->
            val day = monday.plusDays(offset)
            val totals = totals(
                transactions,
                PeriodRange(day.toEpochDay(), day.plusDays(1).toEpochDay()),
            )
            ChartPoint(
                label = DateUtils.dayShort(day),
                income = totals.income,
                expense = totals.expense,
            )
        }
    }

    fun monthlyChart(
        transactions: List<Transaction>,
        anchor: YearMonth,
        months: Int = 6,
    ): List<ChartPoint> {
        val count = months.coerceAtLeast(1)
        return (count - 1 downTo 0).map { back ->
            val month = anchor.minusMonths(back.toLong())
            val totals = totals(transactions, monthRange(month))
            ChartPoint(
                label = DateUtils.monthShort(month.monthValue),
                income = totals.income,
                expense = totals.expense,
            )
        }
    }

    fun categoryDistribution(
        transactions: List<Transaction>,
        type: TransactionType,
        range: PeriodRange,
    ): List<CategoryTotal> {
        val totals = mutableMapOf<Category, Long>()
        for (transaction in transactions) {
            if (transaction.type != type || !range.contains(transaction.dateEpochDay)) continue
            totals[transaction.category] = (totals[transaction.category] ?: 0L) + transaction.amount
        }
        return totals.entries
            .filter { it.value > 0L }
            .map { CategoryTotal(it.key, it.value) }
            .sortedWith(compareByDescending<CategoryTotal> { it.amount }.thenBy { it.category.ordinal })
    }

    fun budgetStatus(budget: Long, used: Long): BudgetStatus = BudgetStatus(budget, used)
}
