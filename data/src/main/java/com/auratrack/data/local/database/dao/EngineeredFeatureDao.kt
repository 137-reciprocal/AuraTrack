package com.auratrack.data.local.database.dao

import androidx.room.*
import com.auratrack.data.local.database.entity.EngineeredFeatureEntity
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

/**
 * DAO for engineered features.
 */
@Dao
interface EngineeredFeatureDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(feature: EngineeredFeatureEntity): Long

    @Query("SELECT * FROM engineered_features WHERE date = :date LIMIT 1")
    suspend fun getByDate(date: LocalDate): EngineeredFeatureEntity?

    @Query("SELECT * FROM engineered_features ORDER BY date DESC LIMIT :limit")
    fun getRecent(limit: Int): Flow<List<EngineeredFeatureEntity>>

    @Query("SELECT * FROM engineered_features ORDER BY date DESC")
    fun getAll(): Flow<List<EngineeredFeatureEntity>>

    @Query("SELECT * FROM engineered_features WHERE date >= :startDate AND date <= :endDate ORDER BY date ASC")
    suspend fun getDateRange(startDate: LocalDate, endDate: LocalDate): List<EngineeredFeatureEntity>

    @Delete
    suspend fun delete(feature: EngineeredFeatureEntity)
}
