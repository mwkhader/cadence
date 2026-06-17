package com.cadence.core.engine

import com.cadence.core.model.CycleEntry
import com.cadence.core.model.SignalStrength
import com.cadence.core.model.StressSignalResult
import kotlin.math.abs
import kotlin.math.min
import kotlin.math.sqrt

private const val MIN_CYCLES_REQUIRED = 3
// A deviation > 2 standard deviations from personal baseline triggers a signal
private const val DEVIATION_THRESHOLD_MULTIPLIER = 2.0
// Absolute floor: always flag if deviation > this many days regardless of std dev
private const val ABSOLUTE_DEVIATION_FLOOR = 14

class StressSignalDetector {

    fun detect(cycles: List<CycleEntry>): StressSignalResult? {
        if (cycles.size < MIN_CYCLES_REQUIRED) return null

        val sorted = cycles.sortedBy { it.periodStart }

        // Use all-but-last as baseline, assess the most recent cycle
        val baseline = sorted.dropLast(1)
        val latest = sorted.last()

        val baselineLengths = baseline.map { it.cycleLength.toDouble() }
        val baselineMean = baselineLengths.average()
        val baselineStdDev = stdDev(baselineLengths)

        val deviation = abs(latest.cycleLength - baselineMean)
        val deviationDays = deviation.toInt()

        val threshold = maxOf(
            DEVIATION_THRESHOLD_MULTIPLIER * baselineStdDev,
            ABSOLUTE_DEVIATION_FLOOR.toDouble()
        )

        val strength = when {
            deviation < threshold -> SignalStrength.NONE
            deviation < threshold * 1.5 -> SignalStrength.MILD
            deviation < threshold * 2.0 -> SignalStrength.MODERATE
            else -> SignalStrength.STRONG
        }

        // Confidence grows with the size of the baseline
        val confidence = min(1.0, baseline.size / 8.0)

        return StressSignalResult(
            strength = strength,
            confidence = confidence,
            deviatingCycleId = if (strength != SignalStrength.NONE) latest.id else null,
            deviationDays = deviationDays,
            isInformationalOnly = true
        )
    }

    private fun stdDev(values: List<Double>): Double {
        if (values.size < 2) return 0.0
        val mean = values.average()
        val variance = values.sumOf { (it - mean) * (it - mean) } / (values.size - 1)
        return sqrt(variance)
    }
}
