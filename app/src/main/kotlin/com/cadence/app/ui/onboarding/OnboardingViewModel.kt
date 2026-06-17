package com.cadence.app.ui.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cadence.app.platform.PreferencesRepository
import com.cadence.core.model.CycleEntry
import com.cadence.core.repository.CycleRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

data class OnboardingFormState(
    val lastPeriodStart: LocalDate? = null,
    val typicalCycleLength: Int = 28
)

@HiltViewModel
class OnboardingViewModel @Inject constructor(
    private val repository: CycleRepository,
    private val prefs: PreferencesRepository
) : ViewModel() {

    private val _formState = MutableStateFlow(OnboardingFormState())
    val formState: StateFlow<OnboardingFormState> = _formState.asStateFlow()

    fun setLastPeriodToToday() = _formState.update { it.copy(lastPeriodStart = LocalDate.now()) }

    fun decrementLastPeriodDay() = _formState.update { state ->
        val current = state.lastPeriodStart ?: LocalDate.now()
        state.copy(lastPeriodStart = current.minusDays(1))
    }

    fun incrementLastPeriodDay() = _formState.update { state ->
        val current = state.lastPeriodStart ?: LocalDate.now()
        val next = current.plusDays(1)
        if (!next.isAfter(LocalDate.now())) state.copy(lastPeriodStart = next) else state
    }

    fun decrementCycleLength() = _formState.update {
        it.copy(typicalCycleLength = (it.typicalCycleLength - 1).coerceAtLeast(18))
    }

    fun incrementCycleLength() = _formState.update {
        it.copy(typicalCycleLength = (it.typicalCycleLength + 1).coerceAtMost(60))
    }

    fun save(onComplete: () -> Unit) {
        val state = _formState.value
        val start = state.lastPeriodStart ?: return
        viewModelScope.launch {
            repository.insert(
                CycleEntry(
                    id = 0L,
                    periodStart = start,
                    periodEnd = start.plusDays(4),
                    cycleLength = state.typicalCycleLength
                )
            )
            prefs.setOnboardingComplete()
            onComplete()
        }
    }
}
