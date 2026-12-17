package com.khafidzamrdn.dompetku.data.backup

import com.khafidzamrdn.dompetku.domain.model.Category
import com.khafidzamrdn.dompetku.domain.model.Transaction
import com.khafidzamrdn.dompetku.domain.model.TransactionType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BackupCodecTest {

    @Test
    fun encodeThenDecode_roundTripsTransactionsAndBudget() {
        val original = listOf(
            Transaction(
                id = 5L,
                type = TransactionType.INCOME,
                category = Category.SALARY,
                amount = 5_000_000L,
                note = "Gaji bulanan",
                dateEpochDay = 20_700L,
                createdAt = 111L,
            ),
            Transaction(
                id = 9L,
                type = TransactionType.EXPENSE,
                category = Category.FOOD,
                amount = 35_000L,
                note = "Makan siang",
                dateEpochDay = 20_701L,
                createdAt = 222L,
            ),
        )

        val encoded = BackupCodec.encode(original, monthlyBudget = 2_500_000L, exportedAt = 999L)
        val restored = BackupCodec.decode(encoded).getOrElse { throw AssertionError(it) }

        assertEquals(2_500_000L, restored.monthlyBudget)
        assertEquals(2, restored.transactions.size)
        assertEquals(TransactionType.INCOME, restored.transactions[0].type)
        assertEquals(Category.SALARY, restored.transactions[0].category)
        assertEquals(5_000_000L, restored.transactions[0].amount)
        assertEquals("Gaji bulanan", restored.transactions[0].note)
        assertEquals(20_700L, restored.transactions[0].dateEpochDay)
        assertEquals(111L, restored.transactions[0].createdAt)
        assertEquals(Category.FOOD, restored.transactions[1].category)
        assertEquals(35_000L, restored.transactions[1].amount)
    }

    @Test
    fun decode_rejectsInvalidPayloads() {
        assertTrue(BackupCodec.decode("bukan json").isFailure)
        assertTrue(BackupCodec.decode("""{"schemaVersion":2,"transactions":[]}""").isFailure)
        assertTrue(
            BackupCodec.decode(
                """{"schemaVersion":1,"monthlyBudget":0,"transactions":[{"type":"EXPENSE","category":"FOOD","amount":-10,"dateEpochDay":1}]}""",
            ).isFailure,
        )
        assertTrue(
            BackupCodec.decode(
                """{"schemaVersion":1,"monthlyBudget":0,"transactions":[{"type":"UNKNOWN","category":"FOOD","amount":10,"dateEpochDay":1}]}""",
            ).isFailure,
        )
    }
}
