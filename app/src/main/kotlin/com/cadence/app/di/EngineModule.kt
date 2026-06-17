package com.cadence.app.di

import com.cadence.core.engine.CyclePredictor
import com.cadence.core.engine.FertileWindowEstimator
import com.cadence.core.engine.PcosSignalDetector
import com.cadence.core.engine.RegularityAnalyzer
import com.cadence.core.engine.StressSignalDetector
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object EngineModule {

    @Provides @Singleton fun provideCyclePredictor() = CyclePredictor()
    @Provides @Singleton fun provideRegularityAnalyzer() = RegularityAnalyzer()
    @Provides @Singleton fun provideFertileWindowEstimator() = FertileWindowEstimator()
    @Provides @Singleton fun providePcosSignalDetector() = PcosSignalDetector()
    @Provides @Singleton fun provideStressSignalDetector() = StressSignalDetector()
}
