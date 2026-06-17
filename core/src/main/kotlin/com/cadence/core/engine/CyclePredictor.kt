package com.cadence.core.engine

import com.cadence.core.model.CycleEntry
import com.cadence.core.model.PredictionResult
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sqrt

class CyclePredictor {

    fun predictNextPeriod(cycles: List<CycleEntry>): PredictionResult? {
        if (cycles.isEmpty()) return null

        val sorted = cycles.sortedBy { it.periodStart }
        val lengths = sorted.map { it.cycleLength.toDouble() }
        val mean = lengths.average()
        val stdDev = if (lengths.size > 1) stdDev(lengths) else mean * 0.2

        val lastStart = sorted.last().periodStart
        val centerDate = lastStart.plusDays(mean.roundToInt().toLong())

        // Range is ±1 std dev (minimum 1 day each side)
        val halfRange = maxOf(1.0, stdDev).roundToInt().toLong()
        val earliestDate = centerDate.minusDays(halfRange)
        val latestDate = centerDate.plusDays(halfRange)

        // Pregnancy test: most accurate on or just after the predicted period start
        val pregnancyTestDate = centerDate

        // Confidence: grows with cycles, decreases with high variance
        // Floor at 0.2 for single cycle, ceiling at 0.95
        val baseConfidence = min(0.95, sorted.size / 12.0 + 0.2)
        val variancePenalty = min(0.4, stdDev / 30.0)
        val confidence = (baseConfidence - variancePenalty).coerceIn(0.0, 1.0)

        return PredictionResult(
            centerDate = centerDate,
            earliestDate = earliestDate,
            latestDate = latestDate,
            pregnancyTestDate = pregnancyTestDate,
            confidence = confidence
        )
    }

    private fun stdDev(values: List<Double>): Double {
        val mean = values.average()
        val variance = values.sumOf { (it - mean) * (it - mean) } / (values.size - 1)
        return sqrt(variance)
    }
}
