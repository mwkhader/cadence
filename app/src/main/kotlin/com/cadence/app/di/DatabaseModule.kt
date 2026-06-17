package com.cadence.app.di

import android.content.Context
import com.cadence.data.db.CadenceDatabase
import com.cadence.data.db.CycleDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): CadenceDatabase =
        CadenceDatabase.create(context)

    @Provides
    fun provideCycleDao(db: CadenceDatabase): CycleDao = db.cycleDao()
}
