package com.cadence.app.platform

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.*
import org.junit.Assert.*
import org.junit.Test

/**
 * Tests for UserPreferences defaults and mutations.
 * DataStore itself is not tested here (that's an integration concern);
 * we test the in-memory fake used by other tests and the preferences model.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class UserPreferencesTest {

    @Test
    fun `default preferences have onboarding incomplete`() = runTest {
        val prefs = UserPreferences()
        assertFalse(prefs.onboardingComplete)
    }

    @Test
    fun `default notifications are off`() = runTest {
        val prefs = UserPreferences()
        assertFalse(prefs.periodReminderEnabled)
        assertFalse(prefs.fertileReminderEnabled)
    }

    @Test
    fun `default app lock is off`() = runTest {
        val prefs = UserPreferences()
        assertFalse(prefs.appLockEnabled)
    }

    @Test
    fun `copy preserves unmodified fields`() {
        val prefs = UserPreferences(onboardingComplete = true, periodReminderEnabled = true)
        val updated = prefs.copy(appLockEnabled = true)
        assertTrue(updated.onboardingComplete)
        assertTrue(updated.periodReminderEnabled)
        assertTrue(updated.appLockEnabled)
    }
}
