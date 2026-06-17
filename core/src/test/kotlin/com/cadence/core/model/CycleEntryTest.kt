package com.cadence.core.model

import org.junit.Assert.*
import org.junit.Test
import java.time.LocalDate

class CycleEntryTest {

    @Test
    fun `period duration is inclusive of start and end`() {
        val entry = CycleEntry(
            id = 1L,
            periodStart = LocalDate.of(2024, 1, 1),
            periodEnd = LocalDate.of(2024, 1, 5),
            cycleLength = 28
        )
        assertEquals(5, entry.periodDurationDays)
    }

    @Test
    fun `single day period has duration of 1`() {
        val entry = CycleEntry(
            id = 1L,
            periodStart = LocalDate.of(2024, 1, 1),
            periodEnd = LocalDate.of(2024, 1, 1),
            cycleLength = 28
        )
        assertEquals(1, entry.periodDurationDays)
    }

    @Test
    fun `cycle entry requires periodEnd not before periodStart`() {
        assertThrows(IllegalArgumentException::class.java) {
            CycleEntry(
                id = 1L,
                periodStart = LocalDate.of(2024, 1, 5),
                periodEnd = LocalDate.of(2024, 1, 1),
                cycleLength = 28
            )
        }
    }

    @Test
    fun `cycle length must be positive`() {
        assertThrows(IllegalArgumentException::class.java) {
            CycleEntry(
                id = 1L,
                periodStart = LocalDate.of(2024, 1, 1),
                periodEnd = LocalDate.of(2024, 1, 5),
                cycleLength = 0
            )
        }
    }

    @Test
    fun `isLikelyOvulationDay returns true 14 days before next period`() {
        val entry = CycleEntry(
            id = 1L,
            periodStart = LocalDate.of(2024, 1, 1),
            periodEnd = LocalDate.of(2024, 1, 5),
            cycleLength = 28
        )
        // Next period = Jan 29, so ovulation = Jan 15
        val expectedOvulation = LocalDate.of(2024, 1, 15)
        assertEquals(expectedOvulation, entry.estimatedOvulationDate)
    }
}
