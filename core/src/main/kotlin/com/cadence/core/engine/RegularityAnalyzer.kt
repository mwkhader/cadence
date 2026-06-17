package com.cadence.core.engine

import com.cadence.core.model.CycleEntry
import com.cadence.core.model.RegularityLevel
import com.cadence.core.model.RegularityResult
import kotlin.math.min
import kotlin.math.sqrt

class RegularityAnalyzer {

    fun analyze(cycles: List<CycleEntry>): RegularityResult? {
        if (cycles.size < 2) return null

        val lengths = cycles.map { it.cycleLength.toDouble() }
        val mean = lengths.average()
        val stdDev = stdDev(lengths)
        val min = cycles.minOf { it.cycleLength }
        val max = cycles.maxOf { it.cycleLength }

        val level = when {
            stdDev <= 3.0 -> RegularityLevel.REGULAR
            stdDev <= 7.0 -> RegularityLevel.SOMEWHAT_IRREGULAR
            else -> RegularityLevel.IRREGULAR
        }

        // Confidence grows with history, caps at 1.0, meaningful at 6+ cycles
        val confidence = min(1.0, cycles.size / 12.0)

        return RegularityResult(
            level = level,
            meanCycleDays = mean,
            stdDevDays = stdDev,
            minCycleDays = min,
            maxCycleDays = max,
            confidence = confidence
        )
    }

    private fun stdDev(values: List<Double>): Double {
        if (values.size < 2) return 0.0
        val mean = values.average()
        val variance = values.sumOf { (it - mean) * (it - mean) } / (values.size - 1)
        return sqrt(variance)
    }
}
