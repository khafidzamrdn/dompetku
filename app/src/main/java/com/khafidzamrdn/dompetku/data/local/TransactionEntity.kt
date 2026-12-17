package com.khafidzamrdn.dompetku.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.khafidzamrdn.dompetku.domain.model.Category
import com.khafidzamrdn.dompetku.domain.model.Transaction
import com.khafidzamrdn.dompetku.domain.model.TransactionType

@Entity(tableName = "transactions")
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val type: String,
    val category: String,
    val amount: Long,
    val note: String,
    val dateEpochDay: Long,
    val createdAt: Long,
)

fun TransactionEntity.toDomain(): Transaction = Transaction(
    id = id,
    type = runCatching { TransactionType.valueOf(type) }.getOrDefault(TransactionType.EXPENSE),
    category = Category.fromName(category),
    amount = amount,
    note = note,
    dateEpochDay = dateEpochDay,
    createdAt = createdAt,
)

fun Transaction.toEntity(): TransactionEntity = TransactionEntity(
    id = id,
    type = type.name,
    category = category.name,
    amount = amount,
    note = note,
    dateEpochDay = dateEpochDay,
    createdAt = createdAt,
)
