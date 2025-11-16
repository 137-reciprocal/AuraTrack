package com.auratrack.data.local.crypto

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.google.crypto.tink.Aead
import com.google.crypto.tink.KeyTemplates
import com.google.crypto.tink.aead.AeadConfig
import com.google.crypto.tink.integration.android.AndroidKeysetManager
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.nio.charset.StandardCharsets
import java.security.SecureRandom
import javax.inject.Inject
import javax.inject.Singleton

/**
 * CryptoManager: Secure key management using Tink + DataStore.
 *
 * This class:
 * 1. Uses Tink's AndroidKeysetManager to generate a master key (Android Keystore-backed)
 * 2. Generates a random 256-bit passphrase for SQLCipher
 * 3. Encrypts the passphrase using the Tink master key
 * 4. Stores the encrypted passphrase in DataStore
 *
 * Replaces deprecated EncryptedSharedPreferences (Section 2.4).
 */
@Singleton
class CryptoManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    companion object {
        private const val KEYSET_NAME = "auratrack_master_keyset"
        private const val KEYSET_PREF_NAME = "auratrack_keyset_prefs"
        private const val ENCRYPTED_PASSPHRASE_KEY = "encrypted_db_passphrase"
        private const val MASTER_KEY_URI = "android-keystore://auratrack_master_key"
        private const val PASSPHRASE_LENGTH_BYTES = 32 // 256 bits
    }

    private val Context.cryptoDataStore: DataStore<Preferences> by preferencesDataStore(
        name = "crypto_datastore"
    )

    private val encryptedPassphraseKey = stringPreferencesKey(ENCRYPTED_PASSPHRASE_KEY)

    // In-memory cache of the passphrase to avoid repeated DataStore reads
    @Volatile
    private var cachedPassphrase: ByteArray? = null

    // Tink AEAD primitive for encryption/decryption
    private val aead: Aead by lazy {
        AeadConfig.register()

        val keysetManager = AndroidKeysetManager.Builder()
            .withSharedPref(context, KEYSET_NAME, KEYSET_PREF_NAME)
            .withKeyTemplate(KeyTemplates.get("AES256_GCM"))
            .withMasterKeyUri(MASTER_KEY_URI)
            .build()

        keysetManager.keysetHandle.getPrimitive(Aead::class.java)
    }

    /**
     * Gets the SQLCipher database passphrase.
     * Generates and stores a new one on first call.
     * Uses in-memory cache to avoid blocking DataStore reads on subsequent calls.
     */
    suspend fun getDatabasePassphrase(): ByteArray {
        // Return cached value if available
        cachedPassphrase?.let { return it }

        val encryptedPassphrase = context.cryptoDataStore.data
            .map { preferences -> preferences[encryptedPassphraseKey] }
            .first()

        val passphrase = if (encryptedPassphrase != null) {
            // Decrypt existing passphrase
            decryptPassphrase(encryptedPassphrase)
        } else {
            // Generate, encrypt, and store new passphrase
            val newPassphrase = generateRandomPassphrase()
            val encrypted = encryptPassphrase(newPassphrase)
            storeEncryptedPassphrase(encrypted)
            newPassphrase
        }

        // Cache the passphrase in memory
        cachedPassphrase = passphrase
        return passphrase
    }

    /**
     * Generates a cryptographically secure random passphrase.
     */
    private fun generateRandomPassphrase(): ByteArray {
        val passphrase = ByteArray(PASSPHRASE_LENGTH_BYTES)
        SecureRandom().nextBytes(passphrase)
        return passphrase
    }

    /**
     * Encrypts the passphrase using Tink's AEAD primitive.
     */
    private fun encryptPassphrase(passphrase: ByteArray): String {
        val encrypted = aead.encrypt(passphrase, null)
        return android.util.Base64.encodeToString(encrypted, android.util.Base64.NO_WRAP)
    }

    /**
     * Decrypts the passphrase using Tink's AEAD primitive.
     */
    private fun decryptPassphrase(encryptedBase64: String): ByteArray {
        val encrypted = android.util.Base64.decode(encryptedBase64, android.util.Base64.NO_WRAP)
        return aead.decrypt(encrypted, null)
    }

    /**
     * Stores the encrypted passphrase in DataStore.
     */
    private suspend fun storeEncryptedPassphrase(encryptedPassphrase: String) {
        context.cryptoDataStore.edit { preferences ->
            preferences[encryptedPassphraseKey] = encryptedPassphrase
        }
    }

    /**
     * Gets the passphrase as a String for SQLCipher SupportFactory.
     */
    suspend fun getDatabasePassphraseString(): String {
        return String(getDatabasePassphrase(), StandardCharsets.UTF_8)
    }
}
