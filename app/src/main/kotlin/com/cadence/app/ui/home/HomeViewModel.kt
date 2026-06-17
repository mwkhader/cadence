package com.cadence.app.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cadence.core.engine.CyclePredictor
import com.cadence.core.engine.FertileWindowEstimator
import com.cadence.core.engine.RegularityAnalyzer
import com.cadence.core.model.CycleEntry
import com.cadence.core.model.FertileWindowResult
import com.cadence.core.model.PredictionResult
import com.cadence.core.repository.CycleRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import java.time.LocalDate
import javax.inject.Inject

sealed interface HomeUiState {
    data class ColdStart(val cyclesLogged: Int) : HomeUiState
    data class Loaded(
        val cyclesLogged: Int,
        val currentCycleDay: Int,
        val estimatedCycleLength: Int,
        val nextPeriodPrediction: PredictionResult?,
        val fertileWindow: FertileWindowResult?,
        val isPeriodSoonOrDue: Boolean
    ) : HomeUiState
}

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val repository: CycleRepository,
    private val predictor: CyclePredictor,
    private val regularityAnalyzer: RegularityAnalyzer,
    private val fertileWindowEstimator: FertileWindowEstimator
) : ViewModel() {

    val uiState: StateFlow<HomeUiState> = repository.observeAll()
        .map { cycles -> buildState(cycles) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = HomeUiState.ColdStart(0)
        )

    private fun buildState(cycles: List<CycleEntry>): HomeUiState {
        val sorted = cycles.sortedBy { it.periodStart }

        if (sorted.size < 1) return HomeUiState.ColdStart(0)

        val prediction = predictor.predictNextPeriod(sorted)
        val regularity = regularityAnalyzer.analyze(sorted)
        val estimatedLength = regularity?.meanCycleDays?.toInt() ?: 28

        val lastCycle = sorted.last()
        val today = LocalDate.now()
        val cycleDay = (today.toEpochDay() - lastCycle.periodStart.toEpochDay() + 1)
            .toInt().coerceAtLeast(1)

        val fertileWindow = if (prediction != null && prediction.confidence >= 0.5)
            fertileWindowEstimator.estimate(sorted) else null

        val isPeriodSoonOrDue = prediction?.let {
            today.isAfter(it.earliestDate.minusDays(3)) || today.isAfter(it.centerDate)
        } ?: false

        return HomeUiState.Loaded(
            cyclesLogged = sorted.size,
            currentCycleDay = cycleDay,
            estimatedCycleLength = estimatedLength,
            nextPeriodPrediction = prediction,
            fertileWindow = fertileWindow,
            isPeriodSoonOrDue = isPeriodSoonOrDue
        )
    }
}
