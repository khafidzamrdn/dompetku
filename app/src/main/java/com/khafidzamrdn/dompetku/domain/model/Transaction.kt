package com.khafidzamrdn.dompetku.domain.model

enum class TransactionType(val label: String) {
    INCOME("Pemasukan"),
    EXPENSE("Pengeluaran"),
}

enum class Category(
    val label: String,
    val supportedTypes: Set<TransactionType>,
) {
    FOOD("Makanan", setOf(TransactionType.EXPENSE)),
    TRANSPORT("Transportasi", setOf(TransactionType.EXPENSE)),
    EDUCATION("Pendidikan", setOf(TransactionType.EXPENSE)),
    HEALTH("Kesehatan", setOf(TransactionType.EXPENSE)),
    ENTERTAINMENT("Hiburan", setOf(TransactionType.EXPENSE)),
    SHOPPING("Belanja", setOf(TransactionType.EXPENSE)),
    BILLS("Tagihan", setOf(TransactionType.EXPENSE)),
    SALARY("Gaji", setOf(TransactionType.INCOME)),
    GIFT("Hadiah", setOf(TransactionType.INCOME)),
    OTHER("Lainnya", setOf(TransactionType.INCOME, TransactionType.EXPENSE));

    companion object {
        fun forType(type: TransactionType): List<Category> =
            entries.filter { type in it.supportedTypes }

        fun fromName(name: String): Category =
            entries.firstOrNull { it.name == name } ?: OTHER
    }
}

data class Transaction(
    val id: Long = 0L,
    val type: TransactionType,
    val category: Category,
    val amount: Long,
    val note: String,
    val dateEpochDay: Long,
    val createdAt: Long = System.currentTimeMillis(),
)
