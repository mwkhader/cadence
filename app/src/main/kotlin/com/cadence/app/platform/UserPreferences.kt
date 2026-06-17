package com.cadence.app.platform

data class UserPreferences(
    val onboardingComplete: Boolean = false,
    val periodReminderEnabled: Boolean = false,
    val fertileReminderEnabled: Boolean = false,
    val appLockEnabled: Boolean = false
)
