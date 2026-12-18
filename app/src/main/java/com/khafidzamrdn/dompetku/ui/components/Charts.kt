package com.khafidzamrdn.dompetku.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.khafidzamrdn.dompetku.domain.CategoryTotal
import com.khafidzamrdn.dompetku.domain.ChartPoint
import com.khafidzamrdn.dompetku.domain.Money
import kotlin.math.round

@Composable
private fun LegendSwatch(filled: Boolean, label: String) {
    val ink = MaterialTheme.colorScheme.onSurface
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .width(10.dp)
                .height(10.dp)
                .then(
                    if (filled) {
                        Modifier.background(ink, RoundedCornerShape(2.dp))
                    } else {
                        Modifier.border(1.5.dp, ink, RoundedCornerShape(2.dp))
                    },
                ),
        )
        Spacer(Modifier.width(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun ChartBar(
    value: Long,
    maxValue: Long,
    filled: Boolean,
    maxHeight: Dp,
) {
    val width = 8.dp
    if (value <= 0L) {
        Spacer(Modifier.width(width))
        return
    }
    val fraction = (value.toDouble() / maxValue.toDouble()).toFloat().coerceIn(0f, 1f)
    val barHeight = (maxHeight * fraction).coerceAtLeast(4.dp)
    val ink = MaterialTheme.colorScheme.onSurface
    val shape = RoundedCornerShape(topStart = 2.dp, topEnd = 2.dp)
    Box(
        modifier = Modifier
            .width(width)
            .height(barHeight)
            .clip(shape)
            .then(
                if (filled) Modifier.background(ink)
                else Modifier.border(1.5.dp, ink, shape),
            ),
    )
}

@Composable
fun IncomeExpenseBarChart(
    points: List<ChartPoint>,
    modifier: Modifier = Modifier,
) {
    val hasData = points.any { it.income > 0L || it.expense > 0L }
    val maxValue = maxOf(points.maxOfOrNull { maxOf(it.income, it.expense) } ?: 0L, 1L)
    val chartHeight = 140.dp
    val muted = MaterialTheme.colorScheme.onSurfaceVariant

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            LegendSwatch(filled = true, label = "Pemasukan")
            Spacer(Modifier.width(16.dp))
            LegendSwatch(filled = false, label = "Pengeluaran")
        }
        Spacer(Modifier.height(18.dp))
        if (!hasData) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(chartHeight),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "Belum ada transaksi pada periode ini",
                    style = MaterialTheme.typography.bodySmall,
                    color = muted,
                )
            }
        } else {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(chartHeight),
                horizontalArrangement = Arrangement.spacedBy(2.dp),
                verticalAlignment = Alignment.Bottom,
            ) {
                points.forEach { point ->
                    Row(
                        modifier = Modifier.weight(1f),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.Bottom,
                    ) {
                        ChartBar(
                            value = point.income,
                            maxValue = maxValue,
                            filled = true,
                            maxHeight = chartHeight,
                        )
                        Spacer(Modifier.width(3.dp))
                        ChartBar(
                            value = point.expense,
                            maxValue = maxValue,
                            filled = false,
                            maxHeight = chartHeight,
                        )
                    }
                }
            }
            Hairline()
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                points.forEach { point ->
                    Text(
                        text = point.label,
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.labelSmall,
                        color = muted,
                        maxLines = 1,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }
    }
}

@Composable
fun CategoryDistribution(
    items: List<CategoryTotal>,
    modifier: Modifier = Modifier,
) {
    val total = items.sumOf { it.amount }
    val muted = MaterialTheme.colorScheme.onSurfaceVariant

    if (items.isEmpty() || total <= 0L) {
        Text(
            text = "Belum ada pengeluaran pada periode ini",
            modifier = modifier.padding(vertical = 4.dp),
            style = MaterialTheme.typography.bodySmall,
            color = muted,
        )
        return
    }

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(18.dp)) {
        items.forEach { item ->
            val fraction = item.amount.toDouble() / total.toDouble()
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = item.category.label,
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                    )
                    Text(
                        text = percentLabel(fraction),
                        style = MaterialTheme.typography.labelSmall,
                        color = muted,
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = Money.formatRupiah(item.amount),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                    )
                }
                Spacer(Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = { fraction.toFloat().coerceIn(0f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(2.dp)),
                    color = MaterialTheme.colorScheme.onSurface,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant,
                    strokeCap = StrokeCap.Butt,
                )
            }
        }
    }
}

private fun percentLabel(fraction: Double): String {
    val tenths = round(fraction * 1000.0).toInt()
    return if (tenths % 10 == 0) {
        "${tenths / 10}%"
    } else {
        "${tenths / 10},${tenths % 10}%"
    }
}
