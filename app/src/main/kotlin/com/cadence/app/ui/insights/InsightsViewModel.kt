package com.cadence.app.ui.insights

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cadence.core.engine.*
import com.cadence.core.model.*
import com.cadence.core.repository.CycleRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import javax.inject.Inject

sealed interface InsightsUiState {
    data class ColdStart(val cyclesLogged: Int) : InsightsUiState
    data class Loaded(
        val cyclesLogged: Int,
        val regularityResult: RegularityResult?,
        val nextPeriodPrediction: PredictionResult?,
        val fertileWindow: FertileWindowResult?,
        // Null means "not shown" (either no signal or threshold not met)
        val pcosSignal: PcosSignalResult?,
        val stressSignal: StressSignalResult?
    ) : InsightsUiState
}

private const val PCOS_MIN_CYCLES = 6

@HiltViewModel
class InsightsViewModel @Inject constructor(
    private val repository: CycleRepository,
    private val predictor: CyclePredictor,
    private val regularityAnalyzer: RegularityAnalyzer,
    private val fertileWindowEstimator: FertileWindowEstimator,
    private val pcosSignalDetector: PcosSignalDetector,
    private val stressSignalDetector: StressSignalDetector
) : ViewModel() {

    val uiState: StateFlow<InsightsUiState> = repository.observeAll()
        .map { cycles -> buildState(cycles.sortedBy { it.periodStart }) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = InsightsUiState.ColdStart(0)
        )

    private fun buildState(sorted: List<CycleEntry>): InsightsUiState {
        if (sorted.isEmpty()) return InsightsUiState.ColdStart(0)

        val regularity = regularityAnalyzer.analyze(sorted)
        val prediction = predictor.predictNextPeriod(sorted)
        val fertileWindow = fertileWindowEstimator.estimate(sorted)

        // PCOS: only surface if we have enough data AND a real signal
        val pcosRaw = if (sorted.size >= PCOS_MIN_CYCLES) pcosSignalDetector.detect(sorted) else null
        val pcosSignal = pcosRaw?.takeIf { it.strength != SignalStrength.NONE }

        // Stress: surface if detected and non-trivial
        val stressRaw = stressSignalDetector.detect(sorted)
        val stressSignal = stressRaw?.takeIf { it.strength != SignalStrength.NONE }

        return InsightsUiState.Loaded(
            cyclesLogged = sorted.size,
            regularityResult = regularity,
            nextPeriodPrediction = prediction,
            fertileWindow = fertileWindow,
            pcosSignal = pcosSignal,
            stressSignal = stressSignal
        )
    }
}
