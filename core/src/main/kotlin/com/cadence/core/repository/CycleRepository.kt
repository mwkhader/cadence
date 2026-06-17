package com.cadence.core.repository

import com.cadence.core.model.CycleEntry
import kotlinx.coroutines.flow.Flow

interface CycleRepository {
    fun observeAll(): Flow<List<CycleEntry>>
    suspend fun getAll(): List<CycleEntry>
    suspend fun getById(id: Long): CycleEntry?
    suspend fun insert(entry: CycleEntry): Long
    suspend fun update(entry: CycleEntry)
    suspend fun delete(id: Long)
    suspend fun deleteAll()
}
