package com.auratrack.domain.model

import java.time.LocalDate

/**
 * Domain model representing the engineered features calculated daily.
 * These features are derived from raw Health Connect data and ASRM scores.
 */
data class EngineeredFeature(
    val id: Long = 0,
    val date: LocalDate,

    // ASRM Features
    val asrmScore: Int?,
    val asrmAlert: Boolean,

    // Activity Features
    val dailySteps: Int?,
    val stepsAlert: Boolean,

    // Heart Rate Features
    val restingHr: Int?,
    val hrAlert: Boolean,

    // Sleep Features
    val sleepDurationHours: Float?,

    // Circadian Features (most critical)
    val circadianPhaseShift: Float?, // +hours = delay, -hours = advance

    // Activity Variability (key early warning)
    val activityVariability7d: Float? // Coefficient of Variation
)
