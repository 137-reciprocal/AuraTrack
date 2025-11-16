package com.auratrack.data.healthconnect

import android.content.Context
import androidx.health.connect.client.HealthConnectClient
import androidx.health.connect.client.permission.HealthPermission
import androidx.health.connect.client.records.HeartRateRecord
import androidx.health.connect.client.records.SleepSessionRecord
import androidx.health.connect.client.records.StepsRecord
import androidx.health.connect.client.request.ReadRecordsRequest
import androidx.health.connect.client.time.TimeRangeFilter
import com.auratrack.domain.repository.HealthDataRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Implementation of HealthDataRepository using Health Connect SDK.
 */
@Singleton
class HealthDataRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context
) : HealthDataRepository {

    private val healthConnectClient by lazy {
        HealthConnectClient.getOrCreate(context)
    }

    private val requiredPermissions = setOf(
        HealthPermission.getReadPermission(StepsRecord::class),
        HealthPermission.getReadPermission(HeartRateRecord::class),
        HealthPermission.getReadPermission(SleepSessionRecord::class)
    )

    override suspend fun checkPermissionsStatus(): Boolean = withContext(Dispatchers.IO) {
        try {
            val granted = healthConnectClient.permissionController.getGrantedPermissions()
            requiredPermissions.all { it in granted }
        } catch (e: Exception) {
            false
        }
    }

    override suspend fun requestPermissions(): Boolean {
        // Permissions are requested via Activity, not directly here
        // This method is a placeholder for checking status
        return checkPermissionsStatus()
    }

    override suspend fun getStepsForDate(date: LocalDate): Int? = withContext(Dispatchers.IO) {
        try {
            val startTime = date.atStartOfDay(ZoneId.systemDefault()).toInstant()
            val endTime = date.plusDays(1).atStartOfDay(ZoneId.systemDefault()).toInstant()

            val request = ReadRecordsRequest(
                recordType = StepsRecord::class,
                timeRangeFilter = TimeRangeFilter.between(startTime, endTime)
            )

            val response = healthConnectClient.readRecords(request)
            response.records.sumOf { it.count.toInt() }.takeIf { it > 0 }
        } catch (e: Exception) {
            null
        }
    }

    override suspend fun getRestingHeartRateForDate(date: LocalDate): Int? = withContext(Dispatchers.IO) {
        try {
            val startTime = date.atStartOfDay(ZoneId.systemDefault()).toInstant()
            val endTime = date.plusDays(1).atStartOfDay(ZoneId.systemDefault()).toInstant()

            val request = ReadRecordsRequest(
                recordType = HeartRateRecord::class,
                timeRangeFilter = TimeRangeFilter.between(startTime, endTime)
            )

            val response = healthConnectClient.readRecords(request)
            if (response.records.isEmpty()) return@withContext null

            // Calculate average heart rate for the day
            val allSamples = response.records.flatMap { it.samples }
            val avgBpm = allSamples.map { it.beatsPerMinute }.average()
            avgBpm.toInt()
        } catch (e: Exception) {
            null
        }
    }

    override suspend fun getSleepDurationForDate(date: LocalDate): Float? = withContext(Dispatchers.IO) {
        try {
            val startTime = date.atStartOfDay(ZoneId.systemDefault()).toInstant()
            val endTime = date.plusDays(1).atStartOfDay(ZoneId.systemDefault()).toInstant()

            val request = ReadRecordsRequest(
                recordType = SleepSessionRecord::class,
                timeRangeFilter = TimeRangeFilter.between(startTime, endTime)
            )

            val response = healthConnectClient.readRecords(request)
            if (response.records.isEmpty()) return@withContext null

            // Sum all sleep sessions for the date
            val totalMillis = response.records.sumOf {
                it.endTime.toEpochMilli() - it.startTime.toEpochMilli()
            }
            (totalMillis / (1000f * 60f * 60f)) // Convert to hours
        } catch (e: Exception) {
            null
        }
    }

    override suspend fun getSleepMidpointForDate(date: LocalDate): LocalTime? = withContext(Dispatchers.IO) {
        try {
            val startTime = date.atStartOfDay(ZoneId.systemDefault()).toInstant()
            val endTime = date.plusDays(1).atStartOfDay(ZoneId.systemDefault()).toInstant()

            val request = ReadRecordsRequest(
                recordType = SleepSessionRecord::class,
                timeRangeFilter = TimeRangeFilter.between(startTime, endTime)
            )

            val response = healthConnectClient.readRecords(request)
            val mainSession = response.records.maxByOrNull { session ->
                session.endTime.toEpochMilli() - session.startTime.toEpochMilli()
            } ?: return@withContext null

            // Calculate midpoint
            val midpointMillis = (mainSession.startTime.toEpochMilli() + mainSession.endTime.toEpochMilli()) / 2
            java.time.Instant.ofEpochMilli(midpointMillis)
                .atZone(ZoneId.systemDefault())
                .toLocalTime()
        } catch (e: Exception) {
            null
        }
    }

    override suspend fun getStepsForDateRange(
        startDate: LocalDate,
        endDate: LocalDate
    ): Map<LocalDate, Int> = withContext(Dispatchers.IO) {
        val result = mutableMapOf<LocalDate, Int>()
        var currentDate = startDate
        while (!currentDate.isAfter(endDate)) {
            getStepsForDate(currentDate)?.let { steps ->
                result[currentDate] = steps
            }
            currentDate = currentDate.plusDays(1)
        }
        result
    }
}
