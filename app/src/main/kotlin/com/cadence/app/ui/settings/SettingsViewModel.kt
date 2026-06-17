package com.cadence.app.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cadence.core.repository.CycleRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SettingsUiState(
    val periodReminderEnabled: Boolean = false,
    val fertileReminderEnabled: Boolean = false,
    val appLockEnabled: Boolean = false
)

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val repository: CycleRepository
) : ViewModel() {

    // TODO: persist settings via DataStore in Phase 4
    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    fun togglePeriodReminder() = _uiState.update { it.copy(periodReminderEnabled = !it.periodReminderEnabled) }
    fun toggleFertileReminder() = _uiState.update { it.copy(fertileReminderEnabled = !it.fertileReminderEnabled) }
    fun toggleAppLock() = _uiState.update { it.copy(appLockEnabled = !it.appLockEnabled) }

    fun exportData() {
        // TODO: implement JSON export in Phase 4
    }

    fun deleteAllData() {
        viewModelScope.launch { repository.deleteAll() }
    }
}
