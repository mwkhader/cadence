package com.cadence.core.model

enum class RegularityLevel { REGULAR, SOMEWHAT_IRREGULAR, IRREGULAR }

data class RegularityResult(
    val level: RegularityLevel,
    val meanCycleDays: Double,
    val stdDevDays: Double,
    val minCycleDays: Int,
    val maxCycleDays: Int,
    val confidence: Double
)
