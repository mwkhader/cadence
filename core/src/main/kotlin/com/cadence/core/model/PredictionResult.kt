package com.cadence.core.model

import java.time.LocalDate

data class PredictionResult(
    val centerDate: LocalDate,
    val earliestDate: LocalDate,
    val latestDate: LocalDate,
    val pregnancyTestDate: LocalDate,
    val confidence: Double
)
