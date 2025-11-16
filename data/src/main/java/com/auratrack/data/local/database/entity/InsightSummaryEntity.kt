package com.auratrack.data.local.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.auratrack.domain.model.InsightSummary
import java.time.LocalDate
import java.time.LocalDateTime

/**
 * Room entity for AI-generated insights.
 */
@Entity(tableName = "insight_summaries")
data class InsightSummaryEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val generatedDate: LocalDate,
    val generatedTimestamp: LocalDateTime,
    val insightText: String,
    val basedOnDaysCount: Int,
    val hasSignificantPattern: Boolean
) {
    fun toDomain(): InsightSummary = InsightSummary(
        id = id,
        generatedDate = generatedDate,
        generatedTimestamp = generatedTimestamp,
        insightText = insightText,
        basedOnDaysCount = basedOnDaysCount,
        hasSignificantPattern = hasSignificantPattern
    )

    companion object {
        fun fromDomain(insight: InsightSummary): InsightSummaryEntity = InsightSummaryEntity(
            id = insight.id,
            generatedDate = insight.generatedDate,
            generatedTimestamp = insight.generatedTimestamp,
            insightText = insight.insightText,
            basedOnDaysCount = insight.basedOnDaysCount,
            hasSignificantPattern = insight.hasSignificantPattern
        )
    }
}
