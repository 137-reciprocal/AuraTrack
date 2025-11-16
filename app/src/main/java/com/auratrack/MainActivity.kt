package com.auratrack

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.navigation.compose.rememberNavController
import androidx.work.*
import com.auratrack.data.worker.DailyPatternAnalysisWorker
import com.auratrack.ui.navigation.AuraTrackNavHost
import com.auratrack.ui.theme.AuraTrackTheme
import dagger.hilt.android.AndroidEntryPoint
import java.util.concurrent.TimeUnit

/**
 * Main activity for AuraTrack.
 * Sets up navigation, theme, and WorkManager for daily data processing.
 */
@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Schedule daily pattern analysis worker (Section 5.3)
        scheduleDailyAnalysisWorker()

        setContent {
            AuraTrackTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val navController = rememberNavController()
                    AuraTrackNavHost(navController = navController)
                }
            }
        }
    }

    /**
     * Schedules the daily pattern analysis worker.
     * Runs every 24 hours with battery constraints.
     */
    private fun scheduleDailyAnalysisWorker() {
        val constraints = Constraints.Builder()
            .setRequiresBatteryNotLow(true)
            .build()

        val workRequest = PeriodicWorkRequestBuilder<DailyPatternAnalysisWorker>(
            repeatInterval = 24,
            repeatIntervalTimeUnit = TimeUnit.HOURS
        )
            .setConstraints(constraints)
            .build()

        WorkManager.getInstance(applicationContext).enqueueUniquePeriodicWork(
            DailyPatternAnalysisWorker.WORK_NAME,
            ExistingPeriodicWorkPolicy.KEEP,
            workRequest
        )
    }
}
