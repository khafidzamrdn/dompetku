package com.khafidzamrdn.dompetku.data.backup

import com.khafidzamrdn.dompetku.domain.model.Category
import com.khafidzamrdn.dompetku.domain.model.Transaction
import com.khafidzamrdn.dompetku.domain.model.TransactionType
import kotlinx.serialization.Serializable
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

@Serializable
data class BackupTransaction(
    val type: String,
    val category: String,
    val amount: Long,
    val note: String = "",
    val dateEpochDay: Long,
    val createdAt: Long = 0L,
)

@Serializable
data class BackupPayload(
    val app: String = "DompetKu",
    val schemaVersion: Int = 1,
    val exportedAt: Long = 0L,
    val monthlyBudget: Long = 0L,
    val transactions: List<BackupTransaction> = emptyList(),
)

data class RestoreData(
    val transactions: List<Transaction>,
    val monthlyBudget: Long,
)

object BackupCodec {
    private val json = Json {
        ignoreUnknownKeys = true
        prettyPrint = true
        encodeDefaults = true
    }

    fun encode(
        transactions: List<Transaction>,
        monthlyBudget: Long,
        exportedAt: Long = System.currentTimeMillis(),
    ): String {
        val payload = BackupPayload(
            exportedAt = exportedAt,
            monthlyBudget = monthlyBudget,
            transactions = transactions.map { transaction ->
                BackupTransaction(
                    type = transaction.type.name,
                    category = transaction.category.name,
                    amount = transaction.amount,
                    note = transaction.note,
                    dateEpochDay = transaction.dateEpochDay,
                    createdAt = transaction.createdAt,
                )
            },
        )
        return json.encodeToString(payload)
    }

    fun decode(content: String): Result<RestoreData> = runCatching {
        val payload = json.decodeFromString<BackupPayload>(content)
        require(payload.schemaVersion == 1) { "Versi backup tidak didukung" }
        require(payload.monthlyBudget >= 0L) { "Anggaran pada backup tidak valid" }
        val transactions = payload.transactions.map { item ->
            val type = TransactionType.entries.firstOrNull { it.name == item.type }
                ?: throw IllegalArgumentException("Jenis transaksi tidak dikenal")
            require(item.amount > 0L) { "Nominal transaksi pada backup tidak valid" }
            val category = Category.entries.firstOrNull { it.name == item.category } ?: Category.OTHER
            Transaction(
                type = type,
                category = category,
                amount = item.amount,
                note = item.note.trim(),
                dateEpochDay = item.dateEpochDay,
                createdAt = item.createdAt,
            )
        }
        RestoreData(transactions = transactions, monthlyBudget = payload.monthlyBudget)
    }
}
