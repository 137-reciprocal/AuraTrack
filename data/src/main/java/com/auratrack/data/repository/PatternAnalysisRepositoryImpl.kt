package com.auratrack.data.repository

import com.auratrack.data.ai.GeminiNanoClient
import com.auratrack.data.local.database.dao.AsrmEntryDao
import com.auratrack.data.local.database.dao.EngineeredFeatureDao
import com.auratrack.data.local.database.dao.InsightSummaryDao
import com.auratrack.data.local.database.entity.AsrmEntryEntity
import com.auratrack.data.local.database.entity.EngineeredFeatureEntity
import com.auratrack.data.local.database.entity.InsightSummaryEntity
import com.auratrack.domain.model.AsrmEntry
import com.auratrack.domain.model.EngineeredFeature
import com.auratrack.domain.model.InsightSummary
import com.auratrack.domain.repository.HealthDataRepository
import com.auratrack.domain.repository.PatternAnalysisRepository
import com.auratrack.domain.repository.UserPreferencesRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.sqrt

/**
 * Implementation of PatternAnalysisRepository.
 * Orchestrates data collection, feature engineering, and AI insights.
 */
@Singleton
class PatternAnalysisRepositoryImpl @Inject constructor(
    private val asrmDao: AsrmEntryDao,
    private val engineeredFeatureDao: EngineeredFeatureDao,
    private val insightDao: InsightSummaryDao,
    private val healthDataRepository: HealthDataRepository,
    private val geminiClient: GeminiNanoClient,
    private val userPreferencesRepository: UserPreferencesRepository
) : PatternAnalysisRepository {

    // ASRM Operations
    override suspend fun saveAsrmEntry(entry: AsrmEntry) {
        asrmDao.insert(AsrmEntryEntity.fromDomain(entry))
    }

    override suspend fun getAsrmEntry(date: LocalDate): AsrmEntry? {
        return asrmDao.getByDate(date)?.toDomain()
    }

    override fun getAsrmHistory(days: Int): Flow<List<AsrmEntry>> {
        return asrmDao.getRecent(days).map { list -> list.map { it.toDomain() } }
    }

    // Engineered Features Operations
    override suspend fun saveEngineeredFeature(feature: EngineeredFeature) {
        engineeredFeatureDao.insert(EngineeredFeatureEntity.fromDomain(feature))
    }

    override suspend fun getEngineeredFeature(date: LocalDate): EngineeredFeature? {
        return engineeredFeatureDao.getByDate(date)?.toDomain()
    }

    override fun getEngineeredFeatures(days: Int): Flow<List<EngineeredFeature>> {
        return engineeredFeatureDao.getRecent(days).map { list -> list.map { it.toDomain() } }
    }

    override fun getAllEngineeredFeatures(): Flow<List<EngineeredFeature>> {
        return engineeredFeatureDao.getAll().map { list -> list.map { it.toDomain() } }
    }

    // Insight Operations
    override suspend fun saveInsightSummary(insight: InsightSummary) {
        insightDao.insert(InsightSummaryEntity.fromDomain(insight))
    }

    override suspend fun getLatestInsight(): InsightSummary? {
        return insightDao.getLatest()?.toDomain()
    }

    override fun getInsightHistory(days: Int): Flow<List<InsightSummary>> {
        return insightDao.getRecent(days).map { list -> list.map { it.toDomain() } }
    }

    // Data Processing (Section 3.2)
    override suspend fun processDailyData(date: LocalDate): Result<EngineeredFeature> {
        return try {
            // Gather raw data
            val asrmEntry = getAsrmEntry(date)
            val steps = healthDataRepository.getStepsForDate(date)
            val rhr = healthDataRepository.getRestingHeartRateForDate(date)
            val sleepDuration = healthDataRepository.getSleepDurationForDate(date)
            val sleepMidpoint = healthDataRepository.getSleepMidpointForDate(date)

            // Calculate features
            val asrmScore = asrmEntry?.totalScore
            val asrmAlert = (asrmScore ?: 0) > 5

            val stepsAlert = (steps ?: Int.MAX_VALUE) < 6000
            val hrAlert = (rhr ?: 0) > 60

            // Circadian phase shift
            val circadianShift = calculateCircadianPhaseShift(date, sleepMidpoint)

            // Activity variability (7-day window)
            val activityVariability = calculateActivityVariability(date)

            val feature = EngineeredFeature(
                date = date,
                asrmScore = asrmScore,
                asrmAlert = asrmAlert,
                dailySteps = steps,
                stepsAlert = stepsAlert,
                restingHr = rhr,
                hrAlert = hrAlert,
                sleepDurationHours = sleepDuration,
                circadianPhaseShift = circadianShift,
                activityVariability7d = activityVariability
            )

            saveEngineeredFeature(feature)
            Result.success(feature)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Calculates circadian phase shift (Section 3.2.8).
     * Returns change in sleep midpoint from previous day (in hours).
     */
    private suspend fun calculateCircadianPhaseShift(
        date: LocalDate,
        currentMidpoint: LocalTime?
    ): Float? {
        if (currentMidpoint == null) return null

        val previousDate = date.minusDays(1)
        val previousMidpoint = healthDataRepository.getSleepMidpointForDate(previousDate)
            ?: return null

        // Calculate difference in hours
        val currentMinutes = currentMidpoint.hour * 60 + currentMidpoint.minute
        val previousMinutes = previousMidpoint.hour * 60 + previousMidpoint.minute

        var diff = (currentMinutes - previousMinutes) / 60f

        // Handle day boundary (e.g., 1 AM vs 11 PM)
        if (diff > 12) diff -= 24
        if (diff < -12) diff += 24

        return diff
    }

    /**
     * Calculates activity variability (Section 3.2.9).
     * Returns Coefficient of Variation for last 7 days of steps.
     */
    private suspend fun calculateActivityVariability(date: LocalDate): Float? {
        val startDate = date.minusDays(6)
        val endDate = date

        val stepsMap = healthDataRepository.getStepsForDateRange(startDate, endDate)
        if (stepsMap.size < 7) return null

        val stepsList = stepsMap.values.map { it.toFloat() }
        val mean = stepsList.average().toFloat()
        if (mean == 0f) return null

        val variance = stepsList.map { (it - mean) * (it - mean) }.average().toFloat()
        val stdDev = sqrt(variance)

        return stdDev / mean // Coefficient of Variation
    }

    // AI Insight Generation (Section 4)
    override suspend fun generateInsight(date: LocalDate): Result<InsightSummary> {
        return try {
            // Get last 7 days of features
            val endDate = date
            val startDate = date.minusDays(6)
            val features = engineeredFeatureDao.getDateRange(startDate, endDate)
                .map { it.toDomain() }

            if (features.isEmpty()) {
                return Result.failure(Exception("Not enough data for insights"))
            }

            // Generate insight using Gemini Nano
            val insightResult = geminiClient.generateInsight(features)
            val insightText = insightResult.getOrThrow()

            val insight = InsightSummary(
                generatedDate = date,
                generatedTimestamp = LocalDateTime.now(),
                insightText = insightText,
                basedOnDaysCount = features.size,
                hasSignificantPattern = insightText != "Your patterns appear to be stable this week."
            )

            saveInsightSummary(insight)
            Result.success(insight)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // Baseline Management (Section 3.3)
    override suspend fun checkAndEstablishBaseline(): Result<Boolean> {
        return try {
            val prefs = userPreferencesRepository.getUserPreferences().first()

            // If baseline is already established, nothing to do
            if (prefs.baselineEstablished) {
                return Result.success(true)
            }

            // Get the first data date
            val firstDate = prefs.firstDataDate
            if (firstDate == null) {
                // No data yet, set first data date to today
                userPreferencesRepository.setFirstDataDate(LocalDate.now())
                return Result.success(false)
            }

            // Check if we have 14 days of data
            val daysSinceFirst = java.time.temporal.ChronoUnit.DAYS.between(firstDate, LocalDate.now())
            if (daysSinceFirst < 14) {
                // Not enough data yet
                return Result.success(false)
            }

            // Calculate baseline averages from first 14 days
            val endDate = firstDate.plusDays(13) // Days 0-13 = 14 days
            val features = engineeredFeatureDao.getDateRange(firstDate, endDate)
                .map { it.toDomain() }

            if (features.size < 14) {
                // Not enough data collected yet
                return Result.success(false)
            }

            // Calculate average circadian phase shift (excluding nulls)
            val circadianShifts = features.mapNotNull { it.circadianPhaseShift }
            val avgCircadian = if (circadianShifts.isNotEmpty()) {
                circadianShifts.average().toFloat()
            } else {
                0f
            }

            // Calculate average activity variability (excluding nulls)
            val activityVariabilities = features.mapNotNull { it.activityVariability7d }
            val avgActivity = if (activityVariabilities.isNotEmpty()) {
                activityVariabilities.average().toFloat()
            } else {
                0f
            }

            // Store baseline and mark as established
            userPreferencesRepository.updateBaselineAverages(avgCircadian, avgActivity)
            userPreferencesRepository.setBaselineEstablished(true)

            Result.success(true)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
