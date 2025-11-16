package com.auratrack.data.local.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.auratrack.data.local.database.dao.AsrmEntryDao
import com.auratrack.data.local.database.dao.EngineeredFeatureDao
import com.auratrack.data.local.database.dao.InsightSummaryDao
import com.auratrack.data.local.database.entity.AsrmEntryEntity
import com.auratrack.data.local.database.entity.Converters
import com.auratrack.data.local.database.entity.EngineeredFeatureEntity
import com.auratrack.data.local.database.entity.InsightSummaryEntity

/**
 * Room database for AuraTrack.
 * Encrypted using SQLCipher (passphrase from CryptoManager).
 */
@Database(
    entities = [
        AsrmEntryEntity::class,
        EngineeredFeatureEntity::class,
        InsightSummaryEntity::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AuraTrackDatabase : RoomDatabase() {
    abstract fun asrmEntryDao(): AsrmEntryDao
    abstract fun engineeredFeatureDao(): EngineeredFeatureDao
    abstract fun insightSummaryDao(): InsightSummaryDao

    companion object {
        const val DATABASE_NAME = "auratrack_database"
    }
}
