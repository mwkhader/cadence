package com.cadence.core.model

// Ordinal matters: NONE < MILD < MODERATE < STRONG
enum class SignalStrength { NONE, MILD, MODERATE, STRONG }

data class PcosSignalResult(
    val strength: SignalStrength,
    val confidence: Double,
    val isInformationalOnly: Boolean = true,
    val recommendClinicianConsult: Boolean = true
)

data class StressSignalResult(
    val strength: SignalStrength,
    val confidence: Double,
    val deviatingCycleId: Long?,
    val deviationDays: Int,
    val isInformationalOnly: Boolean = true
)
