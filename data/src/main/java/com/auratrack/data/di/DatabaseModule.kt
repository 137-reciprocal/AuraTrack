package com.auratrack.data.di

import android.content.Context
import androidx.room.Room
import com.auratrack.data.local.crypto.CryptoManager
import com.auratrack.data.local.database.AuraTrackDatabase
import com.auratrack.data.local.database.dao.AsrmEntryDao
import com.auratrack.data.local.database.dao.EngineeredFeatureDao
import com.auratrack.data.local.database.dao.InsightSummaryDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.runBlocking
import net.sqlcipher.database.SupportFactory
import javax.inject.Singleton

/**
 * Hilt module for providing database and DAOs.
 * Configures Room with SQLCipher encryption (Section 2.3).
 */
@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(
        @ApplicationContext context: Context,
        cryptoManager: CryptoManager
    ): AuraTrackDatabase {
        // Get the passphrase from CryptoManager (Tink-encrypted, stored in DataStore)
        // Note: runBlocking is acceptable here because:
        // 1. Hilt providers must be synchronous
        // 2. CryptoManager caches the passphrase in memory after first retrieval
        // 3. This only blocks once on first app launch; subsequent accesses are instant
        val passphrase = runBlocking {
            cryptoManager.getDatabasePassphrase()
        }

        // Create SQLCipher SupportFactory
        val factory = SupportFactory(passphrase)

        return Room.databaseBuilder(
            context,
            AuraTrackDatabase::class.java,
            AuraTrackDatabase.DATABASE_NAME
        )
            .openHelperFactory(factory)
            .build()
    }

    @Provides
    fun provideAsrmEntryDao(database: AuraTrackDatabase): AsrmEntryDao {
        return database.asrmEntryDao()
    }

    @Provides
    fun provideEngineeredFeatureDao(database: AuraTrackDatabase): EngineeredFeatureDao {
        return database.engineeredFeatureDao()
    }

    @Provides
    fun provideInsightSummaryDao(database: AuraTrackDatabase): InsightSummaryDao {
        return database.insightSummaryDao()
    }
}
