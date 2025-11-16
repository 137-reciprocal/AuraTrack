package com.auratrack.domain.model

import java.time.LocalDate
import java.time.LocalDateTime

/**
 * Domain model for AI-generated pattern insights.
 * Generated daily by Gemini Nano analyzing the past 7 days of data.
 */
data class InsightSummary(
    val id: Long = 0,
    val generatedDate: LocalDate,
    val generatedTimestamp: LocalDateTime,

    // The simple text summary from Gemini Nano
    val insightText: String,

    // Metadata
    val basedOnDaysCount: Int = 7,
    val hasSignificantPattern: Boolean = false
)
