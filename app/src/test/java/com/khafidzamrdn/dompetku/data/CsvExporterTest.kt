package com.khafidzamrdn.dompetku.data

import com.khafidzamrdn.dompetku.domain.model.Category
import com.khafidzamrdn.dompetku.domain.model.Transaction
import com.khafidzamrdn.dompetku.domain.model.TransactionType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class CsvExporterTest {

    @Test
    fun export_writesHeaderAndEmptyBodyWhenNoTransactions() {
        assertEquals("Tanggal,Jenis,Kategori,Keterangan,Nominal\n", CsvExporter.export(emptyList()))
    }

    @Test
    fun export_sortsByDateDescendingAndEscapesFields() {
        val transactions = listOf(
            Transaction(
                id = 1L,
                type = TransactionType.EXPENSE,
                category = Category.FOOD,
                amount = 25_000L,
                note = "Makan \"siang\", #1",
                dateEpochDay = LocalDate.of(2026, 12, 17).toEpochDay(),
                createdAt = 10L,
            ),
            Transaction(
                id = 2L,
                type = TransactionType.INCOME,
                category = Category.SALARY,
                amount = 5_000_000L,
                note = "Gaji\nbonus",
                dateEpochDay = LocalDate.of(2026, 12, 16).toEpochDay(),
                createdAt = 20L,
            ),
        )

        val csv = CsvExporter.export(transactions)
        val expected = buildString {
            append("Tanggal,Jenis,Kategori,Keterangan,Nominal\n")
            append("2026-12-17,Pengeluaran,Makanan,\"Makan \"\"siang\"\", #1\",25000\n")
            append("2026-12-16,Pemasukan,Gaji,\"Gaji\nbonus\",5000000\n")
        }
        assertEquals(expected, csv)
        assertTrue(csv.lines().first().startsWith("Tanggal,Jenis,Kategori"))
    }
}
