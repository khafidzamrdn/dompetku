package com.khafidzamrdn.dompetku.data

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.khafidzamrdn.dompetku.data.local.AppDatabase
import com.khafidzamrdn.dompetku.data.local.TransactionDao
import com.khafidzamrdn.dompetku.data.local.TransactionEntity
import com.khafidzamrdn.dompetku.data.local.toDomain
import com.khafidzamrdn.dompetku.domain.model.Category
import com.khafidzamrdn.dompetku.domain.model.TransactionType
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class TransactionDaoTest {

    private lateinit var database: AppDatabase
    private lateinit var dao: TransactionDao

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        dao = database.transactionDao()
    }

    @After
    fun tearDown() {
        database.close()
    }

    private fun entity(
        type: TransactionType = TransactionType.EXPENSE,
        category: Category = Category.FOOD,
        amount: Long = 25_000L,
        note: String = "Makan siang",
        dateEpochDay: Long = 20_700L,
        createdAt: Long = 1L,
    ) = TransactionEntity(
        type = type.name,
        category = category.name,
        amount = amount,
        note = note,
        dateEpochDay = dateEpochDay,
        createdAt = createdAt,
    )

    @Test
    fun insertUpdateDelete_persistsChanges() = runTest {
        val id = dao.insert(entity())
        assertTrue(id > 0L)

        val inserted = dao.getById(id)
        assertNotNull(inserted)
        assertEquals(25_000L, inserted!!.amount)
        assertEquals("Makan siang", inserted.note)
        assertEquals(1, dao.getAll().size)

        dao.update(inserted.copy(amount = 30_000L, note = "Makan malam"))
        val updated = dao.getById(id)
        assertNotNull(updated)
        assertEquals(30_000L, updated!!.amount)
        assertEquals("Makan malam", updated.note)
        assertEquals(Category.FOOD, updated.toDomain().category)

        dao.deleteById(id)
        assertNull(dao.getById(id))
        assertTrue(dao.getAll().isEmpty())
    }

    @Test
    fun getAllAndObserveAll_orderByDateThenCreatedAtDescending() = runTest {
        dao.insert(entity(note = "lama", dateEpochDay = 10L, createdAt = 1L))
        dao.insert(entity(note = "baru", dateEpochDay = 10L, createdAt = 2L))
        dao.insert(
            entity(
                type = TransactionType.INCOME,
                category = Category.SALARY,
                amount = 5_000_000L,
                note = "gaji",
                dateEpochDay = 11L,
                createdAt = 1L,
            ),
        )

        val expectedOrder = listOf("gaji", "baru", "lama")
        assertEquals(expectedOrder, dao.getAll().map { it.note })
        assertEquals(expectedOrder, dao.observeAll().first().map { it.note })
    }

    @Test
    fun replaceAll_replacesExistingRows() = runTest {
        dao.insert(entity(note = "akan dihapus"))

        dao.replaceAll(
            listOf(
                entity(
                    type = TransactionType.INCOME,
                    category = Category.SALARY,
                    amount = 5_000_000L,
                    note = "gaji",
                    dateEpochDay = 11L,
                    createdAt = 2L,
                ),
                entity(
                    category = Category.TRANSPORT,
                    amount = 15_000L,
                    note = "ojek",
                    dateEpochDay = 12L,
                    createdAt = 3L,
                ),
            ),
        )

        val all = dao.getAll()
        assertEquals(2, all.size)
        assertEquals(setOf("gaji", "ojek"), all.map { it.note }.toSet())
        assertTrue(all.none { it.note == "akan dihapus" })
    }
}
