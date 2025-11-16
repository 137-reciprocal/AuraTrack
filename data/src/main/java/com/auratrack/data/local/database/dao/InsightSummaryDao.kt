package com.auratrack.data.local.database.dao

import androidx.room.*
import com.auratrack.data.local.database.entity.InsightSummaryEntity
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

/**
 * DAO for insight summaries.
 */
@Dao
interface InsightSummaryDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(insight: InsightSummaryEntity): Long

    @Query("SELECT * FROM insight_summaries ORDER BY generatedDate DESC LIMIT 1")
    suspend fun getLatest(): InsightSummaryEntity?

    @Query("SELECT * FROM insight_summaries ORDER BY generatedDate DESC LIMIT :limit")
    fun getRecent(limit: Int): Flow<List<InsightSummaryEntity>>

    @Query("SELECT * FROM insight_summaries WHERE generatedDate >= :startDate ORDER BY generatedDate DESC")
    fun getSince(startDate: LocalDate): Flow<List<InsightSummaryEntity>>

    @Delete
    suspend fun delete(insight: InsightSummaryEntity)
}
