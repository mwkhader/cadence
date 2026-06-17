package com.cadence.app

import com.cadence.core.model.CycleEntry
import java.time.LocalDate

// Test fixtures mirroring core/test/Fixtures — duplicated here since core's test
// source set is not visible to :app tests. Keep in sync with core/test/Fixtures.kt.
object AppFixtures {

    fun regularCycles(
        count: Int = 6,
        cycleLength: Int = 28,
        periodLength: Int = 5,
        startDate: LocalDate = LocalDate.of(2024, 1, 1)
    ): List<CycleEntry> {
        val cycles = mutableListOf<CycleEntry>()
        var date = startDate
        repeat(count) { i ->
            cycles.add(
                CycleEntry(
                    id = i.toLong(),
                    periodStart = date,
                    periodEnd = date.plusDays(periodLength.toLong() - 1),
                    cycleLength = cycleLength
                )
            )
            date = date.plusDays(cycleLength.toLong())
        }
        return cycles
    }

    fun pcosCycles(startDate: LocalDate = LocalDate.of(2023, 1, 1)): List<CycleEntry> {
        val lengths = listOf(55, 70, 48, 90, 62, 45, 80)
        val cycles = mutableListOf<CycleEntry>()
        var date = startDate
        lengths.forEachIndexed { i, len ->
            cycles.add(CycleEntry(i.toLong(), date, date.plusDays(4), len))
            date = date.plusDays(len.toLong())
        }
        return cycles
    }

    fun stressCycles(startDate: LocalDate = LocalDate.of(2024, 1, 1)): List<CycleEntry> {
        val lengths = listOf(28, 29, 28, 27, 28, 50)
        val cycles = mutableListOf<CycleEntry>()
        var date = startDate
        lengths.forEachIndexed { i, len ->
            cycles.add(CycleEntry(i.toLong(), date, date.plusDays(5), len))
            date = date.plusDays(len.toLong())
        }
        return cycles
    }

    val singleCycle = listOf(
        CycleEntry(0L, LocalDate.of(2024, 1, 1), LocalDate.of(2024, 1, 5), 28)
    )
}
