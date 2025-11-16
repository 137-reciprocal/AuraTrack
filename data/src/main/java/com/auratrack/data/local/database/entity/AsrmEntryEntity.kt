package com.auratrack.data.local.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.auratrack.domain.model.AsrmEntry
import java.time.LocalDate

/**
 * Room entity for ASRM survey entries.
 */
@Entity(tableName = "asrm_entries")
data class AsrmEntryEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val date: LocalDate,
    val moodScore: Int,
    val selfConfidenceScore: Int,
    val sleepScore: Int,
    val speechScore: Int,
    val activityScore: Int,
    val totalScore: Int
) {
    fun toDomain(): AsrmEntry = AsrmEntry(
        id = id,
        date = date,
        moodScore = moodScore,
        selfConfidenceScore = selfConfidenceScore,
        sleepScore = sleepScore,
        speechScore = speechScore,
        activityScore = activityScore,
        totalScore = totalScore
    )

    companion object {
        fun fromDomain(asrm: AsrmEntry): AsrmEntryEntity = AsrmEntryEntity(
            id = asrm.id,
            date = asrm.date,
            moodScore = asrm.moodScore,
            selfConfidenceScore = asrm.selfConfidenceScore,
            sleepScore = asrm.sleepScore,
            speechScore = asrm.speechScore,
            activityScore = asrm.activityScore,
            totalScore = asrm.totalScore
        )
    }
}
