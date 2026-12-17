package com.khafidzamrdn.dompetku.data

import com.khafidzamrdn.dompetku.domain.model.Transaction
import java.time.LocalDate

object CsvExporter {
    private const val HEADER = "Tanggal,Jenis,Kategori,Keterangan,Nominal"

    fun export(transactions: List<Transaction>): String {
        val builder = StringBuilder()
        builder.append(HEADER).append('\n')
        val sorted = transactions.sortedWith(
            compareByDescending<Transaction> { it.dateEpochDay }
                .thenByDescending { it.createdAt }
                .thenByDescending { it.id },
        )
        for (transaction in sorted) {
            val date = LocalDate.ofEpochDay(transaction.dateEpochDay).toString()
            builder.append(csvField(date)).append(',')
                .append(csvField(transaction.type.label)).append(',')
                .append(csvField(transaction.category.label)).append(',')
                .append(csvField(transaction.note)).append(',')
                .append(transaction.amount).append('\n')
        }
        return builder.toString()
    }

    private fun csvField(value: String): String {
        val normalized = value.replace("\r\n", "\n").replace('\r', '\n')
        val needsQuotes = normalized.any { it == ',' || it == '"' || it == '\n' }
        return if (needsQuotes) {
            "\"${normalized.replace("\"", "\"\"")}\""
        } else {
            normalized
        }
    }
}
