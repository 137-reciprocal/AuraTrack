package com.auratrack.domain.repository

import com.auratrack.domain.model.UserPreferences
import kotlinx.coroutines.flow.Flow

/**
 * Repository interface for user preferences and app state.
 * Implemented in the data layer using DataStore.
 */
interface UserPreferencesRepository {

    fun getUserPreferences(): Flow<UserPreferences>

    suspend fun updateOnboardingCompleted(completed: Boolean)
    suspend fun updateDisclaimerAcknowledged(acknowledged: Boolean)
    suspend fun updateHealthConnectPermissions(granted: Boolean)
    suspend fun updateNotificationPermissions(granted: Boolean)

    suspend fun setFirstDataDate(date: java.time.LocalDate)
    suspend fun setBaselineEstablished(established: Boolean)
    suspend fun updateBaselineAverages(
        circadianPhaseShift: Float,
        activityVariability: Float
    )
}
