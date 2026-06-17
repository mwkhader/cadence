package com.cadence.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "cycle_entries")
data class CycleEntryEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val periodStartEpochDay: Long,
    val periodEndEpochDay: Long,
    val cycleLength: Int,
    val notes: String = ""
)
