package com.auratrack.domain.model

import java.time.LocalDate

/**
 * Domain model for user preferences and app state.
 * Includes the critical 14-day baseline establishment flag.
 */
data class UserPreferences(
    val userId: String = "default_user",

    // Onboarding state
    val hasCompletedOnboarding: Boolean = false,
    val hasAcknowledgedDisclaimer: Boolean = false,

    // 14-Day Baseline (Section 3.3)
    val firstDataDate: LocalDate? = null,
    val baselineEstablished: Boolean = false,

    // Baseline averages (calculated after 14 days)
    val baselineCircadianPhaseShift: Float? = null,
    val baselineActivityVariability7d: Float? = null,

    // Permissions
    val hasHealthConnectPermissions: Boolean = false,
    val hasNotificationPermissions: Boolean = false
)
