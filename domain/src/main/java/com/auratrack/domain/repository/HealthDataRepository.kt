package com.auratrack.domain.repository

import java.time.LocalDate

/**
 * Repository interface for Health Connect data access.
 * Implemented in the data layer.
 */
interface HealthDataRepository {

    // Permission Management
    suspend fun checkPermissionsStatus(): Boolean
    suspend fun requestPermissions(): Boolean

    // Data Retrieval (returns null if no data available)
    suspend fun getStepsForDate(date: LocalDate): Int?
    suspend fun getRestingHeartRateForDate(date: LocalDate): Int?
    suspend fun getSleepDurationForDate(date: LocalDate): Float?
    suspend fun getSleepMidpointForDate(date: LocalDate): java.time.LocalTime?

    // Batch operations for historical data
    suspend fun getStepsForDateRange(startDate: LocalDate, endDate: LocalDate): Map<LocalDate, Int>
}
