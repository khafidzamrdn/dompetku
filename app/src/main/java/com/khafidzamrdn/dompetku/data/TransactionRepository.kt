package com.khafidzamrdn.dompetku.data

import com.khafidzamrdn.dompetku.data.local.TransactionDao
import com.khafidzamrdn.dompetku.data.local.toDomain
import com.khafidzamrdn.dompetku.data.local.toEntity
import com.khafidzamrdn.dompetku.domain.model.Transaction
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class TransactionRepository(private val dao: TransactionDao) {

    fun observeAll(): Flow<List<Transaction>> =
        dao.observeAll().map { entities -> entities.map { it.toDomain() } }

    suspend fun getAll(): List<Transaction> =
        dao.getAll().map { it.toDomain() }

    suspend fun getById(id: Long): Transaction? =
        dao.getById(id)?.toDomain()

    suspend fun add(transaction: Transaction): Long =
        dao.insert(transaction.copy(id = 0L).toEntity())

    suspend fun update(transaction: Transaction) {
        dao.update(transaction.toEntity())
    }

    suspend fun delete(id: Long) {
        dao.deleteById(id)
    }

    suspend fun replaceAll(transactions: List<Transaction>) {
        dao.replaceAll(transactions.map { it.copy(id = 0L).toEntity() })
    }
}
