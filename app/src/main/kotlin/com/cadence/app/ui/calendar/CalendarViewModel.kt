package com.cadence.app.ui.calendar

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cadence.core.engine.CyclePredictor
import com.cadence.core.engine.FertileWindowEstimator
import com.cadence.core.repository.CycleRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import java.time.LocalDate
import javax.inject.Inject

data class CalendarUiState(
    val periodDays: Set<LocalDate> = emptySet(),
    val predictedDays: Set<LocalDate> = emptySet(),
    val fertileDays: Set<LocalDate> = emptySet()
)

@HiltViewModel
class CalendarViewModel @Inject constructor(
    private val repository: CycleRepository,
    private val predictor: CyclePredictor,
    private val fertileWindowEstimator: FertileWindowEstimator
) : ViewModel() {

    val uiState: StateFlow<CalendarUiState> = repository.observeAll()
        .map { cycles ->
            val sorted = cycles.sortedBy { it.periodStart }

            // Logged period days
            val periodDays = sorted.flatMap { entry ->
                generateSequence(entry.periodStart) { d ->
                    val next = d.plusDays(1)
                    if (!next.isAfter(entry.periodEnd)) next else null
                }.toList()
            }.toSet()

            // Predicted period range
            val prediction = predictor.predictNextPeriod(sorted)
            val predictedDays = prediction?.let {
                generateSequence(it.earliestDate) { d ->
                    val next = d.plusDays(1)
                    if (!next.isAfter(it.latestDate)) next else null
                }.toSet()
            } ?: emptySet()

            // Fertile window days
            val fw = if (prediction != null && prediction.confidence >= 0.5)
                fertileWindowEstimator.estimate(sorted) else null
            val fertileDays = fw?.let {
                generateSequence(it.fertileWindowStart) { d ->
                    val next = d.plusDays(1)
                    if (!next.isAfter(it.fertileWindowEnd)) next else null
                }.toSet()
            } ?: emptySet()

            CalendarUiState(periodDays, predictedDays, fertileDays)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = CalendarUiState()
        )
}
