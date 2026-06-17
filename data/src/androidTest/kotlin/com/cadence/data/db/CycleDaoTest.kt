package com.cadence.data.db

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.time.LocalDate

@RunWith(AndroidJUnit4::class)
class CycleDaoTest {

    private lateinit var db: CadenceDatabase
    private lateinit var dao: CycleDao

    @Before
    fun setup() {
        // In-memory DB: no encryption needed for tests, fast, auto-cleared
        db = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            CadenceDatabase::class.java
        ).allowMainThreadQueries().build()
        dao = db.cycleDao()
    }

    @After
    fun teardown() = db.close()

    // --- Insert ---

    @Test
    fun insertReturnsGeneratedId() = runTest {
        val entity = aCycleEntity(id = 0)
        val id = dao.insert(entity)
        assertTrue("Generated ID should be > 0", id > 0)
    }

    @Test
    fun insertedEntryCanBeRetrievedById() = runTest {
        val id = dao.insert(aCycleEntity(id = 0))
        val retrieved = dao.getById(id)
        assertNotNull(retrieved)
        assertEquals(id, retrieved!!.id)
    }

    // --- Observe all ---

    @Test
    fun observeAllEmitsEmptyListInitially() = runTest {
        val all = dao.observeAll().first()
        assertTrue(all.isEmpty())
    }

    @Test
    fun observeAllEmitsInsertedEntries() = runTest {
        dao.insert(aCycleEntity(id = 0, startEpochDay = LocalDate.of(2024, 1, 1).toEpochDay()))
        dao.insert(aCycleEntity(id = 0, startEpochDay = LocalDate.of(2024, 2, 1).toEpochDay()))
        val all = dao.observeAll().first()
        assertEquals(2, all.size)
    }

    @Test
    fun observeAllOrdersByPeriodStartDescending() = runTest {
        val jan = LocalDate.of(2024, 1, 1).toEpochDay()
        val mar = LocalDate.of(2024, 3, 1).toEpochDay()
        dao.insert(aCycleEntity(id = 0, startEpochDay = jan))
        dao.insert(aCycleEntity(id = 0, startEpochDay = mar))
        val all = dao.observeAll().first()
        assertTrue("Most recent cycle should be first", all[0].periodStartEpochDay > all[1].periodStartEpochDay)
    }

    // --- Update ---

    @Test
    fun updateChangesStoredFields() = runTest {
        val id = dao.insert(aCycleEntity(id = 0, cycleLength = 28))
        dao.update(aCycleEntity(id = id, cycleLength = 30))
        val updated = dao.getById(id)
        assertEquals(30, updated!!.cycleLength)
    }

    // --- Delete ---

    @Test
    fun deleteByIdRemovesEntry() = runTest {
        val id = dao.insert(aCycleEntity(id = 0))
        dao.deleteById(id)
        assertNull(dao.getById(id))
    }

    @Test
    fun deleteByIdDoesNotAffectOtherEntries() = runTest {
        val id1 = dao.insert(aCycleEntity(id = 0))
        val id2 = dao.insert(aCycleEntity(id = 0))
        dao.deleteById(id1)
        assertNotNull(dao.getById(id2))
    }

    @Test
    fun deleteAllClearsTable() = runTest {
        dao.insert(aCycleEntity(id = 0))
        dao.insert(aCycleEntity(id = 0))
        dao.deleteAll()
        val all = dao.observeAll().first()
        assertTrue(all.isEmpty())
    }

    // --- Get all (suspend) ---

    @Test
    fun getAllReturnsSameAsObserveAllFirstEmission() = runTest {
        dao.insert(aCycleEntity(id = 0))
        dao.insert(aCycleEntity(id = 0))
        val fromSuspend = dao.getAll()
        val fromFlow = dao.observeAll().first()
        assertEquals(fromFlow.size, fromSuspend.size)
    }

    // --- Flow reactivity ---

    @Test
    fun observeAllEmitsAgainAfterInsert() = runTest {
        val emissions = mutableListOf<Int>()
        val job = kotlinx.coroutines.launch {
            dao.observeAll().collect { emissions.add(it.size) }
        }
        dao.insert(aCycleEntity(id = 0))
        kotlinx.coroutines.delay(100)
        job.cancel()
        assertTrue("Should have received at least 2 emissions", emissions.size >= 2)
    }

    private fun aCycleEntity(
        id: Long = 0,
        startEpochDay: Long = LocalDate.of(2024, 1, 1).toEpochDay(),
        cycleLength: Int = 28
    ) = CycleEntryEntity(
        id = id,
        periodStartEpochDay = startEpochDay,
        periodEndEpochDay = startEpochDay + 4,
        cycleLength = cycleLength,
        notes = ""
    )
}
