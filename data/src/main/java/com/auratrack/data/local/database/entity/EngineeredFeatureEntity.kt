package com.auratrack.data.local.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.auratrack.domain.model.EngineeredFeature
import java.time.LocalDate

/**
 * Room entity for engineered features (daily calculated metrics).
 */
@Entity(tableName = "engineered_features")
data class EngineeredFeatureEntity(
    @PrimaryKey(autoGenerate = true)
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

    // Circadian Features
    val circadianPhaseShift: Float?,

    // Activity Variability
    val activityVariability7d: Float?
) {
    fun toDomain(): EngineeredFeature = EngineeredFeature(
        id = id,
        date = date,
        asrmScore = asrmScore,
        asrmAlert = asrmAlert,
        dailySteps = dailySteps,
        stepsAlert = stepsAlert,
        restingHr = restingHr,
        hrAlert = hrAlert,
        sleepDurationHours = sleepDurationHours,
        circadianPhaseShift = circadianPhaseShift,
        activityVariability7d = activityVariability7d
    )

    companion object {
        fun fromDomain(feature: EngineeredFeature): EngineeredFeatureEntity = EngineeredFeatureEntity(
            id = feature.id,
            date = feature.date,
            asrmScore = feature.asrmScore,
            asrmAlert = feature.asrmAlert,
            dailySteps = feature.dailySteps,
            stepsAlert = feature.stepsAlert,
            restingHr = feature.restingHr,
            hrAlert = feature.hrAlert,
            sleepDurationHours = feature.sleepDurationHours,
            circadianPhaseShift = feature.circadianPhaseShift,
            activityVariability7d = feature.activityVariability7d
        )
    }
}
