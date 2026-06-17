package com.cadence.core

import com.cadence.core.model.CycleEntry
import java.time.LocalDate

object Fixtures {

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

    fun irregularCycles(startDate: LocalDate = LocalDate.of(2024, 1, 1)): List<CycleEntry> {
        val lengths = listOf(35, 22, 40, 28, 45, 21, 38)
        val cycles = mutableListOf<CycleEntry>()
        var date = startDate
        lengths.forEachIndexed { i, len ->
            cycles.add(
                CycleEntry(
                    id = i.toLong(),
                    periodStart = date,
                    periodEnd = date.plusDays(5),
                    cycleLength = len
                )
            )
            date = date.plusDays(len.toLong())
        }
        return cycles
    }

    fun pcosCycles(startDate: LocalDate = LocalDate.of(2023, 1, 1)): List<CycleEntry> {
        // Pattern: very long cycles (40–90 days), high variance, consistent with PCOS
        val lengths = listOf(55, 70, 48, 90, 62, 45, 80)
        val cycles = mutableListOf<CycleEntry>()
        var date = startDate
        lengths.forEachIndexed { i, len ->
            cycles.add(
                CycleEntry(
                    id = i.toLong(),
                    periodStart = date,
                    periodEnd = date.plusDays(4),
                    cycleLength = len
                )
            )
            date = date.plusDays(len.toLong())
        }
        return cycles
    }

    fun stressCycles(startDate: LocalDate = LocalDate.of(2024, 1, 1)): List<CycleEntry> {
        // 5 regular cycles then one dramatically different one
        val lengths = listOf(28, 29, 28, 27, 28, 50)
        val cycles = mutableListOf<CycleEntry>()
        var date = startDate
        lengths.forEachIndexed { i, len ->
            cycles.add(
                CycleEntry(
                    id = i.toLong(),
                    periodStart = date,
                    periodEnd = date.plusDays(5),
                    cycleLength = len
                )
            )
            date = date.plusDays(len.toLong())
        }
        return cycles
    }

    val singleCycle = listOf(
        CycleEntry(
            id = 0L,
            periodStart = LocalDate.of(2024, 1, 1),
            periodEnd = LocalDate.of(2024, 1, 5),
            cycleLength = 28
        )
    )

    val emptyCycles: List<CycleEntry> = emptyList()
}
