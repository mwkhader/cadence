package com.cadence.core.mapper

import com.cadence.core.model.CycleEntry
import org.junit.Assert.*
import org.junit.Test
import java.time.LocalDate

class CycleEntryMapperTest {

    private val sampleEntry = CycleEntry(
        id = 42L,
        periodStart = LocalDate.of(2024, 3, 15),
        periodEnd = LocalDate.of(2024, 3, 20),
        cycleLength = 28,
        notes = "some notes"
    )

    @Test
    fun `toEntity preserves id`() {
        assertEquals(42L, CycleEntryMapper.toEntity(sampleEntry).id)
    }

    @Test
    fun `toEntity encodes periodStart as epoch day`() {
        val raw = CycleEntryMapper.toEntity(sampleEntry)
        assertEquals(LocalDate.of(2024, 3, 15).toEpochDay(), raw.periodStartEpochDay)
    }

    @Test
    fun `toEntity encodes periodEnd as epoch day`() {
        val raw = CycleEntryMapper.toEntity(sampleEntry)
        assertEquals(LocalDate.of(2024, 3, 20).toEpochDay(), raw.periodEndEpochDay)
    }

    @Test
    fun `toEntity preserves cycleLength`() {
        assertEquals(28, CycleEntryMapper.toEntity(sampleEntry).cycleLength)
    }

    @Test
    fun `toEntity preserves notes`() {
        assertEquals("some notes", CycleEntryMapper.toEntity(sampleEntry).notes)
    }

    @Test
    fun `toDomain restores periodStart from epoch day`() {
        val raw = CycleEntryMapper.toEntity(sampleEntry)
        val domain = CycleEntryMapper.toDomain(raw)
        assertEquals(LocalDate.of(2024, 3, 15), domain.periodStart)
    }

    @Test
    fun `toDomain restores periodEnd from epoch day`() {
        val raw = CycleEntryMapper.toEntity(sampleEntry)
        val domain = CycleEntryMapper.toDomain(raw)
        assertEquals(LocalDate.of(2024, 3, 20), domain.periodEnd)
    }

    @Test
    fun `round-trip toEntity then toDomain produces identical CycleEntry`() {
        val raw = CycleEntryMapper.toEntity(sampleEntry)
        val restored = CycleEntryMapper.toDomain(raw)
        assertEquals(sampleEntry, restored)
    }

    @Test
    fun `round-trip toDomain then toEntity produces identical CycleEntryRaw`() {
        val raw = CycleEntryMapper.toEntity(sampleEntry)
        val domain = CycleEntryMapper.toDomain(raw)
        val rawAgain = CycleEntryMapper.toEntity(domain)
        assertEquals(raw, rawAgain)
    }

    @Test
    fun `mapping preserves epoch day ordering (earlier dates have smaller epoch days)`() {
        val earlier = CycleEntry(1L, LocalDate.of(2023, 1, 1), LocalDate.of(2023, 1, 5), 28)
        val later = CycleEntry(2L, LocalDate.of(2024, 1, 1), LocalDate.of(2024, 1, 5), 28)
        val rawEarlier = CycleEntryMapper.toEntity(earlier)
        val rawLater = CycleEntryMapper.toEntity(later)
        assertTrue(rawEarlier.periodStartEpochDay < rawLater.periodStartEpochDay)
    }

    @Test
    fun `empty notes round-trips correctly`() {
        val noNotes = sampleEntry.copy(notes = "")
        assertEquals("", CycleEntryMapper.toDomain(CycleEntryMapper.toEntity(noNotes)).notes)
    }
}
