package com.cadence.core.engine

import com.cadence.core.model.CycleEntry
import com.cadence.core.model.FertileWindowResult
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sqrt

private const val LUTEAL_PHASE_DAYS = 14L
private const val FERTILE_DAYS_BEFORE_OVULATION = 5L
private const val FERTILE_DAYS_AFTER_OVULATION = 1L

class FertileWindowEstimator {

    fun estimate(cycles: List<CycleEntry>): FertileWindowResult? {
        if (cycles.isEmpty()) return null

        val sorted = cycles.sortedBy { it.periodStart }
        val lengths = sorted.map { it.cycleLength.toDouble() }
        val meanLength = lengths.average()
        val stdDev = if (lengths.size > 1) stdDev(lengths) else meanLength * 0.2

        val lastStart = sorted.last().periodStart
        val predictedNextPeriod = lastStart.plusDays(meanLength.roundToInt().toLong())
        val ovulation = predictedNextPeriod.minusDays(LUTEAL_PHASE_DAYS)

        val baseConfidence = min(0.9, sorted.size / 10.0 + 0.2)
        val variancePenalty = min(0.4, stdDev / 30.0)
        val confidence = (baseConfidence - variancePenalty).coerceIn(0.0, 1.0)

        return FertileWindowResult(
            fertileWindowStart = ovulation.minusDays(FERTILE_DAYS_BEFORE_OVULATION),
            fertileWindowEnd = ovulation.plusDays(FERTILE_DAYS_AFTER_OVULATION),
            estimatedOvulationDate = ovulation,
            confidence = confidence,
            isInformationalOnly = true
        )
    }

    private fun stdDev(values: List<Double>): Double {
        val mean = values.average()
        val variance = values.sumOf { (it - mean) * (it - mean) } / (values.size - 1)
        return sqrt(variance)
    }
}
