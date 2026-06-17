package com.cadence.data.repo

import com.cadence.core.mapper.CycleEntryMapper
import com.cadence.core.mapper.CycleEntryRaw
import com.cadence.core.model.CycleEntry
import com.cadence.core.repository.CycleRepository
import com.cadence.data.db.CycleDao
import com.cadence.data.db.CycleEntryEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class CycleRepositoryImpl(private val dao: CycleDao) : CycleRepository {

    override fun observeAll(): Flow<List<CycleEntry>> =
        dao.observeAll().map { entities -> entities.map { it.toDomain() } }

    override suspend fun getAll(): List<CycleEntry> =
        dao.getAll().map { it.toDomain() }

    override suspend fun getById(id: Long): CycleEntry? =
        dao.getById(id)?.toDomain()

    override suspend fun insert(entry: CycleEntry): Long =
        dao.insert(entry.toEntity())

    override suspend fun update(entry: CycleEntry) =
        dao.update(entry.toEntity())

    override suspend fun delete(id: Long) =
        dao.deleteById(id)

    override suspend fun deleteAll() =
        dao.deleteAll()

    private fun CycleEntryEntity.toDomain(): CycleEntry =
        CycleEntryMapper.toDomain(CycleEntryRaw(id, periodStartEpochDay, periodEndEpochDay, cycleLength, notes))

    private fun CycleEntry.toEntity(): CycleEntryEntity =
        CycleEntryMapper.toEntity(this).let {
            CycleEntryEntity(it.id, it.periodStartEpochDay, it.periodEndEpochDay, it.cycleLength, it.notes)
        }
}
