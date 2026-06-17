package com.cadence.core.model

import java.time.LocalDate

data class CycleEntry(
    val id: Long,
    val periodStart: LocalDate,
    val periodEnd: LocalDate,
    val cycleLength: Int,
    val notes: String = ""
) {
    init {
        require(!periodEnd.isBefore(periodStart)) {
            "periodEnd ($periodEnd) must not be before periodStart ($periodStart)"
        }
        require(cycleLength > 0) { "cycleLength must be positive, was $cycleLength" }
    }

    val periodDurationDays: Int
        get() = (periodEnd.toEpochDay() - periodStart.toEpochDay() + 1).toInt()

    // Standard luteal phase: ovulation ~14 days before the start of next period
    val estimatedOvulationDate: LocalDate
        get() = periodStart.plusDays(cycleLength.toLong() - 14)
}
