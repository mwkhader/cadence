package com.cadence.app.ui.log

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cadence.core.model.CycleEntry
import com.cadence.core.model.FlowLevel
import com.cadence.core.model.MoodLevel
import com.cadence.core.model.Symptom
import com.cadence.core.repository.CycleRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

data class LogFormState(
    val date: LocalDate = LocalDate.now(),
    val flowLevel: FlowLevel? = null,
    val mood: MoodLevel? = null,
    val symptoms: Set<Symptom> = emptySet(),
    val notes: String = "",
    val isSaved: Boolean = false,
    val isLoading: Boolean = false
)

@HiltViewModel
class LogViewModel @Inject constructor(
    private val repository: CycleRepository
) : ViewModel() {

    private val _formState = MutableStateFlow(LogFormState())
    val formState: StateFlow<LogFormState> = _formState.asStateFlow()

    fun setDate(date: LocalDate) = _formState.update { it.copy(date = date) }
    fun setFlowLevel(level: FlowLevel?) = _formState.update { it.copy(flowLevel = level) }
    fun setMood(mood: MoodLevel?) = _formState.update { it.copy(mood = mood) }
    fun setNotes(notes: String) = _formState.update { it.copy(notes = notes) }

    fun toggleSymptom(symptom: Symptom) = _formState.update { state ->
        val updated = if (symptom in state.symptoms)
            state.symptoms - symptom else state.symptoms + symptom
        state.copy(symptoms = updated)
    }

    fun save() {
        val state = _formState.value
        // Only insert a CycleEntry if a flow level is recorded (= period day)
        if (state.flowLevel == null) {
            _formState.update { it.copy(isSaved = true) }
            return
        }
        viewModelScope.launch {
            _formState.update { it.copy(isLoading = true) }
            repository.insert(
                CycleEntry(
                    id = 0L,
                    periodStart = state.date,
                    periodEnd = state.date,  // user can extend end by logging subsequent days
                    cycleLength = 28,        // default; engine will override as history grows
                    notes = state.notes
                )
            )
            _formState.update { it.copy(isLoading = false, isSaved = true) }
        }
    }

    fun reset() = _formState.update { LogFormState() }
}
