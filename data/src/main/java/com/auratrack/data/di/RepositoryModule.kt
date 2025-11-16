package com.auratrack.data.di

import com.auratrack.data.healthconnect.HealthDataRepositoryImpl
import com.auratrack.data.local.datastore.UserPreferencesRepositoryImpl
import com.auratrack.data.repository.PatternAnalysisRepositoryImpl
import com.auratrack.domain.repository.HealthDataRepository
import com.auratrack.domain.repository.PatternAnalysisRepository
import com.auratrack.domain.repository.UserPreferencesRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Hilt module for binding repository interfaces to implementations.
 */
@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindPatternAnalysisRepository(
        impl: PatternAnalysisRepositoryImpl
    ): PatternAnalysisRepository

    @Binds
    @Singleton
    abstract fun bindHealthDataRepository(
        impl: HealthDataRepositoryImpl
    ): HealthDataRepository

    @Binds
    @Singleton
    abstract fun bindUserPreferencesRepository(
        impl: UserPreferencesRepositoryImpl
    ): UserPreferencesRepository
}
