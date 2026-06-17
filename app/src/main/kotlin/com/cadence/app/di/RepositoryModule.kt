package com.cadence.app.di

import com.cadence.core.repository.CycleRepository
import com.cadence.data.db.CycleDao
import com.cadence.data.repo.CycleRepositoryImpl
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object RepositoryModule {

    @Provides
    @Singleton
    fun provideCycleRepository(dao: CycleDao): CycleRepository = CycleRepositoryImpl(dao)
}
