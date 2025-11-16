package com.auratrack.data.worker

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.auratrack.domain.repository.PatternAnalysisRepository
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import java.time.LocalDate

/**
 * Daily WorkManager worker that processes health data and generates insights.
 * Runs every 24 hours as specified in Section 5.3.
 */
@HiltWorker
class DailyPatternAnalysisWorker @AssistedInject constructor(
    @Assisted appContext: Context,
    @Assisted workerParams: WorkerParameters,
    private val patternAnalysisRepository: PatternAnalysisRepository
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        return try {
            val today = LocalDate.now()

            // Step 1: Process daily data (fetch from Health Connect + calculate features)
            val featureResult = patternAnalysisRepository.processDailyData(today)
            if (featureResult.isFailure) {
                // Log but don't fail - might not have data yet
                return Result.success()
            }

            // Step 2: Check and establish baseline if needed (Section 3.3)
            patternAnalysisRepository.checkAndEstablishBaseline()

            // Step 3: Generate AI insight from last 7 days
            val insightResult = patternAnalysisRepository.generateInsight(today)
            if (insightResult.isFailure) {
                // Log but don't fail - might not have enough data
                return Result.success()
            }

            // Step 4: (Optional) Check for significant patterns and send notification
            val insight = insightResult.getOrNull()
            if (insight != null && insight.hasSignificantPattern) {
                // TODO: Send notification using NotificationManager
                // For now, just log
            }

            Result.success()
        } catch (e: Exception) {
            // Retry on failure
            Result.retry()
        }
    }

    companion object {
        const val WORK_NAME = "daily_pattern_analysis"
    }
}
