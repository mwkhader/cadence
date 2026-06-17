package com.cadence.core.engine

import com.cadence.core.model.CycleEntry
import com.cadence.core.model.PcosSignalResult
import com.cadence.core.model.SignalStrength
import kotlin.math.min
import kotlin.math.sqrt

// Clinical thresholds based on Rotterdam criteria (informational use only)
private const val LONG_CYCLE_THRESHOLD = 35.0  // mean cycle > 35 days
private const val HIGH_VARIANCE_THRESHOLD = 10.0
private const val MIN_CYCLES_REQUIRED = 3

class PcosSignalDetector {

    fun detect(cycles: List<CycleEntry>): PcosSignalResult? {
        if (cycles.size < MIN_CYCLES_REQUIRED) return null

        val lengths = cycles.map { it.cycleLength.toDouble() }
        val mean = lengths.average()
        val stdDev = stdDev(lengths)

        val longCycles = mean > LONG_CYCLE_THRESHOLD
        val highVariance = stdDev > HIGH_VARIANCE_THRESHOLD

        val strength = when {
            !longCycles && !highVariance -> SignalStrength.NONE
            longCycles && !highVariance -> SignalStrength.MILD
            !longCycles && highVariance -> SignalStrength.MILD
            mean > 45 && stdDev > 15 -> SignalStrength.STRONG
            else -> SignalStrength.MODERATE
        }

        val confidence = min(1.0, cycles.size / 10.0)

        return PcosSignalResult(
            strength = strength,
            confidence = confidence,
            isInformationalOnly = true,
            recommendClinicianConsult = strength != SignalStrength.NONE
        )
    }

    private fun stdDev(values: List<Double>): Double {
        if (values.size < 2) return 0.0
        val mean = values.average()
        val variance = values.sumOf { (it - mean) * (it - mean) } / (values.size - 1)
        return sqrt(variance)
    }
}
