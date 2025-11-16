package com.auratrack.data.local.database.dao

import androidx.room.*
import com.auratrack.data.local.database.entity.AsrmEntryEntity
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

/**
 * DAO for ASRM entries.
 */
@Dao
interface AsrmEntryDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entry: AsrmEntryEntity): Long

    @Query("SELECT * FROM asrm_entries WHERE date = :date LIMIT 1")
    suspend fun getByDate(date: LocalDate): AsrmEntryEntity?

    @Query("SELECT * FROM asrm_entries ORDER BY date DESC LIMIT :limit")
    fun getRecent(limit: Int): Flow<List<AsrmEntryEntity>>

    @Query("SELECT * FROM asrm_entries ORDER BY date DESC")
    fun getAll(): Flow<List<AsrmEntryEntity>>

    @Delete
    suspend fun delete(entry: AsrmEntryEntity)
}
