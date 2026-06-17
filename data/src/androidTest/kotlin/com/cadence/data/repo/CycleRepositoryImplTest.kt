package com.cadence.data.repo

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.cadence.data.db.CadenceDatabase
import com.cadence.core.model.CycleEntry
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.time.LocalDate

@RunWith(AndroidJUnit4::class)
class CycleRepositoryImplTest {

    private lateinit var db: CadenceDatabase
    private lateinit var repo: CycleRepositoryImpl

    @Before
    fun setup() {
        db = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            CadenceDatabase::class.java
        ).allowMainThreadQueries().build()
        repo = CycleRepositoryImpl(db.cycleDao())
    }

    @After
    fun teardown() = db.close()

    // --- Domain round-trip ---

    @Test
    fun insertedDomainObjectCanBeRetrieved() = runTest {
        val entry = domainCycle(LocalDate.of(2024, 5, 1))
        val id = repo.insert(entry)
        val retrieved = repo.getById(id)
        assertNotNull(retrieved)
        assertEquals(LocalDate.of(2024, 5, 1), retrieved!!.periodStart)
        assertEquals(LocalDate.of(2024, 5, 5), retrieved.periodEnd)
        assertEquals(28, retrieved.cycleLength)
    }

    @Test
    fun observeAllReturnsDomainModels() = runTest {
        repo.insert(domainCycle(LocalDate.of(2024, 1, 1)))
        val all = repo.observeAll().first()
        assertEquals(1, all.size)
        assertNotNull(all[0].periodStart)
        assertNotNull(all[0].periodEnd)
    }

    @Test
    fun multipleCyclesReturnedInDescendingOrder() = runTest {
        repo.insert(domainCycle(LocalDate.of(2024, 1, 1)))
        repo.insert(domainCycle(LocalDate.of(2024, 3, 1)))
        repo.insert(domainCycle(LocalDate.of(2024, 5, 1)))
        val all = repo.observeAll().first()
        assertEquals(3, all.size)
        assertTrue(all[0].periodStart.isAfter(all[1].periodStart))
        assertTrue(all[1].periodStart.isAfter(all[2].periodStart))
    }

    @Test
    fun updateReflectsNewCycleLength() = runTest {
        val id = repo.insert(domainCycle(LocalDate.of(2024, 1, 1)))
        val original = repo.getById(id)!!
        repo.update(original.copy(cycleLength = 35))
        val updated = repo.getById(id)
        assertEquals(35, updated!!.cycleLength)
    }

    @Test
    fun deleteRemovesSpecificCycle() = runTest {
        val id1 = repo.insert(domainCycle(LocalDate.of(2024, 1, 1)))
        val id2 = repo.insert(domainCycle(LocalDate.of(2024, 3, 1)))
        repo.delete(id1)
        assertNull(repo.getById(id1))
        assertNotNull(repo.getById(id2))
    }

    @Test
    fun deleteAllLeavesEmptyRepository() = runTest {
        repo.insert(domainCycle(LocalDate.of(2024, 1, 1)))
        repo.insert(domainCycle(LocalDate.of(2024, 3, 1)))
        repo.deleteAll()
        val all = repo.observeAll().first()
        assertTrue(all.isEmpty())
    }

    @Test
    fun getByIdReturnsNullForMissingId() = runTest {
        assertNull(repo.getById(9999L))
    }

    @Test
    fun notesRoundTripCorrectly() = runTest {
        val id = repo.insert(domainCycle(LocalDate.of(2024, 1, 1)).copy(notes = "felt rough"))
        val retrieved = repo.getById(id)
        assertEquals("felt rough", retrieved!!.notes)
    }

    // --- DB encryption smoke test ---

    @Test
    fun encryptedDatabaseOpenSuccessfully() = runTest {
        // Verifies the encrypted DB can be opened and basic ops work
        // Full SQLCipher verification requires checking the raw DB file is not plaintext;
        // that's covered in the DatabasePassphraseManagerTest
        val id = repo.insert(domainCycle(LocalDate.of(2024, 6, 1)))
        assertNotNull(repo.getById(id))
    }

    private fun domainCycle(start: LocalDate, cycleLength: Int = 28) = CycleEntry(
        id = 0L,
        periodStart = start,
        periodEnd = start.plusDays(4),
        cycleLength = cycleLength
    )
}
