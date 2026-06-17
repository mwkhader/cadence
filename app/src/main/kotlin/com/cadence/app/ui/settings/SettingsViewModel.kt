package com.cadence.app.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cadence.app.platform.CycleExporter
import com.cadence.app.platform.PreferencesRepository
import com.cadence.core.repository.CycleRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SettingsUiState(
    val periodReminderEnabled: Boolean = false,
    val fertileReminderEnabled: Boolean = false,
    val appLockEnabled: Boolean = false
)

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val repository: CycleRepository,
    private val prefs: PreferencesRepository
) : ViewModel() {

    val uiState: StateFlow<SettingsUiState> = prefs.preferences
        .map { p ->
            SettingsUiState(
                periodReminderEnabled = p.periodReminderEnabled,
                fertileReminderEnabled = p.fertileReminderEnabled,
                appLockEnabled = p.appLockEnabled
            )
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), SettingsUiState())

    fun togglePeriodReminder() = viewModelScope.launch {
        prefs.setPeriodReminder(!uiState.value.periodReminderEnabled)
    }

    fun toggleFertileReminder() = viewModelScope.launch {
        prefs.setFertileReminder(!uiState.value.fertileReminderEnabled)
    }

    fun toggleAppLock() = viewModelScope.launch {
        prefs.setAppLock(!uiState.value.appLockEnabled)
    }

    private val _exportEvent = MutableSharedFlow<String>(extraBufferCapacity = 1)
    val exportEvent: SharedFlow<String> = _exportEvent.asSharedFlow()

    fun exportData() = viewModelScope.launch {
        val json = CycleExporter.toJson(repository.getAll())
        _exportEvent.emit(json)
    }

    fun deleteAllData() = viewModelScope.launch { repository.deleteAll() }
}
