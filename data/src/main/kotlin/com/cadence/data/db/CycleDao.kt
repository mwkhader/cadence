package com.cadence.data.db

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface CycleDao {

    @Query("SELECT * FROM cycle_entries ORDER BY periodStartEpochDay DESC")
    fun observeAll(): Flow<List<CycleEntryEntity>>

    @Query("SELECT * FROM cycle_entries ORDER BY periodStartEpochDay DESC")
    suspend fun getAll(): List<CycleEntryEntity>

    @Query("SELECT * FROM cycle_entries WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): CycleEntryEntity?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(entity: CycleEntryEntity): Long

    @Update
    suspend fun update(entity: CycleEntryEntity)

    @Query("DELETE FROM cycle_entries WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM cycle_entries")
    suspend fun deleteAll()
}
