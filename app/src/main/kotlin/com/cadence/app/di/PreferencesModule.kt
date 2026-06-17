package com.cadence.app.di

import com.cadence.app.platform.PreferencesRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object PreferencesModule {
    // PreferencesRepository is @Singleton with @Inject constructor — Hilt provides it directly.
    // This module exists as an extension point for future overrides (e.g. tests).
}
