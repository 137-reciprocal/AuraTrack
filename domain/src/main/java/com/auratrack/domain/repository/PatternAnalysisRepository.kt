package com.auratrack.domain.repository

import com.auratrack.domain.model.AsrmEntry
import com.auratrack.domain.model.EngineeredFeature
import com.auratrack.domain.model.InsightSummary
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

/**
 * Repository interface for pattern analysis operations.
 * Implemented in the data layer.
 */
interface PatternAnalysisRepository {

    // ASRM Operations
    suspend fun saveAsrmEntry(entry: AsrmEntry)
    suspend fun getAsrmEntry(date: LocalDate): AsrmEntry?
    fun getAsrmHistory(days: Int = 7): Flow<List<AsrmEntry>>

    // Engineered Features Operations
    suspend fun saveEngineeredFeature(feature: EngineeredFeature)
    suspend fun getEngineeredFeature(date: LocalDate): EngineeredFeature?
    fun getEngineeredFeatures(days: Int = 7): Flow<List<EngineeredFeature>>
    fun getAllEngineeredFeatures(): Flow<List<EngineeredFeature>>

    // Insight Operations
    suspend fun saveInsightSummary(insight: InsightSummary)
    suspend fun getLatestInsight(): InsightSummary?
    fun getInsightHistory(days: Int = 30): Flow<List<InsightSummary>>

    // Data Processing (triggered by WorkManager)
    suspend fun processDailyData(date: LocalDate): Result<EngineeredFeature>
    suspend fun generateInsight(date: LocalDate): Result<InsightSummary>

    // Baseline Management (Section 3.3)
    suspend fun checkAndEstablishBaseline(): Result<Boolean>
}
