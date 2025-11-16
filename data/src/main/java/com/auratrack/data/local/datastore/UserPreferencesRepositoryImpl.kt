package com.auratrack.data.local.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.auratrack.domain.model.UserPreferences
import com.auratrack.domain.repository.UserPreferencesRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Implementation of UserPreferencesRepository using DataStore.
 */
@Singleton
class UserPreferencesRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context
) : UserPreferencesRepository {

    companion object {
        private val Context.userPrefsDataStore: DataStore<Preferences> by preferencesDataStore(
            name = "user_preferences"
        )

        private val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        private val DISCLAIMER_ACKNOWLEDGED = booleanPreferencesKey("disclaimer_acknowledged")
        private val HEALTH_CONNECT_PERMISSIONS = booleanPreferencesKey("health_connect_permissions")
        private val NOTIFICATION_PERMISSIONS = booleanPreferencesKey("notification_permissions")
        private val FIRST_DATA_DATE = stringPreferencesKey("first_data_date")
        private val BASELINE_ESTABLISHED = booleanPreferencesKey("baseline_established")
        private val BASELINE_CIRCADIAN = floatPreferencesKey("baseline_circadian_phase_shift")
        private val BASELINE_ACTIVITY = floatPreferencesKey("baseline_activity_variability")
    }

    override fun getUserPreferences(): Flow<UserPreferences> {
        return context.userPrefsDataStore.data.map { prefs ->
            UserPreferences(
                hasCompletedOnboarding = prefs[ONBOARDING_COMPLETED] ?: false,
                hasAcknowledgedDisclaimer = prefs[DISCLAIMER_ACKNOWLEDGED] ?: false,
                hasHealthConnectPermissions = prefs[HEALTH_CONNECT_PERMISSIONS] ?: false,
                hasNotificationPermissions = prefs[NOTIFICATION_PERMISSIONS] ?: false,
                firstDataDate = prefs[FIRST_DATA_DATE]?.let { LocalDate.parse(it) },
                baselineEstablished = prefs[BASELINE_ESTABLISHED] ?: false,
                baselineCircadianPhaseShift = prefs[BASELINE_CIRCADIAN],
                baselineActivityVariability7d = prefs[BASELINE_ACTIVITY]
            )
        }
    }

    override suspend fun updateOnboardingCompleted(completed: Boolean) {
        context.userPrefsDataStore.edit { it[ONBOARDING_COMPLETED] = completed }
    }

    override suspend fun updateDisclaimerAcknowledged(acknowledged: Boolean) {
        context.userPrefsDataStore.edit { it[DISCLAIMER_ACKNOWLEDGED] = acknowledged }
    }

    override suspend fun updateHealthConnectPermissions(granted: Boolean) {
        context.userPrefsDataStore.edit { it[HEALTH_CONNECT_PERMISSIONS] = granted }
    }

    override suspend fun updateNotificationPermissions(granted: Boolean) {
        context.userPrefsDataStore.edit { it[NOTIFICATION_PERMISSIONS] = granted }
    }

    override suspend fun setFirstDataDate(date: LocalDate) {
        context.userPrefsDataStore.edit { it[FIRST_DATA_DATE] = date.toString() }
    }

    override suspend fun setBaselineEstablished(established: Boolean) {
        context.userPrefsDataStore.edit { it[BASELINE_ESTABLISHED] = established }
    }

    override suspend fun updateBaselineAverages(
        circadianPhaseShift: Float,
        activityVariability: Float
    ) {
        context.userPrefsDataStore.edit { prefs ->
            prefs[BASELINE_CIRCADIAN] = circadianPhaseShift
            prefs[BASELINE_ACTIVITY] = activityVariability
        }
    }
}
