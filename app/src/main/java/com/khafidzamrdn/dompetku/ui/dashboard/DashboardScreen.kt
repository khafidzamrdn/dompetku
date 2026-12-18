package com.khafidzamrdn.dompetku.ui.dashboard

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.khafidzamrdn.dompetku.domain.BudgetLevel
import com.khafidzamrdn.dompetku.domain.BudgetStatus
import com.khafidzamrdn.dompetku.domain.DateUtils
import com.khafidzamrdn.dompetku.domain.Money
import com.khafidzamrdn.dompetku.ui.components.CenterLoading
import com.khafidzamrdn.dompetku.ui.components.EmptyState
import com.khafidzamrdn.dompetku.ui.components.Hairline
import com.khafidzamrdn.dompetku.ui.components.IncomeExpenseBarChart
import com.khafidzamrdn.dompetku.ui.components.LedgerRow
import com.khafidzamrdn.dompetku.ui.components.SectionHeader
import com.khafidzamrdn.dompetku.ui.components.TransactionRow
import com.khafidzamrdn.dompetku.ui.components.WarningBanner
import com.khafidzamrdn.dompetku.ui.components.amountSize
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.temporal.TemporalAdjusters
import kotlin.math.abs

@Composable
fun DashboardScreen(
    viewModel: DashboardViewModel,
    onAddTransaction: () -> Unit,
    onSeeAllTransactions: () -> Unit,
    onOpenBudget: () -> Unit,
    onTransactionClick: (Long) -> Unit,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val now = LocalDate.now()
    val monthLabel = DateUtils.formatMonthYear(YearMonth.from(now))

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onAddTransaction,
                shape = RoundedCornerShape(12.dp),
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                elevation = FloatingActionButtonDefaults.elevation(0.dp, 0.dp, 0.dp, 0.dp),
                icon = {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp),
                    )
                },
                text = { Text("Tambah transaksi", fontWeight = FontWeight.SemiBold) },
            )
        },
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .statusBarsPadding(),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 112.dp),
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "DompetKu",
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Text(
                        text = monthLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            item {
                Spacer(Modifier.height(24.dp))
                BalanceBlock(
                    balance = state.totalBalance,
                    income = state.monthIncome,
                    expense = state.monthExpense,
                )
            }

            item {
                Spacer(Modifier.height(24.dp))
                BudgetSummary(
                    status = state.budgetStatus,
                    onClick = onOpenBudget,
                )
            }

            item {
                Spacer(Modifier.height(28.dp))
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Arus kas 7 hari terakhir",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = weekRangeLabel(now),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(16.dp))
                    IncomeExpenseBarChart(points = state.weeklyChart)
                }
            }

            item {
                Spacer(Modifier.height(28.dp))
                SectionHeader(
                    title = "Transaksi terbaru",
                    actionLabel = if (state.hasTransactions) "Lihat semua" else null,
                    onAction = if (state.hasTransactions) onSeeAllTransactions else null,
                )
            }

            when {
                state.isLoading -> {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(120.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(28.dp),
                                strokeWidth = 2.dp,
                            )
                        }
                    }
                }

                state.recentTransactions.isEmpty() -> {
                    item {
                        EmptyState(
                            title = "Belum ada transaksi",
                            message = "Transaksi pertamamu akan muncul di sini dan langsung mengubah saldo, grafik, serta status anggaran.",
                            icon = Icons.Rounded.AccountBalanceWallet,
                            actionLabel = "Tambah transaksi",
                            onAction = onAddTransaction,
                        )
                    }
                }

                else -> {
                    item {
                        Spacer(Modifier.height(4.dp))
                        Hairline()
                    }
                    items(state.recentTransactions, key = { it.id }) { transaction ->
                        TransactionRow(
                            transaction = transaction,
                            onClick = { onTransactionClick(transaction.id) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BalanceBlock(
    balance: Long,
    income: Long,
    expense: Long,
) {
    val balanceText = Money.formatRupiah(balance)
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "Saldo total",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = balanceText,
            style = MaterialTheme.typography.displaySmall.copy(
                fontSize = amountSize(balanceText, large = true),
            ),
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(Modifier.height(16.dp))
        Hairline()
        LedgerRow(label = "Pemasukan bulan ini", value = Money.formatSignedRupiah(income))
        LedgerRow(label = "Pengeluaran bulan ini", value = Money.formatSignedRupiah(-expense))
    }
}

@Composable
private fun BudgetSummary(
    status: BudgetStatus,
    onClick: () -> Unit,
) {
    val hasBudget = status.budget > 0L
    val percent = (status.ratio * 100).toInt()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 2.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "Anggaran bulanan",
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = if (hasBudget) "Kelola" else "Atur",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary,
            )
        }
        if (!hasBudget) {
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Belum diatur. Tetapkan batas pengeluaran bulan ini.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            return@Column
        }

        Spacer(Modifier.height(14.dp))
        Row(verticalAlignment = Alignment.Bottom) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (status.remaining >= 0L) "Sisa anggaran" else "Melebihi anggaran",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = Money.formatRupiah(abs(status.remaining)),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(Modifier.width(12.dp))
            Text(
                text = "$percent% terpakai",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
        Spacer(Modifier.height(10.dp))
        LinearProgressIndicator(
            progress = { status.ratio.coerceIn(0f, 1f) },
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(2.dp)),
            color = MaterialTheme.colorScheme.onSurface,
            trackColor = MaterialTheme.colorScheme.surfaceVariant,
            strokeCap = StrokeCap.Butt,
        )
        Spacer(Modifier.height(10.dp))
        when (status.level) {
            BudgetLevel.WARNING -> WarningBanner(
                text = "Pengeluaran sudah $percent% dari anggaran bulan ini.",
            )

            BudgetLevel.OVER -> WarningBanner(
                text = "Anggaran bulan ini terlampaui.",
                strong = true,
            )

            else -> Text(
                text = "Terpakai ${Money.formatRupiah(status.used)} dari ${Money.formatRupiah(status.budget)}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

private fun weekRangeLabel(today: LocalDate): String {
    val monday = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
    val sunday = monday.plusDays(6)
    return if (monday.month == sunday.month) {
        "${monday.dayOfMonth}–${sunday.dayOfMonth} ${DateUtils.monthShort(sunday.monthValue)} ${sunday.year}"
    } else {
        "${monday.dayOfMonth} ${DateUtils.monthShort(monday.monthValue)} – " +
            "${sunday.dayOfMonth} ${DateUtils.monthShort(sunday.monthValue)} ${sunday.year}"
    }
}
