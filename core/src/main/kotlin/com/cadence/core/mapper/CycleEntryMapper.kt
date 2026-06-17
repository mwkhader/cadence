package com.cadence.core.mapper

import com.cadence.core.model.CycleEntry
import java.time.LocalDate

/**
 * Bidirectional mapper between domain CycleEntry and the flat, serializable form
 * used by the Room entity. Lives in :core so it can be unit-tested without Android.
 */
object CycleEntryMapper {

    fun toEntity(entry: CycleEntry): CycleEntryRaw = CycleEntryRaw(
        id = entry.id,
        periodStartEpochDay = entry.periodStart.toEpochDay(),
        periodEndEpochDay = entry.periodEnd.toEpochDay(),
        cycleLength = entry.cycleLength,
        notes = entry.notes
    )

    fun toDomain(raw: CycleEntryRaw): CycleEntry = CycleEntry(
        id = raw.id,
        periodStart = LocalDate.ofEpochDay(raw.periodStartEpochDay),
        periodEnd = LocalDate.ofEpochDay(raw.periodEndEpochDay),
        cycleLength = raw.cycleLength,
        notes = raw.notes
    )
}

/** Flat data holder — no Room annotations so it stays in :core and is JVM-testable. */
data class CycleEntryRaw(
    val id: Long,
    val periodStartEpochDay: Long,
    val periodEndEpochDay: Long,
    val cycleLength: Int,
    val notes: String = ""
)
