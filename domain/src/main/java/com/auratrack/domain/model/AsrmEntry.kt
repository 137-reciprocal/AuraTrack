package com.auratrack.domain.model

import java.time.LocalDate

/**
 * Domain model for Altman Self-Rating Mania Scale (ASRM) survey entry.
 * Each question is scored 0-4, total score ranges from 0-20.
 */
data class AsrmEntry(
    val id: Long = 0,
    val date: LocalDate,

    // The 5 ASRM questions (each scored 0-4)
    val moodScore: Int,           // Q1: Mood/Feeling
    val selfConfidenceScore: Int, // Q2: Self-confidence
    val sleepScore: Int,          // Q3: Sleep need
    val speechScore: Int,         // Q4: Speech/Talkativeness
    val activityScore: Int,       // Q5: Activity level

    // Calculated total (sum of all 5)
    val totalScore: Int = moodScore + selfConfidenceScore + sleepScore + speechScore + activityScore
)
