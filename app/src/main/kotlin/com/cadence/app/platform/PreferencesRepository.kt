package com.cadence.app.platform

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "cadence_prefs")

private object Keys {
    val ONBOARDING_COMPLETE = booleanPreferencesKey("onboarding_complete")
    val PERIOD_REMINDER = booleanPreferencesKey("period_reminder")
    val FERTILE_REMINDER = booleanPreferencesKey("fertile_reminder")
    val APP_LOCK = booleanPreferencesKey("app_lock")
}

@Singleton
class PreferencesRepository @Inject constructor(
    @ApplicationContext private val context: Context
) {
    val preferences: Flow<UserPreferences> = context.dataStore.data.map { prefs ->
        UserPreferences(
            onboardingComplete = prefs[Keys.ONBOARDING_COMPLETE] ?: false,
            periodReminderEnabled = prefs[Keys.PERIOD_REMINDER] ?: false,
            fertileReminderEnabled = prefs[Keys.FERTILE_REMINDER] ?: false,
            appLockEnabled = prefs[Keys.APP_LOCK] ?: false
        )
    }

    suspend fun setOnboardingComplete() {
        context.dataStore.edit { it[Keys.ONBOARDING_COMPLETE] = true }
    }

    suspend fun setPeriodReminder(enabled: Boolean) {
        context.dataStore.edit { it[Keys.PERIOD_REMINDER] = enabled }
    }

    suspend fun setFertileReminder(enabled: Boolean) {
        context.dataStore.edit { it[Keys.FERTILE_REMINDER] = enabled }
    }

    suspend fun setAppLock(enabled: Boolean) {
        context.dataStore.edit { it[Keys.APP_LOCK] = enabled }
    }
}
