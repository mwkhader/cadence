package com.cadence.core.model

import java.time.LocalDate

data class FertileWindowResult(
    val fertileWindowStart: LocalDate,
    val fertileWindowEnd: LocalDate,
    val estimatedOvulationDate: LocalDate,
    val confidence: Double,
    val isInformationalOnly: Boolean = true
)
